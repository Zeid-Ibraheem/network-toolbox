package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.ecrans.calculs.CalculsActivity;

/** Écran d'accueil : un bouton par outil + calculs + historique + réglages. */
public class AccueilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);

        ouvrir(R.id.bouton_ip, CalculIpActivity.class);
        ouvrir(R.id.bouton_domaine, DomaineActivity.class);
        ouvrir(R.id.bouton_antennes, AntennesActivity.class);
        ouvrir(R.id.bouton_failles, FaillesActivity.class);
        ouvrir(R.id.bouton_vitesse, VitesseActivity.class);
        ouvrir(R.id.bouton_calculs, CalculsActivity.class);
        ouvrir(R.id.bouton_historique, HistoriqueActivity.class);
        ouvrir(R.id.bouton_reglages, ReglagesActivity.class);
    }

    /** Clic → Intent explicite vers l'activité (cours p. 30 et p. 36). */
    private void ouvrir(int idBouton, Class<?> activite) {
        findViewById(idBouton).setOnClickListener(v -> startActivity(new Intent(this, activite)));
    }
}
