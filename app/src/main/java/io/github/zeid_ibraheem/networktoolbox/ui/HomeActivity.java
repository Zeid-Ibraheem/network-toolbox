package io.github.zeid_ibraheem.networktoolbox.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.ui.cells.CellsActivity;
import io.github.zeid_ibraheem.networktoolbox.ui.domain.DomainActivity;
import io.github.zeid_ibraheem.networktoolbox.ui.ip.IpActivity;

/** List of tools, plus history and settings. */
public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        open(R.id.home_ip, IpActivity.class);
        open(R.id.home_domain, DomainActivity.class);
        open(R.id.home_cells, CellsActivity.class);
        open(R.id.home_history, HistoryActivity.class);
        open(R.id.home_settings, SettingsActivity.class);
    }

    private void open(int buttonId, Class<?> screen) {
        findViewById(buttonId).setOnClickListener(v -> startActivity(new Intent(this, screen)));
    }
}
