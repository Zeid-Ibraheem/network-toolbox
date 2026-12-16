package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.zeid_ibraheem.networktoolbox.R;

/** Ressources (cours) du BUT R&T citées dans l'appli : code → nom officiel du programme national. */
public final class Ressources {

    private static final Pattern CODE = Pattern.compile("R[1-6]\\.\\d{2}");

    private Ressources() {
    }

    public static String nom(Context c, String code) {
        switch (code) {
            case "R1.01":
                return c.getString(R.string.r101);
            case "R1.02":
                return c.getString(R.string.r102);
            case "R1.03":
                return c.getString(R.string.r103);
            case "R2.01":
                return c.getString(R.string.r201);
            case "R2.03":
                return c.getString(R.string.r203);
            case "R3.05":
                return c.getString(R.string.r305);
            case "R3.06":
                return c.getString(R.string.r306);
            case "R3.07":
                return c.getString(R.string.r307);
            default:
                return "";
        }
    }

    /** Les codes (R3.06…) écrits dans un texte, dans l'ordre, sans doublons. */
    public static String[] dans(String texte) {
        List<String> codes = new ArrayList<>();
        Matcher m = CODE.matcher(texte);
        while (m.find()) if (!codes.contains(m.group())) codes.add(m.group());
        return codes.toArray(new String[0]);
    }
}
