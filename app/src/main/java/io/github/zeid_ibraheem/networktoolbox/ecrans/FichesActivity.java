package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import io.github.zeid_ibraheem.networktoolbox.R;

/** Fiches de révision hors ligne : un bouton par fiche, qui ouvre FicheActivity avec son nom (cours p. 39). */
public class FichesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fiches);
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran

        ouvrir(R.id.fiche_ports, FicheActivity.PORTS);
        ouvrir(R.id.fiche_masques, FicheActivity.MASQUES);
        ouvrir(R.id.fiche_osi, FicheActivity.OSI);
        ouvrir(R.id.fiche_http, FicheActivity.HTTP);
        ouvrir(R.id.fiche_bandes, FicheActivity.BANDES);
        ouvrir(R.id.fiche_wifi, FicheActivity.WIFI);
    }

    /** Clic → Intent explicite + le nom de la fiche en extra. */
    private void ouvrir(int idBouton, String fiche) {
        findViewById(idBouton).setOnClickListener(v -> {
            Intent intent = new Intent(this, FicheActivity.class);
            intent.putExtra(FicheActivity.EXTRA_FICHE, fiche);
            startActivity(intent);
        });
    }
}
