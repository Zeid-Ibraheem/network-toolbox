package io.github.zeid_ibraheem.networktoolbox.outils.ip;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Lecture des réponses de RIPEstat (registre européen des adresses IP).
 * Lecture du JSON avec org.json, comme dans le cours (p. 46).
 * Le téléchargement lui-même est fait par Reseau.telecharger.
 */
public final class RipeStat {

    /** Adresse publique du téléphone. */
    public static final String URL_MON_IP = "https://stat.ripe.net/data/whats-my-ip/data.json";
    /** Qui annonce une adresse sur Internet (ajouter l'adresse au bout). */
    public static final String URL_PROPRIETAIRE = "https://stat.ripe.net/data/prefix-overview/data.json?resource=";

    /** Ce que RIPEstat dit d'une adresse. Un champ peut être vide. */
    public static final class Proprietaire {
        public boolean annoncee;
        public String bloc = "";          // ex. 193.48.0.0/14
        public String numeroAs = "";      // ex. 2200
        public String detenteur = "";     // ex. FR-RENATER - Renater
        public String attribution = "";   // allocation du registre
    }

    private RipeStat() {
    }

    /** {"status":"ok","data":{"ip":"..."}} → l'adresse. */
    public static String lireMonIp(String json) throws JSONException {
        JSONObject data = donnees(json);
        String ip = data.getString("ip").trim();
        // garde-fou : chiffres, lettres a-f, ":" et "." seulement (IPv4 ou IPv6)
        if (ip.isEmpty() || ip.length() > 45 || !ip.matches("[0-9A-Fa-f:.]+")) {
            throw new JSONException("ip inattendue");
        }
        return ip;
    }

    public static Proprietaire lireProprietaire(String json) throws JSONException {
        JSONObject data = donnees(json);
        Proprietaire p = new Proprietaire();
        p.annoncee = data.optBoolean("announced", false);
        p.bloc = propre(data.optString("resource", ""));

        JSONArray asns = data.optJSONArray("asns");
        if (asns != null && asns.length() > 0) {
            JSONObject premier = asns.getJSONObject(0);
            p.numeroAs = propre(premier.optString("asn", ""));
            p.detenteur = propre(premier.optString("holder", ""));
        }
        JSONObject bloc = data.optJSONObject("block");
        if (bloc != null) p.attribution = propre(bloc.optString("desc", ""));
        return p;
    }

    /** Vérifie "status":"ok" et renvoie l'objet "data". */
    private static JSONObject donnees(String json) throws JSONException {
        JSONObject objet = new JSONObject(json);
        if (!"ok".equals(objet.optString("status"))) throw new JSONException("status pas ok");
        return objet.getJSONObject("data");
    }

    /** Texte reçu : sans caractères de contrôle, 120 caractères max. */
    private static String propre(String texte) {
        String t = texte.replaceAll("\\p{Cntrl}", " ").trim();
        return t.length() > 120 ? t.substring(0, 120) : t;
    }
}
