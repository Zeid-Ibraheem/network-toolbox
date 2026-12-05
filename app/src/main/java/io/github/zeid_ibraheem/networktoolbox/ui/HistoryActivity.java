package io.github.zeid_ibraheem.networktoolbox.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.storage.History;
import io.github.zeid_ibraheem.networktoolbox.storage.HistoryEntry;

/** Every saved result, newest first. Tap to open, long press to delete. */
public class HistoryActivity extends AppCompatActivity {

    private History history;
    private ListView list;
    private final List<HistoryEntry> entries = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        history = new History(this);
        list = findViewById(R.id.history_list);
        list.setEmptyView(findViewById(R.id.history_empty));
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        list.setAdapter(adapter);

        list.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, ResultActivity.class);
            intent.putExtra(ResultActivity.EXTRA_ENTRY_ID, entries.get(position).id);
            startActivity(intent);
        });
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmDelete(entries.get(position));
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        entries.clear();
        entries.addAll(history.all());
        List<String> lines = new ArrayList<>();
        for (HistoryEntry entry : entries) {
            String when = DateUtils.getRelativeTimeSpanString(entry.timeMillis).toString();
            lines.add(getString(ToolNames.of(entry.tool)) + " · " + entry.summary + "\n" + when);
        }
        adapter.clear();
        adapter.addAll(lines);
        adapter.notifyDataSetChanged();
    }

    private void confirmDelete(HistoryEntry entry) {
        new AlertDialog.Builder(this)
                .setMessage(R.string.delete_confirm)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    history.delete(entry.id);
                    reload();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
