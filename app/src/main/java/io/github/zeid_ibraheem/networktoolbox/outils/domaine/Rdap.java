package io.github.zeid_ibraheem.networktoolbox.outils.domaine;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.TimeZone;

/**
 * RDAP : le « whois » moderne, en HTTPS et en JSON (RFC 9083).
 * rdap.org renvoie vers le bon registre (.fr → AFNIC, .com → Verisign…).
 * On garde : registraire, date de création, date d'expiration.
 */
public final class Rdap {

    /** Ce qu'on retient du domaine. Dates en ms, -1 si absentes. */
    public static final class Infos {
        public String registraire = "";
        public long creation = -1;
        public long expiration = -1;
    }

    private Rdap() {
    }

    public static String url(String domaine) {
        return "https://rdap.org/domain/" + domaine;
    }

    /** JSON RDAP → infos (JSONException si ce n'est pas du RDAP). */
    public static Infos lire(String json) throws JSONException {
        JSONObject o = new JSONObject(json);
        if (!"domain".equals(o.optString("objectClassName"))) throw new JSONException("pas un domaine RDAP");
        Infos i = new Infos();

        // events : [{"eventAction": "registration", "eventDate": "2001-05-21T00:00:00Z"}, ...]
        JSONArray evenements = o.optJSONArray("events");
        if (evenements != null) {
            for (int k = 0; k < evenements.length(); k++) {
                JSONObject e = evenements.getJSONObject(k);
                long date = date(e.optString("eventDate"));
                switch (e.optString("eventAction")) {
                    case "registration":
                        i.creation = date;
                        break;
                    case "expiration":
                        i.expiration = date;
                        break;
                    default:
                        break;
                }
            }
        }

        // entities : celle qui a le rôle "registrar" ; son nom est dans la vCard (["fn", {}, "text", "Nom"])
        JSONArray entites = o.optJSONArray("entities");
        if (entites != null) {
            for (int k = 0; k < entites.length(); k++) {
                JSONObject e = entites.getJSONObject(k);
                JSONArray roles = e.optJSONArray("roles");
                if (roles == null || !roles.toString().contains("\"registrar\"")) continue;
                i.registraire = nomVcard(e.optJSONArray("vcardArray"));
                if (i.registraire.isEmpty()) i.registraire = e.optString("handle");
                break;
            }
        }
        return i;
    }

    private static String nomVcard(JSONArray vcard) {
        if (vcard == null || vcard.length() < 2) return "";
        JSONArray champs = vcard.optJSONArray(1);
        if (champs == null) return "";
        for (int k = 0; k < champs.length(); k++) {
            JSONArray c = champs.optJSONArray(k);
            if (c != null && c.length() >= 4 && "fn".equals(c.optString(0))) return c.optString(3);
        }
        return "";
    }

    /** "2001-05-21T00:00:00Z" (ou avec fractions de seconde) → ms, -1 si illisible. */
    static long date(String texte) {
        if (texte == null || texte.length() < 10) return -1;
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            return f.parse(texte.substring(0, 10)).getTime();
        } catch (ParseException e) {
            return -1;
        }
    }
}
