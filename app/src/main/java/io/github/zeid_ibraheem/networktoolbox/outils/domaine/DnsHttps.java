package io.github.zeid_ibraheem.networktoolbox.outils.domaine;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * DNS over HTTPS de Google : une question DNS = une requête HTTPS, réponse en JSON.
 * Lecture du JSON avec org.json (cours p. 46).
 */
public final class DnsHttps {

    // numéros des types d'enregistrement DNS
    public static final int A = 1;
    public static final int AAAA = 28;
    public static final int MX = 15;
    public static final int TXT = 16;

    /** Réponse utile : est-ce signé (DNSSEC) + les données du bon type. */
    public static final class Reponse {
        public boolean existe;                           // Status 0 = le nom existe
        public boolean signee;                           // champ "AD"
        public final List<String> donnees = new ArrayList<>();
    }

    private DnsHttps() {
    }

    /** Adresse de la requête, ex. https://dns.google/resolve?name=exemple.fr&type=16 */
    public static String url(String nom, int type) {
        try {
            return "https://dns.google/resolve?name=" + URLEncoder.encode(nom, "UTF-8") + "&type=" + type;
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);   // UTF-8 existe toujours
        }
    }

    /** {"Status":0,"AD":true,"Answer":[{"type":16,"data":"..."}]} → Reponse. */
    public static Reponse lire(String json, int type) throws JSONException {
        JSONObject o = new JSONObject(json);
        int status = o.getInt("Status");   // 0 = trouvé, 3 = le nom n'existe pas
        if (status != 0 && status != 3) throw new JSONException("Status " + status);
        Reponse r = new Reponse();
        r.existe = status == 0;
        r.signee = o.optBoolean("AD", false);
        JSONArray reponses = o.optJSONArray("Answer");   // absent s'il n'y a rien
        if (reponses != null) {
            for (int i = 0; i < reponses.length(); i++) {
                JSONObject ligne = reponses.getJSONObject(i);
                if (ligne.optInt("type") == type) r.donnees.add(ligne.optString("data", ""));
            }
        }
        return r;
    }
}
