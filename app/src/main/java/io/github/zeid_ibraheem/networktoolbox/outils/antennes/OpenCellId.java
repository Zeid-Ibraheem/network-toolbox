package io.github.zeid_ibraheem.networktoolbox.outils.antennes;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * OpenCelliD : position estimée d'une antenne à partir de ses identifiants.
 * Clé gratuite, tapée dans les réglages (jamais dans le code).
 */
public final class OpenCellId {

    /** Position estimée d'une antenne. */
    public static final class Position {
        public double latitude;
        public double longitude;
        public int portee;      // portée estimée, en mètres
        public int mesures;     // nombre de mesures derrière l'estimation
    }

    private OpenCellId() {
    }

    /** radio : "LTE" (4G) ou "NR" (5G). lac = TAC en 4G/5G, cellid = identifiant de la cellule. */
    public static String url(String cle, int mcc, int mnc, long lac, long cellid, String radio) {
        return "https://opencellid.org/cell/get?key=" + cle + "&mcc=" + mcc + "&mnc=" + mnc
                + "&lac=" + lac + "&cellid=" + cellid + "&radio=" + radio + "&format=json";
    }

    /** {"lat":..,"lon":..,"range":..,"samples":..} → Position, ou null si l'antenne n'est pas connue. */
    public static Position lire(String json) throws JSONException {
        JSONObject o = new JSONObject(json);
        if (o.has("error")) return null;   // ex. antenne absente de la base
        Position p = new Position();
        p.latitude = o.getDouble("lat");
        p.longitude = o.getDouble("lon");
        p.portee = o.optInt("range", 0);
        p.mesures = o.optInt("samples", 0);
        if (p.latitude < -90 || p.latitude > 90 || p.longitude < -180 || p.longitude > 180) {
            throw new JSONException("position impossible");
        }
        return p;
    }
}
