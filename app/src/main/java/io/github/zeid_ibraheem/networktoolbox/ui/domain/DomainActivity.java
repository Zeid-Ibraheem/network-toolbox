package io.github.zeid_ibraheem.networktoolbox.ui.domain;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import io.github.zeid_ibraheem.networktoolbox.R;

/** Domain audit. Placeholder until the tool is built (see docs/roadmap.md). */
public class DomainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_placeholder);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }
}
