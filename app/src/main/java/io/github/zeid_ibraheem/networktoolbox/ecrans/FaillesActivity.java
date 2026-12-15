package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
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
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran

        saisie = findViewById(R.id.saisie_failles);
        resultat = findViewById(R.id.resultat_failles);
        boutonChercher = findViewById(R.id.bouton_chercher);
        boutonEnregistrer = findViewById(R.id.bouton_enregistrer_failles);
        boutonChercher.setOnClickListener(v -> chercher());
        boutonEnregistrer.setOnClickListener(v -> enregistrer());
        if (savedInstanceState != null) resultat.setText(savedInstanceState.getCharSequence(ETAT_RESULTAT, ""));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putCharSequence(ETAT_RESULTAT, resultat.getText());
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
        resultat.setText(Bloc.attente(this, getString(R.string.en_cours)));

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
        // en gros : le nombre de failles ; puis chaque faille, son numéro coloré selon la gravité
        SpannableStringBuilder t = new SpannableStringBuilder();
        Bloc.enAvant(this, t, getString(R.string.failles_titre, motCle), getString(R.string.failles_total, n, failles.size()),
                n == 0 ? R.color.bon : R.color.attention);
        for (Nvd.Faille f : failles) {
            String note = f.score < 0 ? "?" : String.format(Locale.getDefault(), "%.1f", f.score);
            String gravite = note + " " + getString(texteGravite(Nvd.gravite(f.score))) + " · " + f.date;
            String description = f.description.length() > 160 ? f.description.substring(0, 160) + "…" : f.description;
            int couleur = ContextCompat.getColor(this, couleurGravite(Nvd.gravite(f.score)));
            Bloc.ajouter(t, f.id, new ForegroundColorSpan(couleur), new StyleSpan(Typeface.BOLD), new TypefaceSpan("monospace"));
            t.append("  ");
            Bloc.ajouter(t, gravite, new ForegroundColorSpan(couleur));
            t.append('\n');
            Bloc.ajouter(t, description, new ForegroundColorSpan(ContextCompat.getColor(this, R.color.texte_secondaire)), new RelativeSizeSpan(0.9f));
            t.append("\n\n");
            lignes.put(f.id, gravite);
        }
        resultat.setText(t);
        boutonEnregistrer.setEnabled(true);
    }

    private void erreur(String texte) {
        resultat.setText(Bloc.erreur(this, texte));
    }

    private void enregistrer() {
        String resume = getString(R.string.resume_failles, recherche, total);
        new Historique(this).ajouter(Resultat.nouveau(Resultat.OUTIL_FAILLES, recherche, resume, lignes));
        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();
    }

    /** Haute / critique → rouge, moyenne → orange, faible → vert. */
    private static int couleurGravite(Nvd.Gravite g) {
        switch (g) {
            case HAUTE:
            case CRITIQUE:
                return R.color.probleme;
            case MOYENNE:
                return R.color.attention;
            case FAIBLE:
            case AUCUNE:
                return R.color.bon;
            default:
                return R.color.texte_secondaire;
        }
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
