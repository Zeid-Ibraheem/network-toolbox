package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import io.github.zeid_ibraheem.networktoolbox.R;

/** Antennes mobiles. Écran vide pour l'instant (voir docs/planning.md). */
public class AntennesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bientot);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);   // flèche retour
    }
}
