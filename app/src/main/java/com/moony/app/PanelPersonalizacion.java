package com.moony.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class PanelPersonalizacion {

    static final String[] LONGITUD_NOMBRES = {"Breves", "Normales", "Detalladas"};
    static final String[] LONGITUD_VALORES = {"breve", "normal", "detallada"};
    static final String[] TONO_NOMBRES = {"Neutro", "Cercano", "Formal"};
    static final String[] TONO_VALORES = {"neutro", "cercano", "formal"};

    final Activity act;
    final FrameLayout raiz;
    Switch swOscuro, swOir;
    TextView vozActual, valorNombre, valorLongitud, valorTono;
    boolean cargando = false;
    boolean abierto = false;

    PanelPersonalizacion(Activity a) {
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
        titulo.setText("Personalización");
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

        cont.addView(seccion("Apariencia", 22));
        cont.addView(linea());
        swOscuro = nuevoInterruptor();
        swOscuro.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean on) {
                if (!cargando) cambiarTema(on);
            }
        });
        cont.addView(filaInterruptor("Dark Mode", "Cambia los colores a negro y blanco.", swOscuro));
        cont.addView(linea());

        cont.addView(seccion("Moony y tú", 40));
        cont.addView(linea());
        valorNombre = nuevoValor();
        cont.addView(filaDialogo("Cómo te llama Moony", valorNombre, new Runnable() {
            public void run() { pedirNombre(); }
        }));
        cont.addView(linea());
        valorLongitud = nuevoValor();
        cont.addView(filaDialogo("Longitud de las respuestas", valorLongitud, new Runnable() {
            public void run() { elegirLongitud(); }
        }));
        cont.addView(linea());
        valorTono = nuevoValor();
        cont.addView(filaDialogo("Tono de Moony", valorTono, new Runnable() {
            public void run() { elegirTono(); }
        }));
        cont.addView(linea());

        cont.addView(seccion("Voz", 40));
        cont.addView(linea());
        vozActual = nuevoValor();
        cont.addView(filaDialogo("Voz de Moony", vozActual, new Runnable() {
            public void run() {
                if (act instanceof MainActivity) {
                    ((MainActivity) act).voz.menu(new Runnable() {
                        public void run() { actualizarValores(); }
                    });
                }
            }
        }));
        cont.addView(linea());
        swOir = nuevoInterruptor();
        swOir.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean on) {
                if (!cargando && act instanceof MainActivity) ((MainActivity) act).voz.oirPropio(on);
            }
        });
        cont.addView(filaInterruptor("Oír con Moony",
                "Moony entiende tu voz con su propio reconocimiento. El audio no se guarda. "
                        + "Si falla, usa el del teléfono.", swOir));
        cont.addView(linea());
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
        t.setTypeface(Estilos.quicksand(act));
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

    TextView nuevoValor() {
        TextView v = new TextView(act);
        v.setTextSize(15);
        v.setTextColor(Estilos.SUAVE);
        v.setPadding(0, dp(4), 0, 0);
        return v;
    }

    Switch nuevoInterruptor() {
        Switch s = new Switch(act);
        int[][] estados = {{android.R.attr.state_checked}, {}};
        s.setThumbTintList(new ColorStateList(estados, new int[]{Estilos.ROSA, Estilos.SUAVE}));
        s.setTrackTintList(new ColorStateList(estados,
                new int[]{Estilos.conAlfa(Estilos.LILA, 0x99), 0x44FFFFFF}));
        return s;
    }

    View filaInterruptor(String titulo, String detalle, final Switch sw) {
        LinearLayout f = new LinearLayout(act);
        f.setOrientation(LinearLayout.HORIZONTAL);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.setPadding(0, dp(20), 0, dp(20));

        LinearLayout textos = new LinearLayout(act);
        textos.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(act);
        t.setText(titulo);
        t.setTextSize(19);
        t.setTypeface(Estilos.quicksand(act));
        t.setTextColor(Estilos.TEXTO);
        textos.addView(t);
        TextView d = new TextView(act);
        d.setText(detalle);
        d.setTextSize(15);
        d.setTextColor(Estilos.SUAVE);
        d.setLineSpacing(0f, 1.1f);
        d.setPadding(0, dp(4), 0, 0);
        textos.addView(d);
        f.addView(textos, new LinearLayout.LayoutParams(0, -2, 1f));

        LinearLayout.LayoutParams ls = new LinearLayout.LayoutParams(-2, -2);
        ls.setMargins(dp(16), 0, 0, 0);
        f.addView(sw, ls);
        f.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { sw.toggle(); }
        });
        return f;
    }

    View filaDialogo(String titulo, TextView valor, final Runnable alTocar) {
        LinearLayout f = new LinearLayout(act);
        f.setOrientation(LinearLayout.HORIZONTAL);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.setPadding(0, dp(20), 0, dp(20));

        LinearLayout textos = new LinearLayout(act);
        textos.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(act);
        t.setText(titulo);
        t.setTextSize(19);
        t.setTypeface(Estilos.quicksand(act));
        t.setTextColor(Estilos.TEXTO);
        textos.addView(t);
        textos.addView(valor);
        f.addView(textos, new LinearLayout.LayoutParams(0, -2, 1f));
        f.addView(Iconos.vista(act, Iconos.CHEVRON, Estilos.SUAVE), new LinearLayout.LayoutParams(dp(26), dp(26)));
        f.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { alTocar.run(); }
        });
        return f;
    }

    int indiceDe(String[] valores, String actual) {
        for (int k = 0; k < valores.length; k++) {
            if (valores[k].equals(actual)) return k;
        }
        return 0;
    }

    void actualizarValores() {
        String n = Ajustes.nombreUsuario(act).trim();
        valorNombre.setText(n.length() > 0 ? n : "Sin nombre: toca para ponerlo");
        valorLongitud.setText(LONGITUD_NOMBRES[indiceDe(LONGITUD_VALORES, Ajustes.longitudRespuesta(act))]);
        valorTono.setText(TONO_NOMBRES[indiceDe(TONO_VALORES, Ajustes.tonoRespuesta(act))]);
        if (act instanceof MainActivity) vozActual.setText(((MainActivity) act).voz.nombreActual());
    }

    void pedirNombre() {
        final EditText et = new EditText(act);
        et.setText(Ajustes.nombreUsuario(act));
        et.setHint("Tu nombre");
        et.setSingleLine(true);
        et.setSelectAllOnFocus(true);
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        new AlertDialog.Builder(act)
            .setTitle("¿Cómo quieres que te llame Moony?")
            .setView(et)
            .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) {
                    Ajustes.nombreUsuario(act, et.getText().toString().trim());
                    actualizarValores();
                }
            })
            .setNeutralButton("Quitar", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) {
                    Ajustes.nombreUsuario(act, "");
                    actualizarValores();
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    void elegirLongitud() {
        new AlertDialog.Builder(act)
            .setTitle("Longitud de las respuestas")
            .setSingleChoiceItems(LONGITUD_NOMBRES, indiceDe(LONGITUD_VALORES, Ajustes.longitudRespuesta(act)),
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int cual) {
                        Ajustes.longitudRespuesta(act, LONGITUD_VALORES[cual]);
                        actualizarValores();
                        d.dismiss();
                    }
                })
            .show();
    }

    void elegirTono() {
        new AlertDialog.Builder(act)
            .setTitle("Tono de Moony")
            .setSingleChoiceItems(TONO_NOMBRES, indiceDe(TONO_VALORES, Ajustes.tonoRespuesta(act)),
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int cual) {
                        Ajustes.tonoRespuesta(act, TONO_VALORES[cual]);
                        actualizarValores();
                        d.dismiss();
                    }
                })
            .show();
    }

    void cambiarTema(boolean on) {
        MainActivity principal = act instanceof MainActivity ? (MainActivity) act : null;
        if (principal != null && principal.pensando) {
            Toast.makeText(act, "Espera a que Moony termine de responder.", Toast.LENGTH_SHORT).show();
            cargando = true;
            swOscuro.setChecked(!on);
            cargando = false;
            return;
        }
        Ajustes.modoOscuro(act, on);
        Estilos.aplicar(on);
        if (principal != null) {
            Chats.Chat c = principal.actual;
            if (c != null && c.id != null && c.mensajes != null && c.mensajes.length() > 0) {
                MainActivity.chatPendiente = c.id;
            }
        }
        act.recreate();
    }

    void abrir() {
        actualizarValores();
        cargando = true;
        swOscuro.setChecked(Ajustes.modoOscuro(act));
        if (act instanceof MainActivity) swOir.setChecked(((MainActivity) act).voz.oirPropio);
        cargando = false;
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
}
