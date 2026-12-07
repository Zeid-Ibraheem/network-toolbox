package io.github.zeid_ibraheem.networktoolbox.stockage;

import android.content.Context;
import android.content.SharedPreferences;

/** Réglages de l'appli. Les clés d'API restent sur le téléphone, jamais dans le code. */
public final class Reglages {

    private static final String PREFS = "reglages";
    private static final String CLE_OPENCELLID = "cle_opencellid";

    private final SharedPreferences prefs;

    public Reglages(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public String cleOpenCellId() {
        return prefs.getString(CLE_OPENCELLID, "");
    }

    public void changerCleOpenCellId(String cle) {
        prefs.edit().putString(CLE_OPENCELLID, cle == null ? "" : cle.trim()).apply();
    }
}
