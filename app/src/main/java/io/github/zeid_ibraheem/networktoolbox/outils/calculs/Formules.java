package io.github.zeid_ibraheem.networktoolbox.outils.calculs;

/**
 * Formules des cours de télécoms du S3, en Java pur (testables sur PC, voir FormulesTest).
 * R3.05 : transmissions numériques · R3.06 : propagation, antennes · R3.07 : réseaux d'accès.
 * Unités SI partout (Hz, m, W) ; les écrans font les conversions MHz, km, mW…
 */
public final class Formules {

    /** Vitesse de la lumière dans le vide, ≈ 3·10^8 m/s (valeur arrondie habituelle). */
    public static final double C = 3e8;

    private Formules() {
    }

    // ---------- Décibels ----------

    /** dB → rapport linéaire : 10^(dB/10). Ex. 30 dB → 1000. */
    public static double dbVersLineaire(double db) {
        return Math.pow(10, db / 10);
    }

    /** rapport linéaire → dB : 10·log(x). x doit être > 0. */
    public static double lineaireVersDb(double x) {
        if (x <= 0) throw new IllegalArgumentException("rapport ≤ 0");
        return 10 * Math.log10(x);
    }

    /** dBm → mW : 10^(dBm/10). 0 dBm = 1 mW. */
    public static double dbmVersMw(double dbm) {
        return Math.pow(10, dbm / 10);
    }

    /** mW → dBm : 10·log(P en mW). */
    public static double mwVersDbm(double mw) {
        if (mw <= 0) throw new IllegalArgumentException("puissance ≤ 0");
        return 10 * Math.log10(mw);
    }

    // ---------- Ondes (R3.06) ----------

    /** λ = c / (n·f). n = indice du milieu (1 dans l'air, ≈ 1,47 dans une fibre). */
    public static double longueurOnde(double frequenceHz, double indice) {
        if (frequenceHz <= 0 || indice <= 0) throw new IllegalArgumentException("f ou n ≤ 0");
        return C / (indice * frequenceHz);
    }

    /** f = c / (n·λ). */
    public static double frequence(double longueurOndeM, double indice) {
        if (longueurOndeM <= 0 || indice <= 0) throw new IllegalArgumentException("λ ou n ≤ 0");
        return C / (indice * longueurOndeM);
    }

    // ---------- Débits (R3.05, R3.07) ----------

    /** Shannon : C = B·log2(1 + SNR), SNR en linéaire. Débit max théorique en bit/s. */
    public static double shannon(double bandeHz, double snrDb) {
        if (bandeHz <= 0) throw new IllegalArgumentException("B ≤ 0");
        return bandeHz * log2(1 + dbVersLineaire(snrDb));
    }

    /** Débit binaire : D = R·log2(M). R = rapidité (bauds), M = valence (nb de symboles). */
    public static double vitesseBinaire(double rapiditeBauds, double valence) {
        if (rapiditeBauds <= 0 || valence < 2) throw new IllegalArgumentException("R ≤ 0 ou M < 2");
        return rapiditeBauds * log2(valence);
    }

    /** Nyquist : rapidité max sans interférence = 2·B. */
    public static double rapiditeMaxNyquist(double bandeHz) {
        if (bandeHz <= 0) throw new IllegalArgumentException("B ≤ 0");
        return 2 * bandeHz;
    }

    /** Temps de transfert : 8 × taille (octets) / débit (bit/s), en secondes. */
    public static double tempsTransfert(double tailleOctets, double bitsParSeconde) {
        if (tailleOctets < 0 || bitsParSeconde <= 0) throw new IllegalArgumentException("taille < 0 ou débit ≤ 0");
        return 8 * tailleOctets / bitsParSeconde;
    }

    // ---------- Théorie de l'information (R3.05) ----------

    /** Entropie : H = −Σ p·log2(p), en bit/symbole. Les probabilités doivent faire 1 (à 1 % près). */
    public static double entropie(double[] probabilites) {
        double somme = 0;
        double h = 0;
        for (double p : probabilites) {
            if (p < 0 || p > 1) throw new IllegalArgumentException("probabilité hors de [0 ; 1]");
            somme += p;
            if (p > 0) h -= p * log2(p);   // p = 0 ne compte pas
        }
        if (Math.abs(somme - 1) > 0.01) throw new IllegalArgumentException("somme ≠ 1");
        return h;
    }

