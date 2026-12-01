package com.moony.app;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.text.SpannableString;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class LoginActivity extends Activity {

    TextView boton;
    TextView estado;
    CheckBox cbTerminos;
    CheckBox cbPrivacidad;
    boolean soloAceptar = false;
    String mensajeActual = "";
    String detalleActual = "";

    int dp(float v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Estilos.cargarTema(this);

        soloAceptar = Acceso.haySesion(this);

        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setGravity(Gravity.CENTER);
        raiz.setBackgroundColor(Estilos.FONDO);
        raiz.setPadding(dp(32), dp(32), dp(32), dp(32));
        raiz.setFitsSystemWindows(true);

        ImageView luna = new ImageView(this);
        luna.setImageResource(R.drawable.moony_luna);
        Estilos.tonoLuna(luna);
        luna.setScaleType(ImageView.ScaleType.FIT_CENTER);
        raiz.addView(luna, new LinearLayout.LayoutParams(dp(120), dp(120)));

        ObjectAnimator flotar = ObjectAnimator.ofFloat(luna, "translationY", -dp(6), dp(6));
        flotar.setDuration(2600);
        flotar.setRepeatCount(ObjectAnimator.INFINITE);
        flotar.setRepeatMode(ObjectAnimator.REVERSE);
        flotar.setInterpolator(new AccelerateDecelerateInterpolator());
        flotar.start();

        TextView titulo = new TextView(this);
        titulo.setText("MoonyAI");
        titulo.setTextColor(Estilos.LILA);
        titulo.setTextSize(32);
        titulo.setTypeface(Estilos.quicksand(this));
        titulo.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpTitulo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTitulo.topMargin = dp(16);
        raiz.addView(titulo, lpTitulo);

        TextView sub = new TextView(this);
        sub.setText(soloAceptar
                ? "Antes de seguir, acepta los términos de uso y la política de privacidad."
                : "Inicia sesión para usar a Moony.\nUsamos tu cuenta solo para llevar la cuenta de tus lunitas.");
        sub.setTextColor(Estilos.SUAVE);
        sub.setTextSize(15);
        sub.setGravity(Gravity.CENTER);
        sub.setLineSpacing(0, 1.2f);
        LinearLayout.LayoutParams lpSub = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpSub.topMargin = dp(10);
        raiz.addView(sub, lpSub);

        cbTerminos = new CheckBox(this);
        cbPrivacidad = new CheckBox(this);
        LinearLayout.LayoutParams lpAcepto1 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpAcepto1.topMargin = dp(28);
        raiz.addView(filaAcepto(cbTerminos, "Acepto los ", "Términos de uso", Acceso.URL_TERMINOS), lpAcepto1);
        LinearLayout.LayoutParams lpAcepto2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpAcepto2.topMargin = dp(4);
        raiz.addView(filaAcepto(cbPrivacidad, "Acepto la ", "Política de privacidad", Acceso.URL_PRIVACIDAD), lpAcepto2);

        boton = new TextView(this);
        boton.setText(textoBoton());
        boton.setTextColor(Estilos.TINTA);
        boton.setTextSize(17);
        boton.setTypeface(null, android.graphics.Typeface.BOLD);
        boton.setGravity(Gravity.CENTER);
        boton.setPadding(dp(28), 0, dp(28), 0);
        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(Estilos.LILA);
        fondo.setCornerRadius(dp(28));
        boton.setBackground(fondo);
        boton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                empezar();
            }
        });
        LinearLayout.LayoutParams lpBoton = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(56));
        lpBoton.topMargin = dp(28);
        raiz.addView(boton, lpBoton);
        actualizarBoton();

        estado = new TextView(this);
        estado.setTextColor(0xFFFF8A80);
        estado.setTextSize(14);
        estado.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpEstado = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpEstado.topMargin = dp(16);
        raiz.addView(estado, lpEstado);
        estado.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (detalleActual.length() > 0) {
                    estado.setText(mensajeActual + "\n\n" + detalleActual);
                }
            }
        });

        TextView version = new TextView(this);
        version.setText(Acceso.VERSION);
        version.setTextColor(Estilos.SUAVE);
        version.setAlpha(0.5f);
        version.setTextSize(11);
        version.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpVersion = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpVersion.topMargin = dp(24);
        raiz.addView(version, lpVersion);

        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                new android.window.OnBackInvokedCallback() {
                    public void onBackInvoked() {
                        finishAffinity();
                    }
                });

        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setBackgroundColor(Estilos.FONDO);
        sv.addView(raiz, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
    }

    String textoBoton() {
        return soloAceptar ? "Aceptar y continuar" : "Continuar con Google";
    }

    void actualizarBoton() {
        boolean listo = cbTerminos.isChecked() && cbPrivacidad.isChecked();
        boton.setEnabled(listo);
        boton.setAlpha(listo ? 1f : 0.4f);
    }

    View filaAcepto(CheckBox cb, String antes, String enlace, final String url) {
        LinearLayout f = new LinearLayout(this);
        f.setOrientation(LinearLayout.HORIZONTAL);
        f.setGravity(Gravity.CENTER_VERTICAL);
        cb.setButtonTintList(android.content.res.ColorStateList.valueOf(Estilos.LILA));
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton v, boolean on) {
                if (boton != null) actualizarBoton();
            }
        });
        f.addView(cb);

        TextView t = new TextView(this);
        t.setTextSize(15);
        t.setTextColor(Estilos.TEXTO);
        SpannableString texto = new SpannableString(antes + enlace);
        texto.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View v) {
                Acceso.abrirEnlace(LoginActivity.this, url);
            }

            @Override
            public void updateDrawState(TextPaint p) {
                p.setColor(Acceso.AZUL);
                p.setUnderlineText(true);
            }
        }, antes.length(), texto.length(), 0);
        t.setText(texto);
        t.setMovementMethod(LinkMovementMethod.getInstance());
        t.setHighlightColor(0);
        f.addView(t);
        return f;
    }

    void empezar() {
        if (!cbTerminos.isChecked() || !cbPrivacidad.isChecked()) return;
        if (soloAceptar) {
            Acceso.guardarAceptacion(this);
            finish();
            return;
        }
        boton.setEnabled(false);
        boton.setAlpha(0.6f);
        boton.setText("Abriendo Google…");
        estado.setText("");
        Acceso.iniciar(this, new Acceso.Resultado() {
            public void alTerminar(boolean ok, String mensaje, String detalle) {
                if (ok) {
                    Acceso.guardarAceptacion(LoginActivity.this);
                    finish();
                } else {
                    boton.setText(textoBoton());
                    actualizarBoton();
                    mensajeActual = mensaje;
                    detalleActual = detalle == null ? "" : detalle;
                    estado.setText(detalleActual.length() > 0
                            ? mensaje + "\n\n(Toca aquí para ver detalles técnicos)" : mensaje);
                }
            }
        });
    }

}
