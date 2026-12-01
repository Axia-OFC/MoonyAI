package com.moony.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import java.util.ArrayList;

public class Ajustes {

    static final int MAX_NOTAS = 60;

    static SharedPreferences p(Context c) {
        return c.getSharedPreferences("moony", Context.MODE_PRIVATE);
    }

    static boolean moonMemory(Context c) {
        return p(c).getBoolean("moonMemory", false);
    }

    static void moonMemory(Context c, boolean v) {
        p(c).edit().putBoolean("moonMemory", v).apply();
    }

    static String nombreUsuario(Context c) {
        return p(c).getString("nombreUsuario", "");
    }

    static void nombreUsuario(Context c, String v) {
        p(c).edit().putString("nombreUsuario", v).apply();
    }

    static String longitudRespuesta(Context c) {
        return p(c).getString("longitudRespuesta", "normal");
    }

    static void longitudRespuesta(Context c, String v) {
        p(c).edit().putString("longitudRespuesta", v).apply();
    }

    static String tonoRespuesta(Context c) {
        return p(c).getString("tonoRespuesta", "neutro");
    }

    static void tonoRespuesta(Context c, String v) {
        p(c).edit().putString("tonoRespuesta", v).apply();
    }

    static String cabeceraPreferencias(Context c) {
        try {
            org.json.JSONObject o = new org.json.JSONObject();
            String n = nombreUsuario(c).trim();
            if (n.length() > 0) o.put("n", n.length() > 16 ? n.substring(0, 16) : n);
            String l = longitudRespuesta(c);
            if (!l.equals("normal")) o.put("l", l);
            String t = tonoRespuesta(c);
            if (!t.equals("neutro")) o.put("t", t);
            if (o.length() == 0) return null;
            return java.net.URLEncoder.encode(o.toString(), "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            return null;
        }
    }

    static boolean modoOscuro(Context c) {
        return p(c).getBoolean("modoOscuro", false);
    }

    static void modoOscuro(Context c, boolean v) {
        p(c).edit().putBoolean("modoOscuro", v).apply();
    }

    static boolean memoriaAlta(Context c) {
        return p(c).getBoolean("memoriaAlta", false);
    }

    static void memoriaAlta(Context c, boolean v) {
        p(c).edit().putBoolean("memoriaAlta", v).apply();
    }

    static int maxMensajes(Context c) {
        return memoriaAlta(c) ? 50 : 20;
    }

    static String claveNotas(Context c) {
        String id = Acceso.cuentaId(c);
        String k = "notas_" + id;
        if (!id.equals("sin-cuenta") && !p(c).contains(k) && p(c).contains("notas")) {

            p(c).edit().putString(k, p(c).getString("notas", "[]")).remove("notas").apply();
        }
        return k;
    }

    static void borrarNotasDeLaCuenta(Context c) {
        p(c).edit().remove(claveNotas(c)).apply();
    }

    static ArrayList<String> notas(Context c) {
        ArrayList<String> lista = new ArrayList<String>();
        try {
            JSONArray a = new JSONArray(p(c).getString(claveNotas(c), "[]"));
            for (int i = 0; i < a.length(); i++) lista.add(a.getString(i));
        } catch (Exception e) { }
        return lista;
    }

    static void guardarNotas(Context c, ArrayList<String> lista) {
        JSONArray a = new JSONArray();
        for (String s : lista) a.put(s);
        p(c).edit().putString(claveNotas(c), a.toString()).apply();
    }

    static boolean agregarNota(Context c, String nota) {
        String n = (nota == null) ? "" : nota.trim();
        if (n.length() == 0) return false;
        if (n.length() > 300) n = n.substring(0, 300);
        ArrayList<String> l = notas(c);
        for (String x : l) {
            if (x.equalsIgnoreCase(n)) return true;
        }
        l.add(n);
        while (l.size() > MAX_NOTAS) l.remove(0);
        guardarNotas(c, l);
        return true;
    }

    static int olvidarNotas(Context c, String palabras) {
        String clave = Herramientas.limpio(palabras.trim());
        if (clave.length() == 0) return 0;
        ArrayList<String> l = notas(c);
        int borradas = 0;
        for (int i = l.size() - 1; i >= 0; i--) {
            if (Herramientas.limpio(l.get(i)).contains(clave)) {
                l.remove(i);
                borradas++;
            }
        }
        if (borradas > 0) guardarNotas(c, l);
        return borradas;
    }

    static void borrarNota(Context c, int indice) {
        ArrayList<String> l = notas(c);
        if (indice >= 0 && indice < l.size()) {
            l.remove(indice);
            guardarNotas(c, l);
        }
    }

    static void borrarTodas(Context c) {
        guardarNotas(c, new ArrayList<String>());
    }
}