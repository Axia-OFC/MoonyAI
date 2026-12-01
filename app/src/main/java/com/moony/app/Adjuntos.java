package com.moony.app;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Base64;
import java.io.*;

public class Adjuntos {

    static class Resultado {
        String mime;
        String data;
        String nombre;
    }

    static Resultado leer(Context c, Uri uri) throws Exception {
        try {
            return leerSeguro(c, uri);
        } catch (OutOfMemoryError e) {
            throw new Exception("El archivo es demasiado grande para este teléfono.");
        }
    }

    static Resultado leerSeguro(Context c, Uri uri) throws Exception {
        Resultado r = new Resultado();
        r.nombre = nombreDe(c, uri);
        String mime = c.getContentResolver().getType(uri);
        if (mime == null) mime = "application/octet-stream";
        byte[] bytes;
        if (mime.startsWith("image/")) {
            bytes = imagenReducida(c, uri);
            mime = "image/jpeg";
        } else {
            bytes = leerBytes(c.getContentResolver().openInputStream(uri), 6 * 1024 * 1024);
        }
        r.mime = mime;
        r.data = Base64.encodeToString(bytes, Base64.NO_WRAP);
        return r;
    }

    static String nombreDe(Context c, Uri uri) {
        String n = "archivo";
        Cursor cur = null;
        try {
            cur = c.getContentResolver().query(uri, null, null, null, null);
            if (cur != null && cur.moveToFirst()) {
                int idx = cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) n = cur.getString(idx);
            }
        } catch (Exception e) {
        } finally {
            if (cur != null) cur.close();
        }
        return n;
    }

    static byte[] leerBytes(InputStream in, int max) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        int total = 0;
        while ((n = in.read(buf)) > 0) {
            total += n;
            if (total > max) throw new IOException("El archivo supera los 6 MB");
            bos.write(buf, 0, n);
        }
        in.close();
        return bos.toByteArray();
    }

    static byte[] imagenReducida(Context c, Uri uri) throws Exception {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        InputStream in = c.getContentResolver().openInputStream(uri);
        BitmapFactory.decodeStream(in, null, o);
        in.close();
        int lado = Math.max(o.outWidth, o.outHeight);
        int muestra = 1;
        while (lado / muestra > 2400) muestra *= 2;

        BitmapFactory.Options o2 = new BitmapFactory.Options();
        o2.inSampleSize = muestra;
        in = c.getContentResolver().openInputStream(uri);
        Bitmap bmp = BitmapFactory.decodeStream(in, null, o2);
        in.close();
        if (bmp == null) throw new Exception("No pude leer la imagen");

        int giro = 0;
        try {
            in = c.getContentResolver().openInputStream(uri);
            android.media.ExifInterface ex = new android.media.ExifInterface(in);
            int ori = ex.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL);
            if (ori == android.media.ExifInterface.ORIENTATION_ROTATE_90) giro = 90;
            else if (ori == android.media.ExifInterface.ORIENTATION_ROTATE_180) giro = 180;
            else if (ori == android.media.ExifInterface.ORIENTATION_ROTATE_270) giro = 270;
            in.close();
        } catch (Exception e) { }

        Matrix m = new Matrix();
        if (giro != 0) m.postRotate(giro);
        float esc = 1600f / Math.max(bmp.getWidth(), bmp.getHeight());
        if (esc < 1f) m.postScale(esc, esc);
        if (giro != 0 || esc < 1f) {
            bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 85, bos);
        return bos.toByteArray();
    }
}