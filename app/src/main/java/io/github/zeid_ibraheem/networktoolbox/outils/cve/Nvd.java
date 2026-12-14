package io.github.zeid_ibraheem.networktoolbox.outils.cve;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * NVD (base des failles du NIST) : failles connues pour un mot-clé (ex. "Cisco IOS XE").
 * La NVD rend les failles de la plus ancienne à la plus récente : on demande d'abord
 * le total, puis seulement les dernières.
 */
public final class Nvd {

    /** Nombre de failles affichées. */
    public static final int NOMBRE = 20;

    /** Une faille. */
    public static final class Faille {
        public String id = "";            // ex. CVE-2023-20198
        public String date = "";          // AAAA-MM-JJ
        public double score = -1;         // note CVSS de 0 à 10, -1 si inconnue
        public String description = "";
    }

    private Nvd() {
    }

    /** Adresse de la requête. debut = position de la 1re faille voulue. */
    public static String url(String motCle, int debut, int combien) {
        try {
            return "https://services.nvd.nist.gov/rest/json/cves/2.0?keywordSearch="
                    + URLEncoder.encode(motCle, "UTF-8").replace("+", "%20")
                    + "&startIndex=" + debut + "&resultsPerPage=" + combien;
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Pour avoir les NOMBRE dernières : commencer à total − NOMBRE (jamais en dessous de 0). */
    public static int debutDesDernieres(int total) {
        return Math.max(0, total - NOMBRE);
    }

    public static int lireTotal(String json) throws JSONException {
        return new JSONObject(json).getInt("totalResults");
    }

    public static List<Faille> lireFailles(String json) throws JSONException {
        List<Faille> failles = new ArrayList<>();
        JSONArray liste = new JSONObject(json).getJSONArray("vulnerabilities");
        for (int i = 0; i < liste.length(); i++) {
            JSONObject cve = liste.getJSONObject(i).getJSONObject("cve");
            Faille f = new Faille();
            f.id = cve.getString("id");
            String date = cve.optString("published", "");
            f.date = date.length() >= 10 ? date.substring(0, 10) : date;
            f.description = descriptionAnglaise(cve.optJSONArray("descriptions"));
            f.score = score(cve.optJSONObject("metrics"));
            failles.add(0, f);   // en tête : la plus récente en premier
        }
        return failles;
    }

    private static String descriptionAnglaise(JSONArray descriptions) throws JSONException {
        if (descriptions == null) return "";
        for (int i = 0; i < descriptions.length(); i++) {
            JSONObject d = descriptions.getJSONObject(i);
            if ("en".equals(d.optString("lang"))) return d.optString("value", "");
        }
        return "";
    }

    /** Note CVSS : version 3.1, sinon 3.0, sinon 2 (vieilles failles). */
    private static double score(JSONObject metrics) throws JSONException {
        if (metrics == null) return -1;
        for (String version : new String[]{"cvssMetricV31", "cvssMetricV30", "cvssMetricV2"}) {
            JSONArray liste = metrics.optJSONArray(version);
            if (liste != null && liste.length() > 0) {
                return liste.getJSONObject(0).getJSONObject("cvssData").getDouble("baseScore");
            }
        }
        return -1;
    }

    /** Gravité selon la note CVSS 3 : 0 aucune, < 4 faible, < 7 moyenne, < 9 haute, sinon critique. */
    public enum Gravite { INCONNUE, AUCUNE, FAIBLE, MOYENNE, HAUTE, CRITIQUE }

    public static Gravite gravite(double score) {
        if (score < 0) return Gravite.INCONNUE;
        if (score == 0) return Gravite.AUCUNE;
        if (score < 4) return Gravite.FAIBLE;
        if (score < 7) return Gravite.MOYENNE;
        if (score < 9) return Gravite.HAUTE;
        return Gravite.CRITIQUE;
    }
}
