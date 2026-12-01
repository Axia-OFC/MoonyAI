package com.moony.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;

public class PanelAjustes {

    interface Cambio {
        void alCambiar(boolean activado);
    }

    final Activity act;
    final FrameLayout raiz;
    Switch swMoon, swAlta;
    LinearLayout filaNotas;
    View lineaNotas;
    TextView notasNumero;
    TextView perfilNombre, perfilCorreo;
    boolean cargando = false;
    boolean abierto = false;

    PanelAjustes(Activity a) {
        act = a;
        raiz = new FrameLayout(a);
        raiz.setBackground(Estilos.fondoPantalla());
        raiz.setClickable(true);
        raiz.setVisibility(View.GONE);

        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        raiz.addView(col, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout cab = new LinearLayout(a);
        cab.setOrientation(LinearLayout.HORIZONTAL);
        cab.setGravity(Gravity.CENTER_VERTICAL);
        cab.setPadding(dp(12), dp(14), dp(16), dp(10));
        ImageView atras = Iconos.vista(a, Iconos.ATRAS, Estilos.TEXTO);
        atras.setPadding(dp(10), dp(10), dp(10), dp(10));
        cab.addView(atras, new LinearLayout.LayoutParams(dp(44), dp(44)));
        atras.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { cerrar(); }
        });
        TextView titulo = new TextView(a);
        titulo.setText("Ajustes");
        titulo.setTextSize(28);
        titulo.setTypeface(Estilos.quicksand(a));
        titulo.setTextColor(Estilos.TEXTO);
        titulo.setPadding(dp(12), 0, 0, 0);
        cab.addView(titulo);
        col.addView(cab);

        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout cont = new LinearLayout(a);
        cont.setOrientation(LinearLayout.VERTICAL);
        cont.setPadding(dp(20), dp(6), dp(20), dp(32));
        sv.addView(cont);
        col.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        cont.addView(seccion("Cuenta", 22));
        cont.addView(linea());
        cont.addView(filaCuenta());
        cont.addView(linea());
        cont.addView(filaIr("Cerrar sesión", "Tendrás que entrar de nuevo con Google.",
                Estilos.TEXTO, true, new View.OnClickListener() {
                    public void onClick(View v) { confirmarCerrarSesion(); }
                }));
        cont.addView(linea());

