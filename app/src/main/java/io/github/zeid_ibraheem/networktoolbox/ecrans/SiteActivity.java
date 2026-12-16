package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.outils.domaine.AnalyseDns;
import io.github.zeid_ibraheem.networktoolbox.outils.site.EnTetes;
import io.github.zeid_ibraheem.networktoolbox.reseau.Reseau;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/**
 * Sécurité d'un site web d'après ses en-têtes HTTP : note sur 6.
 * Requête HTTPS (HttpURLConnection, cours p. 44) dans un thread d'arrière-plan (p. 45).
 */
public class SiteActivity extends AppCompatActivity {

    private static final String ETAT_RESULTAT = "resultat";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private EditText saisie;
    private TextView resultat;
    private Button boutonVerifier;
    private Button boutonEnregistrer;
    private Map<String, String> lignes = new LinkedHashMap<>();
    private String site = "";
    private int note;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_site);
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran
        Ecran.ressources(this, "R2.03");

        saisie = findViewById(R.id.saisie_site);
        resultat = findViewById(R.id.resultat_site);
        boutonVerifier = findViewById(R.id.bouton_verifier_site);
        boutonEnregistrer = findViewById(R.id.bouton_enregistrer_site);
        boutonVerifier.setOnClickListener(v -> verifier());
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

    private void verifier() {
        String nom = AnalyseDns.nettoyerNom(saisie.getText().toString());   // "https://Exemple.fr/page" → "exemple.fr"
        if (nom == null) {
            resultat.setText(Bloc.erreur(this, getString(R.string.domaine_invalide)));
            return;
        }
        boutonVerifier.setEnabled(false);
        boutonEnregistrer.setEnabled(false);
        resultat.setText(Bloc.attente(this, getString(R.string.en_cours)));
        executor.execute(() -> {
            try {
                Reseau.Reponse r = Reseau.entetes("https://" + nom + "/");
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonVerifier.setEnabled(true);
                    afficher(nom, r);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonVerifier.setEnabled(true);
                    resultat.setText(Bloc.erreur(this, getString(Textes.erreur(e))));
                });
            }
        });
    }

    private void afficher(String nom, Reseau.Reponse r) {
        Map<String, String> h = r.entetes;
        String hsts = EnTetes.valeur(h, "Strict-Transport-Security");
        String csp = EnTetes.valeur(h, "Content-Security-Policy");
        String nosniff = EnTetes.valeur(h, "X-Content-Type-Options");
        String xFrame = EnTetes.valeur(h, "X-Frame-Options");
        String referrer = EnTetes.valeur(h, "Referrer-Policy");
        String permissions = EnTetes.valeur(h, "Permissions-Policy");
        String serveur = EnTetes.valeur(h, "Server");

        lignes = new LinkedHashMap<>();
        note = 0;
        lignes.put(getString(R.string.site_adresse), r.adresse + " · HTTP " + r.code);
        point(EnTetes.hstsBon(hsts), R.string.site_hsts, hsts, R.string.site_hsts_manque);
        point(csp != null, R.string.site_csp, csp, R.string.site_csp_manque);
        point(EnTetes.nosniff(nosniff), R.string.site_nosniff, nosniff, R.string.site_nosniff_manque);
        point(EnTetes.antiIntegration(xFrame, csp), R.string.site_integration,
                xFrame != null ? xFrame : "frame-ancestors", R.string.site_integration_manque);
        point(referrer != null, R.string.site_referrer, referrer, R.string.site_referrer_manque);
        point(permissions != null, R.string.site_permissions, permissions, R.string.site_permissions_manque);
        if (serveur != null) {
            lignes.put(getString(R.string.site_serveur), EnTetes.versionVisible(serveur)
                    ? "! " + serveur + " · " + getString(R.string.site_version_visible) : serveur);
        }

        site = nom;
        int couleur = note == 6 ? R.color.bon : note >= 4 ? R.color.attention : R.color.probleme;
        resultat.setText(Bloc.resultat(this, nom, getString(R.string.note_sur_6, note), couleur, lignes));
        boutonEnregistrer.setEnabled(true);
    }

    /** Un point de la note : "✓ HSTS" → valeur, ou "✗ HSTS" → ce qui manque. Valeurs longues coupées. */
    private void point(boolean bon, int nom, String valeur, int manque) {
        if (bon) note++;
        String texte = bon ? valeur : getString(manque);
        if (texte.length() > 140) texte = texte.substring(0, 140) + "…";
        lignes.put((bon ? "✓ " : "✗ ") + getString(nom), texte);
    }

    private void enregistrer() {
        String resume = getString(R.string.resume_domaine, site, note);
        new Historique(this).ajouter(Resultat.nouveau(Resultat.OUTIL_SITE, site, resume, lignes));
        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();
    }
}
