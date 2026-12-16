package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.text.DateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.outils.domaine.AnalyseDns;
import io.github.zeid_ibraheem.networktoolbox.outils.domaine.AnalyseDns.Etat;
import io.github.zeid_ibraheem.networktoolbox.outils.domaine.DnsHttps;
import io.github.zeid_ibraheem.networktoolbox.outils.domaine.Rdap;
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
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran
        Ecran.ressources(this, "R2.03");   // cours en lien, sous le titre

        saisie = findViewById(R.id.saisie_domaine);
        resultat = findViewById(R.id.resultat_domaine);
        boutonVerifier = findViewById(R.id.bouton_verifier);
        boutonEnregistrer = findViewById(R.id.bouton_enregistrer_domaine);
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
        String nom = AnalyseDns.nettoyerNom(saisie.getText().toString());
        if (nom == null) {
            afficherErreur(getString(R.string.domaine_invalide));
            return;
        }
        boutonVerifier.setEnabled(false);
        boutonEnregistrer.setEnabled(false);
        resultat.setText(Bloc.attente(this, getString(R.string.en_cours)));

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
                // RDAP (registraire, dates) : en plus, une erreur ici n'arrête pas l'audit non plus
                Rdap.Infos infos = null;
                try {
                    infos = Rdap.lire(Reseau.telecharger(Rdap.url(nom)));
                } catch (Exception e) {
                    // registre sans RDAP, ou sous-domaine (www.exemple.fr n'est pas enregistré seul)
                }
                Rdap.Infos rdap = infos;
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonVerifier.setEnabled(true);
                    afficher(nom, a, aaaa, mx, txt, dmarc, fin, rdap);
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
                          DnsHttps.Reponse txt, DnsHttps.Reponse dmarc, long finCertificat, Rdap.Infos rdap) {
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

        // enregistrement du domaine (RDAP) : pas compté dans la note
        if (rdap != null) {
            DateFormat format = DateFormat.getDateInstance(DateFormat.LONG);
            if (!rdap.registraire.isEmpty()) lignes.put(getString(R.string.rdap_registraire), rdap.registraire);
            if (rdap.creation > 0) lignes.put(getString(R.string.rdap_creation), format.format(new Date(rdap.creation)));
            if (rdap.expiration > 0) {
                long jours = AnalyseDns.joursRestants(rdap.expiration, System.currentTimeMillis());
                String date = format.format(new Date(rdap.expiration));
                lignes.put(getString(R.string.rdap_expiration), jours < 30
                        ? "! " + getString(R.string.rdap_bientot, date, jours) : date);
            }
        }

        domaine = nom;
        // note en gros : 6/6 vert, 4-5 orange, moins rouge
        int couleur = note == 6 ? R.color.bon : note >= 4 ? R.color.attention : R.color.probleme;
        resultat.setText(Bloc.resultat(this, nom, getString(R.string.note_sur_6, note), couleur, lignes));
        boutonEnregistrer.setEnabled(true);
    }

    /** Une ligne : "✓ SPF" → "v=spf1 ...". Compte les ✓ pour la note. */
    private void ajouter(int nom, Etat etat, String valeur) {
        if (etat == Etat.BON) note++;
        lignes.put(AnalyseDns.symbole(etat) + " " + getString(nom), valeur);
    }

    private void afficherErreur(String texte) {
        resultat.setText(Bloc.erreur(this, texte));
    }

    private void enregistrer() {
        String resume = getString(R.string.resume_domaine, domaine, note);
        new Historique(this).ajouter(Resultat.nouveau(Resultat.OUTIL_DOMAINE, domaine, resume, lignes));
        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();
    }
}
