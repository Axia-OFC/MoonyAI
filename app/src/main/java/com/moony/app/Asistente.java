package com.moony.app;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.service.voice.VoiceInteractionService;
import android.service.voice.VoiceInteractionSession;
import android.service.voice.VoiceInteractionSessionService;
import android.speech.RecognitionService;
import android.speech.SpeechRecognizer;
import android.text.InputType;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;

public class Asistente {

    public static class Servicio extends VoiceInteractionService { }

    public static class SesionServicio extends VoiceInteractionSessionService {
        @Override
        public VoiceInteractionSession onNewSession(Bundle args) {
            return new Sesion(this);
        }
    }

    static class ScrollLimitado extends ScrollView {
        float fraccion = 0.4f;

        ScrollLimitado(Context c) { super(c); }

        @Override
        protected void onMeasure(int w, int h) {
            int max = (int) (getResources().getDisplayMetrics().heightPixels * fraccion);
            super.onMeasure(w, MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST));
        }
    }

    static class FondoPanel extends Drawable {
        final Paint pRelleno = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint pBorde = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint pHalo = new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF todo = new RectF();
        final RectF caja = new RectF();
        final Matrix giro = new Matrix();
        final float radio;
        final float margen;
        SweepGradient barrido;
        ValueAnimator reloj;
        float angulo = 0f;
        float cx, cy;

        FondoPanel(float radio, float grosor) {
            this.radio = radio;
            this.margen = grosor * 1.5f;
            pRelleno.setStyle(Paint.Style.FILL);
            pBorde.setStyle(Paint.Style.STROKE);
            pBorde.setStrokeWidth(grosor);
            pHalo.setStyle(Paint.Style.STROKE);
            pHalo.setStrokeWidth(grosor * 3f);
            pHalo.setAlpha(45);
        }

        @Override
        protected void onBoundsChange(Rect r) {
            todo.set(r.left, r.top, r.right, r.bottom);
            caja.set(r.left + margen, r.top + margen, r.right - margen, r.bottom - margen);
            cx = r.exactCenterX();
            cy = r.exactCenterY();
            pRelleno.setShader(new LinearGradient(0, r.top, 0, r.bottom,
                    Estilos.FONDO2, Estilos.FONDO, Shader.TileMode.CLAMP));
            int debil = Estilos.conAlfa(Estilos.LILA, 0x40);
            barrido = new SweepGradient(cx, cy,
                    new int[]{debil, debil, Estilos.LILA, Estilos.ROSA, debil},
                    new float[]{0f, 0.55f, 0.82f, 0.95f, 1f});
            pBorde.setShader(barrido);
            pHalo.setShader(barrido);
        }

        void iniciar() {
            if (reloj != null) return;
            reloj = ValueAnimator.ofFloat(0f, 360f);
            reloj.setDuration(6000);
            reloj.setInterpolator(new LinearInterpolator());
            reloj.setRepeatCount(ValueAnimator.INFINITE);
            reloj.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                public void onAnimationUpdate(ValueAnimator a) {
                    angulo = (Float) a.getAnimatedValue();
                    invalidateSelf();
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
        public void draw(Canvas c) {
            if (barrido == null) return;
            giro.setRotate(angulo, cx, cy);
            barrido.setLocalMatrix(giro);
            c.drawRoundRect(todo, radio, radio, pRelleno);
            float ri = Math.max(0f, radio - margen);
            c.drawRoundRect(caja, ri, ri, pHalo);
            c.drawRoundRect(caja, ri, ri, pBorde);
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

    static class PanelLuz extends LinearLayout {
        final FondoPanel luz;

        PanelLuz(Context c, FondoPanel f) {
            super(c);
            luz = f;
            setBackground(f);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            luz.iniciar();
        }

        @Override
        protected void onDetachedFromWindow() {
            luz.detener();
            super.onDetachedFromWindow();
        }
    }

    static class BordeLuz extends View {
        final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Matrix giro = new Matrix();
        final RectF destino = new RectF();
        final float dens;
        Bitmap mascara;
        SweepGradient barrido;
        ValueAnimator reloj;
        float t = 0f;
        float cx, cy;

        BordeLuz(Context c) {
            super(c);
            dens = c.getResources().getDisplayMetrics().density;
            pincel.setFilterBitmap(true);
        }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            if (w == 0 || h == 0) return;
            int red = 4;
            int bw = Math.max(1, w / red);
            int bh = Math.max(1, h / red);
            Bitmap m = Bitmap.createBitmap(bw, bh, Bitmap.Config.ALPHA_8);
            Canvas cm = new Canvas(m);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            float k = dens / red;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(8 * k);
            p.setColor(Color.BLACK);
            p.setMaskFilter(new BlurMaskFilter(18 * k, BlurMaskFilter.Blur.NORMAL));
            float radio = 44 * k;
            cm.drawRoundRect(new RectF(0, 0, bw, bh), radio, radio, p);
            mascara = m;
            destino.set(0, 0, w, h);
            cx = w / 2f;
            cy = h / 2f;
            barrido = new SweepGradient(cx, cy,
                    new int[]{Estilos.ROSA, Estilos.LILA, Estilos.conAlfa(Estilos.ROSA, 0x80), Estilos.ROSA},
                    new float[]{0f, 0.35f, 0.7f, 1f});
            pincel.setShader(barrido);
        }

        void iniciar() {
            if (reloj != null) return;
            reloj = ValueAnimator.ofFloat(0f, 1f);
            reloj.setDuration(1000);
            reloj.setRepeatCount(ValueAnimator.INFINITE);
            reloj.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                public void onAnimationUpdate(ValueAnimator a) {
                    t += 0.03f;
                    invalidate();
                }
            });
            reloj.start();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            iniciar();
        }

        @Override
        protected void onDetachedFromWindow() {
            if (reloj != null) {
                reloj.cancel();
                reloj = null;
            }
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas c) {
            if (mascara == null || barrido == null) return;
            giro.setRotate((t * 25f) % 360f, cx, cy);
            barrido.setLocalMatrix(giro);
            float pulso = 0.75f + 0.25f * (float) Math.sin(t * 1.3f);
            pincel.setAlpha((int) (255 * pulso));
            c.drawBitmap(mascara, null, destino, pincel);
        }
    }

    public static class Sesion extends VoiceInteractionSession {

        final Context ctx;
        final Handler ui = new Handler(Looper.getMainLooper());
        final Lanzador lanzador;

        FrameLayout raiz;
        TextView estado;
        TextView respuesta;
        EditText entrada;
        PanelLuz panel;
        ScrollLimitado scroll;
        View velo;
        BordeLuz borde;
        LinearLayout cab;
        TextView chip;
        LinearLayout fila;
        ImageView lunita;
        ObjectAnimator flotarY;
        boolean entradaLista = false;
        boolean tecladoVisible = false;
        long ultimaEntrada = 0;

        volatile String capMime = null;
        volatile String capData = null;
        boolean pensando = false;
        JSONArray hist = new JSONArray();

        public Sesion(Context context) {
            super(context);
            ctx = context;
            lanzador = new Lanzador(context);
        }

        class Lanzador extends ContextWrapper {
            boolean lanzo = false;

            Lanzador(Context base) { super(base); }

            @Override
            public void startActivity(Intent i) { lanzar(i); }

            @Override
            public void startActivity(Intent i, Bundle o) { lanzar(i); }

            void lanzar(Intent i) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                lanzo = true;
                try {
                    getBaseContext().startActivity(i);
                } catch (RuntimeException e) {
                    try {
                        startAssistantActivity(i);
                    } catch (RuntimeException e2) {
                        throw e;
                    }
                }
            }
        }

        int dp(float v) {
            return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                    ctx.getResources().getDisplayMetrics());
        }

        String hora() {
            return new java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(new java.util.Date());
        }

        @Override
        public View onCreateContentView() {
            Estilos.cargarTema(getContext());
            try {
                Window w = getWindow().getWindow();
                w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            } catch (Exception e) { }

            raiz = new FrameLayout(ctx);
            raiz.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            velo = new View(ctx);
            velo.setBackgroundColor(0x40000000);
            velo.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { finish(); }
            });
            raiz.addView(velo, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            borde = new BordeLuz(ctx);
            raiz.addView(borde, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            panel = new PanelLuz(ctx, new FondoPanel(dp(28), dp(1.5f)));
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setPadding(dp(16), dp(12), dp(16), dp(14));
            panel.setClickable(true);

            FrameLayout.LayoutParams lpPanel = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM);
            lpPanel.setMargins(dp(10), 0, dp(10), dp(10));
            raiz.addView(panel, lpPanel);

            cab = new LinearLayout(ctx);
            cab.setOrientation(LinearLayout.HORIZONTAL);
            cab.setGravity(Gravity.CENTER_VERTICAL);

            lunita = new ImageView(ctx);
            lunita.setImageResource(R.drawable.moony_luna);
            Estilos.tonoLuna(lunita);
            lunita.setScaleType(ImageView.ScaleType.FIT_CENTER);
            cab.addView(lunita, new LinearLayout.LayoutParams(dp(32), dp(32)));

            TextView titulo = new TextView(ctx);
            titulo.setPadding(dp(8), 0, 0, 0);
            titulo.setText("MoonyAI");
            titulo.setTextColor(Estilos.LILA);
            titulo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            titulo.setTypeface(null, android.graphics.Typeface.BOLD);
            cab.addView(titulo, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            chip = new TextView(ctx);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            chip.setTypeface(null, android.graphics.Typeface.BOLD);
            chip.setPadding(dp(10), dp(4), dp(10), dp(4));
            cab.addView(chip);
            pintarLunitas();

            TextView abrir = new TextView(ctx);
            Iconos.poner(abrir, Iconos.SALIR_EXT, Estilos.SUAVE);
            abrir.setTextColor(Estilos.SUAVE);
            abrir.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            abrir.setPadding(dp(12), dp(4), dp(12), dp(4));
            abrir.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent();
                    i.setClassName(ctx.getPackageName(), "com.moony.app.MainActivity");
                    lanzador.startActivity(i);
                    ui.postDelayed(new Runnable() {
                        public void run() { finish(); }
                    }, 300);
                }
            });
            cab.addView(abrir);

            TextView cerrar = new TextView(ctx);
            Iconos.poner(cerrar, Iconos.CERRAR, Estilos.SUAVE);
            cerrar.setTextColor(Estilos.SUAVE);
            cerrar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            cerrar.setPadding(dp(12), dp(4), dp(4), dp(4));
            cerrar.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { finish(); }
            });
            cab.addView(cerrar);
            panel.addView(cab);

            estado = new TextView(ctx);
            estado.setTextColor(Estilos.SUAVE);
            estado.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            estado.setPadding(0, dp(2), 0, dp(6));
            panel.addView(estado);

            scroll = new ScrollLimitado(ctx);
            respuesta = new TextView(ctx);
            respuesta.setTextColor(Estilos.TEXTO);
            respuesta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            respuesta.setLineSpacing(0, 1.15f);
            respuesta.setTextIsSelectable(true);
            respuesta.setVisibility(View.GONE);
            scroll.addView(respuesta);
            panel.addView(scroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            fila = new LinearLayout(ctx);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lpFila = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpFila.topMargin = dp(10);
            panel.addView(fila, lpFila);

            entrada = new EditText(ctx);
            entrada.setHint("Pregúntale a Moony…");
            entrada.setHintTextColor(Estilos.SUAVE);
            entrada.setTextColor(Estilos.TEXTO);
            entrada.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            entrada.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            entrada.setImeOptions(EditorInfo.IME_ACTION_SEND);
            entrada.setSingleLine(true);
            entrada.setPadding(dp(16), dp(10), dp(16), dp(10));
            entrada.setBackground(Estilos.panel(ctx, 24));
            entrada.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                public boolean onEditorAction(TextView v, int actionId, KeyEvent e) {
                    if (actionId == EditorInfo.IME_ACTION_SEND) {
                        enviar();
                        return true;
                    }
                    return false;
                }
            });
            fila.addView(entrada, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView boton = new TextView(ctx);
            Iconos.poner(boton, Iconos.ENVIAR, Estilos.TINTA);
            boton.setTextColor(Estilos.TINTA);
            boton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            boton.setGravity(Gravity.CENTER);
            boton.setBackground(Estilos.botonEnviar());
            boton.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { enviar(); }
            });
            LinearLayout.LayoutParams lpBoton = new LinearLayout.LayoutParams(dp(46), dp(46));
            lpBoton.leftMargin = dp(8);
            fila.addView(boton, lpBoton);

            View.OnClickListener alTocar = new View.OnClickListener() {
                public void onClick(View v) { programarAjuste(); }
            };
            entrada.setOnClickListener(alTocar);
            entrada.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                public void onFocusChange(View v, boolean foco) { programarAjuste(); }
            });
            raiz.getViewTreeObserver().addOnGlobalLayoutListener(
                    new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                        public void onGlobalLayout() { ajustarTeclado(); }
                    });
            raiz.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                public WindowInsets onApplyWindowInsets(View v, WindowInsets ins) {
                    ui.post(new Runnable() {
                        public void run() { ajustarTeclado(); }
                    });
                    return v.onApplyWindowInsets(ins);
                }
            });

            raiz.post(new Runnable() {
                public void run() { entrar(); }
            });

            return raiz;
        }

        void pintarLunitas() {
            if (chip == null) return;
            android.content.SharedPreferences sp = ctx.getSharedPreferences("moony_lunitas", 0);
            int quedan = sp.getInt("restantes", -1);
            int max = sp.getInt("maximo", -1);
            long reinicio = sp.getLong("reinicio", 0);
            if (quedan >= 0 && max > 0 && reinicio > 0 && System.currentTimeMillis() >= reinicio) quedan = max;
            if (quedan < 0) {
                Iconos.conTexto(chip, Iconos.LUNA, Estilos.SUAVE, " --");
                chip.setTextColor(Estilos.SUAVE);
                return;
            }
            boolean poco = max > 0 && quedan * 4 < max;
            int color = quedan == 0 ? 0xFFFF8A80 : (poco ? Estilos.ROSA : Estilos.LILA);
            Iconos.conTexto(chip, Iconos.LUNA, color, " " + quedan);
            chip.setTextColor(color);
        }

        void entrar() {
            long ahora = System.currentTimeMillis();
            if (ahora - ultimaEntrada < 500) return;
            ultimaEntrada = ahora;
            entradaLista = false;

            velo.setAlpha(0f);
            velo.animate().alpha(1f).setDuration(350).start();

            borde.setAlpha(0f);
            borde.animate().alpha(1f).setDuration(900).start();

            panel.setAlpha(0f);
            panel.setTranslationY(dp(70));
            panel.animate().alpha(1f).translationY(0f).setDuration(520)
                    .setInterpolator(new DecelerateInterpolator(2f))
                    .withEndAction(new Runnable() {
                        public void run() {
                            entradaLista = true;
                            flotar(true);
                        }
                    }).start();

            View[] hijos = {cab, estado, fila};
            for (int k = 0; k < hijos.length; k++) {
                View v = hijos[k];
                v.setAlpha(0f);
                v.setTranslationY(dp(18));
                v.animate().alpha(1f).translationY(0f).setStartDelay(160 + k * 90)
                        .setDuration(380).setInterpolator(new DecelerateInterpolator(2f)).start();
            }

            lunita.setScaleX(0.3f);
            lunita.setScaleY(0.3f);
            lunita.setRotation(-25f);
            lunita.animate().scaleX(1f).scaleY(1f).rotation(0f).setStartDelay(200)
                    .setDuration(650).setInterpolator(new OvershootInterpolator(2.2f)).start();
        }

        void flotar(boolean si) {
            if (si) {
                if (flotarY != null || tecladoVisible || !entradaLista) return;
                flotarY = ObjectAnimator.ofFloat(panel, "translationY", -dp(4), dp(4));
                flotarY.setDuration(2600);
                flotarY.setRepeatCount(ObjectAnimator.INFINITE);
                flotarY.setRepeatMode(ObjectAnimator.REVERSE);
                flotarY.setInterpolator(new AccelerateDecelerateInterpolator());
                flotarY.start();
            } else {
                if (flotarY != null) {
                    flotarY.cancel();
                    flotarY = null;
                }
                panel.animate().translationY(0f).setDuration(200).start();
            }
        }

        void programarAjuste() {
            int[] esperas = {0, 150, 350, 700, 1200};
            for (int i = 0; i < esperas.length; i++) {
                ui.postDelayed(new Runnable() {
                    public void run() { ajustarTeclado(); }
                }, esperas[i]);
            }
        }

        void ajustarTeclado() {
            if (raiz == null || panel == null) return;
            int extra = 0;
            int nav = 0;
            try {
                int[] loc = new int[2];
                raiz.getLocationOnScreen(loc);
                int raizAbajo = loc[1] + raiz.getHeight();
                if (Build.VERSION.SDK_INT >= 30) {
                    WindowInsets wi = raiz.getRootWindowInsets();
                    int pantalla = ctx.getSystemService(WindowManager.class)
                            .getMaximumWindowMetrics().getBounds().height();
                    if (wi != null && raizAbajo >= pantalla - 2) {
                        nav = wi.getInsets(WindowInsets.Type.navigationBars()).bottom;
                    }
                    if (wi != null && wi.isVisible(WindowInsets.Type.ime())) {
                        int teclado = wi.getInsets(WindowInsets.Type.ime()).bottom;
                        extra = Math.max(0, raizAbajo - (pantalla - teclado));
                    }
                } else {
                    Rect r = new Rect();
                    raiz.getWindowVisibleDisplayFrame(r);
                    extra = Math.max(0, raizAbajo - r.bottom);
                }
            } catch (Exception e) { }

            boolean visible = extra > 0;
            if (visible != tecladoVisible) {
                tecladoVisible = visible;
                flotar(!visible);
            }

            float fraccion = extra > 0 ? 0.22f : 0.4f;
            if (scroll.fraccion != fraccion) {
                scroll.fraccion = fraccion;
                scroll.requestLayout();
            }
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) panel.getLayoutParams();
            int nuevo = dp(10) + (extra > 0 ? extra : nav);
            if (lp.bottomMargin != nuevo) {
                lp.bottomMargin = nuevo;
                panel.setLayoutParams(lp);
            }
        }

        @Override
        public void onShow(Bundle args, int showFlags) {
            super.onShow(args, showFlags);
            hist = new JSONArray();
            pensando = false;
            lanzador.lanzo = false;
            if (respuesta != null) {
                respuesta.setText("");
                respuesta.setVisibility(View.GONE);
            }
            if (entrada != null) entrada.setText("");
            if (raiz != null) entrar();
            pintarLunitas();
            new Thread(new Runnable() {
                public void run() {
                    Servidor.consultarLunitas(ctx);
                    ui.post(new Runnable() {
                        public void run() { pintarLunitas(); }
                    });
                }
            }).start();
            if (estado != null) {
                if ((showFlags & SHOW_WITH_SCREENSHOT) != 0) {
                    estado.setText("Mirando tu pantalla…");
                } else {
                    estado.setText("Sin captura de pantalla (actívala en los ajustes del asistente)");
                }
            }
        }

        @Override
        public void onHide() {
            super.onHide();
            capMime = null;
            capData = null;
        }

        @Override
        public void onHandleScreenshot(final Bitmap captura) {
            if (captura == null) {
                ui.post(new Runnable() {
                    public void run() {
                        if (estado != null) estado.setText("No pude ver la pantalla");
                    }
                });
                return;
            }
            new Thread(new Runnable() {
                public void run() {
                    try {
                        int ancho = captura.getWidth();
                        int alto = captura.getHeight();
                        float esc = 1280f / Math.max(ancho, alto);
                        Bitmap b = captura;
                        if (esc < 1f) {
                            b = Bitmap.createScaledBitmap(captura,
                                    Math.round(ancho * esc), Math.round(alto * esc), true);
                        }
                        ByteArrayOutputStream bos = new ByteArrayOutputStream();
                        b.compress(Bitmap.CompressFormat.JPEG, 70, bos);
                        capData = Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP);
                        capMime = "image/jpeg";
                        ui.post(new Runnable() {
                            public void run() {
                                if (estado != null) estado.setText("Veo tu pantalla");
                            }
                        });
                    } catch (Exception e) {
                        ui.post(new Runnable() {
                            public void run() {
                                if (estado != null) estado.setText("No pude ver la pantalla");
                            }
                        });
                    }
                }
            }).start();
        }

        LinearLayout cajaPermiso;

        void quitarPermiso() {
            if (cajaPermiso != null) {
                panel.removeView(cajaPermiso);
                cajaPermiso = null;
            }
        }

        TextView botonTexto(String texto, boolean principal) {
            TextView b = new TextView(ctx);
            b.setText(texto);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            b.setTypeface(null, android.graphics.Typeface.BOLD);
            b.setGravity(Gravity.CENTER);
            b.setPadding(dp(20), 0, dp(20), 0);
            if (principal) {
                b.setTextColor(Estilos.TINTA);
                GradientDrawable g = new GradientDrawable();
                g.setColor(Estilos.LILA);
                g.setCornerRadius(dp(22));
                b.setBackground(g);
            } else {
                b.setTextColor(Estilos.SUAVE);
                b.setBackground(Estilos.panel(ctx, 22));
            }
            return b;
        }

        void pedirPermiso(final JSONArray acciones) {
            quitarPermiso();
            cajaPermiso = new LinearLayout(ctx);
            cajaPermiso.setOrientation(LinearLayout.VERTICAL);
            cajaPermiso.setPadding(dp(14), dp(12), dp(14), dp(12));
            cajaPermiso.setBackground(Estilos.panel(ctx, 16));

            TextView t = new TextView(ctx);
            t.setText("Moony quiere hacer esto:\n" + Herramientas.describirTodas(acciones)
                    + "\n\nLo pidió después de leer tu pantalla. ¿Lo permites?");
            t.setTextColor(Estilos.TEXTO);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            cajaPermiso.addView(t);

            LinearLayout botones = new LinearLayout(ctx);
            botones.setOrientation(LinearLayout.HORIZONTAL);
            botones.setGravity(Gravity.END);
            TextView no = botonTexto("Ahora no", false);
            no.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    quitarPermiso();
                    respuesta.setText("Listo, no hice nada.");
                }
            });
            TextView si = botonTexto("Permitir", true);
            si.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    String hecho = Herramientas.ejecutarTodas(lanzador, acciones);
                    quitarPermiso();
                    respuesta.setText(Formato.formatear(hecho.length() > 0 ? hecho : "Listo."));
                    if (lanzador.lanzo) {
                        ui.postDelayed(new Runnable() {
                            public void run() { finish(); }
                        }, 600);
                    }
                }
            });
            LinearLayout.LayoutParams lpBoton = new LinearLayout.LayoutParams(-2, dp(44));
            lpBoton.leftMargin = dp(10);
            botones.addView(no, lpBoton);
            botones.addView(si, lpBoton);
            LinearLayout.LayoutParams lpBotones = new LinearLayout.LayoutParams(-1, -2);
            lpBotones.topMargin = dp(10);
            cajaPermiso.addView(botones, lpBotones);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(10);
            panel.addView(cajaPermiso, panel.indexOfChild(fila), lp);
        }

        void enviar() {
            if (pensando) return;
            quitarPermiso();
            final String texto = entrada.getText().toString().trim();
            if (texto.length() == 0) return;
            entrada.setText("");

            try {
                JSONObject mio = new JSONObject();
                mio.put("rol", "user");
                mio.put("texto", texto);
                mio.put("hora", hora());
                hist.put(mio);
            } catch (Exception e) { }

            pensando = true;
            respuesta.setVisibility(View.VISIBLE);
            respuesta.setText("· · ·");

            final JSONArray historial = hist;
            final String mime = capMime;
            final String data = capData;

            new Thread(new Runnable() {
                public void run() {
                    final Servidor.Respuesta sr = Servidor.preguntar(ctx, historial, mime, data);
                    ui.post(new Runnable() {
                        public void run() {
                            terminar(sr, historial, data != null);
                        }
                    });
                }
            }).start();
        }

        void terminar(Servidor.Respuesta sr, JSONArray historial, boolean conCaptura) {
            String mostrar = sr.texto;
            boolean hayAcciones = sr.ok && sr.acciones != null && sr.acciones.length() > 0;
            boolean preguntar = hayAcciones && conCaptura;
            if (hayAcciones && !preguntar) {
                String hecho = Herramientas.ejecutarTodas(lanzador, sr.acciones);
                if (hecho.length() > 0) mostrar = (mostrar.length() > 0 ? mostrar + "\n" : "") + hecho;
            }
            if (mostrar.length() == 0) mostrar = preguntar ? "Moony quiere hacer algo:" : "Listo.";

            try {
                if (sr.ok) {
                    JSONObject moony = new JSONObject();
                    moony.put("rol", "model");
                    moony.put("texto", mostrar);
                    moony.put("hora", hora());
                    historial.put(moony);
                } else {
                    historial.remove(historial.length() - 1);
                }
            } catch (Exception e) { }

            pensando = false;
            pintarLunitas();
            respuesta.setText(Formato.formatear(mostrar));
            if (preguntar) pedirPermiso(sr.acciones);

            if (lanzador.lanzo) {
                ui.postDelayed(new Runnable() {
                    public void run() { finish(); }
                }, 600);
            }
        }
    }

    public static class Reconocedor extends RecognitionService {
        @Override
        protected void onStartListening(Intent intent, Callback callback) {
            try {
                callback.error(SpeechRecognizer.ERROR_CLIENT);
            } catch (Exception e) { }
        }

        @Override
        protected void onCancel(Callback callback) { }

        @Override
        protected void onStopListening(Callback callback) { }
    }
}
