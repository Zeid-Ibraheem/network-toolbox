package io.github.zeid_ibraheem.networktoolbox.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Map;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.storage.History;
import io.github.zeid_ibraheem.networktoolbox.storage.HistoryEntry;

/**
 * One saved result in full, shared by every tool.
 * Receives only the result's id, then reads it from the history.
 */
public class ResultActivity extends AppCompatActivity {

    public static final String EXTRA_ENTRY_ID = "io.github.zeid_ibraheem.networktoolbox.ENTRY_ID";

    private HistoryEntry entry;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        entry = new History(this).find(getIntent().getStringExtra(EXTRA_ENTRY_ID));
        if (entry == null) {
            Toast.makeText(this, R.string.result_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String date = dateText();
        ((TextView) findViewById(R.id.result_title)).setText(getString(ToolNames.of(entry.tool)));
        ((TextView) findViewById(R.id.result_date)).setText(date);

        StringBuilder body = new StringBuilder();
        body.append(getString(R.string.label_input)).append(": ").append(entry.input).append("\n\n");
        for (Map.Entry<String, String> row : entry.details.entrySet()) {
            body.append(row.getKey()).append(": ").append(row.getValue()).append('\n');
        }
        ((TextView) findViewById(R.id.result_body)).setText(body.toString().trim());

        findViewById(R.id.result_share).setOnClickListener(v -> share(date));
        findViewById(R.id.result_delete).setOnClickListener(v -> confirmDelete());
    }

    private String dateText() {
        return DateUtils.formatDateTime(this, entry.timeMillis,
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_SHOW_YEAR);
    }

    private void share(String date) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, entry.toPlainText(getString(ToolNames.of(entry.tool)), date));
        startActivity(Intent.createChooser(send, getString(R.string.share)));
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.delete_confirm)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    new History(this).delete(entry.id);
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
