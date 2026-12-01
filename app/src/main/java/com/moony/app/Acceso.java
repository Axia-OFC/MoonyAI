package com.moony.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.CancellationSignal;
import android.widget.Toast;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import org.json.JSONObject;
import java.util.concurrent.Executors;

public class Acceso {

    static final String CLIENTE_WEB =
            "831339697001-8g1gv1mud8gdmohngs1nb5pteboqp6kg.apps.googleusercontent.com";

    interface Resultado {
        void alTerminar(boolean ok, String mensaje, String detalle);
    }

    static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("moony_sesion", 0);
    }

    static String token(Context c) {
        return haySesion(c) ? sp(c).getString("token", null) : null;
    }

    static boolean haySesion(Context c) {
        SharedPreferences p = sp(c);
        return p.getString("token", null) != null
                && System.currentTimeMillis() < p.getLong("expira", 0);
    }

    static final String URL_TERMINOS = "https://github.com/Axia-OFC/MoonyAI/blob/main/T%C3%A9rminos-de-uso.md";
    static final String URL_PRIVACIDAD = "https://github.com/Axia-OFC/MoonyAI/blob/main/Pol%C3%ADtica-de-privacidad.md";

    static final String VERSION_LEGAL = "2026-11-28";

    static final int AZUL = 0xFF6CA8FF;

    static boolean aceptoLegal(Context c) {
        return VERSION_LEGAL.equals(sp(c).getString("legal", ""));
    }

    static void guardarAceptacion(Context c) {
        sp(c).edit().putString("legal", VERSION_LEGAL).apply();
    }

    static void abrirEnlace(Context c, String url) {
        try {
            c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(c, "No pude abrir el enlace.", Toast.LENGTH_SHORT).show();
        }
    }

    static String correo(Context c) {
        return sp(c).getString("correo", "");
    }

    static String nombre(Context c) {
        return sp(c).getString("nombre", "");
    }

    static void cerrar(Context c) {
        sp(c).edit().remove("token").remove("expira").apply();
        Servidor.sesionCache = null;
    }

    static void cerrarSesion(Context c) {
        sp(c).edit().clear().apply();
        Servidor.sesionCache = null;
        c.getSharedPreferences("moony_lunitas", 0).edit().clear().apply();
    }

    static String cuentaId(Context c) {
        String correo = sp(c).getString("correo", "").trim().toLowerCase(java.util.Locale.ROOT);
        if (correo.length() == 0) return "sin-cuenta";
        try {
            byte[] h = java.security.MessageDigest.getInstance("SHA-256").digest(correo.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) sb.append(String.format("%02x", h[i]));
            return sb.toString();
        } catch (Exception e) {
            return "sin-cuenta";
        }
    }

    static void borrarCuenta(final Activity act, final Resultado cb) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    Servidor.sesionCache = token(act);
                    JSONObject o = Servidor.postRuta("/borrar-cuenta", new JSONObject());
                    if (o.optBoolean("cuentaBorrada", false)) {

                        Chats.borrarTodos(act);
                        Ajustes.borrarNotasDeLaCuenta(act);
                        cerrarSesion(act);
                        avisar(act, cb, true, "");
                    } else {
                        avisar(act, cb, false, o.optString("respuesta", "No pude borrar la cuenta."));
                    }
                } catch (Exception e) {
                    avisar(act, cb, false, "No pude borrar la cuenta. Revisa tu conexión e inténtalo de nuevo.");
                }
            }
        }).start();
    }

    static void iniciar(final Activity act, final Resultado cb) {
        try {
            CredentialManager cm = CredentialManager.create(act);

            GetSignInWithGoogleOption opcion = new GetSignInWithGoogleOption.Builder(CLIENTE_WEB).build();
            GetCredentialRequest pedido = new GetCredentialRequest.Builder()
                    .addCredentialOption(opcion)
                    .build();
            cm.getCredentialAsync(act, pedido, new CancellationSignal(),
                    Executors.newSingleThreadExecutor(),
                    new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                        @Override
                        public void onResult(GetCredentialResponse r) {
                            alRecibir(act, r, cb);
                        }

                        @Override
                        public void onError(GetCredentialException e) {
                            avisar(act, cb, false, mensajeAmable(e), detalleTecnico(act, e.getType() + ": " + e.getMessage()));
                        }
                    });
        } catch (Exception e) {
            avisar(act, cb, false, AMABLE, detalleTecnico(act, "No se pudo abrir Google: " + e));
        }
    }

    static void alRecibir(Activity act, GetCredentialResponse r, Resultado cb) {
        try {
            Credential c = r.getCredential();
            if (!(c instanceof CustomCredential)
                    || !GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(c.getType())) {
                avisar(act, cb, false, AMABLE, detalleTecnico(act, "Google no devolvió una cuenta válida."));
                return;
            }
            String idToken = GoogleIdTokenCredential
                    .createFrom(((CustomCredential) c).getData()).getIdToken();
            JSONObject j = new JSONObject();
            j.put("idToken", idToken);
            JSONObject o = Servidor.postRuta("/login", j);
            JSONObject s = o.optJSONObject("sesion");
            if (s == null) {
                avisar(act, cb, false, o.optString("respuesta", "No pude iniciar sesión."));
                return;
            }
            long expira = System.currentTimeMillis() + s.optLong("expiraEnSeg", 0) * 1000L;
            sp(act).edit()
                    .putString("token", s.getString("token"))
                    .putString("correo", s.optString("correo", ""))
                    .putString("nombre", s.optString("nombre", ""))
                    .putLong("expira", expira)
                    .apply();
            Servidor.sesionCache = s.getString("token");
            avisar(act, cb, true, "");
        } catch (Exception e) {
            avisar(act, cb, false, AMABLE, detalleTecnico(act, "Error: " + e));
        }
    }

    static final String VERSION = "login-4";

    static final String AMABLE =
            "No pudimos iniciar sesión con Google. Revisa que tengas una cuenta de Google en tu teléfono e inténtalo de nuevo.";

    static String mensajeAmable(GetCredentialException e) {
        if (e instanceof GetCredentialCancellationException) return "Cancelaste el inicio de sesión.";
        return AMABLE;
    }

    static String detalleTecnico(Context c, String tecnico) {
        return tecnico + "\nHuella SHA-1 de esta app:\n" + huellaApp(c) + "\nVersión: " + VERSION;
    }

    static String huellaApp(Context c) {
        try {
            android.content.pm.PackageInfo pi = c.getPackageManager().getPackageInfo(
                    c.getPackageName(), android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES);
            android.content.pm.Signature[] firmas = pi.signingInfo.getApkContentsSigners();
            byte[] d = java.security.MessageDigest.getInstance("SHA-1").digest(firmas[0].toByteArray());
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < d.length; i++) {
                if (i > 0) sb.append(':');
                sb.append(String.format("%02X", d[i]));
            }
            return sb.toString();
        } catch (Exception e) {
            return "(no se pudo leer)";
        }
    }

    static void avisar(Activity act, Resultado cb, boolean ok, String msg) {
        avisar(act, cb, ok, msg, "");
    }

    static void avisar(final Activity act, final Resultado cb, final boolean ok,
                       final String msg, final String detalle) {
        act.runOnUiThread(new Runnable() {
            public void run() {
                cb.alTerminar(ok, msg, detalle);
            }
        });
    }
}
