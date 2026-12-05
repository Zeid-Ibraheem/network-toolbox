package io.github.zeid_ibraheem.networktoolbox.storage;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** One saved result, from any tool. */
public final class HistoryEntry {

    public static final String TOOL_IP = "ip";
    public static final String TOOL_DOMAIN = "domain";
    public static final String TOOL_CELLS = "cells";

    public final String id;
    public final String tool;
    public final long timeMillis;
    public final String input;
    public final String summary;
    /** Label → value, in display order. Labels are stored in the language used when saving. */
    public final Map<String, String> details;

    public HistoryEntry(String id, String tool, long timeMillis, String input, String summary,
                        Map<String, String> details) {
        this.id = id;
        this.tool = tool;
        this.timeMillis = timeMillis;
        this.input = input;
        this.summary = summary;
        this.details = Collections.unmodifiableMap(new LinkedHashMap<>(details));
    }

    /** A new entry with a fresh id, dated now. */
    public static HistoryEntry create(String tool, String input, String summary, Map<String, String> details) {
        return new HistoryEntry(UUID.randomUUID().toString(), tool, System.currentTimeMillis(), input, summary, details);
    }

    /** The whole entry as plain text, for sharing. */
    public String toPlainText(String toolName, String dateText) {
        StringBuilder text = new StringBuilder();
        text.append(toolName).append(" · ").append(dateText).append('\n');
        text.append(input).append('\n');
        for (Map.Entry<String, String> row : details.entrySet()) {
            text.append(row.getKey()).append(": ").append(row.getValue()).append('\n');
        }
        return text.toString().trim();
    }
}
