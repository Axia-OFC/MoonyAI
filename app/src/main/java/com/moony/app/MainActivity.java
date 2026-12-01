package com.moony.app;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.SpeechRecognizer;
import android.speech.tts.Voice;
import android.text.Spanned;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;

public class MainActivity extends Activity {

    static final int ESCUCHANDO = 1, PENSANDO = 2, HABLANDO = 3;

    final Handler ui = new Handler(Looper.getMainLooper());

    int LUNA_GRANDE, LUNA_CAB, HUECO;

    FrameLayout escena, lunaCaja, vozPanel;
    LinearLayout chat, mensajes;
    View cabecera, huecoLuna, barra;
    TextView chipLunitas;
        ImageView lunaLunitas;
    ScrollView scroll;
    EditText caja;
    TextView chip, saludo, vozEstado, vozTexto;
    ImageView luna;
    Brillos brillos;
    MenuLateral menu;    PanelAjustes ajustes;
    PanelPersonalizacion personalizacion;
    PanelLicencias licencias;
    static String chatPendiente;
    ObjectAnimator latido, flotarY, flotarRot;
    Voz voz;

    boolean pensando = false;
    boolean cargando = false;
    boolean hayMensajes = false;
    boolean lunaCentro = true;
    boolean animando = false;
    boolean modoVoz = false;
    int estadoActual = ESCUCHANDO;
    int silencios = 0;
    int reintentos = 0;
    float nivelSuave = 0f;

    Chats.Chat actual = new Chats.Chat();
    String cuentaMostrada = null;
    JSONArray historial = actual.mensajes;

    String adjMime = null;
    String adjData = null;
    String adjNombre = null;

    int dp(int v) {
        return Estilos.dp(this, v);
    }

    String horaActual() {
        return new java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(new java.util.Date());
    }

    void abajo() {
        scroll.post(new Runnable() {
            public void run() { scroll.scrollTo(0, mensajes.getHeight()); }
        });
    }

    TextView burbuja(String texto, boolean mia) {
        return burbuja(texto, mia, null, true);
    }

    TextView burbuja(String texto, boolean mia, String horaTxt, boolean animar) {
        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lf = new LinearLayout.LayoutParams(-2, -2);
        lf.gravity = mia ? Gravity.END : Gravity.START;
        lf.setMargins(0, dp(6), 0, dp(6));
        fila.setLayoutParams(lf);

        TextView t = new TextView(this);
        t.setText(texto);
        t.setTextSize(16);
        t.setTextColor(mia ? Estilos.TINTA : Estilos.TEXTO);
        t.setLineSpacing(0f, 1.1f);
        t.setPadding(dp(15), dp(11), dp(15), dp(11));
        t.setBackground(Estilos.formaBurbuja(this, mia));
        t.setMaxWidth((int) (getResources().getDisplayMetrics().widthPixels * 0.78f));
        t.setOnLongClickListener(new View.OnLongClickListener() {
            public boolean onLongClick(View v) {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("Moony", ((TextView) v).getText().toString()));
                Toast.makeText(MainActivity.this, "Mensaje copiado", Toast.LENGTH_SHORT).show();
                return true;
            }
        });
        fila.addView(t, new LinearLayout.LayoutParams(-2, -2));

        TextView hora = new TextView(this);
        hora.setText(horaTxt != null ? horaTxt : horaActual());
        hora.setTextSize(11);
        hora.setTextColor(Estilos.SUAVE);
        LinearLayout.LayoutParams lh = new LinearLayout.LayoutParams(-2, -2);
        lh.gravity = mia ? Gravity.END : Gravity.START;
        lh.setMargins(dp(6), dp(2), dp(6), 0);
        fila.addView(hora, lh);

