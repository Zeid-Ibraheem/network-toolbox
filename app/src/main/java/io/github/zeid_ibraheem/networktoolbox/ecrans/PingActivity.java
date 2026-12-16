package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.outils.ping.Ports;
import io.github.zeid_ibraheem.networktoolbox.outils.vitesse.Mesures;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/**
 * Ping (TCP) et test de ports d'une machine.
 * Réseau dans un thread d'arrière-plan + runOnUiThread (cours p. 45) ; sockets Java (hors cours).
 */
public class PingActivity extends AppCompatActivity {

    private static final String ETAT_RESULTAT = "resultat";
    private static final int ESSAIS = 5;          // 5 « ping »
    private static final int DELAI_PING = 3000;   // ms
    private static final int DELAI_PORT = 1500;   // ms par port

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private EditText hote;
    private EditText portPing;
    private EditText listePorts;
    private TextView resultat;
    private Button boutonPing;
    private Button boutonPorts;
    private Button boutonEnregistrer;
    private Map<String, String> lignes = new LinkedHashMap<>();
    private String resume = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ping);
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran
        Ecran.ressources(this, "R2.01", "R2.03");   // cours en lien, sous le titre

        hote = findViewById(R.id.saisie_hote);
        portPing = findViewById(R.id.saisie_port_ping);
        listePorts = findViewById(R.id.saisie_ports);
        resultat = findViewById(R.id.resultat_ping);
        boutonPing = findViewById(R.id.bouton_ping);
        boutonPorts = findViewById(R.id.bouton_ports);
        boutonEnregistrer = findViewById(R.id.bouton_enregistrer_ping);
        if (savedInstanceState == null) listePorts.setText(Ports.COURANTS);

        boutonPing.setOnClickListener(v -> ping());
        boutonPorts.setOnClickListener(v -> testerPorts());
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
        executor.shutdownNow();   // arrête un test en cours
    }

    /** Nom ou adresse tapé, ou null (message affiché). */
    private String lireHote() {
        String h = hote.getText().toString().trim();
        if (h.isEmpty() || h.contains(" ") || h.contains("/")) {
            erreur(getString(R.string.ping_hote_vide));
            return null;
        }
        return h;
    }

    private void commencer() {
        boutonPing.setEnabled(false);
        boutonPorts.setEnabled(false);
        boutonEnregistrer.setEnabled(false);
        resultat.setText(Bloc.attente(this, getString(R.string.en_cours)));
    }

    private void finir() {
        boutonPing.setEnabled(true);
        boutonPorts.setEnabled(true);
    }

    // ---------- Ping : 5 connexions TCP chronométrées ----------

    private void ping() {
        String h = lireHote();
        if (h == null) return;
        int port;
        try {
            port = Ports.lire(portPing.getText().toString()).get(0);
        } catch (Ports.ListeException e) {
            erreur(getString(R.string.ping_port_faux));
            return;
        }
        commencer();
        executor.execute(() -> {
            try {
                long debutDns = System.nanoTime();
                InetAddress ip = InetAddress.getByName(h);   // résolution DNS
                double dns = (System.nanoTime() - debutDns) / 1e6;
                double[] temps = new double[ESSAIS];
                int reussis = 0;
                for (int i = 0; i < ESSAIS; i++) {
                    try {
                        temps[reussis] = Ports.connecter(ip, port, DELAI_PING);
                        reussis++;
                    } catch (IOException e) {
                        // essai perdu
                    }
                }
                double[] mesures = Arrays.copyOf(temps, reussis);
                int n = reussis;
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    finir();
                    afficherPing(h, ip, port, dns, mesures, n);
                });
            } catch (UnknownHostException e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    finir();
                    erreur(getString(R.string.ping_inconnu, h));
                });
            }
        });
    }

    private void afficherPing(String h, InetAddress ip, int port, double dns, double[] temps, int reussis) {
        if (reussis == 0) {
            erreur(getString(R.string.ping_aucune_reponse, h, port));
            return;
        }
        double moyenne = Mesures.moyenne(temps);
        lignes = new LinkedHashMap<>();
        lignes.put(getString(R.string.ping_moyenne), ms(moyenne));
        lignes.put(getString(R.string.ping_adresse), ip.getHostAddress() + " · port " + port);
        lignes.put(getString(R.string.ping_min), ms(Mesures.minimum(temps)));
        lignes.put(getString(R.string.ping_max), ms(max(temps)));
        lignes.put(getString(R.string.ping_gigue), ms(Mesures.gigue(temps)));
        int perte = Ports.perte(reussis, ESSAIS);
        lignes.put(getString(R.string.ping_perte), (perte == 0 ? "✓ " : "! ") + perte + " % (" + reussis + "/" + ESSAIS + ")");
        lignes.put(getString(R.string.ping_dns), ms(dns));
        resume = h + " · " + ms(moyenne);

        // moins de 50 ms vert, moins de 150 ms orange, sinon rouge
        int couleur = moyenne < 50 ? R.color.bon : moyenne < 150 ? R.color.attention : R.color.probleme;
        Map<String, String> reste = new LinkedHashMap<>(lignes);
        reste.remove(getString(R.string.ping_moyenne));
        resultat.setText(Bloc.resultat(this, getString(R.string.ping_moyenne), ms(moyenne), couleur, reste));
        boutonEnregistrer.setEnabled(true);
    }

    // ---------- Ports : ouvert / fermé / filtré ----------

    private void testerPorts() {
        String h = lireHote();
        if (h == null) return;
        List<Integer> ports;
        try {
            ports = Ports.lire(listePorts.getText().toString());
        } catch (Ports.ListeException e) {
            erreur(getString(R.string.ports_liste_fausse, Ports.MAX_PORTS));
            return;
        }
        commencer();
        executor.execute(() -> {
            try {
                InetAddress ip = InetAddress.getByName(h);
                Map<Integer, Ports.Etat> etats = new LinkedHashMap<>();
                for (int p : ports) {
                    if (Thread.currentThread().isInterrupted()) return;   // écran fermé
                    etats.put(p, Ports.etat(ip, p, DELAI_PORT));
                }
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    finir();
                    afficherPorts(h, ip, etats);
                });
            } catch (UnknownHostException e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    finir();
                    erreur(getString(R.string.ping_inconnu, h));
                });
            }
        });
    }

    private void afficherPorts(String h, InetAddress ip, Map<Integer, Ports.Etat> etats) {
        int ouverts = 0;
        Map<String, String> l = new LinkedHashMap<>();
        for (Map.Entry<Integer, Ports.Etat> e : etats.entrySet()) {
            String service = Ports.service(e.getKey());
            String nom = e.getKey() + (service.isEmpty() ? "" : " · " + service);
            if (e.getValue() == Ports.Etat.OUVERT) ouverts++;
            l.put(nom, texteEtat(e.getValue()));
        }
        String total = getString(R.string.ports_total, ouverts, etats.size());
        lignes = new LinkedHashMap<>();
        lignes.put(getString(R.string.ports_ouverts), total);
        lignes.put(getString(R.string.ping_adresse), ip.getHostAddress());
        lignes.putAll(l);
        resume = h + " · " + total;
        Map<String, String> reste = new LinkedHashMap<>(lignes);
        reste.remove(getString(R.string.ports_ouverts));
        resultat.setText(Bloc.resultat(this, getString(R.string.ports_ouverts), total, R.color.accent, reste));
        boutonEnregistrer.setEnabled(true);
    }

    /** ✓ ouvert (vert), ✗ fermé (rouge), ! filtré (orange) : couleurs données par Bloc. */
    private String texteEtat(Ports.Etat e) {
        switch (e) {
            case OUVERT:
                return "✓ " + getString(R.string.port_ouvert);
            case FERME:
                return "✗ " + getString(R.string.port_ferme);
            default:
                return "! " + getString(R.string.port_filtre);
        }
    }

    private void erreur(String texte) {
        boutonEnregistrer.setEnabled(false);
        resultat.setText(Bloc.erreur(this, texte));
    }

    private void enregistrer() {
        new Historique(this).ajouter(Resultat.nouveau(Resultat.OUTIL_PING, hote.getText().toString().trim(), resume, lignes));
        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();
    }

    private static String ms(double v) {
        return String.format(Locale.getDefault(), "%.1f ms", v);
    }

    private static double max(double[] t) {
        double m = 0;
        for (double v : t) m = Math.max(m, v);
        return m;
    }
}
