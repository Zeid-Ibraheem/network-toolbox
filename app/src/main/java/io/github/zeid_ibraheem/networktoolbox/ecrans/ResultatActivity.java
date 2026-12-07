package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Map;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/**
 * Détail d'un résultat, commun à tous les outils.
 * Reçoit seulement l'id dans l'Intent (cours p. 39), relit le résultat dans l'historique (p. 41).
 */
public class ResultatActivity extends AppCompatActivity {

    /** Nom de l'extra : l'id du résultat. */
    public static final String EXTRA_ID = "id";

    private Resultat resultat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultat);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        String id = getIntent().getStringExtra(EXTRA_ID);
        resultat = id == null ? null : new Historique(this).trouver(id);
        if (resultat == null) {
            Toast.makeText(this, R.string.resultat_introuvable, Toast.LENGTH_SHORT).show();
            finish();   // retour à l'écran d'avant (pile de retour, cours p. 42)
            return;
        }

        String date = DateUtils.formatDateTime(this, resultat.date,
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_SHOW_YEAR);
        ((TextView) findViewById(R.id.titre_detail)).setText(getString(Textes.nomOutil(resultat.outil)));
        ((TextView) findViewById(R.id.date_detail)).setText(date);

        StringBuilder corps = new StringBuilder(getString(R.string.ligne_saisie) + " : " + resultat.saisie + "\n\n");
        for (Map.Entry<String, String> l : resultat.lignes.entrySet()) {
            corps.append(l.getKey()).append(" : ").append(l.getValue()).append('\n');
        }
        ((TextView) findViewById(R.id.corps_detail)).setText(corps.toString().trim());

        findViewById(R.id.bouton_partager).setOnClickListener(v -> partager(date));
        findViewById(R.id.bouton_supprimer).setOnClickListener(v -> confirmerSuppression());
    }

    /** Intent implicite : Android propose les applis qui savent partager du texte (cours p. 37-38). */
    private void partager(String date) {
        Intent envoi = new Intent(Intent.ACTION_SEND);
        envoi.setType("text/plain");
        envoi.putExtra(Intent.EXTRA_TEXT, resultat.enTexte(getString(Textes.nomOutil(resultat.outil)), date));
        startActivity(Intent.createChooser(envoi, getString(R.string.partager)));
    }

    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirmer_suppression)
                .setPositiveButton(R.string.supprimer, (d, which) -> {
                    new Historique(this).supprimer(resultat.id);
                    finish();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }
}
