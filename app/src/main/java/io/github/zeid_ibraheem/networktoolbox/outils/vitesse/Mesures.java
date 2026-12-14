package io.github.zeid_ibraheem.networktoolbox.outils.vitesse;

/** Calculs du test de débit, en Java pur (testés dans MesuresTest). */
public final class Mesures {

    private Mesures() {
    }

    /** Vitesse en Mbit/s : octets × 8 / secondes / 10^6. */
    public static double mbitParSeconde(long octets, long nanosecondes) {
        if (nanosecondes <= 0) throw new IllegalArgumentException("durée ≤ 0");
        return octets * 8.0 / (nanosecondes / 1e9) / 1e6;
    }

    /** Moyenne des temps (en ms). */
    public static double moyenne(double[] tempsMs) {
        if (tempsMs.length == 0) throw new IllegalArgumentException("aucune mesure");
        double somme = 0;
        for (double t : tempsMs) somme += t;
        return somme / tempsMs.length;
    }

    /** Plus petit temps (en ms) : la latence « réelle », sans les ralentissements passagers. */
    public static double minimum(double[] tempsMs) {
        if (tempsMs.length == 0) throw new IllegalArgumentException("aucune mesure");
        double min = tempsMs[0];
        for (double t : tempsMs) min = Math.min(min, t);
        return min;
    }

    /** Gigue : écart moyen entre deux mesures qui se suivent (en ms). Compte pour la voix et la vidéo. */
    public static double gigue(double[] tempsMs) {
        if (tempsMs.length < 2) return 0;
        double somme = 0;
        for (int i = 1; i < tempsMs.length; i++) somme += Math.abs(tempsMs[i] - tempsMs[i - 1]);
        return somme / (tempsMs.length - 1);
    }
}
