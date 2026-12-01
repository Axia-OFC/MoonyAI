package com.moony.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import java.util.Random;

public class Brillos extends View {

    static final int N = 22;

    final float[] x = new float[N];
    final float[] y = new float[N];
    final float[] tam = new float[N];
    final float[] fase = new float[N];
    final float[] veloc = new float[N];
    final int[] color = new int[N];
    final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path estrella = new Path();
    final float dens;
    ValueAnimator reloj;
    float t = 0f;
    float energia = 1f;
    float energiaObjetivo = 1f;

    Brillos(Context c) {
        super(c);
        dens = c.getResources().getDisplayMetrics().density;
        Random az = new Random(11);
        for (int i = 0; i < N; i++) {
            x[i] = az.nextFloat();
            y[i] = az.nextFloat();
            tam[i] = 4 + az.nextFloat() * 9;
            fase[i] = az.nextFloat() * 6.28f;
            veloc[i] = 0.6f + az.nextFloat() * 1.4f;
            color[i] = (i % 3 == 0) ? Estilos.LILA : Estilos.ROSA;
        }
    }

    void setEnergia(float e) {
        energiaObjetivo = e;
    }

    void iniciar() {
        if (reloj != null) return;
        reloj = ValueAnimator.ofFloat(0f, 1f);
        reloj.setDuration(1000);
        reloj.setRepeatCount(ValueAnimator.INFINITE);
        reloj.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                t += 0.016f * energia;
                energia += (energiaObjetivo - energia) * 0.05f;
                invalidate();
            }
        });
        reloj.start();
    }

    void detener() {
        if (reloj != null) {
            reloj.cancel();
            reloj = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        detener();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;
        for (int i = 0; i < N; i++) {
            float brillo = 0.5f + 0.5f * (float) Math.sin(t * veloc[i] * 2.2f + fase[i]);
            brillo = brillo * brillo;
            float px = x[i] * w + (float) Math.sin(t * 0.5f * veloc[i] + fase[i]) * 10f * dens;
            float py = ((y[i] * h - t * 7f * dens * veloc[i]) % h + h) % h;
            float s = tam[i] * dens * (0.6f + 0.4f * brillo);

            estrella.reset();
            estrella.moveTo(px, py - s);
            estrella.quadTo(px, py, px + s, py);
            estrella.quadTo(px, py, px, py + s);
            estrella.quadTo(px, py, px - s, py);
            estrella.quadTo(px, py, px, py - s);
            estrella.close();

            pincel.setColor(color[i]);
            pincel.setAlpha((int) (255 * brillo * 0.9f));
            c.drawPath(estrella, pincel);
        }
    }
}