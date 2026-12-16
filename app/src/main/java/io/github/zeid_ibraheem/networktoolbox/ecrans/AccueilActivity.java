package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import io.github.zeid_ibraheem.networktoolbox.BuildConfig;
import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.ecrans.calculs.CalculsActivity;

/** Écran d'accueil : une carte par outil + historique + réglages. */
public class AccueilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);
        Ecran.preparer(this, false);   // barre du haut, pas de flèche retour sur l'accueil

        // version affichée en bas (vient de build.gradle.kts)
        TextView version = findViewById(R.id.version_appli);
        version.setText(getString(R.string.version_appli, BuildConfig.VERSION_NAME));

        ouvrir(R.id.bouton_ip, CalculIpActivity.class);
        ouvrir(R.id.bouton_domaine, DomaineActivity.class);
        ouvrir(R.id.bouton_site, SiteActivity.class);
        ouvrir(R.id.bouton_wifi, WifiActivity.class);
        ouvrir(R.id.bouton_antennes, AntennesActivity.class);
        ouvrir(R.id.bouton_ping, PingActivity.class);
        ouvrir(R.id.bouton_failles, FaillesActivity.class);
        ouvrir(R.id.bouton_vitesse, VitesseActivity.class);
        ouvrir(R.id.bouton_calculs, CalculsActivity.class);
        ouvrir(R.id.bouton_fiches, FichesActivity.class);
        ouvrir(R.id.bouton_historique, HistoriqueActivity.class);
        ouvrir(R.id.bouton_reglages, ReglagesActivity.class);
    }

    /** Clic sur la carte → Intent explicite vers l'activité (cours p. 30 et p. 36). */
    private void ouvrir(int idBouton, Class<?> activite) {
        findViewById(idBouton).setOnClickListener(v -> startActivity(new Intent(this, activite)));
    }
}
