package io.github.zeid_ibraheem.networktoolbox.stockage;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Historique des résultats, du plus récent au plus ancien.
 * SharedPreferences + liste en JSON, comme dans le cours (p. 47-48).
 * Gardé après fermeture de l'appli et redémarrage du téléphone.
 */
public final class Historique {

    private static final String PREFS = "historique";   // nom du fichier
    private static final String CLE = "resultats";      // clé de la donnée
    /** Au-delà, les plus anciens sont retirés. */
    public static final int MAX = 500;

    private final SharedPreferences prefs;

    public Historique(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public List<Resultat> tout() {
        List<Resultat> liste = new ArrayList<>();
        try {
            JSONArray tableau = new JSONArray(prefs.getString(CLE, "[]"));   // "[]" si rien encore
            for (int i = 0; i < tableau.length(); i++) {
                liste.add(depuisJson(tableau.getJSONObject(i)));
            }
        } catch (JSONException e) {
            // fichier abîmé : on repart de zéro plutôt que de planter
            return new ArrayList<>();
        }
        return liste;
    }

    public Resultat trouver(String id) {
        for (Resultat r : tout()) {
            if (r.id.equals(id)) return r;
        }
        return null;
    }

    public void ajouter(Resultat r) {
        List<Resultat> liste = tout();
        liste.add(0, r);                                  // en tête : le plus récent
        while (liste.size() > MAX) liste.remove(liste.size() - 1);
        enregistrer(liste);
    }

    public void supprimer(String id) {
        List<Resultat> liste = tout();
        for (int i = liste.size() - 1; i >= 0; i--) {
            if (liste.get(i).id.equals(id)) liste.remove(i);
        }
        enregistrer(liste);
    }

    public void vider() {
        prefs.edit().remove(CLE).apply();
    }

    /** Écrit toute la liste à chaque modification (cours p. 48). */
    private void enregistrer(List<Resultat> liste) {
        JSONArray tableau = new JSONArray();
        try {
            for (Resultat r : liste) tableau.put(versJson(r));
        } catch (JSONException e) {
            return;   // ne devrait pas arriver : on garde l'ancienne liste
        }
        prefs.edit().putString(CLE, tableau.toString()).apply();   // edit() puis apply()
    }

    private static JSONObject versJson(Resultat r) throws JSONException {
        // lignes : tableau de {nom, valeur} pour garder l'ordre
        JSONArray lignes = new JSONArray();
        for (Map.Entry<String, String> l : r.lignes.entrySet()) {
            lignes.put(new JSONObject().put("nom", l.getKey()).put("valeur", l.getValue()));
        }
        return new JSONObject()
                .put("id", r.id)
                .put("outil", r.outil)
                .put("date", r.date)
                .put("saisie", r.saisie)
                .put("resume", r.resume)
                .put("lignes", lignes);
    }

    private static Resultat depuisJson(JSONObject o) throws JSONException {
        Map<String, String> lignes = new LinkedHashMap<>();
        JSONArray tableau = o.getJSONArray("lignes");
        for (int i = 0; i < tableau.length(); i++) {
            JSONObject l = tableau.getJSONObject(i);
            lignes.put(l.getString("nom"), l.getString("valeur"));
        }
        return new Resultat(o.getString("id"), o.getString("outil"), o.getLong("date"),
                o.getString("saisie"), o.getString("resume"), lignes);
    }
}
