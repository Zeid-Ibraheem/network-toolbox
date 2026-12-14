package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.outils.cve.Nvd;
import io.github.zeid_ibraheem.networktoolbox.reseau.Reseau;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/** Failles connues (CVE) d'un équipement, via la base NVD. Les 20 plus récentes. */
public class FaillesActivity extends AppCompatActivity {

    private static final String ETAT_RESULTAT = "resultat";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private EditText saisie;
    private TextView resultat;
    private Button boutonChercher;
    private Button boutonEnregistrer;
    private Map<String, String> lignes = new LinkedHashMap<>();
    private String recherche = "";
    private int total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_failles);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        saisie = findViewById(R.id.saisie_failles);
        resultat = findViewById(R.id.resultat_failles);
        boutonChercher = findViewById(R.id.bouton_chercher);
        boutonEnregistrer = findViewById(R.id.bouton_enregistrer_failles);
        boutonChercher.setOnClickListener(v -> chercher());
        boutonEnregistrer.setOnClickListener(v -> enregistrer());
        if (savedInstanceState != null) resultat.setText(savedInstanceState.getString(ETAT_RESULTAT, ""));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(ETAT_RESULTAT, resultat.getText().toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    private void chercher() {
        String motCle = saisie.getText().toString().trim();
        if (motCle.length() < 3) {
            erreur(getString(R.string.failles_trop_court));
            return;
        }
        boutonChercher.setEnabled(false);
        boutonEnregistrer.setEnabled(false);
        resultat.setTextColor(ContextCompat.getColor(this, R.color.texte_secondaire));
        resultat.setText(R.string.en_cours);

        executor.execute(() -> {
            try {
                // 1re requête : combien de failles ; 2e : seulement les 20 dernières
                int n = Nvd.lireTotal(Reseau.telecharger(Nvd.url(motCle, 0, 1)));
                List<Nvd.Faille> failles = n == 0 ? null
                        : Nvd.lireFailles(Reseau.telecharger(Nvd.url(motCle, Nvd.debutDesDernieres(n), Nvd.NOMBRE)));
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonChercher.setEnabled(true);
                    if (failles == null) erreur(getString(R.string.failles_aucune, motCle));
                    else afficher(motCle, n, failles);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonChercher.setEnabled(true);
                    erreur(getString(Textes.erreur(e)));
                });
            }
        });
    }

    private void afficher(String motCle, int n, List<Nvd.Faille> failles) {
        recherche = motCle;
        total = n;
        lignes = new LinkedHashMap<>();
        StringBuilder t = new StringBuilder(getString(R.string.failles_entete, n, failles.size())).append("\n\n");
        for (Nvd.Faille f : failles) {
            String note = f.score < 0 ? "?" : String.format(Locale.getDefault(), "%.1f", f.score);
            String entete = f.id + " · " + note + " " + getString(texteGravite(Nvd.gravite(f.score))) + " · " + f.date;
            String description = f.description.length() > 160 ? f.description.substring(0, 160) + "…" : f.description;
            t.append(entete).append('\n').append(description).append("\n\n");
            lignes.put(f.id, note + " " + getString(texteGravite(Nvd.gravite(f.score))) + " · " + f.date);
        }
        resultat.setTextColor(ContextCompat.getColor(this, R.color.texte));
        resultat.setText(t.toString().trim());
        boutonEnregistrer.setEnabled(true);
    }

    private void erreur(String texte) {
        resultat.setTextColor(ContextCompat.getColor(this, R.color.probleme));
        resultat.setText(texte);
    }

    private void enregistrer() {
        String resume = getString(R.string.resume_failles, recherche, total);
        new Historique(this).ajouter(Resultat.nouveau(Resultat.OUTIL_FAILLES, recherche, resume, lignes));
        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();
    }

    private static int texteGravite(Nvd.Gravite g) {
        switch (g) {
            case AUCUNE:
                return R.string.gravite_aucune;
            case FAIBLE:
                return R.string.gravite_faible;
            case MOYENNE:
                return R.string.gravite_moyenne;
            case HAUTE:
                return R.string.gravite_haute;
            case CRITIQUE:
                return R.string.gravite_critique;
            default:
                return R.string.gravite_inconnue;
        }
    }
}
