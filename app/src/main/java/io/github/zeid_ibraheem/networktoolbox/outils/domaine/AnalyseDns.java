package io.github.zeid_ibraheem.networktoolbox.outils.domaine;

/**
 * Règles de l'audit de domaine, en Java pur (testées dans AnalyseDnsTest).
 * Rien ici ne parle au réseau : on reçoit des textes, on rend un verdict.
 */
public final class AnalyseDns {

    /** Verdict d'une vérification : bon, à vérifier, problème. */
    public enum Etat { BON, ATTENTION, PROBLEME }

    private AnalyseDns() {
    }

    /**
     * Nettoie la saisie : "https://Exemple.fr/page" → "exemple.fr".
     * Renvoie null si ce n'est pas un nom de domaine.
     */
    public static String nettoyerNom(String saisie) {
        if (saisie == null) return null;
        String nom = saisie.trim().toLowerCase();
        nom = nom.replaceFirst("^[a-z]+://", "");   // enlève http:// ou https://
        int fin = nom.indexOf('/');
        if (fin >= 0) nom = nom.substring(0, fin);    // enlève le chemin
        if (nom.endsWith(".")) nom = nom.substring(0, nom.length() - 1);
        // lettres, chiffres, tirets, au moins un point, extension de 2 lettres ou plus
        if (!nom.matches("([a-z0-9]([a-z0-9-]*[a-z0-9])?\\.)+[a-z]{2,}")) return null;
        if (nom.length() > 253) return null;
        return nom;
    }

    /** Un enregistrement TXT arrive entre guillemets, parfois en morceaux : "abc" "def" → abcdef. */
    public static String texteTxt(String brut) {
        return brut.replace("\" \"", "").replace("\"", "").trim();
    }

    /** SPF : un TXT qui commence par v=spf1. */
    public static boolean estSpf(String txt) {
        return txt.toLowerCase().startsWith("v=spf1");
    }

    /** DMARC : un TXT qui commence par v=DMARC1. */
    public static boolean estDmarc(String txt) {
        return txt.toLowerCase().startsWith("v=dmarc1");
    }

    /** Règle p= d'un DMARC : none, quarantine ou reject (null si absente). */
    public static String politiqueDmarc(String txt) {
        for (String morceau : txt.split(";")) {
            String m = morceau.trim().toLowerCase();
            if (m.startsWith("p=")) return m.substring(2).trim();
        }
        return null;
    }

    /** reject ou quarantine = bon, none = à vérifier (les faux mails passent quand même), rien = problème. */
    public static Etat etatDmarc(String politique) {
        if (politique == null) return Etat.PROBLEME;
        if (politique.equals("reject") || politique.equals("quarantine")) return Etat.BON;
        return Etat.ATTENTION;
    }

    /** Certificat : plus de 30 jours = bon, 0 à 30 = à vérifier, expiré = problème. */
    public static Etat etatCertificat(long joursRestants) {
        if (joursRestants < 0) return Etat.PROBLEME;
        if (joursRestants <= 30) return Etat.ATTENTION;
        return Etat.BON;
    }

    /** Jours entre maintenant et la fin de validité (négatif si expiré). */
    public static long joursRestants(long finMillis, long maintenantMillis) {
        return Math.floorDiv(finMillis - maintenantMillis, 24L * 3600 * 1000);
    }

    /** Symbole affiché devant chaque ligne. */
    public static String symbole(Etat e) {
        switch (e) {
            case BON:
                return "✓";
            case ATTENTION:
                return "!";
            default:
                return "✗";
        }
    }
}
