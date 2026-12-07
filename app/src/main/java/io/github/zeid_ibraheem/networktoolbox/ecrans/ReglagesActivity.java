package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Reglages;

/** Réglages : clé OpenCelliD, vider l'historique. */
public class ReglagesActivity extends AppCompatActivity {

    private Reglages reglages;
    private EditText cleOpenCellId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reglages);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        reglages = new Reglages(this);
        cleOpenCellId = findViewById(R.id.cle_opencellid);
        // premier lancement seulement : après rotation, le champ garde sa saisie tout seul
        if (savedInstanceState == null) cleOpenCellId.setText(reglages.cleOpenCellId());

        findViewById(R.id.bouton_vider).setOnClickListener(v -> confirmerVidage());
    }

    /** onPause : on enregistre la clé en quittant l'écran (cycle de vie, cours p. 14). */
    @Override
    protected void onPause() {
        super.onPause();
        reglages.changerCleOpenCellId(cleOpenCellId.getText().toString());
    }

    private void confirmerVidage() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirmer_vidage)
                .setPositiveButton(R.string.supprimer, (d, which) -> {
                    new Historique(this).vider();
                    Toast.makeText(this, R.string.historique_vide_ok, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }
}