        mensajes.addView(fila);
        if (animar) {
            fila.setAlpha(0f);
            fila.setTranslationY(dp(14));
            fila.animate().alpha(1f).translationY(0f).setDuration(240).start();
        }
        abajo();
        return t;
    }

    void escribir(final TextView t, final Spanned completo) {
        final int total = completo.length();
        final int paso = Math.max(1, total / 120);
        final int[] n = {0};
        ui.post(new Runnable() {
            public void run() {
                n[0] = Math.min(total, n[0] + paso);
                t.setText(completo.subSequence(0, n[0]));
                abajo();
                if (n[0] < total) ui.postDelayed(this, 18);
            }
        });
    }

    void pararLatido() {
        latido.cancel();
        luna.setAlpha(1f);
        luna.setScaleX(1f);
        luna.setScaleY(1f);
    }

    void pulsar(long duracion) {
        latido.cancel();
        latido.setDuration(duracion);
        latido.start();
    }

    float[] poseCentro() {
        int cw = chat.getWidth();
        int alto = chat.getHeight();
        float arriba, abajoY;
        if (modoVoz) {
            arriba = dp(70);
            abajoY = alto - dp(220);
        } else {
            arriba = cabecera.getBottom();
            abajoY = barra.getTop() - (hayMensajes ? 0 : dp(50));
        }
        float tam = Math.min(LUNA_GRANDE, abajoY - arriba - dp(16));
        if (tam < dp(90)) tam = dp(90);
        float x = (cw - tam) / 2f;
        float y = arriba + ((abajoY - arriba) - tam) / 2f;
        return new float[]{x, y, tam / LUNA_GRANDE};
    }

    float[] poseCabecera() {
        float x = dp(18) + dp(54);
        float y = cabecera.getTop() + (cabecera.getHeight() - LUNA_CAB) / 2f;
        return new float[]{x, y, (float) LUNA_CAB / LUNA_GRANDE};
    }

    void colocarLuna() {
        if (chat.getWidth() == 0) return;
        float[] p = lunaCentro ? poseCentro() : poseCabecera();
        lunaCaja.setTranslationX(p[0]);
        lunaCaja.setTranslationY(p[1]);
        lunaCaja.setScaleX(p[2]);
        lunaCaja.setScaleY(p[2]);
        if (lunaCentro) {
            saludo.setTranslationY(p[1] + p[2] * LUNA_GRANDE * 0.88f + dp(4));
        }
    }

    void moverLuna(boolean aCentro) {
        lunaCentro = aCentro;
        float[] p = aCentro ? poseCentro() : poseCabecera();
        animando = true;
        lunaCaja.animate()
                .translationX(p[0]).translationY(p[1]).scaleX(p[2]).scaleY(p[2])
                .setDuration(650)
                .setInterpolator(new DecelerateInterpolator(1.6f))
                .withEndAction(new Runnable() {
                    public void run() {
                        animando = false;
                        colocarLuna();
                    }
                }).start();
        if (aCentro) {
            saludo.setTranslationY(p[1] + p[2] * LUNA_GRANDE * 0.88f + dp(4));
            iniciarFlotar();
        } else {
            pararFlotar();
        }
        animarHueco(aCentro ? 0 : HUECO);
        mostrarBrillos(aCentro);
        actualizarSaludo();
    }

    void animarHueco(int hasta) {
        final ViewGroup.LayoutParams lp = huecoLuna.getLayoutParams();
        ValueAnimator va = ValueAnimator.ofInt(lp.width, hasta);
        va.setDuration(650);
        va.setInterpolator(new DecelerateInterpolator(1.6f));
        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                lp.width = (Integer) a.getAnimatedValue();
                huecoLuna.setLayoutParams(lp);
            }
        });
        va.start();
    }

    void iniciarFlotar() {
        if (flotarY != null) return;
        flotarY = ObjectAnimator.ofFloat(luna, "translationY", -dp(7), dp(7));
        flotarY.setDuration(2600);
        flotarY.setRepeatCount(ObjectAnimator.INFINITE);
        flotarY.setRepeatMode(ObjectAnimator.REVERSE);
        flotarY.setInterpolator(new AccelerateDecelerateInterpolator());
        flotarY.start();

        flotarRot = ObjectAnimator.ofFloat(luna, "rotation", -2.5f, 2.5f);
        flotarRot.setDuration(4100);
        flotarRot.setRepeatCount(ObjectAnimator.INFINITE);
        flotarRot.setRepeatMode(ObjectAnimator.REVERSE);
        flotarRot.setInterpolator(new AccelerateDecelerateInterpolator());
        flotarRot.start();
    }

    void pararFlotar() {
        if (flotarY != null) { flotarY.cancel(); flotarY = null; }
        if (flotarRot != null) { flotarRot.cancel(); flotarRot = null; }
        luna.setTranslationY(0f);
        luna.setRotation(0f);
    }

    void mostrarBrillos(boolean ver) {
        if (ver) {
            brillos.setVisibility(View.VISIBLE);
            brillos.iniciar();
            brillos.animate().alpha(1f).setDuration(500).start();
        } else {
            brillos.animate().alpha(0f).setDuration(400).withEndAction(new Runnable() {
                public void run() {
                    if (brillos.getAlpha() == 0f) {
                        brillos.detener();
                        brillos.setVisibility(View.GONE);
                    }
                }
            }).start();
        }
    }

    void actualizarSaludo() {
        boolean ver = !hayMensajes && !modoVoz;
        saludo.animate().alpha(ver ? 1f : 0f).setDuration(350).start();
    }

    void pasarAlChat() {
        if (hayMensajes) return;
        hayMensajes = true;
        if (!modoVoz) moverLuna(false);
        actualizarSaludo();
    }

    void abrirMenu() {
        if (modoVoz) return;
        ocultarTeclado();
        menu.abrir(actual.id);
    }

    void iniciarChatNuevo() {
        if (pensando) {
            Toast.makeText(this, "Espera a que Moony termine de responder.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (actual.vacio()) return;
        reiniciarChat();
    }

    void reiniciarChat() {
        actual = new Chats.Chat();
        historial = actual.mensajes;
        mensajes.removeAllViews();
        hayMensajes = false;
        quitarAdjunto();
        caja.setText("");
        voz.parar();
        if (modoVoz) salirModoVoz();
        else moverLuna(true);
    }

    void cargarChat(String id) {
        if (pensando) {
            Toast.makeText(this, "Espera a que Moony termine de responder.", Toast.LENGTH_SHORT).show();
            return;
        }
        Chats.Chat c = Chats.cargar(this, id);
        if (c == null) {
            Toast.makeText(this, "No pude abrir ese chat.", Toast.LENGTH_SHORT).show();
            return;
        }
        voz.parar();
        actual = c;
        historial = c.mensajes;
        quitarAdjunto();
        caja.setText("");
        mostrarMensajesGuardados();
        hayMensajes = true;
        if (lunaCentro && !modoVoz) moverLuna(false);
        else actualizarSaludo();
    }

    void mostrarMensajesGuardados() {
        mensajes.removeAllViews();
        for (int i = 0; i < historial.length(); i++) {
            try {
                JSONObject m = historial.getJSONObject(i);
                boolean mio = m.getString("rol").equals("user");
                String texto = m.getString("texto");
                String hora = m.optString("hora", null);
                if (mio) {
                    burbuja(textoVisibleUsuario(texto), true, hora, false);
                } else {
                    TextView t = burbuja("", false, hora, false);
                    t.setText(Formato.formatear(texto));
                }
            } catch (Exception e) { }
        }
        abajo();
    }

    String textoVisibleUsuario(String texto) {
        if (texto.startsWith("[Adjunto: ")) {
            int fin = texto.indexOf("] ");
            if (fin > 0) return "Adjunto: " + texto.substring(10, fin) + "\n" + texto.substring(fin + 2);
        }
        return texto;
    }

    void eliminarChat(String id) {
        Chats.borrar(this, id);
        if (id.equals(actual.id)) reiniciarChat();
    }

    void cambiarTitulo(String id, String titulo) {
        Chats.renombrar(this, id, titulo);
        if (id.equals(actual.id)) actual.titulo = titulo;
    }

    void pedirTitulo(final Chats.Chat chat) {
        chat.titulo = "";
        final JSONArray inicio = new JSONArray();
        for (int i = 0; i < chat.mensajes.length() && i < 2; i++) {
            try {
                inicio.put(chat.mensajes.getJSONObject(i));
            } catch (Exception e) { }
        }
        new Thread(new Runnable() {
            public void run() {
                final String t = Servidor.titulo(inicio);
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (t != null) {
                            chat.titulo = t;
                            Chats.guardar(MainActivity.this, chat);
                            if (menu.estaAbierto()) menu.refrescar();
                        } else {
                            chat.titulo = null;
                        }
                    }
                });
            }
        }).start();
    }

        void mostrarAjustes() {
        ocultarTeclado();
        ajustes.abrir();
    }

    void estadoVoz(int e) {
        estadoActual = e;
        if (e == ESCUCHANDO) {
            pararLatido();
            vozEstado.setText("Te escucho…");
            brillos.setEnergia(1.8f);
        } else if (e == PENSANDO) {
            vozEstado.setText("Pensando…");
            pulsar(700);
            brillos.setEnergia(3f);
        } else {
            vozEstado.setText("Hablando…  (toca la luna para interrumpir)");
            pulsar(480);
            brillos.setEnergia(2.4f);
        }
    }

    void pulsoVoz(float v) {
        nivelSuave = nivelSuave * 0.7f + v * 0.3f;
        float s = 1f + 0.09f * nivelSuave;
        luna.setScaleX(s);
        luna.setScaleY(s);
    }

    void entrarModoVoz() {
        if (modoVoz || pensando || cargando) return;
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 3);
            return;
        }
        ocultarTeclado();
        modoVoz = true;
        silencios = 0;
        reintentos = 0;
        vozTexto.setText("");
        vozPanel.setAlpha(0f);
        vozPanel.setVisibility(View.VISIBLE);
        vozPanel.animate().alpha(1f).setDuration(300).start();
        moverLuna(true);
        actualizarSaludo();
        escucharVoz();
    }

    void salirModoVoz() {
        if (!modoVoz) return;
        modoVoz = false;
        voz.detenerEscucha();
        voz.parar();
        pararLatido();
        brillos.setEnergia(1f);
        vozPanel.animate().alpha(0f).setDuration(250).withEndAction(new Runnable() {
            public void run() {
                if (!modoVoz) vozPanel.setVisibility(View.GONE);
            }
        }).start();
        moverLuna(!hayMensajes);
        actualizarSaludo();
    }

    void escucharVoz() {
        if (!modoVoz) return;
        estadoVoz(ESCUCHANDO);
        vozEstado.setText("Preparando…");
        final boolean[] oyendo = {false};
        voz.escuchar(new Voz.Oyente() {
            public void nivel(float v) {
                if (!oyendo[0]) {
                    oyendo[0] = true;
                    if (estadoActual == ESCUCHANDO) vozEstado.setText("Te escucho…");
                }
                if (estadoActual == ESCUCHANDO) pulsoVoz(v);
            }
            public void parcial(String t) {
                if (!oyendo[0]) {
                    oyendo[0] = true;
                    if (estadoActual == ESCUCHANDO) vozEstado.setText("Te escucho…");
                }
                vozTexto.setText(t);
            }
            public void resultado(String t) {
                silencios = 0;
                reintentos = 0;
                ui.post(new Runnable() {
                    public void run() { voz.detenerEscucha(); }
                });
                hablarConMoony(t);
            }
            public void error(int c) {
                errorVoz(c);
            }
        });
    }

    void escucharDeNuevo(long espera) {
        ui.postDelayed(new Runnable() {
            public void run() {
                if (modoVoz && !pensando) escucharVoz();
            }
        }, espera);
    }

    void errorVoz(int c) {
        if (!modoVoz) return;
        if (c == SpeechRecognizer.ERROR_NO_MATCH || c == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
            silencios++;
            if (silencios >= 2) {
                salirModoVoz();
                Toast.makeText(this, "No te escuché (volumen del micrófono: " + voz.ultimoPico
                        + "). Toca el micrófono para hablar otra vez.", Toast.LENGTH_LONG).show();
            } else {
                escucharDeNuevo(350);
            }
            return;
        }
        if (c == SpeechRecognizer.ERROR_RECOGNIZER_BUSY && reintentos < 3) {
            reintentos++;
            escucharDeNuevo(700);
            return;
        }
        String msg;
        if (c == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
            msg = "Falta el permiso del micrófono.";
        } else if (c == SpeechRecognizer.ERROR_NETWORK || c == SpeechRecognizer.ERROR_NETWORK_TIMEOUT) {
            msg = "Sin conexión para reconocer la voz.";
        } else if (c == SpeechRecognizer.ERROR_CLIENT && "ninguno".equals(voz.servicioUsado)) {
            msg = "Este teléfono no tiene reconocimiento de voz. Activa \"Oír con Moony\" en Personalización.";
        } else {
            msg = "No pude usar el reconocimiento de voz (código " + c + ", servicio: " + voz.servicioUsado + ").";
        }
        salirModoVoz();
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    void hablarConMoony(String t) {
        vozTexto.setText(t);
        estadoVoz(PENSANDO);
        enviar(t, null, null, null, true);
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] permisos, int[] res) {
        super.onRequestPermissionsResult(req, permisos, res);
        if (req == 3) {
            if (res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED) {
                entrarModoVoz();
            } else {
                Toast.makeText(this, "Activa el micrófono para MoonyAI y vuelve a tocar el micrófono",
                        Toast.LENGTH_LONG).show();
                startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName())));
            }
        }
    }

    void menuVoz() {
        voz.menu();
    }

    void ocultarTeclado() {
        InputMethodManager im = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        im.hideSoftInputFromWindow(caja.getWindowToken(), 0);
        caja.clearFocus();
    }

        void pintarLunitas() {
        if (chipLunitas == null) return;
        android.content.SharedPreferences sp = getSharedPreferences("moony_lunitas", 0);
        int quedan = sp.getInt("restantes", -1);
        int max = sp.getInt("maximo", -1);
        long reinicio = sp.getLong("reinicio", 0);
        if (quedan >= 0 && max > 0 && reinicio > 0 && System.currentTimeMillis() >= reinicio) quedan = max;
        int color;
        String texto;
        if (quedan < 0) {
            color = Estilos.SUAVE;
            texto = "-- lunitas";
        } else {
            boolean poco = max > 0 && quedan * 4 < max;
            color = quedan == 0 ? 0xFFFF8A80 : (poco ? Estilos.ROSA : Estilos.LILA);
            texto = quedan + (quedan == 1 ? " lunita" : " lunitas");
        }
        chipLunitas.setText(texto);
        chipLunitas.setTextColor(color);
        lunaLunitas.setImageDrawable(Iconos.icono(Iconos.LUNA, color));
    }

    void mostrarLunitas() {
        android.content.SharedPreferences sp = getSharedPreferences("moony_lunitas", 0);
        int quedan = sp.getInt("restantes", -1);
        int max = sp.getInt("maximo", -1);
        long reinicio = sp.getLong("reinicio", 0);
        long ahora = System.currentTimeMillis();
        if (quedan >= 0 && max > 0 && reinicio > 0 && ahora >= reinicio) {
            quedan = max;
            reinicio = 0;
        }
        String t;
        if (quedan < 0) {
            t = "Todavía no sé cuántas lunitas tienes. Envía un mensaje y lo veo.";
        } else {
            t = "Tienes " + quedan + " de " + max + " lunitas.";
            if (reinicio > 0 && quedan < max) {
                long min = Math.max(1, (reinicio - ahora + 59999) / 60000);
                t += "\nSe reinician en " + (min >= 60 ? (min / 60) + " h " + (min % 60) + " min" : min + " min");
            }
            t += "\nCada 20 letras gastan 1; con foto o archivo, 7 más.";
        }
        Toast.makeText(this, t, Toast.LENGTH_LONG).show();
    }

    View crearCabecera() {
        LinearLayout cab = new LinearLayout(this);
        cab.setOrientation(LinearLayout.HORIZONTAL);
        cab.setGravity(Gravity.CENTER_VERTICAL);
        cab.setPadding(dp(18), dp(12), dp(18), dp(12));

        TextView menuBtn = new TextView(this);
        Iconos.poner(menuBtn, Iconos.MENU, Estilos.LILA);
        menuBtn.setTextSize(22);
        menuBtn.setTextColor(Estilos.LILA);
        menuBtn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lmb = new LinearLayout.LayoutParams(dp(44), dp(44));
        lmb.setMargins(0, 0, dp(10), 0);
        cab.addView(menuBtn, lmb);
        menuBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { abrirMenu(); }
        });

        huecoLuna = new View(this);
        cab.addView(huecoLuna, new LinearLayout.LayoutParams(0, LUNA_CAB));

        LinearLayout titulos = new LinearLayout(this);
        titulos.setOrientation(LinearLayout.VERTICAL);
                TextView nombre = new TextView(this);
        nombre.setText("MoonyAI");
        nombre.setTextSize(26);
        nombre.setTypeface(Estilos.quicksand(this));
        nombre.setTextColor(Estilos.ROSA);

        LinearLayout filaLunitas = new LinearLayout(this);
        filaLunitas.setOrientation(LinearLayout.HORIZONTAL);
        filaLunitas.setGravity(Gravity.CENTER_VERTICAL);
        lunaLunitas = new ImageView(this);
        filaLunitas.addView(lunaLunitas, new LinearLayout.LayoutParams(dp(12), dp(12)));
        chipLunitas = new TextView(this);
        chipLunitas.setTextSize(12);
        chipLunitas.setTextColor(Estilos.SUAVE);
        chipLunitas.setIncludeFontPadding(false);
        chipLunitas.setPadding(dp(5), 0, 0, 0);
        filaLunitas.addView(chipLunitas);
        filaLunitas.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { mostrarLunitas(); }
        });
        titulos.addView(nombre);
        titulos.addView(filaLunitas);
        cab.addView(titulos);

        cab.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
        pintarLunitas();

        final TextView altavoz = new TextView(this);
        Iconos.poner(altavoz, Iconos.SILENCIO, Estilos.LILA);
        altavoz.setTextSize(22);
        altavoz.setGravity(Gravity.CENTER);
        cab.addView(altavoz, new LinearLayout.LayoutParams(dp(44), dp(44)));
        altavoz.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                voz.siempre = !voz.siempre;
                Iconos.poner(altavoz, voz.siempre ? Iconos.VOLUMEN : Iconos.SILENCIO, Estilos.LILA);
                if (!voz.siempre) voz.parar();
                Toast.makeText(MainActivity.this,
                        voz.siempre ? "Moony leerá sus respuestas en el chat"
                                    : "Moony no leerá las respuestas del chat",
                        Toast.LENGTH_SHORT).show();
            }
        });
        altavoz.setOnLongClickListener(new View.OnLongClickListener() {
            public boolean onLongClick(View v) {
                menuVoz();
                return true;
            }
        });
        cabecera = cab;
        return cab;
    }

        View crearBarra() {
        LinearLayout b = new LinearLayout(this);
        b.setOrientation(LinearLayout.VERTICAL);
        b.setPadding(dp(12), dp(8), dp(12), dp(12));

        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setBackground(Estilos.panel(this, 26));
        tarjeta.setPadding(dp(18), dp(14), dp(10), dp(10));
        b.addView(tarjeta, new LinearLayout.LayoutParams(-1, -2));

        caja = new EditText(this);
        caja.setHint("Escríbele a Moony");

        caja.setTypeface(Estilos.quicksand(this));
        final boolean[] ayuda = {true};
        caja.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(android.text.Editable s) {
                boolean vacio = s.length() == 0;
                if (vacio != ayuda[0]) {
                    ayuda[0] = vacio;
                    caja.setTypeface(vacio ? Estilos.quicksand(MainActivity.this) : Typeface.DEFAULT);
                    caja.setTextSize(vacio ? 21 : 17);
                }
            }
        });
        caja.setHintTextColor(Estilos.SUAVE);
        caja.setTextColor(Estilos.TEXTO);
        caja.setTextSize(21);
        caja.setMaxLines(6);
        caja.setBackground(null);
        caja.setPadding(0, dp(2), dp(8), dp(8));
        tarjeta.addView(caja, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        tarjeta.addView(fila, new LinearLayout.LayoutParams(-1, -2));

        TextView mas = new TextView(this);
        mas.setTextSize(22);
        Iconos.poner(mas, Iconos.MAS, Estilos.LILA);
        mas.setGravity(Gravity.CENTER);
        fila.addView(mas, new LinearLayout.LayoutParams(dp(40), dp(40)));
        mas.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new AlertDialog.Builder(MainActivity.this)
                    .setItems(new String[]{"Foto o imagen", "Archivo (PDF, texto...)"},
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int cual) {
                                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                                i.addCategory(Intent.CATEGORY_OPENABLE);
                                i.setType(cual == 0 ? "image/*" : "*/*");
                                startActivityForResult(i, 1);
                            }
                        })
                    .show();
            }
        });

        TextView version = new TextView(this);
        version.setText("Moony 0.2.0");
        version.setTextSize(14);
        version.setTypeface(Estilos.quicksand(this));
        version.setTextColor(Estilos.TARJETA);
        version.setGravity(Gravity.CENTER);
        version.setPadding(dp(14), 0, dp(14), 0);
        android.graphics.drawable.GradientDrawable pastilla = new android.graphics.drawable.GradientDrawable();
        pastilla.setCornerRadius(dp(20));
        pastilla.setColor(Estilos.LILA);
        version.setBackground(pastilla);
        LinearLayout.LayoutParams lv = new LinearLayout.LayoutParams(-2, dp(34));
        lv.setMargins(dp(8), 0, 0, 0);
        fila.addView(version, lv);

        fila.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));

        TextView mic = new TextView(this);
        mic.setTextSize(20);
        Iconos.poner(mic, Iconos.MIC, Estilos.LILA);
        mic.setGravity(Gravity.CENTER);
        fila.addView(mic, new LinearLayout.LayoutParams(dp(40), dp(40)));
        mic.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { entrarModoVoz(); }
        });

        TextView enviar = new TextView(this);
        enviar.setTextSize(18);
        Iconos.poner(enviar, Iconos.ENVIAR, Estilos.TINTA);
        enviar.setTextColor(Estilos.TINTA);
        enviar.setGravity(Gravity.CENTER);
        enviar.setBackground(Estilos.botonEnviar());
        LinearLayout.LayoutParams le = new LinearLayout.LayoutParams(dp(40), dp(40));
        le.setMargins(dp(6), 0, 0, 0);
        fila.addView(enviar, le);
        enviar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { enviarMensaje(); }
        });

        barra = b;
        return b;
    }

    View crearPanelVoz() {
        vozPanel = new FrameLayout(this);
        vozPanel.setBackground(Estilos.fondoPantalla());
        vozPanel.setClickable(true);
        vozPanel.setVisibility(View.GONE);

        TextView cerrar = new TextView(this);
        Iconos.poner(cerrar, Iconos.CERRAR, Estilos.TEXTO);
        cerrar.setTextSize(20);
        cerrar.setTextColor(Estilos.TEXTO);
        cerrar.setGravity(Gravity.CENTER);
        cerrar.setBackground(Estilos.panelOvalo(this));
        FrameLayout.LayoutParams lc = new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.TOP | Gravity.END);
        lc.setMargins(0, dp(14), dp(16), 0);
        vozPanel.addView(cerrar, lc);
        cerrar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { salirModoVoz(); }
        });

        LinearLayout textos = new LinearLayout(this);
        textos.setOrientation(LinearLayout.VERTICAL);
        textos.setGravity(Gravity.CENTER_HORIZONTAL);

        vozEstado = new TextView(this);
        vozEstado.setTextSize(20);
        vozEstado.setTextColor(Estilos.ROSA);
        vozEstado.setTypeface(null, Typeface.BOLD);
        vozEstado.setGravity(Gravity.CENTER);
        textos.addView(vozEstado, new LinearLayout.LayoutParams(-1, -2));

        vozTexto = new TextView(this);
        vozTexto.setTextSize(16);
        vozTexto.setTextColor(Estilos.TEXTO);
        vozTexto.setGravity(Gravity.CENTER);
        vozTexto.setMaxLines(7);
        vozTexto.setEllipsize(android.text.TextUtils.TruncateAt.END);
        vozTexto.setPadding(dp(28), dp(10), dp(28), 0);
        textos.addView(vozTexto, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout.LayoutParams lt = new FrameLayout.LayoutParams(-1, dp(190), Gravity.BOTTOM);
        lt.setMargins(0, 0, 0, dp(24));
        vozPanel.addView(textos, lt);
        return vozPanel;
    }

    @Override
    protected void onCreate(Bundle b) {
        requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        super.onCreate(b);
        Estilos.cargarTema(this);
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarContrastEnforced(false);
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                new android.window.OnBackInvokedCallback() {
                    public void onBackInvoked() { alAtras(); }
                });

        LUNA_GRANDE = dp(230);
        LUNA_CAB = dp(56);
        HUECO = dp(68);

        voz = new Voz(this);

        escena = new FrameLayout(this);
        escena.setBackground(Estilos.fondoPantalla());

        chat = new LinearLayout(this);
        chat.setOrientation(LinearLayout.VERTICAL);
        chat.addView(crearCabecera());

        View linea = new View(this);
        linea.setBackground(Estilos.lineaCabecera());
        chat.addView(linea, new LinearLayout.LayoutParams(-1, dp(1)));

        scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        mensajes = new LinearLayout(this);
        mensajes.setOrientation(LinearLayout.VERTICAL);
        mensajes.setPadding(dp(16), dp(8), dp(16), dp(8));
        scroll.addView(mensajes);
        chat.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        chip = new TextView(this);
        chip.setTextSize(14);
        chip.setTextColor(Estilos.LILA);
        chip.setBackground(Estilos.panel(this, 16));
        chip.setPadding(dp(14), dp(8), dp(14), dp(8));
        chip.setVisibility(View.GONE);
        LinearLayout.LayoutParams lc = new LinearLayout.LayoutParams(-2, -2);
        lc.setMargins(dp(14), 0, dp(14), dp(4));
        chat.addView(chip, lc);
        chip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { quitarAdjunto(); }
        });

        chat.addView(crearBarra());
        escena.addView(chat, new FrameLayout.LayoutParams(-1, -1));

        escena.addView(crearPanelVoz(), new FrameLayout.LayoutParams(-1, -1));

        brillos = new Brillos(this);
        brillos.setAlpha(0f);
        escena.addView(brillos, new FrameLayout.LayoutParams(-1, -1));

        saludo = new TextView(this);
        saludo.setText("¡Hola! Soy Moony.\n¿En qué te ayudo?");
        saludo.setTextSize(18);
        saludo.setTextColor(Estilos.TEXTO);
        saludo.setGravity(Gravity.CENTER);
        saludo.setLineSpacing(0f, 1.15f);
        saludo.setAlpha(0f);
        escena.addView(saludo, new FrameLayout.LayoutParams(-1, -2));

        lunaCaja = new FrameLayout(this);
        luna = new ImageView(this);
        luna.setImageResource(R.drawable.moony_luna);
        Estilos.tonoLuna(luna);
        luna.setScaleType(ImageView.ScaleType.FIT_CENTER);
        lunaCaja.addView(luna, new FrameLayout.LayoutParams(-1, -1));
        lunaCaja.setPivotX(0f);
        lunaCaja.setPivotY(0f);
        lunaCaja.setAlpha(0f);
        escena.addView(lunaCaja, new FrameLayout.LayoutParams(LUNA_GRANDE, LUNA_GRANDE));
        lunaCaja.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (modoVoz && estadoActual == HABLANDO) {
                    voz.parar();
                    escucharVoz();
                }
            }
        });

        menu = new MenuLateral(this, new MenuLateral.Acciones() {
            public void nuevoChat() { iniciarChatNuevo(); }
            public void abrirChat(String id) { cargarChat(id); }
            public void renombrarChat(String id, String t) { cambiarTitulo(id, t); }
            public void fijarChat(String id, boolean fijado) {
                Chats.fijar(MainActivity.this, id, fijado);
                if (id.equals(actual.id)) actual.fijado = fijado;
            }
            public void borrarChat(String id) { eliminarChat(id); }
            public void abrirAjustes() { mostrarAjustes(); }
            public void abrirPersonalizacion() { ocultarTeclado(); personalizacion.abrir(); }
            public boolean ocupado() { return pensando; }
        });
        escena.addView(menu.vista(), new FrameLayout.LayoutParams(-1, -1));
        
                ajustes = new PanelAjustes(this);
        escena.addView(ajustes.vista(), new FrameLayout.LayoutParams(-1, -1));
        personalizacion = new PanelPersonalizacion(this);
        escena.addView(personalizacion.vista(), new FrameLayout.LayoutParams(-1, -1));
        licencias = new PanelLicencias(this);
        escena.addView(licencias.vista(), new FrameLayout.LayoutParams(-1, -1));

        setContentView(escena);
        getWindow().setBackgroundDrawable(Estilos.fondoPantalla());

        escena.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                Insets barras = insets.getInsets(WindowInsets.Type.systemBars());
                Insets teclado = insets.getInsets(WindowInsets.Type.ime());
                v.setPadding(barras.left, barras.top, barras.right,
                        Math.max(barras.bottom, teclado.bottom));
                return WindowInsets.CONSUMED;
            }
        });

        chat.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            public void onLayoutChange(View v, int a, int b2, int c, int d, int e, int f, int g, int h) {
                if (!animando) colocarLuna();
            }
        });

        latido = ObjectAnimator.ofPropertyValuesHolder(luna,
                PropertyValuesHolder.ofFloat("alpha", 1f, 0.5f),
                PropertyValuesHolder.ofFloat("scaleX", 1f, 1.12f),
                PropertyValuesHolder.ofFloat("scaleY", 1f, 1.12f));
        latido.setDuration(700);
        latido.setRepeatCount(ObjectAnimator.INFINITE);
        latido.setRepeatMode(ObjectAnimator.REVERSE);

        escena.post(new Runnable() {
            public void run() {
                colocarLuna();
                lunaCaja.animate().alpha(1f).setDuration(800).start();
                iniciarFlotar();
                mostrarBrillos(true);
                actualizarSaludo();
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    void alAtras() {
        if (licencias.estaAbierto()) licencias.cerrar();
        else if (personalizacion.estaAbierto()) personalizacion.cerrar();
        else if (ajustes.estaAbierto()) ajustes.cerrar();
        else if (menu.estaAbierto()) { if (!menu.atras()) menu.cerrar(); }
        else if (modoVoz) salirModoVoz();
        else finish();
    }

    @Override
    public void onBackPressed() {
        alAtras();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Acceso.haySesion(this) || !Acceso.aceptoLegal(this)) {
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }
        String cuenta = Acceso.cuentaId(this);
        if (cuentaMostrada != null && !cuentaMostrada.equals(cuenta)) {
            reiniciarChat();
            if (menu.estaAbierto()) menu.refrescar();
        }
        cuentaMostrada = cuenta;
        if (chatPendiente != null) {
            final String pendiente = chatPendiente;
            chatPendiente = null;
            escena.post(new Runnable() {
                public void run() { cargarChat(pendiente); }
            });
        }
        pintarLunitas();
        new Thread(new Runnable() {
            public void run() {
                Servidor.consultarLunitas(MainActivity.this);
                runOnUiThread(new Runnable() {
                    public void run() {
                        pintarLunitas();
                        if (!Acceso.haySesion(MainActivity.this)) {
                            startActivity(new Intent(MainActivity.this, LoginActivity.class));
                        }
                    }
                });
            }
        }).start();
    }

    @Override
    protected void onPause() {
        voz.detenerEscucha();
        voz.parar();
        if (modoVoz) salirModoVoz();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        voz.apagar();
        brillos.detener();
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent datos) {
        super.onActivityResult(req, res, datos);
        if (req == 1 && res == RESULT_OK && datos != null && datos.getData() != null) {
            cargarAdjunto(datos.getData());
        }
    }

    void quitarAdjunto() {
        adjMime = null;
        adjData = null;
        adjNombre = null;
        chip.setVisibility(View.GONE);
    }

    void cargarAdjunto(final Uri uri) {
        cargando = true;
        Iconos.conTexto(chip, Iconos.CLIP, chip.getCurrentTextColor(), " Preparando archivo...");
        chip.setVisibility(View.VISIBLE);

        new Thread(new Runnable() {
            public void run() {
                Adjuntos.Resultado r = null;
                String error = null;
                try {
                    r = Adjuntos.leer(MainActivity.this, uri);
                    } catch (Exception e) {
                    error = e.getMessage();
                }
                final Adjuntos.Resultado fr = r;
                final String fError = error;
                runOnUiThread(new Runnable() {
                    public void run() {
                        cargando = false;
                        if (fr == null) {
                            quitarAdjunto();
                            Toast.makeText(MainActivity.this,
                                    "No pude leer el archivo: " + fError, Toast.LENGTH_LONG).show();
                        } else {
                            adjMime = fr.mime;
                            adjData = fr.data;
                            adjNombre = fr.nombre;
                            Iconos.conTexto(chip, Iconos.CLIP, chip.getCurrentTextColor(), " " + fr.nombre + "   ×");
                            chip.setVisibility(View.VISIBLE);
                        }
                    }
                });
            }
        }).start();
    }

    void enviarMensaje() {
        if (cargando) {
            Toast.makeText(this, "Espera, estoy preparando el archivo...", Toast.LENGTH_SHORT).show();
            return;
        }
        String escrito = caja.getText().toString().trim();
        final String aMime = adjMime;
        final String aData = adjData;
        final String aNombre = adjNombre;
        if ((escrito.length() == 0 && aData == null) || pensando) return;
        if (escrito.length() == 0) escrito = "Analiza lo que te envié.";
        caja.setText("");
        quitarAdjunto();
        enviar(escrito, aNombre, aMime, aData, false);
    }

    void pedirPermisoAcciones(final JSONArray acciones) {
        new android.app.AlertDialog.Builder(this)
            .setTitle("Moony quiere hacer esto")
            .setMessage(Herramientas.describirTodas(acciones)
                    + "\n\nLo pidió después de leer tu archivo o captura. ¿Lo permites?")
            .setPositiveButton("Permitir", new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) {
                    String hecho = Herramientas.ejecutarTodas(MainActivity.this, acciones);
                    if (hecho.length() > 0) {
                        Toast.makeText(MainActivity.this, hecho, Toast.LENGTH_LONG).show();
                    }
                }
            })
            .setNegativeButton("Ahora no", null)
            .show();
    }

    void enviar(final String texto, final String aNombre, final String aMime,
                final String aData, final boolean porVoz) {
        if (pensando) return;
        pasarAlChat();
        voz.parar();

        final Chats.Chat chatEnvio = actual;
        final JSONArray hist = chatEnvio.mensajes;

        burbuja((aNombre != null ? "Adjunto: " + aNombre + "\n" : "") + texto, true);
        final TextView respuesta = burbuja("·", false);
        pensando = true;
        if (!porVoz) latido.start();

        final String[] fases = {"·", "· ·", "· · ·"};
        final int[] paso = {0};
        ui.post(new Runnable() {
            public void run() {
                if (!pensando) return;
                respuesta.setText(fases[paso[0] % 3]);
                paso[0]++;
                ui.postDelayed(this, 380);
            }
        });

        try {
            JSONObject mio = new JSONObject();
            mio.put("rol", "user");
            mio.put("texto", (aNombre != null ? "[Adjunto: " + aNombre + "] " : "") + texto);
            mio.put("hora", horaActual());
            hist.put(mio);
        } catch (Exception e) { }

        new Thread(new Runnable() {
            public void run() {
                                final Servidor.Respuesta sr = Servidor.preguntar(MainActivity.this, hist, aMime, aData);
                runOnUiThread(new Runnable() {
                    public void run() {
                        String mostrar = sr.texto;
                        if (sr.ok && sr.acciones != null && sr.acciones.length() > 0) {
                            if (aData != null) {

                                pedirPermisoAcciones(sr.acciones);
                            } else {
                                String hecho = Herramientas.ejecutarTodas(MainActivity.this, sr.acciones);
                                if (hecho.length() > 0) {
                                    mostrar = (mostrar.length() > 0 ? mostrar + "\n" : "") + hecho;
                                }
                            }
                        }
                        if (mostrar.length() == 0) mostrar = "Listo.";
                        try {
                            if (sr.ok) {
                                JSONObject moony = new JSONObject();
                                moony.put("rol", "model");
                                moony.put("texto", mostrar);
                                moony.put("hora", horaActual());
                                hist.put(moony);
                                chatEnvio.actualizado = System.currentTimeMillis();
                                Chats.guardar(MainActivity.this, chatEnvio);
                                if (chatEnvio.titulo == null && hist.length() >= 2) pedirTitulo(chatEnvio);
                            } else {
                                hist.remove(hist.length() - 1);
                            }
                        } catch (Exception e) { }
                        pensando = false;
                        pintarLunitas();
                        if (sr.necesitaLogin) {
                            startActivity(new Intent(MainActivity.this, LoginActivity.class));
                        }

                        if (porVoz && modoVoz) {
                            respuesta.setText(Formato.formatear(mostrar));
                            if (sr.ok) {
                                vozTexto.setText(Formato.formatear(mostrar));
                                estadoVoz(HABLANDO);
                                voz.hablar(mostrar, new Runnable() {
                                    public void run() {
                                        if (modoVoz) escucharVoz();
                                    }
                                });
                            } else {
                                salirModoVoz();
                                Toast.makeText(MainActivity.this, sr.texto, Toast.LENGTH_LONG).show();
                            }
                        } else {
                            pararLatido();
                            respuesta.setText("");
                            escribir(respuesta, Formato.formatear(mostrar));
                            if (voz.siempre && sr.ok) voz.hablar(mostrar);
                        }
                    }
                });
            }
        }).start();
    }
}