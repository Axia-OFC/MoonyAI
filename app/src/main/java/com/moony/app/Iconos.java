package com.moony.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ImageSpan;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.graphics.PathParser;

public class Iconos {

    static final String MENU = "M4 7h16M4 12h16M4 17h10";
    static final String MAS = "M12 5v14M5 12h14";
    static final String GOTA = "M12 2.69l5.66 5.66a8 8 0 1 1-11.31 0z";
    static final String ENGRANAJE = "M12 9a3 3 0 0 0 0 6 3 3 0 0 0 0-6zM19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z";
    static final String PIN = "M12 17v5M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1z";
    static final String CODIGO = "M16 18l6-6-6-6M8 6l-6 6 6 6";
    static final String ATRAS = "M19 12H5M12 19l-7-7 7-7";
    static final String CERRAR = "M18 6L6 18M6 6l12 12";
    static final String CHEVRON = "M9 18l6-6-6-6";
    static final String ENVIAR = "M22 2L11 13M22 2l-7 20-4-9-9-4 20-7z";
    static final String MIC = "M12 2a3 3 0 0 0-3 3v7a3 3 0 0 0 6 0V5a3 3 0 0 0-3-3zM19 10v2a7 7 0 0 1-14 0v-2M12 19v3";
    static final String VOLUMEN = "M11 5L6 9H2v6h4l5 4V5zM15.54 8.46a5 5 0 0 1 0 7.07M19.07 4.93a10 10 0 0 1 0 14.14";
    static final String SILENCIO = "M11 5L6 9H2v6h4l5 4V5zM22 9l-6 6M16 9l6 6";
    static final String CLIP = "M21.44 11.05l-9.19 9.19a6 6 0 0 1-8.49-8.49l9.19-9.19a4 4 0 0 1 5.66 5.66l-9.2 9.19a2 2 0 0 1-2.83-2.83l8.49-8.48";
    static final String LUNA = "M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z";
    static final String DOCUMENTO = "M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8zM14 2v6h6M16 13H8M16 17H8M10 9H8";
    static final String SALIR_EXT = "M7 17L17 7M7 7h10v10";
    static final String AJUSTES = "M4 21v-7M4 10V3M12 21v-9M12 8V3M20 21v-5M20 12V3M1 14h6M9 8h6M17 16h6";

    static class Trazo extends Drawable {
        final Path forma;
        final Path dibujo = new Path();
        final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Matrix m = new Matrix();

        Trazo(Path forma, int color) {
            this.forma = forma;
            pincel.setColor(color);
            pincel.setStyle(Paint.Style.STROKE);
            pincel.setStrokeCap(Paint.Cap.ROUND);
            pincel.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onBoundsChange(Rect r) {
            m.setScale(r.width() / 24f, r.height() / 24f);
            m.postTranslate(r.left, r.top);
            forma.transform(m, dibujo);
            pincel.setStrokeWidth(2f * r.width() / 24f);
        }

        @Override
        public void draw(Canvas c) {
            c.drawPath(dibujo, pincel);
        }

        @Override
        public void setAlpha(int alpha) { }

        @Override
        public void setColorFilter(ColorFilter filtro) { }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static Drawable icono(String datos, int color) {
        Path p = PathParser.createPathFromPathData(datos);
        if (p == null) p = new Path();
        return new Trazo(p, color);
    }

    static ImageView vista(Context c, String datos, int color) {
        ImageView v = new ImageView(c);
        v.setImageDrawable(icono(datos, color));
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return v;
    }

    static void poner(TextView tv, String datos, int color) {
        tv.setText(conIcono(tv, datos, color, ""));
    }

    static void conTexto(TextView tv, String datos, int color, String texto) {
        tv.setText(conIcono(tv, datos, color, texto));
    }

    static CharSequence conIcono(TextView tv, String datos, int color, String texto) {
        Drawable d = icono(datos, color);
        int t = Math.round(tv.getTextSize() * 1.25f);
        d.setBounds(0, 0, t, t);
        SpannableStringBuilder s = new SpannableStringBuilder();
        SpannableString marca = new SpannableString("\uFFFC");
        marca.setSpan(new ImageSpan(d, ImageSpan.ALIGN_CENTER), 0, 1, 0);
        s.append(marca);
        s.append(texto);
        return s;
    }

    static String sinEmojis(String s) {
        if (s == null) return "";
        String r = s.replaceAll("[\\x{1F300}-\\x{1FAFF}\\x{2600}-\\x{27BF}\\x{2B00}-\\x{2BFF}\\x{2190}-\\x{21FF}\\x{2300}-\\x{23FF}\\x{FE0F}\\x{200D}]+", "");
        return r.replaceAll(" {2,}", " ").trim();
    }
}
