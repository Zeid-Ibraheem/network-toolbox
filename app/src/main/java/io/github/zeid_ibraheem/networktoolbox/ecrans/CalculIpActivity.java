package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.outils.ip.AdresseIpv4;
import io.github.zeid_ibraheem.networktoolbox.outils.ip.AdresseIpv6;
import io.github.zeid_ibraheem.networktoolbox.outils.ip.RipeStat;
import io.github.zeid_ibraheem.networktoolbox.reseau.Reseau;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/**
 * Calculateur IP.
 * - calcul pendant la saisie
 * - découpage en sous-réseaux
 * - "Mon IP" et "Propriétaire" : requêtes HTTPS vers RIPEstat
 */
public class CalculIpActivity extends AppCompatActivity {

    // clé du Bundle (rotation de l'écran, cours p. 22)
    private static final String ETAT_DECOUPAGE = "decoupage";

    /** Un thread d'arrière-plan pour le réseau (cours p. 45). */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private EditText saisie;
    private TextView message;
    private TextView resultats;
    private TextView resultatsProprietaire;
    private TextView resultatsDecoupage;
    private EditText nombreSousReseaux;
    private EditText machinesParSousReseau;
    private Button boutonMonIp;
    private Button boutonProprietaire;
    private Button boutonEnregistrer;

