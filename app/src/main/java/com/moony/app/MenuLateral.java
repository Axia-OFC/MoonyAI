package com.moony.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MenuLateral {

    interface Acciones {
        void nuevoChat();
        void abrirChat(String id);
        void renombrarChat(String id, String nuevoTitulo);
        void fijarChat(String id, boolean fijado);
        void borrarChat(String id);
        void abrirAjustes();
        void abrirPersonalizacion();
        boolean ocupado();
    }

    final Activity act;
    final Acciones acc;
    final FrameLayout raiz;
    final View velo;
    final LinearLayout panel;
    final LinearLayout lista;
    LinearLayout principal, vistaChats, recientes;
    final int ancho;
    boolean abierto = false;
    String idActual = null;

    static final String BURBUJA = "M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z";
    static final String MAS = Iconos.MAS;

    MenuLateral(Activity a, Acciones acciones) {
        act = a;
        acc = acciones;
        ancho = Math.min(dp(340), (int) (a.getResources().getDisplayMetrics().widthPixels * 0.88f));

        raiz = new FrameLayout(a);
        raiz.setVisibility(View.GONE);

        velo = new View(a);
        velo.setBackgroundColor(0xB3000000);
        raiz.addView(velo, new FrameLayout.LayoutParams(-1, -1));
        velo.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { cerrar(); }
        });

        panel = new LinearLayout(a);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Estilos.FONDO);
        panel.setClickable(true);
        raiz.addView(panel, new FrameLayout.LayoutParams(ancho, -1));

        principal = new LinearLayout(a);
        principal.setOrientation(LinearLayout.VERTICAL);
        panel.addView(principal, new LinearLayout.LayoutParams(-1, -1));

        TextView titulo = new TextView(a);
        titulo.setText("Moony");
        titulo.setTextSize(28);
        titulo.setTypeface(Estilos.quicksand(a));
        titulo.setTextColor(Estilos.ROSA);
        titulo.setPadding(dp(26), dp(26), dp(20), dp(14));
        principal.addView(titulo, new LinearLayout.LayoutParams(-1, -2));

        principal.addView(filaMenu(BURBUJA, "Chats", null, new View.OnClickListener() {
            public void onClick(View v) { mostrarChats(); }
        }));
        principal.addView(filaMenu(Iconos.GOTA, "Personalización", null, new View.OnClickListener() {
            public void onClick(View v) {
                cerrar();
                acc.abrirPersonalizacion();
            }
        }));
        principal.addView(filaMenu(Iconos.CODIGO, "MCode", "Próximamente", null));

        TextView rec = etiqueta("CHATS RECIENTES");
        rec.setPadding(dp(26), dp(22), dp(26), dp(8));
        principal.addView(rec, new LinearLayout.LayoutParams(-1, -2));

        ScrollView svRec = new ScrollView(a);
        svRec.setVerticalScrollBarEnabled(false);
        recientes = new LinearLayout(a);
        recientes.setOrientation(LinearLayout.VERTICAL);
        recientes.setPadding(dp(12), 0, dp(12), dp(8));
        svRec.addView(recientes);
        principal.addView(svRec, new LinearLayout.LayoutParams(-1, 0, 1f));

        View linea = new View(a);
        linea.setBackgroundColor(0x33FFFFFF);
        principal.addView(linea, new LinearLayout.LayoutParams(-1, dp(1)));

        LinearLayout barra = new LinearLayout(a);
        barra.setOrientation(LinearLayout.HORIZONTAL);
        barra.setGravity(Gravity.CENTER_VERTICAL);
        barra.setPadding(dp(18), dp(14), dp(20), dp(22));

        ImageView engranaje = Iconos.vista(a, Iconos.ENGRANAJE, Estilos.TEXTO);
        engranaje.setPadding(dp(10), dp(10), dp(10), dp(10));
        barra.addView(engranaje, new LinearLayout.LayoutParams(dp(48), dp(48)));
        engranaje.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                cerrar();
                acc.abrirAjustes();
            }
        });

        barra.addView(new View(a), new LinearLayout.LayoutParams(0, 1, 1f));

        LinearLayout pastilla = new LinearLayout(a);
        pastilla.setOrientation(LinearLayout.HORIZONTAL);
        pastilla.setGravity(Gravity.CENTER);
        pastilla.setPadding(dp(14), 0, dp(16), 0);
        GradientDrawable fondoPastilla = new GradientDrawable();
        fondoPastilla.setCornerRadius(dp(20));
        fondoPastilla.setColor(Estilos.LILA);
        pastilla.setBackground(fondoPastilla);
        pastilla.addView(Iconos.vista(a, Iconos.MAS, Estilos.TARJETA), new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView tPastilla = new TextView(a);
        tPastilla.setText("Nuevo chat");
        tPastilla.setTextSize(14);
        tPastilla.setTypeface(Estilos.quicksand(a));
        tPastilla.setTextColor(Estilos.TARJETA);
        tPastilla.setPadding(dp(6), 0, 0, 0);
        pastilla.addView(tPastilla);
        barra.addView(pastilla, new LinearLayout.LayoutParams(-2, dp(40)));
        pastilla.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (acc.ocupado()) { aviso(); return; }
                cerrar();
                acc.nuevoChat();
            }
        });
        principal.addView(barra, new LinearLayout.LayoutParams(-1, -2));

        vistaChats = new LinearLayout(a);
        vistaChats.setOrientation(LinearLayout.VERTICAL);
        vistaChats.setVisibility(View.GONE);
        panel.addView(vistaChats, new LinearLayout.LayoutParams(-1, -1));

        LinearLayout cab = new LinearLayout(a);
        cab.setOrientation(LinearLayout.HORIZONTAL);
        cab.setGravity(Gravity.CENTER_VERTICAL);
        cab.setPadding(dp(12), dp(16), dp(20), dp(4));
        ImageView atrasIc = Iconos.vista(a, Iconos.ATRAS, Estilos.TEXTO);
        atrasIc.setPadding(dp(10), dp(10), dp(10), dp(10));
        cab.addView(atrasIc, new LinearLayout.LayoutParams(dp(44), dp(44)));
        atrasIc.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { mostrarPrincipal(); }
        });
        TextView tChats = new TextView(a);
        tChats.setText("Chats");
        tChats.setTextSize(24);
        tChats.setTypeface(Estilos.quicksand(a));
        tChats.setTextColor(Estilos.TEXTO);
        tChats.setPadding(dp(8), 0, 0, 0);
        cab.addView(tChats);
        vistaChats.addView(cab, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout nuevo = new LinearLayout(a);
        nuevo.setOrientation(LinearLayout.HORIZONTAL);
        nuevo.setGravity(Gravity.CENTER_VERTICAL);
        nuevo.setPadding(dp(26), dp(16), dp(20), dp(14));
        nuevo.addView(Iconos.vista(a, Iconos.MAS, Estilos.LILA), new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView tNuevo = new TextView(a);
        tNuevo.setText("Nuevo chat");
        tNuevo.setTextSize(18);
        tNuevo.setTypeface(Estilos.quicksand(a));
        tNuevo.setTextColor(Estilos.LILA);
        tNuevo.setPadding(dp(16), 0, 0, 0);
        nuevo.addView(tNuevo);
        vistaChats.addView(nuevo, new LinearLayout.LayoutParams(-1, -2));
        nuevo.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (acc.ocupado()) { aviso(); return; }
                cerrar();
                acc.nuevoChat();
            }
        });

        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        lista = new LinearLayout(a);
        lista.setOrientation(LinearLayout.VERTICAL);
        lista.setPadding(dp(12), dp(4), dp(12), dp(8));
        sv.addView(lista);
        vistaChats.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
    }

    LinearLayout filaMenu(String icono, String texto, String derecha, View.OnClickListener alTocar) {
        LinearLayout f = new LinearLayout(act);
        f.setOrientation(LinearLayout.HORIZONTAL);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.setPadding(dp(24), dp(16), dp(20), dp(16));
        f.addView(Iconos.vista(act, icono, Estilos.TEXTO), new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView t = new TextView(act);
        t.setText(texto);
        t.setTextSize(20);
        t.setTypeface(Estilos.quicksand(act));
        t.setTextColor(Estilos.TEXTO);
        t.setPadding(dp(16), 0, 0, 0);
        f.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        if (derecha != null) {
            TextView d = new TextView(act);
            d.setText(derecha);
            d.setTextSize(15);
            d.setTypeface(Estilos.quicksand(act));
            d.setTextColor(Estilos.SUAVE);
            f.addView(d);
        }
        if (alTocar != null) f.setOnClickListener(alTocar);
        return f;
    }

    void mostrarChats() {
        refrescar();
        principal.setVisibility(View.GONE);
        vistaChats.setVisibility(View.VISIBLE);
    }

    void mostrarPrincipal() {
        vistaChats.setVisibility(View.GONE);
        principal.setVisibility(View.VISIBLE);
    }

    boolean atras() {
        if (vistaChats.getVisibility() == View.VISIBLE) {
            mostrarPrincipal();
            return true;
        }
        return false;
    }

    int dp(int v) {
        return Estilos.dp(act, v);
    }

    View vista() {
        return raiz;
    }

    boolean estaAbierto() {
        return abierto;
    }

    void aviso() {
        Toast.makeText(act, "Espera a que Moony termine de responder.", Toast.LENGTH_SHORT).show();
    }

    void abrir(String id) {
        idActual = id;
        mostrarPrincipal();
        refrescar();
        abierto = true;
        raiz.setVisibility(View.VISIBLE);
        velo.setAlpha(0f);
        velo.animate().alpha(1f).setDuration(250).start();
        panel.setTranslationX(-ancho);
        panel.animate().translationX(0f).setDuration(280)
                .setInterpolator(new DecelerateInterpolator(1.6f)).start();
    }

    void cerrar() {
        if (!abierto) return;
        abierto = false;
        velo.animate().alpha(0f).setDuration(220).start();
        panel.animate().translationX(-ancho).setDuration(240).withEndAction(new Runnable() {
            public void run() {
                if (!abierto) raiz.setVisibility(View.GONE);
            }
        }).start();
    }

    void refrescar() {
        lista.removeAllViews();
        ArrayList<Chats.Chat> chats = Chats.todos(act);
        recientes.removeAllViews();
        long hoyRec = inicioDelDia(System.currentTimeMillis());
        if (chats.isEmpty()) {
            TextView sinChats = new TextView(act);
            sinChats.setText("Aún no tienes chats.");
            sinChats.setTextSize(15);
            sinChats.setTextColor(Estilos.SUAVE);
            sinChats.setPadding(dp(14), dp(6), dp(14), 0);
            recientes.addView(sinChats);
        }
        ArrayList<Chats.Chat> fijados = new ArrayList<Chats.Chat>();
        ArrayList<Chats.Chat> resto = new ArrayList<Chats.Chat>();
        for (Chats.Chat ch : chats) {
            if (ch.fijado) fijados.add(ch);
            else resto.add(ch);
        }
        ArrayList<Chats.Chat> ordenados = new ArrayList<Chats.Chat>(fijados);
        ordenados.addAll(resto);
        for (int k = 0; k < ordenados.size() && k < 5; k++) recientes.addView(fila(ordenados.get(k), hoyRec));
        if (chats.isEmpty()) {
            TextView vacio = new TextView(act);
            vacio.setText("Aún no tienes chats guardados.\nEscríbele algo a Moony para empezar.");
            vacio.setTextSize(15);
            vacio.setTextColor(Estilos.SUAVE);
            vacio.setLineSpacing(0f, 1.15f);
            vacio.setPadding(dp(14), dp(14), dp(14), 0);
            lista.addView(vacio);
            return;
        }
        long hoy0 = inicioDelDia(System.currentTimeMillis());
        if (!fijados.isEmpty()) {
            lista.addView(etiqueta("FIJADOS"));
            for (Chats.Chat c : fijados) lista.addView(fila(c, hoy0));
        }
        String grupoActual = null;
        for (Chats.Chat c : resto) {
            String g = grupo(c.actualizado, hoy0);
            if (!g.equals(grupoActual)) {
                lista.addView(etiqueta(g));
                grupoActual = g;
            }
            lista.addView(fila(c, hoy0));
        }
    }

    long inicioDelDia(long t) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(t);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    String grupo(long t, long hoy0) {
        long dia = 24L * 60 * 60 * 1000;
        if (t >= hoy0) return "HOY";
        if (t >= hoy0 - dia) return "AYER";
        if (t >= hoy0 - 6 * dia) return "ESTA SEMANA";
        return "ANTES";
    }

    String cuando(long t, long hoy0) {
        long dia = 24L * 60 * 60 * 1000;
        if (t >= hoy0) return new SimpleDateFormat("HH:mm", Locale.US).format(new Date(t));
        if (t >= hoy0 - dia) return "Ayer";
        return new SimpleDateFormat("d MMM", Locale.forLanguageTag("es")).format(new Date(t));
    }

    TextView etiqueta(String texto) {
        TextView e = new TextView(act);
        e.setText(texto);
        e.setTextSize(13);
        e.setTypeface(null, Typeface.BOLD);
        e.setTextColor(Estilos.SUAVE);
        e.setLetterSpacing(0.08f);
        e.setPadding(dp(14), dp(18), dp(14), dp(8));
        return e;
    }

    String vistaPrevia(Chats.Chat c) {
        for (int i = 0; i < c.mensajes.length(); i++) {
            org.json.JSONObject m = c.mensajes.optJSONObject(i);
            if (m == null || "model".equals(m.optString("rol"))) continue;
            String t = m.optString("texto", "").trim();
            if (t.startsWith("[Adjunto: ")) {
                int fin = t.indexOf("] ");
                if (fin > 0) t = t.substring(fin + 2).trim();
            }
            return t.replace('\n', ' ');
        }
        return "";
    }

    View fila(final Chats.Chat c, long hoy0) {
        LinearLayout f = new LinearLayout(act);
        f.setOrientation(LinearLayout.HORIZONTAL);
        f.setPadding(dp(14), dp(14), dp(14), dp(14));
        if (c.id.equals(idActual)) {
            GradientDrawable sel = new GradientDrawable();
            sel.setColor(0x22FFFFFF);
            sel.setCornerRadius(dp(16));
            f.setBackground(sel);
        }

        ImageView burbuja = Iconos.vista(act, BURBUJA, Estilos.SUAVE);
        LinearLayout.LayoutParams lb = new LinearLayout.LayoutParams(dp(22), dp(22));
        lb.setMargins(0, dp(3), dp(14), 0);
        f.addView(burbuja, lb);

        LinearLayout textos = new LinearLayout(act);
        textos.setOrientation(LinearLayout.VERTICAL);

        LinearLayout arriba = new LinearLayout(act);
        arriba.setOrientation(LinearLayout.HORIZONTAL);
        arriba.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new TextView(act);
        t.setText(c.tituloMostrado());
        t.setTextSize(18);
        t.setTypeface(Estilos.quicksand(act));
        t.setTextColor(Estilos.TEXTO);
        t.setMaxLines(1);
        t.setEllipsize(TextUtils.TruncateAt.END);
        arriba.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        if (c.fijado) {
            LinearLayout.LayoutParams lpPin = new LinearLayout.LayoutParams(dp(14), dp(14));
            lpPin.setMargins(dp(8), 0, 0, 0);
            arriba.addView(Iconos.vista(act, Iconos.PIN, Estilos.SUAVE), lpPin);
        }
        TextView h = new TextView(act);
        h.setText(cuando(c.actualizado, hoy0));
        h.setTextSize(14);
        h.setTextColor(Estilos.SUAVE);
        h.setPadding(dp(10), 0, 0, 0);
        arriba.addView(h);
        textos.addView(arriba);

        TextView d = new TextView(act);
        d.setText(vistaPrevia(c));
        d.setTextSize(15);
        d.setTextColor(Estilos.SUAVE);
        d.setMaxLines(1);
        d.setEllipsize(TextUtils.TruncateAt.END);
        d.setPadding(0, dp(4), 0, 0);
        textos.addView(d);
        f.addView(textos, new LinearLayout.LayoutParams(0, -2, 1f));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(2), 0, dp(2));
        f.setLayoutParams(lp);

        f.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (acc.ocupado()) { aviso(); return; }
                cerrar();
                acc.abrirChat(c.id);
            }
        });
        f.setOnLongClickListener(new View.OnLongClickListener() {
            public boolean onLongClick(View v) {
                opciones(c);
                return true;
            }
        });
        return f;
    }

    void opciones(final Chats.Chat c) {
        new AlertDialog.Builder(act)
            .setTitle(c.tituloMostrado())
            .setItems(new String[]{"Renombrar", c.fijado ? "Desfijar" : "Fijar", "Eliminar"},
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int cual) {
                        if (cual == 0) renombrar(c);
                        else if (cual == 1) {
                            acc.fijarChat(c.id, !c.fijado);
                            refrescar();
                        } else eliminar(c);
                    }
                })
            .show();
    }

    void renombrar(final Chats.Chat c) {
        final EditText et = new EditText(act);
        et.setText(c.tituloMostrado());
        et.setSingleLine(true);
        et.setSelectAllOnFocus(true);
        new AlertDialog.Builder(act)
            .setTitle("Renombrar chat")
            .setView(et)
            .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) {
                    String n = et.getText().toString().trim();
                    if (n.length() > 0) {
                        acc.renombrarChat(c.id, n);
                        refrescar();
                    }
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    void eliminar(final Chats.Chat c) {
        if (acc.ocupado()) { aviso(); return; }
        new AlertDialog.Builder(act)
            .setTitle("¿Eliminar este chat?")
            .setMessage("«" + c.tituloMostrado() + "» se borrará y no se puede deshacer.")
            .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) {
                    acc.borrarChat(c.id);
                    refrescar();
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }
}