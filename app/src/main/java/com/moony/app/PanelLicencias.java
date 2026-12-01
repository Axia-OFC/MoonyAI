package com.moony.app;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class PanelLicencias {

    final Activity act;
    final FrameLayout raiz;
    boolean abierto = false;

    PanelLicencias(Activity a) {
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
        titulo.setText("Licencias");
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

        TextView intro = new TextView(a);
        intro.setText("Moony usa trabajo de otras personas. Toca una fila para ver su página.");
        intro.setTextSize(15);
        intro.setTextColor(Estilos.SUAVE);
        intro.setLineSpacing(0f, 1.1f);
        intro.setPadding(0, dp(8), 0, dp(14));
        cont.addView(intro);

        cont.addView(seccion("Texto e iconos", 8));
        cont.addView(linea());
        cont.addView(entrada("Quicksand",
                "Fuente de los títulos y botones. SIL Open Font License 1.1.",
                "https://openfontlicense.org/"));
        cont.addView(linea());
        cont.addView(entrada("Feather",
                "Estilo de los iconos. Licencia MIT, © Cole Bemis.",
                "https://github.com/feathericons/feather"));
        cont.addView(linea());
        cont.addView(entrada("AndroidX y Material Components",
                "Bibliotecas de la app. Licencia Apache 2.0.",
                "https://www.apache.org/licenses/LICENSE-2.0"));
        cont.addView(linea());

        cont.addView(seccion("Voz de Moony", 32));
        cont.addView(linea());
        cont.addView(entrada("Piper",
                "Genera la voz en el servidor. Licencia MIT, © Michael Hansen.",
                "https://github.com/rhasspy/piper"));
        cont.addView(linea());
        cont.addView(entrada("espeak-ng",
                "Ayuda a Piper a pronunciar. Licencia GPL-3.0.",
                "https://github.com/espeak-ng/espeak-ng"));
        cont.addView(linea());
        cont.addView(entrada("Voz Claude (México)",
                "Datos con licencia Apache 2.0, según su ficha en Piper Voices.",
                "https://huggingface.co/rhasspy/piper-voices/tree/main/es/es_MX/claude/high"));
        cont.addView(linea());
        cont.addView(entrada("Voz Daniela (Argentina)",
                "Datos de OpenSLR 61, licencia CC BY-SA 4.0. Entrenada por larcanio.",
                "https://huggingface.co/rhasspy/piper-voices/tree/main/es/es_AR/daniela/high"));
        cont.addView(linea());
        cont.addView(entrada("Voz inglesa (LJSpeech)",
                "Datos de LJ Speech (Keith Ito), dominio público. Entrenada con Piper.",
                "https://huggingface.co/rhasspy/piper-voices/tree/main/en/en_US/ljspeech/medium"));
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

    View entrada(String nombre, String detalle, final String url) {
        LinearLayout f = new LinearLayout(act);
        f.setOrientation(LinearLayout.HORIZONTAL);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.setPadding(0, dp(18), 0, dp(18));

        LinearLayout textos = new LinearLayout(act);
        textos.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(act);
        t.setText(nombre);
        t.setTextSize(18);
        t.setTypeface(Estilos.quicksand(act));
        t.setTextColor(Estilos.TEXTO);
        textos.addView(t);
        TextView d = new TextView(act);
        d.setText(detalle);
        d.setTextSize(14);
        d.setTextColor(Estilos.SUAVE);
        d.setLineSpacing(0f, 1.1f);
        d.setPadding(0, dp(4), 0, 0);
        textos.addView(d);
        f.addView(textos, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams lf = new LinearLayout.LayoutParams(dp(22), dp(22));
        lf.setMargins(dp(12), 0, 0, 0);
        f.addView(Iconos.vista(act, Iconos.SALIR_EXT, Estilos.SUAVE), lf);
        f.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Acceso.abrirEnlace(act, url); }
        });
        return f;
    }

    void abrir() {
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
