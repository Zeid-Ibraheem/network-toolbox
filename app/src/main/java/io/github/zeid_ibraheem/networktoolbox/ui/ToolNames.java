package io.github.zeid_ibraheem.networktoolbox.ui;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.storage.HistoryEntry;

/** Tool id stored in the history → its name on screen. */
public final class ToolNames {

    private ToolNames() {
    }

    public static int of(String tool) {
        switch (tool) {
            case HistoryEntry.TOOL_IP:
                return R.string.tool_ip;
            case HistoryEntry.TOOL_DOMAIN:
                return R.string.tool_domain;
            case HistoryEntry.TOOL_CELLS:
                return R.string.tool_cells;
            default:
                return R.string.result;
        }
    }
}
