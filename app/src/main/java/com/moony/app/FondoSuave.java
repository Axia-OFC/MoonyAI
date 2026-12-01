package com.moony.app;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

public class FondoSuave extends Drawable {

    final Paint pGradiente = new Paint();
    final Paint pGrano = new Paint();
    final int[] colores;

    FondoSuave(int[] colores) {
        this.colores = colores;
        pGradiente.setDither(true);

        int lado = 128;
        int[] px = new int[lado * lado];
        java.util.Random azar = new java.util.Random(7);
        for (int i = 0; i < px.length; i++) {
            int v = azar.nextInt(256);
            px[i] = Color.argb(2, v, v, v);
        }
        Bitmap textura = Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888);
        textura.setPixels(px, 0, lado, 0, 0, lado, lado);
        pGrano.setShader(new BitmapShader(textura, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    }

    @Override
    protected void onBoundsChange(Rect r) {
        pGradiente.setShader(new LinearGradient(0, r.top, 0, r.bottom,
                colores, null, Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(Canvas c) {
        c.drawRect(getBounds(), pGradiente);
        c.drawRect(getBounds(), pGrano);
    }

    @Override
    public void setAlpha(int alpha) { }

    @Override
    public void setColorFilter(ColorFilter filtro) { }

    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}