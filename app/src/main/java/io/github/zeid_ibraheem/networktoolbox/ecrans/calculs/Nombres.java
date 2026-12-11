package io.github.zeid_ibraheem.networktoolbox.ecrans.calculs;

import java.text.DecimalFormat;
import java.util.Locale;

import io.github.zeid_ibraheem.networktoolbox.R;

/** Lire et écrire des nombres : virgule ou point, unités adaptées (k, M, G). */
public final class Nombres {

    private Nombres() {
    }

    /** Champ vide ? */
    public static boolean vide(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** "3,5" ou "3.5" → 3.5. Vide ou faux → erreur affichée à l'écran. */
    public static double lire(String s) throws Calculateur.ErreurSaisie {
        if (vide(s)) throw new Calculateur.ErreurSaisie(R.string.calc_champ_vide);
        try {
            double x = Double.parseDouble(s.trim().replace(',', '.'));
            if (Double.isNaN(x) || Double.isInfinite(x)) throw new NumberFormatException();
            return x;
        } catch (NumberFormatException e) {
            throw new Calculateur.ErreurSaisie(R.string.calc_pas_un_nombre);
        }
    }

    /** Nombre lisible : 3 décimales max, notation scientifique si très grand ou très petit. */
    public static String texte(double x) {
        double a = Math.abs(x);
        if (a != 0 && (a >= 1e9 || a < 1e-3)) return String.format(Locale.getDefault(), "%.3e", x);
        return new DecimalFormat("#,##0.###").format(x);
    }

    /** Avec l'unité. */
    public static String texte(double x, String unite) {
        return texte(x) + " " + unite;
    }

    /** Débit en bit/s → "9,967 Mbit/s". */
    public static String vitesse(double bitsParSeconde) {
        return prefixe(bitsParSeconde, "bit/s");
    }

    /** Fréquence en Hz → "2,4 GHz". */
    public static String frequence(double hz) {
        return prefixe(hz, "Hz");
    }

    /** Distance en m → "m" ou "km", ou "nm" pour une longueur d'onde optique. */
    public static String distance(double m) {
        if (m >= 1000) return texte(m / 1000, "km");
        if (m >= 0.01) return texte(m, "m");
        if (m >= 1e-6) return texte(m * 1000, "mm");
        return texte(m * 1e9, "nm");
    }

    /** Durée en s → "1 h 2 min 3 s". */
    public static String duree(double secondes) {
        if (secondes < 60) return texte(secondes, "s");
        long s = Math.round(secondes);
        long h = s / 3600;
        long min = (s % 3600) / 60;
        long reste = s % 60;
        return (h > 0 ? h + " h " : "") + min + " min " + reste + " s";
    }

    /** Choisit k, M ou G selon la taille. */
    private static String prefixe(double x, String unite) {
        double a = Math.abs(x);
        if (a >= 1e9) return texte(x / 1e9, "G" + unite);
        if (a >= 1e6) return texte(x / 1e6, "M" + unite);
        if (a >= 1e3) return texte(x / 1e3, "k" + unite);
        return texte(x, unite);
    }
}
