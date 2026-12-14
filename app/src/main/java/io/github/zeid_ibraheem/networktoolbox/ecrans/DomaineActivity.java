package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.outils.domaine.AnalyseDns;
import io.github.zeid_ibraheem.networktoolbox.outils.domaine.AnalyseDns.Etat;
import io.github.zeid_ibraheem.networktoolbox.outils.domaine.DnsHttps;
import io.github.zeid_ibraheem.networktoolbox.reseau.Reseau;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/**
 * Audit de domaine : 6 vérifications (adresses, MX, SPF, DMARC, DNSSEC, certificat) et une note sur 6.
 * Toutes les requêtes partent dans le thread d'arrière-plan, le résultat revient avec runOnUiThread (cours p. 45).
 */
public class DomaineActivity extends AppCompatActivity {

    private static final String ETAT_RESULTAT = "resultat";   // rotation (cours p. 22)

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private EditText saisie;
    private TextView resultat;
    private Button boutonVerifier;
    private Button boutonEnregistrer;
    private Map<String, String> lignes = new LinkedHashMap<>();
    private String domaine = "";
    private int note;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_domaine);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        saisie = findViewById(R.id.saisie_domaine);
        resultat = findViewById(R.id.resultat_domaine);
        boutonVerifier = findViewById(R.id.bouton_verifier);
        boutonEnregistrer = findViewById(R.id.bouton_enregistrer_domaine);
        boutonVerifier.setOnClickListener(v -> verifier());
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

    private void verifier() {
        String nom = AnalyseDns.nettoyerNom(saisie.getText().toString());
        if (nom == null) {
            afficherErreur(getString(R.string.domaine_invalide));
            return;
        }
        boutonVerifier.setEnabled(false);
        boutonEnregistrer.setEnabled(false);
        resultat.setTextColor(ContextCompat.getColor(this, R.color.texte_secondaire));
        resultat.setText(R.string.en_cours);

        executor.execute(() -> {
            try {
                // 5 questions DNS, l'une après l'autre (lent : thread d'arrière-plan)
                DnsHttps.Reponse a = DnsHttps.lire(Reseau.telecharger(DnsHttps.url(nom, DnsHttps.A)), DnsHttps.A);
                if (!a.existe) {
                    runOnUiThread(() -> {
                        if (isDestroyed()) return;
                        boutonVerifier.setEnabled(true);
                        afficherErreur(getString(R.string.domaine_inexistant, nom));
                    });
                    return;
                }
                DnsHttps.Reponse aaaa = DnsHttps.lire(Reseau.telecharger(DnsHttps.url(nom, DnsHttps.AAAA)), DnsHttps.AAAA);
                DnsHttps.Reponse mx = DnsHttps.lire(Reseau.telecharger(DnsHttps.url(nom, DnsHttps.MX)), DnsHttps.MX);
                DnsHttps.Reponse txt = DnsHttps.lire(Reseau.telecharger(DnsHttps.url(nom, DnsHttps.TXT)), DnsHttps.TXT);
                DnsHttps.Reponse dmarc = DnsHttps.lire(Reseau.telecharger(DnsHttps.url("_dmarc." + nom, DnsHttps.TXT)), DnsHttps.TXT);
                // certificat : une erreur ici n'arrête pas l'audit
                long finCertificat = -1;
                try {
                    finCertificat = Reseau.finCertificat(nom);
                } catch (IOException e) {
                    // certificat refusé par Android, ou pas de site HTTPS
                }
                long fin = finCertificat;
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonVerifier.setEnabled(true);
                    afficher(nom, a, aaaa, mx, txt, dmarc, fin);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonVerifier.setEnabled(true);
                    afficherErreur(getString(Textes.erreur(e)));
                });
            }
        });
    }

    /** Construit les 6 lignes : symbole ✓ ! ✗ + explication simple. */
    private void afficher(String nom, DnsHttps.Reponse a, DnsHttps.Reponse aaaa, DnsHttps.Reponse mx,
                          DnsHttps.Reponse txt, DnsHttps.Reponse dmarc, long finCertificat) {
        lignes = new LinkedHashMap<>();
        note = 0;

        // 1. adresses
        String adresses = TextUtils.join(", ", a.donnees);
        if (!aaaa.donnees.isEmpty()) adresses += (adresses.isEmpty() ? "" : " · ") + TextUtils.join(", ", aaaa.donnees);
        ajouter(R.string.verif_adresses, adresses.isEmpty() ? Etat.PROBLEME : Etat.BON,
                adresses.isEmpty() ? getString(R.string.verif_aucune_adresse) : adresses);

        // 2. serveurs mail
        ajouter(R.string.verif_mx, mx.donnees.isEmpty() ? Etat.ATTENTION : Etat.BON,
                mx.donnees.isEmpty() ? getString(R.string.verif_pas_de_mx) : TextUtils.join(", ", mx.donnees));

        // 3. SPF
        String spf = null;
        for (String brut : txt.donnees) {
            String t = AnalyseDns.texteTxt(brut);
            if (AnalyseDns.estSpf(t)) spf = t;
        }
        ajouter(R.string.verif_spf, spf == null ? Etat.PROBLEME : Etat.BON,
                spf == null ? getString(R.string.verif_pas_de_spf) : spf);

        // 4. DMARC
        String politique = null;
        for (String brut : dmarc.donnees) {
            String t = AnalyseDns.texteTxt(brut);
            if (AnalyseDns.estDmarc(t)) politique = AnalyseDns.politiqueDmarc(t);
        }
        Etat etatDmarc = AnalyseDns.etatDmarc(politique);
        String texteDmarc;
        if (politique == null) texteDmarc = getString(R.string.verif_pas_de_dmarc);
        else if (etatDmarc == Etat.BON) texteDmarc = getString(R.string.verif_dmarc_bon, politique);
        else texteDmarc = getString(R.string.verif_dmarc_none);
        ajouter(R.string.verif_dmarc, etatDmarc, texteDmarc);

        // 5. DNSSEC
        ajouter(R.string.verif_dnssec, a.signee ? Etat.BON : Etat.ATTENTION,
                getString(a.signee ? R.string.verif_dnssec_oui : R.string.verif_dnssec_non));

        // 6. certificat
        if (finCertificat < 0) {
            ajouter(R.string.verif_certificat, Etat.PROBLEME, getString(R.string.verif_certificat_refuse));
        } else {
            long jours = AnalyseDns.joursRestants(finCertificat, System.currentTimeMillis());
            ajouter(R.string.verif_certificat, AnalyseDns.etatCertificat(jours), getString(R.string.verif_certificat_jours, jours));
        }

        domaine = nom;
        StringBuilder texte = new StringBuilder(getString(R.string.verif_note, nom, note)).append("\n\n");
        for (Map.Entry<String, String> l : lignes.entrySet()) {
            texte.append(l.getKey()).append('\n').append("   ").append(l.getValue()).append("\n\n");
        }
        resultat.setTextColor(ContextCompat.getColor(this, R.color.texte));
        resultat.setText(texte.toString().trim());
        boutonEnregistrer.setEnabled(true);
    }

    /** Une ligne : "✓ SPF" → "v=spf1 ...". Compte les ✓ pour la note. */
    private void ajouter(int nom, Etat etat, String valeur) {
        if (etat == Etat.BON) note++;
        lignes.put(AnalyseDns.symbole(etat) + " " + getString(nom), valeur);
    }

    private void afficherErreur(String texte) {
        resultat.setTextColor(ContextCompat.getColor(this, R.color.probleme));
        resultat.setText(texte);
    }

    private void enregistrer() {
        String resume = getString(R.string.resume_domaine, domaine, note);
        new Historique(this).ajouter(Resultat.nouveau(Resultat.OUTIL_DOMAINE, domaine, resume, lignes));
        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();
    }
}