    // ---------- Propagation radio (R3.06, R3.07) ----------

    /** Perte en espace libre (FSPL) : A = 20·log(4πd/λ), en dB. */
    public static double fspl(double frequenceHz, double distanceM) {
        if (distanceM <= 0) throw new IllegalArgumentException("d ≤ 0");
        return 20 * Math.log10(4 * Math.PI * distanceM / longueurOnde(frequenceHz, 1));
    }

    /** Distance pour une perte donnée (FSPL inversée) : d = λ/(4π) · 10^(A/20). Sert à la portée max. */
    public static double distancePourPerte(double frequenceHz, double perteDb) {
        return longueurOnde(frequenceHz, 1) / (4 * Math.PI) * Math.pow(10, perteDb / 20);
    }

    /** PIRE = puissance émise + gain d'antenne − pertes câble (dBm, dBi, dB). */
    public static double pire(double puissanceDbm, double gainDbi, double pertesCableDb) {
        return puissanceDbm + gainDbi - pertesCableDb;
    }

    /** Rayon de la 1re zone de Fresnel au point d1/d2 : r = √(λ·d1·d2 / (d1 + d2)). */
    public static double rayonFresnel(double frequenceHz, double d1M, double d2M) {
        if (d1M <= 0 || d2M <= 0) throw new IllegalArgumentException("d1 ou d2 ≤ 0");
        return Math.sqrt(longueurOnde(frequenceHz, 1) * d1M * d2M / (d1M + d2M));
    }

    /** Gain d'une parabole : G = 10·log(η·(πD/λ)²), en dBi. η = rendement (≈ 0,55). */
    public static double gainParabole(double diametreM, double frequenceHz, double rendement) {
        if (diametreM <= 0 || rendement <= 0 || rendement > 1) throw new IllegalArgumentException("D ≤ 0 ou η hors de ]0 ; 1]");
        double x = Math.PI * diametreM / longueurOnde(frequenceHz, 1);
        return 10 * Math.log10(rendement * x * x);
    }

    /** Ouverture à −3 dB d'une parabole : θ ≈ 70·λ/D, en degrés (approximation). */
    public static double ouvertureParabole(double diametreM, double frequenceHz) {
        if (diametreM <= 0) throw new IllegalArgumentException("D ≤ 0");
        return 70 * longueurOnde(frequenceHz, 1) / diametreM;
    }

    // ---------- Fibre optique (R3.07) ----------

    /** Perte d'un splitter 1:N : 10·log(N) (partage de la puissance) + pertes en excès. */
    public static double perteSplitter(int sorties, double excesDb) {
        if (sorties < 1) throw new IllegalArgumentException("N < 1");
        return 10 * Math.log10(sorties) + excesDb;
    }

    // ---------- Bases (binaire, hexadécimal) ----------

    /** Texte en base 2, 10 ou 16 → nombre (espaces et préfixes 0b / 0x acceptés). Nombre positif, 63 bits max. */
    public static long lireBase(String texte, int base) {
        String t = texte.replaceAll("[\\s_]", "").toLowerCase();
        if (base == 16 && t.startsWith("0x")) t = t.substring(2);
        if (base == 2 && t.startsWith("0b")) t = t.substring(2);
        if (t.isEmpty() || t.startsWith("-") || t.startsWith("+")) throw new IllegalArgumentException("vide ou signe");
        return Long.parseLong(t, base);   // NumberFormatException (= IllegalArgumentException) si chiffre faux ou trop grand
    }

    /** Binaire groupé par 8 bits : 1010 0000 0001 → "00001010 00000001". */
    public static String binaireGroupe(long v) {
        String b = Long.toBinaryString(v);
        while (b.length() % 8 != 0) b = "0" + b;
        StringBuilder t = new StringBuilder();
        for (int i = 0; i < b.length(); i += 8) {
            if (i > 0) t.append(' ');
            t.append(b, i, i + 8);
        }
        return t.toString();
    }

    /** Nombre de bits utiles (au moins 1). */
    public static int bits(long v) {
        return Math.max(1, 64 - Long.numberOfLeadingZeros(v));
    }

    private static double log2(double x) {
        return Math.log(x) / Math.log(2);
    }
}
