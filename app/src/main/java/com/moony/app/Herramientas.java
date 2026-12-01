package com.moony.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.net.Uri;
import android.provider.AlarmClock;
import android.provider.CalendarContract;
import android.provider.Settings;
import org.json.JSONArray;
import org.json.JSONObject;

public class Herramientas {

    static String ejecutar(Context a, String nombre, JSONObject args) {
        try {
            if (nombre.equals("poner_temporizador")) return temporizador(a, args);
            if (nombre.equals("poner_alarma")) return alarma(a, args);
            if (nombre.equals("linterna")) return linterna(a, args);
            if (nombre.equals("abrir_app")) return abrirApp(a, args);
            if (nombre.equals("buscar_web")) return buscarWeb(a, args);
            if (nombre.equals("abrir_url")) return abrirUrl(a, args);
            if (nombre.equals("mapa")) return mapa(a, args);
            if (nombre.equals("enviar_mensaje")) return enviarMensaje(a, args);
            if (nombre.equals("llamar")) return llamar(a, args);
            if (nombre.equals("musica")) return musica(a, args);
            if (nombre.equals("ajustes")) return ajustes(a, args);
            if (nombre.equals("volumen")) return volumen(a, args);
            if (nombre.equals("copiar_texto")) return copiar(a, args);
            if (nombre.equals("crear_evento")) return crearEvento(a, args);
            if (nombre.equals("guardar_nota")) return guardarNota(a, args);
            if (nombre.equals("olvidar_nota")) return olvidarNota(a, args);
            return "No sé hacer eso todavía.";
        } catch (Exception e) {
            return "No pude hacerlo: " + e.getMessage();
        }
    }
    
        static String guardarNota(Context a, JSONObject args) throws Exception {
        if (!Ajustes.moonMemory(a)) return "Moon Memory está desactivada en la configuración.";
        Ajustes.agregarNota(a, args.getString("nota"));
        return "Anotado en Moon Memory.";
    }

    static String olvidarNota(Context a, JSONObject args) throws Exception {
        if (!Ajustes.moonMemory(a)) return "Moon Memory está desactivada en la configuración.";
        int n = Ajustes.olvidarNotas(a, args.getString("palabras"));
        return n > 0 ? "Nota borrada de Moon Memory." : "No encontré esa nota.";
    }

    static String cortar(String s) {
        s = s.replace('\n', ' ').trim();
        return s.length() > 80 ? s.substring(0, 80) + "…" : s;
    }

    static String describir(String nombre, JSONObject args) {
        if (args == null) args = new JSONObject();
        try {
            if (nombre.equals("poner_temporizador"))
                return "Poner un temporizador de " + formato(Math.min(args.getInt("segundos"), 86400));
            if (nombre.equals("poner_alarma"))
                return "Poner una alarma a las " + args.getInt("hora") + ":"
                        + String.format(java.util.Locale.US, "%02d", args.optInt("minutos", 0));
            if (nombre.equals("linterna"))
                return args.optBoolean("encender", true) ? "Encender la linterna" : "Apagar la linterna";
            if (nombre.equals("abrir_app")) return "Abrir la app " + cortar(args.optString("nombre", ""));
            if (nombre.equals("buscar_web")) return "Buscar en internet: " + cortar(args.optString("consulta", ""));
            if (nombre.equals("abrir_url")) return "Abrir la página " + cortar(args.optString("url", ""));
            if (nombre.equals("mapa"))
                return (args.optBoolean("navegar", false) ? "Navegar hacia " : "Mostrar en el mapa: ")
                        + cortar(args.optString("destino", ""));
            if (nombre.equals("enviar_mensaje")) {
                String num = args.optString("numero", "");
                return "Preparar un mensaje" + (num.length() > 0 ? " para " + cortar(num) : "")
                        + " por " + args.optString("app", "whatsapp") + ": " + cortar(args.optString("texto", ""));
            }
            if (nombre.equals("llamar")) return "Llamar al " + cortar(args.optString("numero", ""));
            if (nombre.equals("musica")) return "Buscar música: " + cortar(args.optString("busqueda", ""));
            if (nombre.equals("ajustes")) return "Abrir los ajustes (" + args.optString("seccion", "general") + ")";
            if (nombre.equals("volumen")) return "Cambiar el volumen (" + args.optString("accion", "subir") + ")";
            if (nombre.equals("copiar_texto")) return "Copiar al portapapeles: " + cortar(args.optString("texto", ""));
            if (nombre.equals("crear_evento"))
                return "Crear el evento «" + cortar(args.optString("titulo", "Evento")) + "» ("
                        + args.optString("inicio", "") + ")";
            if (nombre.equals("guardar_nota")) return "Guardar en Moon Memory: " + cortar(args.optString("nota", ""));
            if (nombre.equals("olvidar_nota"))
                return "Borrar de Moon Memory las notas con: " + cortar(args.optString("palabras", ""));
        } catch (Exception e) { }
        return "Hacer algo que no reconozco (" + nombre + ")";
    }

