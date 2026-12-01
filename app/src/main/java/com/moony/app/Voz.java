package com.moony.app;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import java.util.ArrayList;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.SystemClock;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.CountDownLatch;
import org.json.JSONObject;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.speech.RecognitionService;

public class Voz {

    interface Oyente {
        void nivel(float v);
        void parcial(String texto);
        void resultado(String texto);
        void error(int codigo);
    }

    final Activity act;
    final Handler ui = new Handler(Looper.getMainLooper());
    final SharedPreferences prefs;
    TextToSpeech tts;
    SpeechRecognizer reconocedor;
    Runnable alTerminar;
    boolean listo = false;
    boolean siempre = false;
        String servicioUsado = "ninguno";
    float tono = 1f;
    float velocidad = 1f;

    boolean propia = true;
    String vozPropia = "moony-1";
    static final String CLAUDE = "es_MX-claude-high";
    static final String DANIELA = "es_AR-daniela-high";
    int gen = 0;
    MediaPlayer mp;
    CountDownLatch esperaFin;
    final Object cerrojo = new Object();

    Voz(Activity a) {
        act = a;
        prefs = a.getSharedPreferences("moony", Context.MODE_PRIVATE);
        tono = prefs.getFloat("tono", 1f);
        velocidad = prefs.getFloat("velocidad", 1f);
        propia = prefs.getBoolean("voz_propia", true);
        vozPropia = prefs.getString("voz_propia_id", "moony-1");
        if (!idValido(vozPropia)) vozPropia = "moony-1";
        oirPropio = prefs.getBoolean("oir_propio", true);
        tts = new TextToSpeech(a, new TextToSpeech.OnInitListener() {
            public void onInit(int estado) {
                if (estado == TextToSpeech.SUCCESS) {
                    tts.setLanguage(Locale.forLanguageTag("es"));
                    tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                        public void onStart(String id) { }
                        public void onDone(String id) { terminar(); }
                        public void onError(String id) { terminar(); }
                        public void onStop(String id, boolean interrumpido) { }
                    });
                    tts.setPitch(tono);
                    tts.setSpeechRate(velocidad);
                    listo = true;
                    aplicarVozGuardada();
                }
            }
        });
    }

    void terminar() {
        final Runnable r = alTerminar;
        alTerminar = null;
        if (r != null) ui.post(r);
    }

    ArrayList<Voice> vocesEspanol() {
        ArrayList<Voice> lista = new ArrayList<Voice>();
        if (!listo) return lista;
        try {
            for (Voice v : tts.getVoices()) {
                boolean instalada = !v.getFeatures()
                        .contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED);
                if (v.getLocale().getLanguage().equals("es") && instalada) lista.add(v);
            }
        } catch (Exception e) { }
        Collections.sort(lista, new Comparator<Voice>() {
            public int compare(Voice a, Voice b) {
                return a.getName().compareTo(b.getName());
            }
        });
        return lista;
    }

    String etiqueta(Voice v, int n) {
        String pais = v.getLocale().getDisplayCountry(Locale.forLanguageTag("es"));
        if (pais.length() == 0) pais = v.getLocale().getLanguage();
        return "Voz " + n + " · " + pais + (v.isNetworkConnectionRequired() ? " (internet)" : "");
    }

    void elegir(Voice v) {
        tts.setVoice(v);
        propia = false;
        prefs.edit().putString("voz", v.getName()).putBoolean("voz_propia", false).apply();
    }

    void aplicarVozGuardada() {
        String nombre = prefs.getString("voz", null);
        if (nombre == null) return;
        for (Voice v : vocesEspanol()) {
            if (v.getName().equals(nombre)) {
                tts.setVoice(v);
                break;
            }
        }
    }

    void ajustarRelativo(float dTono, float dVel) {
        tono = Math.max(0.6f, Math.min(1.6f, tono + dTono));
        velocidad = Math.max(0.6f, Math.min(1.6f, velocidad + dVel));
        guardarAjustes();
    }

    void restablecer() {
        tono = 1f;
        velocidad = 1f;
        guardarAjustes();
    }

    void guardarAjustes() {
        tts.setPitch(tono);
        tts.setSpeechRate(velocidad);
        prefs.edit().putFloat("tono", tono).putFloat("velocidad", velocidad).apply();
    }

    void hablar(String texto) {
        hablar(texto, null);
    }

    void hablar(String texto, Runnable alFinal) {
        String limpio = Formato.paraVoz(texto);
        if (limpio.length() == 0 || (!propia && !listo)) {
            if (alFinal != null) ui.post(alFinal);
            return;
        }
        if (limpio.length() > 3500) limpio = limpio.substring(0, 3500);
        alTerminar = alFinal;
        if (propia) {
            hablarPropia(limpio);
            return;
        }
        tts.speak(limpio, TextToSpeech.QUEUE_FLUSH, null, "moony");
    }

    void parar() {
        alTerminar = null;
        cortarPropia();
        if (tts != null) tts.stop();
    }

    static final String[] NUBE = {};

    static final String[] MOONY = {"moony-1", "moony-2", "moony-3", "moony-4"};

    boolean idValido(String id) {
        if (id.equals(CLAUDE) || id.equals(DANIELA)) return true;
        for (String m : MOONY) if (id.equals(m)) return true;
        for (String n : NUBE) if (id.equals("cf-" + n)) return true;
        return false;
    }

    void elegirPropia(String id) {
        propia = true;
        vozPropia = id;
        prefs.edit().putBoolean("voz_propia", true).putString("voz_propia_id", id).apply();
    }

    void cortarPropia() {
        synchronized (cerrojo) {
            gen++;
            if (mp != null) {
                try { mp.stop(); } catch (Exception e) { }
            }
            if (esperaFin != null) esperaFin.countDown();
        }
    }

    void hablarPropia(String texto) {
        cortarPropia();
        final int mia;
        synchronized (cerrojo) { mia = gen; }
        final ArrayList<String> trozos = trocear(texto);
        new Thread(new Runnable() {
            public void run() { leerTrozos(trozos, mia); }
        }).start();
    }

    void leerTrozos(ArrayList<String> trozos, int mia) {
        try {
            Servidor.idInstalacion(act);
            Servidor.sesionCache = Acceso.token(act);
        } catch (Throwable e) { }
        byte[] actual = pedirAudio(trozos.get(0));
        int i = 0;
        while (true) {
            if (mia != gen) return;
            if (actual == null) {
                respaldo(trozos, i, mia);
                return;
            }
            final byte[][] siguiente = new byte[1][];
            Thread t = null;
            if (i + 1 < trozos.size()) {
                final String s = trozos.get(i + 1);
                t = new Thread(new Runnable() {
                    public void run() { siguiente[0] = pedirAudio(s); }
                });
                t.start();
            }
            reproducir(actual, mia);
            if (mia != gen) return;
            if (t == null) break;
            try { t.join(); } catch (InterruptedException e) { return; }
            actual = siguiente[0];
            i++;
        }
        if (mia == gen) terminar();
    }

    void respaldo(ArrayList<String> trozos, int desde, final int mia) {
        final StringBuilder sb = new StringBuilder();
        for (int k = desde; k < trozos.size(); k++) sb.append(trozos.get(k)).append(' ');
        ui.post(new Runnable() {
            public void run() {
                if (mia != gen) return;
                if (listo) tts.speak(sb.toString(), TextToSpeech.QUEUE_FLUSH, null, "moony");
                else terminar();
            }
        });
    }

    byte[] pedirAudio(String texto) {
        HttpURLConnection con = null;
        try {
            JSONObject j = new JSONObject();
            j.put("texto", texto);
            j.put("voz", vozPropia);
            j.put("velocidad", velocidad);
            byte[] cuerpo = j.toString().getBytes("UTF-8");
            con = (HttpURLConnection) new URL(Servidor.DIRECCION + "/voz").openConnection();
            con.setRequestMethod("POST");
            con.setConnectTimeout(10000);
            con.setReadTimeout(25000);
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("x-moony-clave", Servidor.CLAVE);
            if (Servidor.idCache != null) con.setRequestProperty("x-moony-id", Servidor.idCache);
            if (Servidor.sesionCache != null) con.setRequestProperty("x-moony-sesion", Servidor.sesionCache);
            con.setDoOutput(true);
            con.setFixedLengthStreamingMode(cuerpo.length);
            OutputStream os = con.getOutputStream();
            os.write(cuerpo);
            os.close();
            String tipo = con.getContentType();
            if (con.getResponseCode() != 200 || tipo == null || !tipo.startsWith("audio")) return null;
            InputStream is = con.getInputStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] b = new byte[16384];
            int n;
            while ((n = is.read(b)) > 0) bos.write(b, 0, n);
            return bos.toByteArray();
        } catch (Throwable e) {
            return null;
        } finally {
            if (con != null) con.disconnect();
        }
    }

    void reproducir(byte[] wav, int mia) {
        File f = null;
        MediaPlayer m = null;
        final CountDownLatch fin = new CountDownLatch(1);
        try {
            f = File.createTempFile("moony_voz", ".wav", act.getCacheDir());
            FileOutputStream os = new FileOutputStream(f);
            os.write(wav);
            os.close();
            m = new MediaPlayer();
            m.setAudioAttributes(new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA).build());
            m.setDataSource(f.getAbsolutePath());
            m.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                public void onCompletion(MediaPlayer p) { fin.countDown(); }
            });
            m.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                public boolean onError(MediaPlayer p, int what, int extra) {
                    fin.countDown();
                    return true;
                }
            });
            m.prepare();
            synchronized (cerrojo) {
                if (mia != gen) return;
                mp = m;
                esperaFin = fin;
                m.start();
            }
            fin.await();
        } catch (Throwable e) {
        } finally {
            synchronized (cerrojo) {
                if (mp == m) mp = null;
                if (esperaFin == fin) esperaFin = null;
            }
            if (m != null) {
                try { m.release(); } catch (Exception e) { }
            }
            if (f != null) f.delete();
        }
    }

    ArrayList<String> trocear(String t) {
        ArrayList<String> r = new ArrayList<String>();
        StringBuilder cur = new StringBuilder();
        for (String frase : t.split("(?<=[.!?…:;])\\s+")) {
            int tope = r.size() == 0 ? 120 : 450;
            while (frase.length() > tope) {
                int corte = frase.lastIndexOf(' ', tope);
                if (corte < 60) corte = tope;
                if (cur.length() > 0) {
                    r.add(cur.toString());
                    cur.setLength(0);
                }
                r.add(frase.substring(0, corte).trim());
                frase = frase.substring(corte).trim();
                tope = 450;
            }
            if (frase.length() == 0) continue;
            if (cur.length() > 0 && cur.length() + frase.length() + 1 > tope) {
                r.add(cur.toString());
                cur.setLength(0);
            }
            if (cur.length() > 0) cur.append(' ');
            cur.append(frase);
        }
        if (cur.length() > 0) r.add(cur.toString());
        if (r.size() == 0) r.add(t);
        return r;
    }

    void opcion(ArrayList<String> items, ArrayList<Runnable> acc, String texto, Runnable r) {
        items.add(texto);
        acc.add(r);
    }

    String nombreActual() {
        if (!propia) return "Voz del teléfono";
        for (int k = 0; k < MOONY.length; k++) {
            if (MOONY[k].equals(vozPropia)) return "Moony · Voz " + (k + 1);
        }
        return "Moony";
    }

    void menu() {
        menu(null);
    }

    void menu(final Runnable alCambiar) {
        final ArrayList<String> items = new ArrayList<String>();
        final ArrayList<Runnable> acc = new ArrayList<Runnable>();
        for (int k = 0; k < MOONY.length; k++) {
            final String idm = MOONY[k];
            opcion(items, acc, "Moony · Voz " + (k + 1) + (propia && vozPropia.equals(idm) ? "  ✓" : ""),
                    new Runnable() { public void run() { elegirPropia(idm); } });
        }
        for (final String n : NUBE) {
            final String id = "cf-" + n;
            opcion(items, acc, "Moony · " + n.substring(0, 1).toUpperCase() + n.substring(1) + " (nube)"
                    + (propia && vozPropia.equals(id) ? "  ✓" : ""),
                    new Runnable() { public void run() { elegirPropia(id); } });
        }
        final ArrayList<Voice> voces = vocesEspanol();
        for (int i = 0; i < voces.size(); i++) {
            final Voice vz = voces.get(i);
            opcion(items, acc, "Teléfono · " + etiqueta(vz, i + 1),
                    new Runnable() { public void run() { elegir(vz); } });
        }
        if (!propia) {
            opcion(items, acc, "Voz más grave",
                    new Runnable() { public void run() { ajustarRelativo(-0.1f, 0f); } });
            opcion(items, acc, "Voz más aguda",
                    new Runnable() { public void run() { ajustarRelativo(0.1f, 0f); } });
        }
        opcion(items, acc, "Hablar más rápido",
                new Runnable() { public void run() { ajustarRelativo(0f, 0.1f); } });
        opcion(items, acc, "Hablar más lento",
                new Runnable() { public void run() { ajustarRelativo(0f, -0.1f); } });
        opcion(items, acc, "Restablecer tono y velocidad",
                new Runnable() { public void run() { restablecer(); } });

        new AlertDialog.Builder(act)
            .setTitle("Voz de Moony")
            .setItems(items.toArray(new String[0]), new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int cual) {
                    acc.get(cual).run();
                    parar();
                    hablar("Hola, soy Moony. Así suena mi voz.");
                    if (alCambiar != null) alCambiar.run();
                }
            }).show();
    }

    boolean oirPropio = true;
    volatile int genOir = 0;
    volatile int ultimoPico = 0;

    void oirPropio(boolean v) {
        oirPropio = v;
        prefs.edit().putBoolean("oir_propio", v).apply();
    }

    boolean hayPermisoMic() {
        return act.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;
    }

    void escucharPropia(final Oyente o) {
        final int mia = ++genOir;
        new Thread(new Runnable() {
            public void run() { grabarYEnviar(o, mia); }
        }).start();
    }

    void fallaOir(final Oyente o, final int mia, final int codigo) {
        ui.post(new Runnable() {
            public void run() {
                if (mia != genOir) return;
                boolean delServidor = codigo == SpeechRecognizer.ERROR_NETWORK
                        || codigo == SpeechRecognizer.ERROR_NETWORK_TIMEOUT
                        || codigo == SpeechRecognizer.ERROR_SERVER
                        || codigo == SpeechRecognizer.ERROR_RECOGNIZER_BUSY;
                if (delServidor && buscarReconocedor() != null) escucharSistema(o);
                else o.error(codigo);
            }
        });
    }

    void grabarYEnviar(final Oyente o, final int mia) {
        byte[] wav = grabarVoz(o, mia);
        if (wav == null) return;

        String texto = null;
        int fallo = 0;
        HttpURLConnection con = null;
        try {
            Servidor.idInstalacion(act);
            Servidor.sesionCache = Acceso.token(act);
            con = (HttpURLConnection) new URL(Servidor.DIRECCION + "/oir").openConnection();
            con.setRequestMethod("POST");
            con.setConnectTimeout(10000);
            con.setReadTimeout(25000);
            con.setRequestProperty("Content-Type", "audio/wav");
            con.setRequestProperty("x-moony-clave", Servidor.CLAVE);
            if (Servidor.idCache != null) con.setRequestProperty("x-moony-id", Servidor.idCache);
            if (Servidor.sesionCache != null) con.setRequestProperty("x-moony-sesion", Servidor.sesionCache);
            con.setDoOutput(true);
            con.setFixedLengthStreamingMode(wav.length);
            OutputStream os = con.getOutputStream();
            os.write(wav);
            os.close();
            int codigo = con.getResponseCode();
            InputStream is = codigo >= 400 ? con.getErrorStream() : con.getInputStream();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            if (is != null) {
                byte[] b = new byte[8192];
                int n;
                while ((n = is.read(b)) > 0) bos.write(b, 0, n);
            }
      if (codigo == 200) {
                texto = new JSONObject(new String(bos.toByteArray(), "UTF-8")).optString("texto", "").trim();
            } else if (codigo == 429 || codigo == 503) {
                fallo = SpeechRecognizer.ERROR_RECOGNIZER_BUSY;
            } else {
                fallo = SpeechRecognizer.ERROR_SERVER;
            }
        } catch (java.net.SocketTimeoutException e) {
            fallo = SpeechRecognizer.ERROR_NETWORK_TIMEOUT;
        } catch (Throwable e) {
            fallo = SpeechRecognizer.ERROR_NETWORK;
        } finally {
            if (con != null) con.disconnect();
        }
        if (mia != genOir) return;
        if (fallo != 0) {
            fallaOir(o, mia, fallo);
            return;
        }
        if (texto == null || texto.length() == 0) {
            fallaOir(o, mia, SpeechRecognizer.ERROR_NO_MATCH);
            return;
        }

        final String fin = texto.replaceAll("(?i)\\b(mony|moni|mooni|mooney|moonie)\\b", "Moony");
        ui.post(new Runnable() {
            public void run() {
                if (mia == genOir) o.resultado(fin);
            }
        });
    }

    byte[] grabarVoz(final Oyente o, final int mia) {
        final int tasa = 16000;
        AudioRecord ar = null;
        try {
            int minimo = AudioRecord.getMinBufferSize(tasa, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);

            int[] fuentes = {MediaRecorder.AudioSource.VOICE_RECOGNITION, MediaRecorder.AudioSource.MIC};
            for (int fuente : fuentes) {
                try {
                    ar = new AudioRecord(fuente, tasa, AudioFormat.CHANNEL_IN_MONO,
                            AudioFormat.ENCODING_PCM_16BIT, Math.max(minimo * 2, 32000));
                    if (ar.getState() == AudioRecord.STATE_INITIALIZED) {
                        ar.startRecording();
                        if (ar.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING) break;
                    }
                } catch (Throwable e) { }
                if (ar != null) {
                    try { ar.stop(); } catch (Exception e) { }
                    ar.release();
                    ar = null;
                }
            }
            if (ar == null) {
                fallaOir(o, mia, SpeechRecognizer.ERROR_AUDIO);
                return null;
            }
            ArrayList<byte[]> bloques = new ArrayList<byte[]>();
            byte[] buf = new byte[3200];
            long inicio = SystemClock.uptimeMillis();
            long ultimaVoz = 0;
            boolean hablo = false;
            int bloquesVoz = 0;
            double fondo = -1;
            double pico = 0;
            boolean falloLectura = false;
            while (mia == genOir) {
                int n = ar.read(buf, 0, buf.length);
                if (n <= 0) { falloLectura = true; break; }
                double suma = 0;
                for (int k = 0; k + 1 < n; k += 2) {
                    short m = (short) ((buf[k] & 0xFF) | (buf[k + 1] << 8));
                    suma += (double) m * m;
                }
                double rms = Math.sqrt(suma / Math.max(1, n / 2));
                long ahora = SystemClock.uptimeMillis();
                if (rms > pico) pico = rms;

                if (fondo < 0) fondo = Math.min(rms, 150);
                else if (rms < fondo) fondo = fondo * 0.6 + rms * 0.4;
                else if (!hablo) fondo = Math.min(fondo * 0.97 + rms * 0.03, 1500);
                if (rms > Math.max(80, fondo * 2.5 + 60)) {
                    hablo = true;
                    ultimaVoz = ahora;
                    bloquesVoz++;
                }
                bloques.add(java.util.Arrays.copyOf(buf, n));
                if (!hablo && bloques.size() > 8) bloques.remove(0);
                final float nivel = (float) Math.min(1.0, rms / Math.max(400.0, pico));
                ui.post(new Runnable() {
                    public void run() {
                        if (mia == genOir) o.nivel(nivel);
                    }
                });
                if (hablo && ahora - ultimaVoz > 850) break;
                if (!hablo && ahora - inicio > 9000) break;
                if (ahora - inicio > 25000) break;
            }
            ultimoPico = (int) pico;
            if (mia != genOir) return null;
            if (!hablo) {

                boolean mudo = falloLectura || pico < 20;
                fallaOir(o, mia, mudo ? SpeechRecognizer.ERROR_AUDIO : SpeechRecognizer.ERROR_SPEECH_TIMEOUT);
                return null;
            }
            if (bloquesVoz < 2) {
                fallaOir(o, mia, SpeechRecognizer.ERROR_NO_MATCH);
                return null;
            }
            ByteArrayOutputStream pcm = new ByteArrayOutputStream();
            for (byte[] b : bloques) pcm.write(b, 0, b.length);
            return envolverWav16(subirVolumen(pcm.toByteArray()), tasa);
        } catch (Throwable e) {
            fallaOir(o, mia, SpeechRecognizer.ERROR_AUDIO);
            return null;
        } finally {
            if (ar != null) {
                try { ar.stop(); } catch (Exception e) { }
                ar.release();
            }
        }
    }

    static byte[] subirVolumen(byte[] pcm) {
        int max = 1;
        for (int k = 0; k + 1 < pcm.length; k += 2) {
            int m = Math.abs((short) ((pcm[k] & 0xFF) | (pcm[k + 1] << 8)));
            if (m > max) max = m;
        }
        if (max >= 8000) return pcm;
        double g = Math.min(20.0, 12000.0 / max);
        byte[] r = new byte[pcm.length];
        for (int k = 0; k + 1 < pcm.length; k += 2) {
            int m = (short) ((pcm[k] & 0xFF) | (pcm[k + 1] << 8));
            int v = (int) Math.max(-32768, Math.min(32767, Math.round(m * g)));
            r[k] = (byte) (v & 0xFF);
            r[k + 1] = (byte) ((v >> 8) & 0xFF);
        }
        return r;
    }

    static byte[] envolverWav16(byte[] pcm, int tasa) {
        byte[] h = new byte[44];
        byte[] riff = "RIFF".getBytes();
        byte[] wave = "WAVEfmt ".getBytes();
        byte[] data = "data".getBytes();
        System.arraycopy(riff, 0, h, 0, 4);
        poner32(h, 4, 36 + pcm.length);
        System.arraycopy(wave, 0, h, 8, 8);
        poner32(h, 16, 16);
        h[20] = 1;
        h[22] = 1;
        poner32(h, 24, tasa);
        poner32(h, 28, tasa * 2);
        h[32] = 2;
        h[34] = 16;
        System.arraycopy(data, 0, h, 36, 4);
        poner32(h, 40, pcm.length);
        byte[] r = new byte[44 + pcm.length];
        System.arraycopy(h, 0, r, 0, 44);
        System.arraycopy(pcm, 0, r, 44, pcm.length);
        return r;
    }

    static void poner32(byte[] b, int pos, int v) {
        b[pos] = (byte) (v & 0xFF);
        b[pos + 1] = (byte) ((v >> 8) & 0xFF);
        b[pos + 2] = (byte) ((v >> 16) & 0xFF);
        b[pos + 3] = (byte) ((v >> 24) & 0xFF);
    }

    ComponentName buscarReconocedor() {
        PackageManager pm = act.getPackageManager();
        ComponentName google = null;
        ComponentName otro = null;
        for (ResolveInfo ri : pm.queryIntentServices(
                new Intent(RecognitionService.SERVICE_INTERFACE), 0)) {
            if (ri.serviceInfo == null) continue;
            if (ri.serviceInfo.packageName.equals(act.getPackageName())) continue;
            ComponentName c = new ComponentName(ri.serviceInfo.packageName, ri.serviceInfo.name);
            if (ri.serviceInfo.packageName.equals("com.google.android.googlequicksearchbox")) google = c;
            else if (otro == null) otro = c;
        }
        return google != null ? google : otro;
    }

    void escuchar(final Oyente o) {
        detenerEscucha();
        parar();
        if (oirPropio && hayPermisoMic()) {
            servicioUsado = "Moony";
            escucharPropia(o);
        } else {
            escucharSistema(o);
        }
    }

    void escucharSistema(final Oyente o) {
        detenerEscucha();
        parar();
        reconocedor = null;
        servicioUsado = "ninguno";
        try {
            ComponentName servicio = buscarReconocedor();
            if (servicio != null) {
                reconocedor = SpeechRecognizer.createSpeechRecognizer(act, servicio);
                servicioUsado = servicio.getPackageName();
            } else if (Build.VERSION.SDK_INT >= 31
                    && SpeechRecognizer.isOnDeviceRecognitionAvailable(act)) {
                reconocedor = SpeechRecognizer.createOnDeviceSpeechRecognizer(act);
                servicioUsado = "en el teléfono";
            }
        } catch (Exception e) {
            reconocedor = null;
        }
        if (reconocedor == null) {
            o.error(SpeechRecognizer.ERROR_CLIENT);
            return;
        }
        reconocedor.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { }
            public void onBeginningOfSpeech() { }
            public void onRmsChanged(float rms) {
                o.nivel(Math.max(0f, Math.min(1f, (rms + 2f) / 12f)));
            }
            public void onBufferReceived(byte[] b) { }
            public void onEndOfSpeech() { }
            public void onError(int codigo) { o.error(codigo); }
            public void onResults(Bundle r) {
                ArrayList<String> l = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (l != null && l.size() > 0) o.resultado(l.get(0));
                else o.error(SpeechRecognizer.ERROR_NO_MATCH);
            }
            public void onPartialResults(Bundle r) {
                ArrayList<String> l = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (l != null && l.size() > 0) o.parcial(l.get(0));
            }
            public void onEvent(int tipo, Bundle b) { }
        });

        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es");
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, act.getPackageName());
        reconocedor.startListening(i);
    }

    void detenerEscucha() {
        genOir++;
        if (reconocedor != null) {
            try {
                reconocedor.cancel();
                reconocedor.destroy();
            } catch (Exception e) { }
            reconocedor = null;
        }
    }

    void apagar() {
        detenerEscucha();
        parar();
        if (tts != null) tts.shutdown();
    }
}