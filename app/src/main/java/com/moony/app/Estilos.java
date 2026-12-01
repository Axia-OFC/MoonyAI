package com.moony.app;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;

public class Estilos {

    private static Typeface quicksand;

    static Typeface quicksand(Context c) {
        if (quicksand == null) {
            try {
                quicksand = androidx.core.content.res.ResourcesCompat.getFont(c, R.font.quicksand_bold);
            } catch (Throwable ex) { }
            if (quicksand == null) quicksand = Typeface.DEFAULT_BOLD;
        }
        return quicksand;
    }

    static boolean negro = false;
    static int FONDO, FONDO2, ROSA, LILA, TEXTO, SUAVE, TINTA, TARJETA;

    static {
        aplicar(false);
    }

    static void aplicar(boolean blancoYNegro) {
        negro = blancoYNegro;
        if (blancoYNegro) {
            FONDO = 0xFF000000;
            FONDO2 = 0xFF0D0D0D;
            ROSA = 0xFFFFFFFF;
            LILA = 0xFFFFFFFF;
            TEXTO = 0xFFFFFFFF;
            SUAVE = 0xFF9A9A9A;
            TINTA = 0xFF000000;
            TARJETA = 0xFF161616;
        } else {
            FONDO = Color.parseColor("#150F18");
            FONDO2 = Color.parseColor("#1F1524");
            ROSA = Color.parseColor("#F9D4FD");
            LILA = Color.parseColor("#E4B2F5");
            TEXTO = Color.parseColor("#FCEBFF");
            SUAVE = Color.parseColor("#B79CC2");
            TINTA = Color.parseColor("#2A1A30");
            TARJETA = Color.parseColor("#2A2131");
        }
    }

    static void cargarTema(Context c) {
        aplicar(Ajustes.modoOscuro(c));
    }

    static int conAlfa(int color, int alfa) {
        return (color & 0x00FFFFFF) | (alfa << 24);
    }

    static void tonoLuna(android.widget.ImageView v) {
        if (negro) {
            android.graphics.ColorMatrix m = new android.graphics.ColorMatrix();
            m.setSaturation(0f);
            v.setColorFilter(new android.graphics.ColorMatrixColorFilter(m));
        } else {
            v.clearColorFilter();
        }
    }

    static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density);
    }

            static Drawable fondoPantalla() {
        return new FondoSuave(new int[]{Color.BLACK, FONDO2});
    }

    static GradientDrawable lineaCabecera() {
        GradientDrawable g = new GradientDrawable();
        g.setColor(conAlfa(LILA, 0x33));
        return g;
    }

    static GradientDrawable panel(Context c, int radio) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(TARJETA);
        g.setCornerRadius(dp(c, radio));
        g.setStroke(dp(c, 1), 0x1FFFFFFF);
        return g;
    }

    static GradientDrawable panelOvalo(Context c) {
        GradientDrawable g = panel(c, 0);
        g.setShape(GradientDrawable.OVAL);
        return g;
    }

    static GradientDrawable botonEnviar() {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(LILA);
        return g;
    }

    static GradientDrawable formaBurbuja(Context c, boolean mia) {
        GradientDrawable g = new GradientDrawable();
        if (mia) {
            g.setColor(LILA);
        } else {
            g.setColor(TARJETA);
            g.setStroke(dp(c, 1), 0x1FFFFFFF);
        }
        float r = dp(c, 20), esq = dp(c, 5);
        g.setCornerRadii(mia ? new float[]{r, r, r, r, esq, esq, r, r}
                             : new float[]{r, r, r, r, r, r, esq, esq});
        return g;
    }
}
