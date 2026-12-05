package io.github.zeid_ibraheem.networktoolbox.storage;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Saved results, newest first, kept in SharedPreferences as one JSON list.
 * Survives closing the app and restarting the phone.
 */
public final class History {

    /** Oldest results are dropped past this count. */
    public static final int MAX_ENTRIES = 500;

    private static final String FILE = "history";
    private static final String KEY = "entries";

    private final SharedPreferences prefs;

    public History(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public List<HistoryEntry> all() {
        String raw = prefs.getString(KEY, "[]");
        List<HistoryEntry> entries = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                HistoryEntry entry = fromJson(array.optJSONObject(i));
                if (entry != null) entries.add(entry);
            }
        } catch (JSONException e) {
            // Unreadable list: start again rather than crash.
            return Collections.emptyList();
        }
        return entries;
    }

    public HistoryEntry find(String id) {
        if (id == null) return null;
        for (HistoryEntry entry : all()) {
            if (entry.id.equals(id)) return entry;
        }
        return null;
    }

    public void add(HistoryEntry entry) {
        List<HistoryEntry> entries = new ArrayList<>(all());
        entries.add(0, entry);
        while (entries.size() > MAX_ENTRIES) entries.remove(entries.size() - 1);
        save(entries);
    }

    public void delete(String id) {
        List<HistoryEntry> entries = new ArrayList<>(all());
        Iterator<HistoryEntry> it = entries.iterator();
        while (it.hasNext()) {
            if (it.next().id.equals(id)) it.remove();
        }
        save(entries);
    }

    public void clear() {
        prefs.edit().remove(KEY).apply();
    }

    private void save(List<HistoryEntry> entries) {
        JSONArray array = new JSONArray();
        for (HistoryEntry entry : entries) {
            try {
                array.put(toJson(entry));
            } catch (JSONException e) {
                // Skip an entry that cannot be written instead of losing the whole list.
            }
        }
        prefs.edit().putString(KEY, array.toString()).apply();
    }

    private static JSONObject toJson(HistoryEntry entry) throws JSONException {
        JSONObject details = new JSONObject();
        JSONArray order = new JSONArray();
        for (Map.Entry<String, String> row : entry.details.entrySet()) {
            details.put(row.getKey(), row.getValue());
            order.put(row.getKey());
        }
        return new JSONObject()
                .put("id", entry.id)
                .put("tool", entry.tool)
                .put("time", entry.timeMillis)
                .put("input", entry.input)
                .put("summary", entry.summary)
                .put("details", details)
                .put("order", order);
    }

    private static HistoryEntry fromJson(JSONObject json) {
        if (json == null) return null;
        String id = json.optString("id", "");
        String tool = json.optString("tool", "");
        if (id.isEmpty() || tool.isEmpty()) return null;

        Map<String, String> details = new LinkedHashMap<>();
        JSONObject values = json.optJSONObject("details");
        JSONArray order = json.optJSONArray("order");
        if (values != null && order != null) {
            for (int i = 0; i < order.length(); i++) {
                String label = order.optString(i, "");
                if (values.has(label)) details.put(label, values.optString(label, ""));
            }
        }
        return new HistoryEntry(id, tool, json.optLong("time", 0L),
                json.optString("input", ""), json.optString("summary", ""), details);
    }
}
