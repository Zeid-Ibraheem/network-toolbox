package io.github.zeid_ibraheem.networktoolbox.ui.cells;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import io.github.zeid_ibraheem.networktoolbox.R;

/** Mobile cells. Placeholder until the tool is built (see docs/roadmap.md). */
public class CellsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_placeholder);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }
}
