package com.moony.app;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class Servidor {

    static final String DIRECCION = "https://????????????.?????.???";
    static final String CLAVE = "??????????????";

    static class Respuesta {
        String texto;
        boolean ok;
        JSONArray acciones;
        boolean necesitaLogin = false;
        boolean rechazado = false;
        int lunitas = -1;
        int lunitasMax = -1;
        int reinicioSeg = 0;
    }

    static String idCache = null;

    static String sesionCache = null;
    static String prefCab = null;

    static String idInstalacion(android.content.Context ctx) {
        if (idCache != null) return idCache;
        android.content.SharedPreferences sp = ctx.getSharedPreferences("moony_lunitas", 0);
        String id = sp.getString("id", null);
        if (id == null) {
            id = java.util.UUID.randomUUID().toString();
            sp.edit().putString("id", id).apply();
        }
        idCache = id;
        return id;
    }

    static JSONObject post(JSONObject j) throws Exception {
        return postRuta("", j);
    }

    static JSONObject postRuta(String ruta, JSONObject j) throws Exception {
        byte[] cuerpo = j.toString().getBytes("UTF-8");
        HttpURLConnection con = (HttpURLConnection) new URL(DIRECCION + ruta).openConnection();
        con.setRequestMethod("POST");
        con.setConnectTimeout(15000);
        con.setReadTimeout(60000);
        con.setRequestProperty("Content-Type", "application/json");
        con.setRequestProperty("x-moony-clave", CLAVE);
        if (idCache != null) con.setRequestProperty("x-moony-id", idCache);
        if (sesionCache != null) con.setRequestProperty("x-moony-sesion", sesionCache);
        if (prefCab != null) con.setRequestProperty("x-moony-pref", prefCab);
        con.setDoOutput(true);
        con.setFixedLengthStreamingMode(cuerpo.length);
        OutputStream os = con.getOutputStream();
        os.write(cuerpo);
        os.close();

        int codigo = con.getResponseCode();
        InputStream is = codigo < 400 ? con.getInputStream() : con.getErrorStream();
        StringBuilder sb = new StringBuilder();
        if (is != null) {
            BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
        }
        try {
            return new JSONObject(sb.toString());
        } catch (Exception e) {

            JSONObject o = new JSONObject();
            o.put("respuesta", codigo >= 500
                    ? "Error de IA: el servidor no está disponible ahora mismo. Inténtalo de nuevo en un momento."
                    : "Error de IA: no pude entender la respuesta del servidor (código " + codigo + ").");
            o.put("acciones", new JSONArray());
            return o;
        }
    }

    static Respuesta preguntar(android.content.Context ctx, JSONArray historial,
                               String adjMime, String adjData) {
        Respuesta r = new Respuesta();
        try {
            idInstalacion(ctx);
            sesionCache = Acceso.token(ctx);
            prefCab = Ajustes.cabeceraPreferencias(ctx);
            int maximo = Ajustes.maxMensajes(ctx);
            JSONObject j = new JSONObject();
            j.put("historial", ultimos(historial, maximo));
            j.put("maxMensajes", maximo);
            j.put("ahora", ahora());
            if (Ajustes.moonMemory(ctx)) {
                j.put("memoriaMoon", true);
                JSONArray notas = new JSONArray();
                for (String n : Ajustes.notas(ctx)) notas.put(n);
                j.put("notas", notas);
            }
            if (adjData != null) {
                JSONArray adj = new JSONArray();
                JSONObject ao = new JSONObject();
                ao.put("mime", adjMime);
                ao.put("data", adjData);
                adj.put(ao);
                j.put("adjuntos", adj);
            }
            JSONObject o = post(j);
            r.texto = o.optString("respuesta", "");
            r.acciones = o.optJSONArray("acciones");
            r.rechazado = o.optBoolean("rechazado", false);
            if (r.rechazado) r.texto = Iconos.sinEmojis(r.texto);
            r.necesitaLogin = o.optBoolean("necesitaLogin", false);
            if (r.necesitaLogin) Acceso.cerrar(ctx);
            r.ok = !r.rechazado && !r.texto.startsWith("Error de IA");
            JSONObject l = o.optJSONObject("lunitas");
            if (l != null) {
                r.lunitas = l.optInt("restantes", -1);
                r.lunitasMax = l.optInt("maximo", -1);
                r.reinicioSeg = l.optInt("reinicioEnSeg", 0);
                guardarLunitas(ctx, l);
            }
        } catch (Throwable e) {
            r.texto = "Ups, no pude conectarme. Revisa tu internet e inténtalo de nuevo.";
            r.ok = false;
        }
        return r;
    }

    static void guardarLunitas(android.content.Context ctx, JSONObject l) {
        if (l == null) return;
        ctx.getSharedPreferences("moony_lunitas", 0).edit()
                .putInt("restantes", l.optInt("restantes", -1))
                .putInt("maximo", l.optInt("maximo", -1))
                .putLong("reinicio", System.currentTimeMillis() + l.optInt("reinicioEnSeg", 0) * 1000L)
                .apply();
    }

    static void consultarLunitas(android.content.Context ctx) {
        try {
            idInstalacion(ctx);
            sesionCache = Acceso.token(ctx);
            if (sesionCache == null) return;
            JSONObject j = new JSONObject();
            j.put("accion", "lunitas");
            JSONObject o = post(j);
            if (o.optBoolean("necesitaLogin", false)) Acceso.cerrar(ctx);
            else guardarLunitas(ctx, o.optJSONObject("lunitas"));
        } catch (Exception e) { }
    }

    static String titulo(JSONArray inicio) {
        try {
            JSONObject j = new JSONObject();
            j.put("accion", "titulo");
            j.put("historial", inicio);
            String t = post(j).getString("respuesta").trim();
            if (t.length() == 0 || t.length() > 60 || t.startsWith("Error de IA")) return null;
            return t;
        } catch (Exception e) {
            return null;
        }
    }

    static JSONArray ultimos(JSONArray todos, int n) {
        if (todos.length() <= n) return todos;
        JSONArray r = new JSONArray();
        for (int i = todos.length() - n; i < todos.length(); i++) {
            try {
                r.put(todos.getJSONObject(i));
            } catch (Exception e) { }
        }
        return r;
    }

    static String ahora() {
        return new SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy, HH:mm", new Locale("es"))
                .format(new Date()) + " (zona " + TimeZone.getDefault().getID() + ")";
    }
}