    static String describirTodas(JSONArray acciones) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < acciones.length(); i++) {
            try {
                JSONObject x = acciones.getJSONObject(i);
                if (sb.length() > 0) sb.append("\n");
                sb.append("• ").append(describir(x.getString("nombre"), x.optJSONObject("args")));
            } catch (Exception e) { }
        }
        return sb.toString();
    }

    static String ejecutarTodas(Context a, JSONArray acciones) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < acciones.length(); i++) {
            try {
                JSONObject x = acciones.getJSONObject(i);
                String r = ejecutar(a, x.getString("nombre"), x.optJSONObject("args"));
                if (sb.length() > 0) sb.append("\n");
                sb.append(r);
            } catch (Exception e) { }
        }
        return sb.toString();
    }

    static String formato(int s) {
        int h = s / 3600, m = (s % 3600) / 60, x = s % 60;
        String t = "";
        if (h > 0) t += h + " h ";
        if (m > 0) t += m + " min ";
        if (x > 0 || t.length() == 0) t += x + " s";
        return t.trim();
    }

    static String limpio(String s) {
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase();
    }

    static String temporizador(Context a, JSONObject args) throws Exception {
        int seg = Math.min(args.getInt("segundos"), 86400);
        Intent i = new Intent(AlarmClock.ACTION_SET_TIMER);
        i.putExtra(AlarmClock.EXTRA_LENGTH, seg);
        i.putExtra(AlarmClock.EXTRA_MESSAGE, args.optString("nombre", "Moony"));
        i.putExtra(AlarmClock.EXTRA_SKIP_UI, true);
        a.startActivity(i);
        return "Temporizador de " + formato(seg) + " puesto.";
    }

    static String alarma(Context a, JSONObject args) throws Exception {
        int h = args.getInt("hora");
        int m = args.optInt("minutos", 0);
        Intent i = new Intent(AlarmClock.ACTION_SET_ALARM);
        i.putExtra(AlarmClock.EXTRA_HOUR, h);
        i.putExtra(AlarmClock.EXTRA_MINUTES, m);
        i.putExtra(AlarmClock.EXTRA_MESSAGE, args.optString("nombre", "Moony"));
        i.putExtra(AlarmClock.EXTRA_SKIP_UI, true);
        a.startActivity(i);
        return String.format("Alarma puesta a las %02d:%02d.", h, m);
    }

    static String linterna(Context a, JSONObject args) throws Exception {
        boolean on = args.optBoolean("encender", true);
        CameraManager cm = (CameraManager) a.getSystemService(Context.CAMERA_SERVICE);
        for (String id : cm.getCameraIdList()) {
            Boolean flash = cm.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
            if (flash != null && flash) {
                cm.setTorchMode(id, on);
                return on ? "Linterna encendida." : "Linterna apagada.";
            }
        }
        return "Este teléfono no tiene linterna disponible.";
    }

    static String abrirApp(Context a, JSONObject args) throws Exception {
        String pedido = args.getString("nombre");
        String buscado = limpio(pedido.trim());
        if (buscado.length() < 2) return "Dime el nombre de la app que quieres abrir.";
        PackageManager pm = a.getPackageManager();
        Intent filtro = new Intent(Intent.ACTION_MAIN);
        filtro.addCategory(Intent.CATEGORY_LAUNCHER);
        Intent mejorIntent = null;
        String mejorEtiqueta = null;
        int mejorPuntos = 0;
        for (ResolveInfo ri : pm.queryIntentActivities(filtro, 0)) {
            String etiqueta = ri.loadLabel(pm).toString();
            String l = limpio(etiqueta);

            int puntos = l.equals(buscado) ? 3 : (l.startsWith(buscado) ? 2 : (l.contains(buscado) ? 1 : 0));
            if (puntos > mejorPuntos) {
                Intent abrir = pm.getLaunchIntentForPackage(ri.activityInfo.packageName);
                if (abrir != null) {
                    mejorPuntos = puntos;
                    mejorIntent = abrir;
                    mejorEtiqueta = etiqueta;
                }
            }
        }
        if (mejorIntent != null) {
            a.startActivity(mejorIntent);
            return "Abriendo " + mejorEtiqueta + ".";
        }
        return "No encontré una app llamada " + pedido + ".";
    }

    static String buscarWeb(Context a, JSONObject args) throws Exception {
        String q = args.getString("consulta");
        a.startActivity(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=" + Uri.encode(q))));
        return "Buscando: " + q;
    }

    static String abrirUrl(Context a, JSONObject args) throws Exception {
        String u = args.getString("url").trim();
        if (!u.matches("^[A-Za-z][A-Za-z0-9+.-]*://.*")) u = "https://" + u;
        Uri uri = Uri.parse(u);
        String esquema = uri.getScheme();
        boolean web = esquema != null
                && (esquema.equalsIgnoreCase("http") || esquema.equalsIgnoreCase("https"));
        if (!web || uri.getHost() == null || uri.getHost().length() == 0) {
            return "No abro ese enlace porque no es una página web (http o https).";
        }
        a.startActivity(new Intent(Intent.ACTION_VIEW, uri));
        return "Abriendo " + u;
    }

    static String mapa(Context a, JSONObject args) throws Exception {
        String d = args.getString("destino");
        boolean nav = args.optBoolean("navegar", false);
        if (nav) {
            try {
                a.startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("google.navigation:q=" + Uri.encode(d))));
                return "Ruta hacia " + d + ".";
            } catch (android.content.ActivityNotFoundException e) {

            }
        }
        try {
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(d))));
        } catch (android.content.ActivityNotFoundException e) {
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(
                    "https://www.google.com/maps/search/?api=1&query=" + Uri.encode(d))));
        }
        return nav ? "Ruta hacia " + d + "." : "Mostrando " + d + ".";
    }

    static String enviarMensaje(Context a, JSONObject args) throws Exception {
        String t = args.getString("texto");
        String app = args.optString("app", "whatsapp");
        String num = args.optString("numero", "").replaceAll("[^0-9+]", "");

        if (app.equals("sms")) {
            Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + num));
            i.putExtra("sms_body", t);
            a.startActivity(i);
            return "SMS listo, toca enviar.";
        }
        if (num.length() > 0) {
            String limpioNum = num.replace("+", "");
            a.startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/" + limpioNum + "?text=" + Uri.encode(t))));
            return "Mensaje listo en WhatsApp, toca enviar.";
        }
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, t);
        i.setPackage("com.whatsapp");
        try {
            a.startActivity(i);
        } catch (ActivityNotFoundException e) {
            i.setPackage(null);
            a.startActivity(Intent.createChooser(i, "Enviar con"));
        }
        return "Elige el chat y toca enviar.";
    }

    static String llamar(Context a, JSONObject args) throws Exception {
        String n = args.getString("numero");
        a.startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(n))));
        return "Marcador listo con " + n + ".";
    }

    static String musica(Context a, JSONObject args) throws Exception {
        String q = args.getString("busqueda");
        a.startActivity(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(q))));
        return "Buscando " + q + " en YouTube.";
    }

    static String ajustes(Context a, JSONObject args) {
        String s = args.optString("seccion", "general");
        String accion;
        if (s.equals("wifi")) accion = Settings.ACTION_WIFI_SETTINGS;
        else if (s.equals("bluetooth")) accion = Settings.ACTION_BLUETOOTH_SETTINGS;
        else if (s.equals("pantalla")) accion = Settings.ACTION_DISPLAY_SETTINGS;
        else if (s.equals("bateria")) accion = Settings.ACTION_BATTERY_SAVER_SETTINGS;
        else if (s.equals("ubicacion")) accion = Settings.ACTION_LOCATION_SOURCE_SETTINGS;
        else if (s.equals("sonido")) accion = Settings.ACTION_SOUND_SETTINGS;
        else accion = Settings.ACTION_SETTINGS;
        a.startActivity(new Intent(accion));
        return "Abriendo ajustes: " + s + ".";
    }

    static String volumen(Context a, JSONObject args) {
        AudioManager am = (AudioManager) a.getSystemService(Context.AUDIO_SERVICE);
        String acc = args.optString("accion", "subir");
        int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        if (acc.equals("subir")) {
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI);
            return "Volumen arriba.";
        }
        if (acc.equals("bajar")) {
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI);
            return "Volumen abajo.";
        }
        if (acc.equals("silenciar")) {
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI);
            return "Multimedia silenciado.";
        }
        int nivel = Math.max(0, Math.min(100, args.optInt("nivel", 50)));
        am.setStreamVolume(AudioManager.STREAM_MUSIC, max * nivel / 100, AudioManager.FLAG_SHOW_UI);
        return "Volumen al " + nivel + "%.";
    }

    static String copiar(Context a, JSONObject args) throws Exception {
        ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Moony", args.getString("texto")));
        return "Copiado al portapapeles.";
    }

    static long fechaEvento(String s) throws Exception {
        String t = s.trim().replace("Z", "").replace("z", "").replace(' ', 'T');
        if (t.length() == 10) t = t + "T09:00";
        if (t.length() > 16) t = t.substring(0, 16);
        java.text.SimpleDateFormat f =
                new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm", java.util.Locale.US);
        return f.parse(t).getTime();
    }

    static String crearEvento(Context a, JSONObject args) throws Exception {
        long ini = fechaEvento(args.getString("inicio"));
        String finTxt = args.optString("fin", "");
        long fin = finTxt.length() > 0 ? fechaEvento(finTxt) : ini + 3600000;
        if (fin <= ini) fin = ini + 3600000;

        Intent i = new Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI);
        i.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, ini);
        i.putExtra(CalendarContract.EXTRA_EVENT_END_TIME, fin);
        i.putExtra(CalendarContract.Events.TITLE, args.optString("titulo", "Evento"));
        String lugar = args.optString("lugar", "");
        if (lugar.length() > 0) i.putExtra(CalendarContract.Events.EVENT_LOCATION, lugar);
        String desc = args.optString("descripcion", "");
        if (desc.length() > 0) i.putExtra(CalendarContract.Events.DESCRIPTION, desc);
        a.startActivity(i);
        return "Evento listo: revisa y toca guardar.";
    }
}