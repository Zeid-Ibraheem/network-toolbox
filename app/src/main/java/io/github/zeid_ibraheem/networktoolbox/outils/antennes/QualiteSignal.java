package io.github.zeid_ibraheem.networktoolbox.outils.antennes;

/** Qualité du signal 4G/5G selon le RSRP (puissance reçue du signal de référence), Java pur. */
public final class QualiteSignal {

    public enum Niveau { EXCELLENT, BON, MOYEN, FAIBLE }

    private QualiteSignal() {
    }

    /** Seuils courants : ≥ −80 dBm excellent, −80 à −90 bon, −90 à −100 moyen, < −100 faible. */
    public static Niveau depuisRsrp(int rsrpDbm) {
        if (rsrpDbm >= -80) return Niveau.EXCELLENT;
        if (rsrpDbm >= -90) return Niveau.BON;
        if (rsrpDbm >= -100) return Niveau.MOYEN;
        return Niveau.FAIBLE;
    }

    /** Valeur plausible ? Android renvoie Integer.MAX_VALUE quand il ne sait pas. */
    public static boolean valide(int valeur) {
        return valeur != Integer.MAX_VALUE && valeur != Integer.MIN_VALUE;
    }
}
