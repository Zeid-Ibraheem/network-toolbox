package io.github.zeid_ibraheem.networktoolbox.ecrans.calculs;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.LinkedHashMap;
import java.util.Map;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.ecrans.Bloc;
import io.github.zeid_ibraheem.networktoolbox.ecrans.Ecran;
import io.github.zeid_ibraheem.networktoolbox.ecrans.Ressources;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/**
 * Écran commun à tous les calculateurs : reçoit l'id dans l'Intent (cours p. 39),
 * affiche les champs utiles et cache les autres (View.GONE).
 */
public class CalculActivity extends AppCompatActivity {

    public static final String EXTRA_CALCUL = "calcul";
    private static final String ETAT_RESULTAT = "resultat";   // rotation (cours p. 22)

    // 10 champs max : libellé + saisie, déclarés dans activity_calcul.xml
    private static final int[] LIBELLES = {R.id.libelle_1, R.id.libelle_2, R.id.libelle_3, R.id.libelle_4,
            R.id.libelle_5, R.id.libelle_6, R.id.libelle_7, R.id.libelle_8, R.id.libelle_9, R.id.libelle_10};
    private static final int[] SAISIES = {R.id.saisie_1, R.id.saisie_2, R.id.saisie_3, R.id.saisie_4,
            R.id.saisie_5, R.id.saisie_6, R.id.saisie_7, R.id.saisie_8, R.id.saisie_9, R.id.saisie_10};

    private Calculateur calculateur;
    private final EditText[] saisies = new EditText[SAISIES.length];
    private TextView resultat;
    private Button boutonEnregistrer;
    private Map<String, String> lignes = new LinkedHashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calcul);
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran

        calculateur = Calculateurs.trouver(getIntent().getStringExtra(EXTRA_CALCUL));
        if (calculateur == null) {
            finish();   // id inconnu : on revient en arrière
            return;
        }
        setTitle(calculateur.titre);
        Ecran.ressources(this, Ressources.dans(getString(calculateur.description)));   // codes écrits dans la description
        ((TextView) findViewById(R.id.description_calcul)).setText(calculateur.description);
        resultat = findViewById(R.id.resultat_calcul);
        boutonEnregistrer = findViewById(R.id.bouton_enregistrer_calcul);

        for (int i = 0; i < SAISIES.length; i++) {
            TextView libelle = findViewById(LIBELLES[i]);
            saisies[i] = findViewById(SAISIES[i]);
            if (i >= calculateur.champs.length) {
                // champ pas utilisé par ce calculateur
                libelle.setVisibility(View.GONE);
                saisies[i].setVisibility(View.GONE);
                continue;
            }
            Champ champ = calculateur.champs[i];
            String nom = getString(champ.nom);
            libelle.setText(champ.unite.isEmpty() ? nom : nom + " (" + champ.unite + ")");
            if (champ.texte) saisies[i].setInputType(InputType.TYPE_CLASS_TEXT);
            // valeur par défaut seulement au premier lancement (après rotation, le champ garde sa saisie)
            if (savedInstanceState == null) saisies[i].setText(champ.defaut);
        }

        findViewById(R.id.bouton_calculer).setOnClickListener(v -> calculer());
        boutonEnregistrer.setOnClickListener(v -> enregistrer());

        if (savedInstanceState != null) resultat.setText(savedInstanceState.getCharSequence(ETAT_RESULTAT, ""));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (resultat != null) outState.putCharSequence(ETAT_RESULTAT, resultat.getText());
    }

    private void calculer() {
        String[] textes = new String[calculateur.champs.length];
        for (int i = 0; i < textes.length; i++) textes[i] = saisies[i].getText().toString();

        boutonEnregistrer.setEnabled(false);
        try {
            lignes = calculateur.calcul.faire(this, textes);
        } catch (Calculateur.ErreurSaisie e) {
            erreur(getString(e.message));
            return;
        } catch (IllegalArgumentException e) {
            erreur(getString(R.string.calc_hors_domaine));   // ex. distance nulle, log d'un négatif
            return;
        }
        resultat.setText(Bloc.resultat(this, lignes));   // 1er résultat en gros
        boutonEnregistrer.setEnabled(true);
    }

    private void erreur(String texte) {
        lignes = new LinkedHashMap<>();
        resultat.setText(Bloc.erreur(this, texte));
    }

    /** Saisie + résultats dans l'historique (cours p. 47). */
    private void enregistrer() {
        StringBuilder saisie = new StringBuilder();
        for (int i = 0; i < calculateur.champs.length; i++) {
            if (i > 0) saisie.append(" · ");
            saisie.append(getString(calculateur.champs[i].nom)).append(" = ").append(saisies[i].getText().toString().trim());
        }
        // résumé : titre + première valeur calculée
        String premiere = lignes.isEmpty() ? "" : lignes.values().iterator().next();
        String resume = getString(calculateur.titre) + " : " + premiere;
        new Historique(this).ajouter(Resultat.nouveau(Resultat.OUTIL_CALCULS, saisie.toString(), resume, lignes));
        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();
    }
}