    /** Adresse affichée (IPv4 ou IPv6, une seule des deux), ou null si saisie vide / fausse. */
    private AdresseIpv4 adresse;
    private AdresseIpv6 adresseV6;
    private Map<String, String> lignes = new LinkedHashMap<>();
    /** Lignes du propriétaire + l'adresse à laquelle elles correspondent. */
    private Map<String, String> lignesProprietaire = new LinkedHashMap<>();
    private String proprietaireDe = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calcul_ip);
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran
        Ecran.ressources(this, "R1.02", "R2.01");   // cours en lien, sous le titre

        saisie = findViewById(R.id.saisie_ip);
        message = findViewById(R.id.message_ip);
        resultats = findViewById(R.id.resultats_ip);
        resultatsProprietaire = findViewById(R.id.resultats_proprietaire);
        resultatsDecoupage = findViewById(R.id.resultats_decoupage);
        nombreSousReseaux = findViewById(R.id.nombre_sous_reseaux);
        machinesParSousReseau = findViewById(R.id.machines_par_sous_reseau);
        boutonMonIp = findViewById(R.id.bouton_mon_ip);
        boutonProprietaire = findViewById(R.id.bouton_proprietaire);
        boutonEnregistrer = findViewById(R.id.bouton_enregistrer);

        // recalcul à chaque lettre tapée
        saisie.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                calculer();
            }
        });
        boutonMonIp.setOnClickListener(v -> chercherMonIp());
        boutonProprietaire.setOnClickListener(v -> chercherProprietaire());
        boutonEnregistrer.setOnClickListener(v -> enregistrer());
        findViewById(R.id.bouton_decouper).setOnClickListener(v -> decouper());

        calculer();
        // après une rotation : on remet ce qui n'est pas recalculé tout seul
        if (savedInstanceState != null) {
            resultatsDecoupage.setText(savedInstanceState.getCharSequence(ETAT_DECOUPAGE, ""));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putCharSequence(ETAT_DECOUPAGE, resultatsDecoupage.getText());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();   // plus besoin du thread
    }

    // ---------- Calcul ----------

    private void calculer() {
        adresse = null;
        adresseV6 = null;
        lignes = new LinkedHashMap<>();
        resultats.setText("");
        boutonEnregistrer.setEnabled(false);
        boutonProprietaire.setEnabled(false);

        String texte = saisie.getText().toString();
        if (texte.trim().isEmpty()) {
            afficherAide(getString(R.string.aide_ip));
            return;
        }
        if (texte.contains(":")) {   // un « : » → IPv6
            calculerV6(texte);
            return;
        }
        try {
            adresse = AdresseIpv4.lire(texte);
        } catch (AdresseIpv4.SaisieException e) {
            afficherErreur(getString(texteErreur(e.erreur)));
            return;
        }
        lignes = lignesDe(adresse);
        // le réseau en gros, le reste dessous
        Map<String, String> reste = new LinkedHashMap<>(lignes);
        String reseau = reste.remove(getString(R.string.ligne_reseau));
        resultats.setText(Bloc.resultat(this, getString(R.string.ligne_reseau), reseau, R.color.accent, reste));
        afficherAide(getString(R.string.aide_ip));
        boutonEnregistrer.setEnabled(true);
        // propriétaire : seulement pour une adresse publique
        boutonProprietaire.setEnabled(adresse.type() == AdresseIpv4.Type.PUBLIQUE);
        if (!proprietaireDe.equals(ipCourante())) effacerProprietaire();
    }

    /** Même chose en IPv6 (pas de découpage : en IPv6, on donne des /64). */
    private void calculerV6(String texte) {
        try {
            adresseV6 = AdresseIpv6.lire(texte);
        } catch (AdresseIpv4.SaisieException e) {
            afficherErreur(getString(texteErreur(e.erreur)));
            return;
        }
        AdresseIpv6 a = adresseV6;
        lignes = new LinkedHashMap<>();
        lignes.put(getString(R.string.ligne_adresse), a.toString());
        lignes.put(getString(R.string.ligne_reseau), AdresseIpv6.courte(a.reseau()) + "/" + a.prefixe());
        lignes.put(getString(R.string.ligne_premiere_adresse), AdresseIpv6.courte(a.reseau()));
        lignes.put(getString(R.string.ligne_derniere_adresse), AdresseIpv6.courte(a.derniere()));
        lignes.put(getString(R.string.ligne_nb_adresses), "2^" + a.bitsHote());
        if (a.nbReseaux64().signum() > 0) lignes.put(getString(R.string.ligne_reseaux_64), a.nbReseaux64().toString());
        lignes.put(getString(R.string.ligne_forme_complete), AdresseIpv6.complete(a.adresse()));
        lignes.put(getString(R.string.ligne_type), getString(texteTypeV6(a.type())));
        Map<String, String> reste = new LinkedHashMap<>(lignes);
        String reseau = reste.remove(getString(R.string.ligne_reseau));
        resultats.setText(Bloc.resultat(this, getString(R.string.ligne_reseau), reseau, R.color.accent, reste));
        afficherAide(getString(R.string.aide_ip));
        boutonEnregistrer.setEnabled(true);
        boutonProprietaire.setEnabled(a.type() == AdresseIpv6.Type.GLOBALE);
        if (!proprietaireDe.equals(ipCourante())) effacerProprietaire();
    }

    /** L'adresse affichée en texte (sans préfixe), ou "" s'il n'y en a pas. */
    private String ipCourante() {
        if (adresse != null) return AdresseIpv4.texte(adresse.adresse());
        if (adresseV6 != null) return AdresseIpv6.courte(adresseV6.adresse());
        return "";
    }

    /** Propriétaire possible seulement pour une adresse publique. */
    private boolean publique() {
        return (adresse != null && adresse.type() == AdresseIpv4.Type.PUBLIQUE)
                || (adresseV6 != null && adresseV6.type() == AdresseIpv6.Type.GLOBALE);
    }

    private Map<String, String> lignesDe(AdresseIpv4 a) {
        Map<String, String> l = new LinkedHashMap<>();
        l.put(getString(R.string.ligne_adresse), a.toString());
        l.put(getString(R.string.ligne_reseau), a.seulementReseau().toString());
        l.put(getString(R.string.ligne_diffusion), AdresseIpv4.texte(a.diffusion()));
        l.put(getString(R.string.ligne_premiere), AdresseIpv4.texte(a.premiereMachine()));
        l.put(getString(R.string.ligne_derniere), AdresseIpv4.texte(a.derniereMachine()));
        l.put(getString(R.string.ligne_machines), nombre(a.nbMachines()));
        l.put(getString(R.string.ligne_masque), AdresseIpv4.texte(a.masque()));
        l.put(getString(R.string.ligne_masque_inverse), AdresseIpv4.texte(a.masqueInverse()));
        l.put(getString(R.string.ligne_type), getString(texteType(a.type())));
        return l;
    }


    // ---------- Réseau : thread d'arrière-plan + runOnUiThread (cours p. 45) ----------

    private void chercherMonIp() {
        boutonMonIp.setEnabled(false);
        executor.execute(() -> {
            try {
                String ip = RipeStat.lireMonIp(Reseau.telecharger(RipeStat.URL_MON_IP));   // lent
                runOnUiThread(() -> {
                    if (isDestroyed()) return;   // l'activité a pu disparaître (rotation, retour)
                    boutonMonIp.setEnabled(true);
                    saisie.setText(ip);   // IPv4 ou IPv6 (fréquent en 4G)
                    saisie.setSelection(saisie.length());
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonMonIp.setEnabled(true);
                    afficherErreur(getString(Textes.erreur(e)));
                });
            }
        });
    }

    private void chercherProprietaire() {
        String ip = ipCourante();
        if (ip.isEmpty()) return;
        boutonProprietaire.setEnabled(false);
        executor.execute(() -> {
            try {
                RipeStat.Proprietaire p = RipeStat.lireProprietaire(
                        Reseau.telecharger(RipeStat.URL_PROPRIETAIRE + ip));
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonProprietaire.setEnabled(true);
                    // l'utilisateur a pu taper une autre adresse entre-temps
                    if (!ip.equals(ipCourante())) return;
                    afficherProprietaire(ip, p);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonProprietaire.setEnabled(publique());
                    resultatsProprietaire.setText(Bloc.erreur(this, getString(Textes.erreur(e))));
                });
            }
        });
    }

    private void afficherProprietaire(String ip, RipeStat.Proprietaire p) {
        Map<String, String> l = new LinkedHashMap<>();
        if (!p.annoncee) l.put(getString(R.string.proprietaire), getString(R.string.pas_annoncee));
        siPasVide(l, R.string.ligne_bloc, p.bloc);
        siPasVide(l, R.string.ligne_as, p.numeroAs.isEmpty() ? "" : "AS" + p.numeroAs);
        siPasVide(l, R.string.ligne_detenteur, p.detenteur);
        siPasVide(l, R.string.ligne_attribution, p.attribution);
        lignesProprietaire = l;
        proprietaireDe = ip;
        resultatsProprietaire.setText(Bloc.resultat(this, l));
    }

    private void siPasVide(Map<String, String> l, int nom, String valeur) {
        if (!valeur.isEmpty()) l.put(getString(nom), valeur);
    }

    private void effacerProprietaire() {
        lignesProprietaire = new LinkedHashMap<>();
        proprietaireDe = "";
        resultatsProprietaire.setText("");
    }

    // ---------- Enregistrer (historique, cours p. 47) ----------

    private void enregistrer() {
        if (adresse == null && adresseV6 == null) return;
        Map<String, String> tout = new LinkedHashMap<>(lignes);
        if (proprietaireDe.equals(ipCourante())) tout.putAll(lignesProprietaire);
        String resume = adresse != null
                ? getString(R.string.resume_ip, adresse.seulementReseau().toString(), nombre(adresse.nbMachines()))
                : AdresseIpv6.courte(adresseV6.reseau()) + "/" + adresseV6.prefixe();
        new Historique(this).ajouter(Resultat.nouveau(Resultat.OUTIL_IP, saisie.getText().toString().trim(), resume, tout));
        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();   // message bref (cours p. 49)
    }

    // ---------- Découpage ----------

    private void decouper() {
        if (adresseV6 != null) {
            erreurDecoupage(getString(R.string.decoupage_ipv4_seulement));
            return;
        }
        if (adresse == null) {
            erreurDecoupage(getString(R.string.aide_ip));
            return;
        }
        try {
            List<AdresseIpv4> sousReseaux = adresse.decouper(
                    (int) Math.min(lireNombre(nombreSousReseaux), Integer.MAX_VALUE),
                    lireNombre(machinesParSousReseau));
            AdresseIpv4 premier = sousReseaux.get(0);
            // en-tête en gros, puis une ligne par sous-réseau (réseau en gras, plage de machines dessous)
            SpannableStringBuilder t = new SpannableStringBuilder();
            Bloc.enAvant(this, t, getString(R.string.decoupage),
                    getString(R.string.decoupage_valeur, sousReseaux.size(), premier.prefixe()), R.color.accent);
            Bloc.ligne(this, t, getString(R.string.machines_par_sous_reseau), nombre(premier.nbMachines()));
            for (AdresseIpv4 sr : sousReseaux) {
                Bloc.ligne(this, t, AdresseIpv4.texte(sr.premiereMachine()) + " – " + AdresseIpv4.texte(sr.derniereMachine()),
                        sr.seulementReseau().toString());
            }
            resultatsDecoupage.setText(t);
        } catch (AdresseIpv4.DecoupageException e) {
            switch (e.erreur) {
                case NOMBRE:
                    erreurDecoupage(getString(R.string.decoupage_nombre, AdresseIpv4.MAX_SOUS_RESEAUX));
                    break;
                case MACHINES:
                    erreurDecoupage(getString(R.string.decoupage_machines));
                    break;
                default:
                    erreurDecoupage(getString(R.string.decoupage_pas_la_place));
                    break;
            }
        }
    }

    private void erreurDecoupage(String texte) {
        resultatsDecoupage.setText(Bloc.erreur(this, texte));
    }

    // ---------- Petits outils ----------

    private void afficherAide(String texte) {
        message.setTextColor(ContextCompat.getColor(this, R.color.texte_secondaire));
        message.setText(texte);
    }

    private void afficherErreur(String texte) {
        message.setText(Bloc.erreur(this, texte));
    }

    /** Nombre tapé dans un champ, ou 0 si vide / pas un nombre. */
    private static long lireNombre(EditText champ) {
        try {
            return Long.parseLong(champ.getText().toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** 16777214 → "16 777 214" (selon la langue). */
    private static String nombre(long n) {
        return NumberFormat.getIntegerInstance().format(n);
    }

    private static int texteErreur(AdresseIpv4.Erreur e) {
        switch (e) {
            case PREFIXE:
                return R.string.erreur_prefixe;
            case MASQUE:
                return R.string.erreur_masque;
            default:
                return R.string.erreur_adresse;
        }
    }

    private static int texteType(AdresseIpv4.Type t) {
        switch (t) {
            case PRIVEE:
                return R.string.type_privee;
            case BOUCLAGE:
                return R.string.type_bouclage;
            case LIEN_LOCAL:
                return R.string.type_lien_local;
            case NAT_OPERATEUR:
                return R.string.type_nat_operateur;
            case MULTIDIFFUSION:
                return R.string.type_multidiffusion;
            case RESERVEE:
                return R.string.type_reservee;
            case CE_RESEAU:
                return R.string.type_ce_reseau;
            default:
                return R.string.type_publique;
        }
    }

    private static int texteTypeV6(AdresseIpv6.Type t) {
        switch (t) {
            case LOCALE_UNIQUE:
                return R.string.type6_locale_unique;
            case LIEN_LOCAL:
                return R.string.type_lien_local;
            case MULTIDIFFUSION:
                return R.string.type_multidiffusion;
            case BOUCLAGE:
                return R.string.type_bouclage;
            case NON_SPECIFIEE:
                return R.string.type6_non_specifiee;
            case DOCUMENTATION:
                return R.string.type6_documentation;
            case IPV4_MAPPEE:
                return R.string.type6_ipv4_mappee;
            default:
                return R.string.type6_globale;
        }
    }
}
