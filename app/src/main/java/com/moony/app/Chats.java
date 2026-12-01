package com.moony.app;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class Chats {

    static class Chat {
        String id;
        String titulo;
        boolean fijado;
        long creado;
        long actualizado;
        JSONArray mensajes = new JSONArray();

        Chat() {
            id = UUID.randomUUID().toString();
            creado = System.currentTimeMillis();
            actualizado = creado;
        }

        boolean vacio() {
            return mensajes.length() == 0;
        }

        String tituloMostrado() {
            return (titulo != null && titulo.length() > 0) ? titulo : "Chat nuevo";
        }
    }

    static File carpeta(Context c) {
        File base = new File(c.getFilesDir(), "chats");
        if (!base.exists()) base.mkdirs();
        String cuenta = Acceso.cuentaId(c);
        File d = new File(base, cuenta);
        if (!d.exists()) {
            d.mkdirs();
            if (!cuenta.equals("sin-cuenta")) {

                File[] viejos = base.listFiles();
                if (viejos != null) {
                    for (File f : viejos) {
                        if (f.isFile() && f.getName().endsWith(".json")) {
                            f.renameTo(new File(d, f.getName()));
                        }
                    }
                }
            }
        }
        return d;
    }

    static void borrarTodos(Context c) {
        File[] archivos = carpeta(c).listFiles();
        if (archivos != null) {
            for (File f : archivos) f.delete();
        }
    }

    static void guardar(Context c, Chat chat) {
        if (chat.vacio()) return;
        try {
            JSONObject o = new JSONObject();
            o.put("id", chat.id);
            o.put("titulo", chat.titulo == null ? JSONObject.NULL : chat.titulo);
            o.put("creado", chat.creado);
            o.put("actualizado", chat.actualizado);
            o.put("fijado", chat.fijado);
            o.put("mensajes", chat.mensajes);

            File destino = new File(carpeta(c), chat.id + ".json");
            File temporal = new File(carpeta(c), chat.id + ".tmp");
            FileOutputStream f = new FileOutputStream(temporal);
            f.write(o.toString().getBytes("UTF-8"));
            f.getFD().sync();
            f.close();
            if (!temporal.renameTo(destino)) {
                destino.delete();
                temporal.renameTo(destino);
            }
        } catch (Exception e) { }
    }

    static Chat leer(File archivo) {
        try {
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(archivo), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();

            JSONObject o = new JSONObject(sb.toString());
            Chat ch = new Chat();
            ch.id = o.getString("id");
            ch.titulo = o.isNull("titulo") ? null : o.optString("titulo", null);
            if (ch.titulo != null && ch.titulo.length() == 0) ch.titulo = null;
            ch.creado = o.optLong("creado");
            ch.actualizado = o.optLong("actualizado");
            ch.fijado = o.optBoolean("fijado", false);
            JSONArray m = o.optJSONArray("mensajes");
            ch.mensajes = (m != null) ? m : new JSONArray();
            return ch;
        } catch (Exception e) {
            return null;
        }
    }

    static Chat cargar(Context c, String id) {
        return leer(new File(carpeta(c), id + ".json"));
    }

    static ArrayList<Chat> todos(Context c) {
        ArrayList<Chat> lista = new ArrayList<Chat>();
        File[] archivos = carpeta(c).listFiles();
        if (archivos != null) {
            for (File f : archivos) {
                if (f.getName().endsWith(".json")) {
                    Chat ch = leer(f);
                    if (ch != null) lista.add(ch);
                }
            }
        }
        Collections.sort(lista, new Comparator<Chat>() {
            public int compare(Chat a, Chat b) {
                return Long.compare(b.actualizado, a.actualizado);
            }
        });
        return lista;
    }

    static void borrar(Context c, String id) {
        new File(carpeta(c), id + ".json").delete();
    }

    static void renombrar(Context c, String id, String titulo) {
        Chat ch = cargar(c, id);
        if (ch == null) return;
        ch.titulo = titulo;
        guardar(c, ch);
    }

    static void fijar(Context c, String id, boolean fijado) {
        Chat ch = cargar(c, id);
        if (ch == null) return;
        ch.fijado = fijado;
        guardar(c, ch);
    }

    static String fecha(long t) {
        Calendar hoy = Calendar.getInstance();
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(t);
        if (c.get(Calendar.YEAR) == hoy.get(Calendar.YEAR)
                && c.get(Calendar.DAY_OF_YEAR) == hoy.get(Calendar.DAY_OF_YEAR)) {
            return "Hoy, " + new SimpleDateFormat("HH:mm").format(new Date(t));
        }
        hoy.add(Calendar.DAY_OF_YEAR, -1);
        if (c.get(Calendar.YEAR) == hoy.get(Calendar.YEAR)
                && c.get(Calendar.DAY_OF_YEAR) == hoy.get(Calendar.DAY_OF_YEAR)) {
            return "Ayer";
        }
        return new SimpleDateFormat("d MMM", new Locale("es")).format(new Date(t));
    }
}