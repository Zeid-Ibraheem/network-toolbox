package io.github.zeid_ibraheem.networktoolbox.outils.site;

import java.util.Locale;
import java.util.Map;

/**
 * Sécurité d'un site d'après ses en-têtes HTTP (Java pur, testé sur PC).
 * 6 points, chacun vaut 1 dans la note :
 * HSTS, CSP, X-Content-Type-Options, protection contre l'intégration (X-Frame-Options ou frame-ancestors),
 * Referrer-Policy, Permissions-Policy.
 */
public final class EnTetes {

    /** HSTS correct : au moins 180 jours (valeur courante recommandée). */
    public static final long HSTS_MIN = 15552000L;

    private EnTetes() {
    }

    /** Valeur d'un en-tête sans tenir compte des majuscules (HTTP les ignore), ou null. */
    public static String valeur(Map<String, String> entetes, String nom) {
        for (Map.Entry<String, String> e : entetes.entrySet()) {
            if (e.getKey() != null && e.getKey().equalsIgnoreCase(nom)) return e.getValue();
        }
        return null;
    }

    /** max-age de HSTS en secondes, -1 si absent ou illisible. */
    public static long maxAgeHsts(String hsts) {
        if (hsts == null) return -1;
        for (String morceau : hsts.split(";")) {
            String m = morceau.trim().toLowerCase(Locale.ROOT);
            if (m.startsWith("max-age=")) {
                try {
                    return Long.parseLong(m.substring(8).replace("\"", "").trim());
                } catch (NumberFormatException e) {
                    return -1;
                }
            }
        }
        return -1;
    }

    public static boolean hstsBon(String hsts) {
        return maxAgeHsts(hsts) >= HSTS_MIN;
    }

    public static boolean nosniff(String valeur) {
        return valeur != null && valeur.trim().equalsIgnoreCase("nosniff");
    }

    /** Intégration dans une autre page bloquée : X-Frame-Options DENY/SAMEORIGIN, ou CSP frame-ancestors. */
    public static boolean antiIntegration(String xFrame, String csp) {
        if (xFrame != null) {
            String x = xFrame.trim().toUpperCase(Locale.ROOT);
            if (x.equals("DENY") || x.equals("SAMEORIGIN")) return true;
        }
        return csp != null && csp.toLowerCase(Locale.ROOT).contains("frame-ancestors");
    }

    /** Le serveur donne-t-il sa version (ex. "Apache/2.4.41") ? Ça aide un attaquant à choisir sa faille. */
    public static boolean versionVisible(String serveur) {
        return serveur != null && serveur.matches(".*/\\d.*");
    }
}