        cont.addView(seccion("Memoria", 40));
        cont.addView(linea());
        cont.addView(fila(0, "Moon Memory", "Guarda lo que le pides y lo usa en otros chats.",
                new Cambio() {
                    public void alCambiar(boolean on) {
                        Ajustes.moonMemory(act, on);
                        actualizarNotas();
                        if (on) {
                            Toast.makeText(act, "Moony podrá guardar notas cortas en tu teléfono.",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                }));
        cont.addView(linea());

        filaNotas = new LinearLayout(a);
        filaNotas.setOrientation(LinearLayout.HORIZONTAL);
        filaNotas.setGravity(Gravity.CENTER_VERTICAL);
        filaNotas.setPadding(0, dp(20), 0, dp(20));
        ImageView doc = Iconos.vista(a, Iconos.DOCUMENTO, Estilos.TEXTO);
        filaNotas.addView(doc, new LinearLayout.LayoutParams(dp(26), dp(26)));
        TextView tNotas = new TextView(a);
        tNotas.setText("Ver notas guardadas");
        tNotas.setTextSize(19);
        tNotas.setTypeface(null, Typeface.BOLD);
        tNotas.setTextColor(Estilos.TEXTO);
        tNotas.setPadding(dp(16), 0, 0, 0);
        filaNotas.addView(tNotas, new LinearLayout.LayoutParams(0, -2, 1f));
        notasNumero = new TextView(a);
        notasNumero.setTextSize(15);
        notasNumero.setTextColor(Estilos.SUAVE);
        notasNumero.setGravity(Gravity.CENTER);
        GradientDrawable aro = new GradientDrawable();
        aro.setShape(GradientDrawable.OVAL);
        aro.setStroke(dp(1), Estilos.SUAVE);
        aro.setColor(0);
        notasNumero.setBackground(aro);
        filaNotas.addView(notasNumero, new LinearLayout.LayoutParams(dp(40), dp(40)));
        ImageView flecha = Iconos.vista(a, Iconos.CHEVRON, Estilos.SUAVE);
        LinearLayout.LayoutParams lf = new LinearLayout.LayoutParams(dp(26), dp(26));
        lf.setMargins(dp(8), 0, 0, 0);
        filaNotas.addView(flecha, lf);
        filaNotas.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { verNotas(); }
        });
        cont.addView(filaNotas);
        lineaNotas = linea();
        cont.addView(lineaNotas);

        cont.addView(fila(1, "Memoria alta", "Recuerda 50 mensajes en vez de 20. Usa x1.5 lunitas.",
                new Cambio() {
                    public void alCambiar(boolean on) {
                        Ajustes.memoriaAlta(act, on);
                    }
                }));
        cont.addView(linea());

        cont.addView(seccion("Teléfono", 40));
        cont.addView(linea());
        cont.addView(filaIr("Moony como asistente", "Elígelo en la lista del sistema para abrirlo con el gesto del asistente.",
                Estilos.TEXTO, true, new View.OnClickListener() {
                    public void onClick(View v) { abrirAsistente(); }
                }));
        cont.addView(linea());

        cont.addView(seccion("Legal", 40));
        cont.addView(linea());
        cont.addView(filaIr("Términos de uso", "Se abre en el navegador.", Acceso.AZUL, true,
                new View.OnClickListener() {
                    public void onClick(View v) { Acceso.abrirEnlace(act, Acceso.URL_TERMINOS); }
                }));
        cont.addView(linea());
        cont.addView(filaIr("Política de privacidad", "Se abre en el navegador.", Acceso.AZUL, true,
                new View.OnClickListener() {
                    public void onClick(View v) { Acceso.abrirEnlace(act, Acceso.URL_PRIVACIDAD); }
                }));
        cont.addView(linea());
        cont.addView(filaIr("Licencias", "Fuentes, voces e iconos que usa Moony.", Estilos.TEXTO, true,
                new View.OnClickListener() {
                    public void onClick(View v) {
                        if (act instanceof MainActivity) ((MainActivity) act).licencias.abrir();
                    }
                }));
        cont.addView(linea());

        cont.addView(new View(a), new LinearLayout.LayoutParams(-1, dp(48)));
        cont.addView(linea());
        cont.addView(filaIr("Borrar cuenta", "Borra chats y notas de este teléfono.",
                0xFFFF8A80, false, new View.OnClickListener() {
                    public void onClick(View v) { confirmarBorrarCuenta(); }
                }));

        TextView version = new TextView(a);
        version.setText("Moony 0.2.0-beta");
        version.setTextSize(15);
        version.setTypeface(Estilos.quicksand(a));
        version.setTextColor(Estilos.SUAVE);
        version.setGravity(Gravity.CENTER);
        version.setPadding(0, dp(36), 0, 0);
        cont.addView(version, new LinearLayout.LayoutParams(-1, -2));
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

    TextView seccion(String texto, int arriba) {
        TextView t = new TextView(act);
        t.setText(texto);
        t.setTextSize(15);
        t.setTextColor(Estilos.SUAVE);
        t.setPadding(0, dp(arriba), 0, dp(12));
        return t;
    }

    View linea() {
        View l = new View(act);
        l.setBackgroundColor(0x2EFFFFFF);
        l.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(1)));
        return l;
    }

    TextView textoTitulo(String t, int color) {
        TextView v = new TextView(act);
        v.setText(t);
        v.setTextSize(19);
        v.setTypeface(Estilos.quicksand(act));
        v.setTextColor(color);
        return v;
    }

    TextView textoDetalle(String t) {
        TextView v = new TextView(act);
        v.setText(t);
        v.setTextSize(15);
        v.setTextColor(Estilos.SUAVE);
        v.setLineSpacing(0f, 1.1f);
        v.setPadding(0, dp(4), 0, 0);
        return v;
    }

    View filaIr(String titulo, String detalle, int color, boolean flecha, View.OnClickListener alTocar) {
        LinearLayout f = new LinearLayout(act);
        f.setOrientation(LinearLayout.HORIZONTAL);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.setPadding(0, dp(20), 0, dp(20));
        LinearLayout textos = new LinearLayout(act);
        textos.setOrientation(LinearLayout.VERTICAL);
        textos.addView(textoTitulo(titulo, color));
        textos.addView(textoDetalle(detalle));
        f.addView(textos, new LinearLayout.LayoutParams(0, -2, 1f));
        if (flecha) {
            f.addView(Iconos.vista(act, Iconos.CHEVRON, Estilos.SUAVE), new LinearLayout.LayoutParams(dp(26), dp(26)));
        }
        f.setOnClickListener(alTocar);
        return f;
    }

    View filaCuenta() {
        LinearLayout f = new LinearLayout(act);
        f.setOrientation(LinearLayout.HORIZONTAL);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.setPadding(0, dp(18), 0, dp(18));

        FrameLayout avatar = new FrameLayout(act);
        GradientDrawable circulo = new GradientDrawable();
        circulo.setShape(GradientDrawable.OVAL);
        circulo.setColor(Estilos.conAlfa(Estilos.LILA, 0x33));
        avatar.setBackground(circulo);
        ImageView lunita = new ImageView(act);
        lunita.setImageResource(R.drawable.moony_luna);
        Estilos.tonoLuna(lunita);
        lunita.setScaleType(ImageView.ScaleType.FIT_CENTER);
        lunita.setPadding(dp(9), dp(9), dp(9), dp(9));
        avatar.addView(lunita, new FrameLayout.LayoutParams(-1, -1));
        f.addView(avatar, new LinearLayout.LayoutParams(dp(60), dp(60)));

        LinearLayout quien = new LinearLayout(act);
        quien.setOrientation(LinearLayout.VERTICAL);
        perfilNombre = textoTitulo("", Estilos.TEXTO);
        perfilNombre.setTextSize(21);
        perfilCorreo = new TextView(act);
        perfilCorreo.setTextSize(16);
        perfilCorreo.setTextColor(Estilos.SUAVE);
        perfilCorreo.setPadding(0, dp(2), 0, 0);
        quien.addView(perfilNombre);
        quien.addView(perfilCorreo);
        LinearLayout.LayoutParams lq = new LinearLayout.LayoutParams(0, -2, 1f);
        lq.setMargins(dp(16), 0, 0, 0);
        f.addView(quien, lq);
        f.addView(Iconos.vista(act, Iconos.CHEVRON, Estilos.SUAVE), new LinearLayout.LayoutParams(dp(26), dp(26)));
        f.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { mostrarCuenta(); }
        });
        return f;
    }

    void mostrarCuenta() {
        android.content.SharedPreferences sp = act.getSharedPreferences("moony_lunitas", 0);
        int quedan = sp.getInt("restantes", -1);
        int max = sp.getInt("maximo", -1);
        long reinicio = sp.getLong("reinicio", 0);
        long ahora = System.currentTimeMillis();
        if (quedan >= 0 && max > 0 && reinicio > 0 && ahora >= reinicio) {
            quedan = max;
            reinicio = 0;
        }
        String t = Acceso.correo(act);
        if (quedan >= 0) {
            t += "\n\nLunitas: " + quedan + " de " + max;
            if (reinicio > 0 && quedan < max) {
                long min = Math.max(1, (reinicio - ahora + 59999) / 60000);
                t += "\nSe reinician en " + (min >= 60 ? (min / 60) + " h " + (min % 60) + " min" : min + " min");
            }
        }
        new AlertDialog.Builder(act)
            .setTitle("Tu cuenta")
            .setMessage(t)
            .setPositiveButton("Cerrar", null)
            .show();
    }

    View fila(int cual, String titulo, String detalle, final Cambio cambio) {
        LinearLayout f = new LinearLayout(act);
        f.setOrientation(LinearLayout.HORIZONTAL);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.setPadding(0, dp(20), 0, dp(20));

        LinearLayout textos = new LinearLayout(act);
        textos.setOrientation(LinearLayout.VERTICAL);
        textos.addView(textoTitulo(titulo, Estilos.TEXTO));
        textos.addView(textoDetalle(detalle));
        f.addView(textos, new LinearLayout.LayoutParams(0, -2, 1f));

        final Switch sw = new Switch(act);
        int[][] estados = {{android.R.attr.state_checked}, {}};
        sw.setThumbTintList(new ColorStateList(estados, new int[]{Estilos.ROSA, Estilos.SUAVE}));
        sw.setTrackTintList(new ColorStateList(estados, new int[]{Estilos.conAlfa(Estilos.LILA, 0x99), 0x44FFFFFF}));
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean on) {
                if (!cargando) cambio.alCambiar(on);
            }
        });
        LinearLayout.LayoutParams ls = new LinearLayout.LayoutParams(-2, -2);
        ls.setMargins(dp(16), 0, 0, 0);
        f.addView(sw, ls);
        f.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { sw.toggle(); }
        });

        if (cual == 0) swMoon = sw;
        else swAlta = sw;
        return f;
    }

    void actualizarNotas() {
        boolean on = Ajustes.moonMemory(act);
        int vis = on ? View.VISIBLE : View.GONE;
        filaNotas.setVisibility(vis);
        lineaNotas.setVisibility(vis);
        notasNumero.setText(String.valueOf(Ajustes.notas(act).size()));
    }

    void actualizarPerfil() {
        String nombre = Acceso.nombre(act);
        String correo = Acceso.correo(act);
        perfilNombre.setText(nombre.length() > 0 ? nombre : "Cuenta de Google");
        perfilCorreo.setText(correo.length() > 0 ? correo : "—");
    }

    void confirmarCerrarSesion() {
        new AlertDialog.Builder(act)
            .setTitle("¿Cerrar sesión?")
            .setMessage("Tendrás que entrar otra vez con Google para usar a Moony. "
                    + "Tus chats y notas se quedan guardados para cuando vuelvas a entrar con esta cuenta.")
            .setPositiveButton("Cerrar sesión", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) {
                    Acceso.cerrarSesion(act);
                    irAlLogin();
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    void confirmarBorrarCuenta() {
        new AlertDialog.Builder(act)
            .setTitle("¿Borrar tu cuenta?")
            .setMessage("Se borrarán tus chats y notas de este teléfono, se cerrará tu sesión "
                    + "en todos tus dispositivos y Moony dejará de reconocer tu cuenta. "
                    + "Esto no se puede deshacer.")
            .setPositiveButton("Borrar cuenta", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) { borrarCuenta(); }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    void borrarCuenta() {
        Toast.makeText(act, "Borrando tu cuenta…", Toast.LENGTH_SHORT).show();
        Acceso.borrarCuenta(act, new Acceso.Resultado() {
            public void alTerminar(boolean ok, String mensaje, String detalle) {
                if (ok) {
                    Toast.makeText(act, "Tu cuenta fue borrada.", Toast.LENGTH_LONG).show();
                    if (act instanceof MainActivity) ((MainActivity) act).reiniciarChat();
                    irAlLogin();
                } else {
                    Toast.makeText(act, mensaje, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    void irAlLogin() {
        cerrar();
        act.startActivity(new Intent(act, LoginActivity.class));
    }

    void abrirAsistente() {
        String[] acciones = {
            android.provider.Settings.ACTION_VOICE_INPUT_SETTINGS,
            android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
            android.provider.Settings.ACTION_SETTINGS
        };
        for (String accion : acciones) {
            try {
                act.startActivity(new Intent(accion));
                return;
            } catch (Exception e) { }
        }
        Toast.makeText(act, "No pude abrir los ajustes del sistema.", Toast.LENGTH_LONG).show();
    }

    void abrir() {
        actualizarPerfil();
        cargando = true;
        swMoon.setChecked(Ajustes.moonMemory(act));
        swAlta.setChecked(Ajustes.memoriaAlta(act));
        cargando = false;
        actualizarNotas();
        abierto = true;
        raiz.setAlpha(0f);
        raiz.setTranslationX(dp(40));
        raiz.setVisibility(View.VISIBLE);
        raiz.animate().alpha(1f).translationX(0f).setDuration(260).start();
    }

    void cerrar() {
        if (!abierto) return;
        abierto = false;
        raiz.animate().alpha(0f).translationX(dp(40)).setDuration(220).withEndAction(new Runnable() {
            public void run() {
                if (!abierto) raiz.setVisibility(View.GONE);
            }
        }).start();
    }

    void verNotas() {
        final ArrayList<String> notas = Ajustes.notas(act);
        AlertDialog.Builder b = new AlertDialog.Builder(act);
        if (notas.isEmpty()) {
            b.setTitle("Notas de Moony");
            b.setMessage("Todavía no hay notas. Cuéntale algo a Moony y pídele que lo recuerde.");
        } else {
            b.setTitle("Notas · toca una para borrarla");
            b.setItems(notas.toArray(new String[0]), new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int i) { confirmarBorrar(i); }
            });
            b.setNeutralButton("Borrar todas", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) { confirmarBorrarTodas(); }
            });
        }
        b.setPositiveButton("Cerrar", null);
        b.show();
    }

    void confirmarBorrar(final int i) {
        ArrayList<String> notas = Ajustes.notas(act);
        if (i < 0 || i >= notas.size()) return;
        new AlertDialog.Builder(act)
            .setTitle("¿Borrar esta nota?")
            .setMessage(notas.get(i))
            .setPositiveButton("Borrar", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) {
                    Ajustes.borrarNota(act, i);
                    actualizarNotas();
                    verNotas();
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    void confirmarBorrarTodas() {
        new AlertDialog.Builder(act)
            .setTitle("¿Borrar todas las notas?")
            .setMessage("Moony olvidará todo lo que había anotado.")
            .setPositiveButton("Borrar todas", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) {
                    Ajustes.borrarTodas(act);
                    actualizarNotas();
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }
}