package io.github.zeid_ibraheem.networktoolbox.storage;

import android.content.Context;
import android.content.SharedPreferences;

/** App settings. API keys stay on the phone, in the app's private storage. */
public final class Settings {

    private static final String FILE = "settings";
    private static final String KEY_OPENCELLID = "opencellid_key";

    private final SharedPreferences prefs;

    public Settings(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public String openCellIdKey() {
        return prefs.getString(KEY_OPENCELLID, "");
    }

    public void setOpenCellIdKey(String key) {
        prefs.edit().putString(KEY_OPENCELLID, key == null ? "" : key.trim()).apply();
    }
}
