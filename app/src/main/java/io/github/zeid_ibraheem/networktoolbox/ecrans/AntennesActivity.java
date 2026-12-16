package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.outils.antennes.LecteurCellule;
import io.github.zeid_ibraheem.networktoolbox.outils.antennes.OpenCellId;
import io.github.zeid_ibraheem.networktoolbox.outils.antennes.QualiteSignal;
import io.github.zeid_ibraheem.networktoolbox.reseau.Reseau;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Reglages;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/**
 * Antennes mobiles : signal de l'antenne utilisée (4G/5G), puis sa position avec OpenCelliD.
 * Android demande la permission de localisation pour lire les antennes (hors cours : demande à l'exécution).
 */
public class AntennesActivity extends AppCompatActivity {

    private int couleurSignal = R.color.accent;   // couleur du signal mis en avant
    private static final int CODE_PERMISSION = 1;
    private static final String ETAT_RESULTAT = "resultat";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private TextView resultat;
    private Button boutonCarte;
    private Button boutonEnregistrer;
    private Map<String, String> lignes = new LinkedHashMap<>();
    private String resume = "";
    private OpenCellId.Position position;   // null tant qu'on ne la connaît pas

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_antennes);
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran
        Ecran.ressources(this, "R3.06", "R3.07");   // cours en lien, sous le titre

        resultat = findViewById(R.id.resultat_antennes);
        boutonCarte = findViewById(R.id.bouton_carte);
        boutonEnregistrer = findViewById(R.id.bouton_enregistrer_antennes);
        findViewById(R.id.bouton_mesurer).setOnClickListener(v -> mesurer());
        boutonCarte.setOnClickListener(v -> ouvrirCarte());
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

    /** 1. permission  2. lecture de l'antenne  3. position (si clé OpenCelliD). */
    private void mesurer() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            // Android affiche sa fenêtre « Autoriser la localisation ? »
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, CODE_PERMISSION);
            return;
        }
        TelephonyManager tm = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);
        LecteurCellule.Cellule c = tm == null ? null : LecteurCellule.lire(tm);
        if (c == null) {
            erreur(getString(R.string.antennes_aucune));
            return;
        }
        afficherSignal(c, tm.getNetworkOperatorName());
        chercherPosition(c);
    }

    /** Réponse de l'utilisateur à la fenêtre de permission. */
    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] permissions, @NonNull int[] reponses) {
        super.onRequestPermissionsResult(code, permissions, reponses);
        if (code != CODE_PERMISSION) return;
        if (reponses.length > 0 && reponses[0] == PackageManager.PERMISSION_GRANTED) mesurer();
        else erreur(getString(R.string.antennes_permission_refusee));
    }

    private void afficherSignal(LecteurCellule.Cellule c, String operateur) {
        lignes = new LinkedHashMap<>();
        position = null;
        boutonCarte.setEnabled(false);
        lignes.put(getString(R.string.ant_reseau), c.generation + (operateur == null || operateur.isEmpty() ? "" : " · " + operateur));
        if (QualiteSignal.valide(c.rsrp)) {
            lignes.put(getString(R.string.ant_rsrp), c.rsrp + " dBm · " + getString(texteNiveau(QualiteSignal.depuisRsrp(c.rsrp))));
        } else if (QualiteSignal.valide(c.dbm)) {
            lignes.put(getString(R.string.ant_force), c.dbm + " dBm");
        }
        if (QualiteSignal.valide(c.rsrq)) lignes.put(getString(R.string.ant_rsrq), c.rsrq + " dB");
        if (QualiteSignal.valide(c.sinr)) lignes.put(getString(R.string.ant_sinr), c.sinr + " dB");
        if (QualiteSignal.valide(c.mcc) && QualiteSignal.valide(c.mnc)) lignes.put(getString(R.string.ant_mcc_mnc), c.mcc + " / " + c.mnc);
        if (c.zone != Long.MAX_VALUE) lignes.put(getString(R.string.ant_zone), String.valueOf(c.zone));
        if (c.id != Long.MAX_VALUE) lignes.put(getString(R.string.ant_cellule), String.valueOf(c.id));
        if (QualiteSignal.valide(c.canal)) lignes.put(getString(R.string.ant_canal), String.valueOf(c.canal));
        resume = lignes.get(getString(R.string.ant_reseau));
        couleurSignal = QualiteSignal.valide(c.rsrp) ? couleurNiveau(QualiteSignal.depuisRsrp(c.rsrp)) : R.color.accent;
        afficher();
        boutonEnregistrer.setEnabled(true);
    }

    /** Position de l'antenne : requête OpenCelliD dans le thread d'arrière-plan (cours p. 45). */
    private void chercherPosition(LecteurCellule.Cellule c) {
        String cle = new Reglages(this).cleOpenCellId();
        if (c.radio.isEmpty() || c.id == Long.MAX_VALUE || c.zone == Long.MAX_VALUE
                || !QualiteSignal.valide(c.mcc) || !QualiteSignal.valide(c.mnc)) {
            return;   // 2G/3G ou identifiants inconnus : pas de recherche
        }
        if (cle.isEmpty()) {
            lignes.put(getString(R.string.ant_position), getString(R.string.antennes_pas_de_cle));
            afficher();
            return;
        }
        String url = OpenCellId.url(cle, c.mcc, c.mnc, c.zone, c.id, c.radio);
        executor.execute(() -> {
            try {
                OpenCellId.Position p = OpenCellId.lire(Reseau.telecharger(url));
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    if (p == null) {
                        lignes.put(getString(R.string.ant_position), getString(R.string.antennes_inconnue));
                    } else {
                        position = p;
                        lignes.put(getString(R.string.ant_position), String.format(Locale.US, "%.5f, %.5f", p.latitude, p.longitude));
                        lignes.put(getString(R.string.ant_portee), getString(R.string.antennes_portee, p.portee, p.mesures));
                        boutonCarte.setEnabled(true);
                    }
                    afficher();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    lignes.put(getString(R.string.ant_position), getString(Textes.erreur(e)));
                    afficher();
                });
            }
        });
    }

    /**
     * Intent implicite (cours p. 37-38) : ouvre Google Maps dans le navigateur, sur la position de l'antenne.
     * setSelector(navigateur) : toujours le navigateur, même si une appli de cartes est installée.
     */
    private void ouvrirCarte() {
        if (position == null) return;
        String coord = String.format(Locale.US, "%.6f,%.6f", position.latitude, position.longitude);
        Intent carte = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + coord));
        carte.addCategory(Intent.CATEGORY_BROWSABLE);
        carte.setSelector(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER));
        try {
            startActivity(carte);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.antennes_pas_de_carte, Toast.LENGTH_SHORT).show();
        }
    }

    private void enregistrer() {
        new Historique(this).ajouter(Resultat.nouveau(Resultat.OUTIL_ANTENNES, getString(R.string.outil_antennes), resume, lignes));
        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();
    }

    /** Le signal (RSRP) en gros, coloré selon son niveau ; sinon la 1re ligne. */
    private void afficher() {
        String cleSignal = getString(R.string.ant_rsrp);
        if (lignes.containsKey(cleSignal)) {
            Map<String, String> reste = new LinkedHashMap<>(lignes);
            String signal = reste.remove(cleSignal);
            resultat.setText(Bloc.resultat(this, cleSignal, signal, couleurSignal, reste));
        } else {
            resultat.setText(Bloc.resultat(this, lignes));
        }
    }

    /** Excellent / bon → vert, moyen → orange, faible → rouge. */
    private static int couleurNiveau(QualiteSignal.Niveau n) {
        switch (n) {
            case EXCELLENT:
            case BON:
                return R.color.bon;
            case MOYEN:
                return R.color.attention;
            default:
                return R.color.probleme;
        }
    }

    private void erreur(String texte) {
        boutonEnregistrer.setEnabled(false);
        boutonCarte.setEnabled(false);
        resultat.setText(Bloc.erreur(this, texte));
    }

    private static int texteNiveau(QualiteSignal.Niveau n) {
        switch (n) {
            case EXCELLENT:
                return R.string.niveau_excellent;
            case BON:
                return R.string.niveau_bon;
            case MOYEN:
                return R.string.niveau_moyen;
            default:
                return R.string.niveau_faible;
        }
    }
}
