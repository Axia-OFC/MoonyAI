package com.moony.app;

import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Formato {

    static SpannableStringBuilder formatear(String s) {
        s = s.replaceAll("(?m)^```.*$", "");
        s = s.replaceAll("(?m)^\\s*[*-]\\s+", "• ");
        s = s.replaceAll("(?m)^#{1,6}\\s+(.*)$", "**$1**");
        SpannableStringBuilder sb = new SpannableStringBuilder(s.trim());
        estilo(sb, "\\*\\*(.+?)\\*\\*", 0);
        estilo(sb, "`([^`]+)`", 1);
        return sb;
    }

    static void estilo(SpannableStringBuilder sb, String regex, int tipo) {
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(sb);
        while (m.find()) {
            String dentro = m.group(1);
            int ini = m.start();
            sb.replace(m.start(), m.end(), dentro);
            int fin = ini + dentro.length();
            if (tipo == 0) {
                sb.setSpan(new StyleSpan(Typeface.BOLD), ini, fin, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else {
                sb.setSpan(new TypefaceSpan("monospace"), ini, fin, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sb.setSpan(new BackgroundColorSpan(Estilos.conAlfa(Estilos.LILA, 0x33)), ini, fin,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            m = p.matcher(sb);
        }
    }

    static String paraVoz(String texto) {
        return texto.replaceAll("\\*\\*|`|#", "")
                .replaceAll("[\\p{So}\\p{Sk}•]", "")
                .replaceAll("\\s+", " ").trim();
    }
}