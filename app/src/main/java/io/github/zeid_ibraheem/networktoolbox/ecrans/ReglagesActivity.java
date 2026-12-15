package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Reglages;

/** Réglages : clé OpenCelliD, langue de l'appli, vider l'historique. */
public class ReglagesActivity extends AppCompatActivity {

    private Reglages reglages;
    private EditText cleOpenCellId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reglages);
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran

        reglages = new Reglages(this);
        cleOpenCellId = findViewById(R.id.cle_opencellid);
        // premier lancement seulement : après rotation, le champ garde sa saisie tout seul
        if (savedInstanceState == null) cleOpenCellId.setText(reglages.cleOpenCellId());

        findViewById(R.id.bouton_vider).setOnClickListener(v -> confirmerVidage());

        // langue de l'appli : page des réglages d'Android, seulement depuis Android 13 (API 33)
        View boutonLangue = findViewById(R.id.bouton_langue);
        if (Build.VERSION.SDK_INT >= 33) boutonLangue.setOnClickListener(v -> ouvrirLangue());
        else boutonLangue.setVisibility(View.GONE);
    }

    /** Intent implicite (cours p. 37-38) vers la page « Langue de l'appli » d'Android. */
    @RequiresApi(33)
    private void ouvrirLangue() {
        Intent langue = new Intent(Settings.ACTION_APP_LOCALE_SETTINGS, Uri.parse("package:" + getPackageName()));
        try {
            startActivity(langue);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.langue_indisponible, Toast.LENGTH_SHORT).show();
        }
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
