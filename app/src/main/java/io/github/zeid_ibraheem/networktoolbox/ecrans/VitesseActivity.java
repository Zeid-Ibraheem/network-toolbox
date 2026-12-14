package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.outils.vitesse.Mesures;
import io.github.zeid_ibraheem.networktoolbox.reseau.Reseau;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/**
 * Test de débit : temps de réponse (5 essais), gigue, puis téléchargement d'un fichier de taille connue.
 * Débit = taille / durée. Serveur de test public de Cloudflare.
 */
public class VitesseActivity extends AppCompatActivity {

    private static final String URL_TEST = "https://speed.cloudflare.com/__down?bytes=";
    private static final int ESSAIS = 5;
    private static final String ETAT_RESULTAT = "resultat";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private EditText taille;
    private TextView resultat;
    private Button boutonLancer;
    private Button boutonEnregistrer;
    private Map<String, String> lignes = new LinkedHashMap<>();
    private String resume = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vitesse);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        taille = findViewById(R.id.taille_test);
        resultat = findViewById(R.id.resultat_vitesse);
        boutonLancer = findViewById(R.id.bouton_lancer);
        boutonEnregistrer = findViewById(R.id.bouton_enregistrer_vitesse);
        boutonLancer.setOnClickListener(v -> lancer());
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

    private void lancer() {
        int mo;
        try {
            mo = Integer.parseInt(taille.getText().toString().trim());
        } catch (NumberFormatException e) {
            mo = 0;
        }
        if (mo < 1 || mo > 100) {
            erreur(getString(R.string.vitesse_taille_invalide));
            return;
        }
        long octets = mo * 1_000_000L;
        String connexion = typeConnexion();
        boutonLancer.setEnabled(false);
        boutonEnregistrer.setEnabled(false);
        resultat.setTextColor(ContextCompat.getColor(this, R.color.texte_secondaire));
        resultat.setText(R.string.en_cours);

        executor.execute(() -> {
            try {
                // 1. temps de réponse : 5 petites requêtes chronométrées
                double[] temps = new double[ESSAIS];
                for (int i = 0; i < ESSAIS; i++) {
                    long debut = System.nanoTime();
                    Reseau.compterOctets(URL_TEST + "0");
                    temps[i] = (System.nanoTime() - debut) / 1e6;   // en ms
                }
                // 2. téléchargement chronométré
                long debut = System.nanoTime();
                long recus = Reseau.compterOctets(URL_TEST + octets);
                long duree = System.nanoTime() - debut;
                double vitesse = Mesures.mbitParSeconde(recus, duree);
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonLancer.setEnabled(true);
                    afficher(connexion, temps, vitesse, recus);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    boutonLancer.setEnabled(true);
                    erreur(getString(Textes.erreur(e)));
                });
            }
        });
    }

    private void afficher(String connexion, double[] temps, double vitesse, long recus) {
        lignes = new LinkedHashMap<>();
        lignes.put(getString(R.string.vit_connexion), connexion);
        lignes.put(getString(R.string.vit_reponse_min), ms(Mesures.minimum(temps)));
        lignes.put(getString(R.string.vit_reponse_moyenne), ms(Mesures.moyenne(temps)));
        lignes.put(getString(R.string.vit_gigue), ms(Mesures.gigue(temps)));
        lignes.put(getString(R.string.vit_descendant), String.format(Locale.getDefault(), "%.1f Mbit/s", vitesse));
        lignes.put(getString(R.string.vit_donnees), String.format(Locale.getDefault(), "%.1f Mo", recus / 1e6));
        resume = connexion + " · " + lignes.get(getString(R.string.vit_descendant));
        StringBuilder t = new StringBuilder();
        for (Map.Entry<String, String> l : lignes.entrySet()) t.append(l.getKey()).append(" : ").append(l.getValue()).append('\n');
        resultat.setTextColor(ContextCompat.getColor(this, R.color.texte));
        resultat.setText(t.toString().trim());
        boutonEnregistrer.setEnabled(true);
    }

    /** Wi-Fi, données mobiles ou autre (ConnectivityManager, hors cours). */
    private String typeConnexion() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        Network reseau = cm == null ? null : cm.getActiveNetwork();
        NetworkCapabilities cap = reseau == null ? null : cm.getNetworkCapabilities(reseau);
        if (cap == null) return getString(R.string.vit_aucune);
        if (cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return getString(R.string.vit_wifi);
        if (cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) return getString(R.string.vit_mobile);
        return getString(R.string.vit_autre);
    }

    private static String ms(double valeur) {
        return String.format(Locale.getDefault(), "%.0f ms", valeur);
    }

    private void erreur(String texte) {
        resultat.setTextColor(ContextCompat.getColor(this, R.color.probleme));
        resultat.setText(texte);
    }

    private void enregistrer() {
        new Historique(this).ajouter(Resultat.nouveau(Resultat.OUTIL_VITESSE, taille.getText().toString().trim() + " Mo", resume, lignes));
        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();
    }
}
