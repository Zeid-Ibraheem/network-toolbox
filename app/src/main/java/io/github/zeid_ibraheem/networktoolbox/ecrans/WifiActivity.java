package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.outils.wifi.CanalWifi;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/**
 * Le Wi-Fi auquel le téléphone est connecté : signal, bande, canal, norme, débit du lien, IP, passerelle, DNS.
 * Pas d'Internet : tout vient d'Android (WifiManager, ConnectivityManager, hors cours).
 * Android ne donne le nom du réseau qu'avec la permission de localisation.
 */
public class WifiActivity extends AppCompatActivity {

    private static final int CODE_PERMISSION = 2;
    private static final String ETAT_RESULTAT = "resultat";

    private TextView resultat;
    private Button boutonEnregistrer;
    private Map<String, String> lignes = new LinkedHashMap<>();
    private String resume = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wifi);
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran
        Ecran.ressources(this, "R1.03", "R3.07");   // cours en lien, sous le titre

        resultat = findViewById(R.id.resultat_wifi);
        boutonEnregistrer = findViewById(R.id.bouton_enregistrer_wifi);
        findViewById(R.id.bouton_mesurer_wifi).setOnClickListener(v -> demander());
        boutonEnregistrer.setOnClickListener(v -> enregistrer());
        if (savedInstanceState != null) resultat.setText(savedInstanceState.getCharSequence(ETAT_RESULTAT, ""));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putCharSequence(ETAT_RESULTAT, resultat.getText());
    }

    /** Permission de localisation (pour le nom du réseau), puis mesure. */
    private void demander() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, CODE_PERMISSION);
            return;
        }
        mesurer();
    }

    /** Refus : on mesure quand même, sans le nom du réseau. */
    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] permissions, @NonNull int[] reponses) {
        super.onRequestPermissionsResult(code, permissions, reponses);
        if (code == CODE_PERMISSION) mesurer();
    }

    @SuppressWarnings("deprecation")   // getConnectionInfo : toujours la façon la plus simple de lire le Wi-Fi actuel
    private void mesurer() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        Network reseau = cm == null ? null : cm.getActiveNetwork();
        NetworkCapabilities capacites = reseau == null ? null : cm.getNetworkCapabilities(reseau);
        if (capacites == null || !capacites.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            erreur(getString(R.string.wifi_pas_connecte));
            return;
        }
        WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiInfo info = wm == null ? null : wm.getConnectionInfo();
        if (info == null) {
            erreur(getString(R.string.wifi_pas_connecte));
            return;
        }

        lignes = new LinkedHashMap<>();
        int rssi = info.getRssi();
        CanalWifi.Niveau niveau = CanalWifi.niveau(rssi);
        String signal = rssi + " dBm · " + getString(texteNiveau(niveau));

        String nom = CanalWifi.nomReseau(info.getSSID());
        lignes.put(getString(R.string.wifi_reseau), nom.isEmpty() ? getString(R.string.wifi_nom_cache) : nom);
        // sans la permission de localisation, Android remplace la borne par une fausse adresse : on ne l'affiche pas
        boolean localisation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        String borne = info.getBSSID();
        if (localisation && borne != null) lignes.put(getString(R.string.wifi_borne), borne);

        int mhz = info.getFrequency();
        int canal = CanalWifi.canal(mhz);
        lignes.put(getString(R.string.wifi_bande), getString(R.string.wifi_bande_valeur, CanalWifi.bande(mhz),
                canal < 0 ? "?" : String.valueOf(canal), mhz));
        if (Build.VERSION.SDK_INT >= 30) lignes.put(getString(R.string.wifi_norme), norme(info.getWifiStandard()));
        lignes.put(getString(R.string.wifi_vitesse_lien), info.getLinkSpeed() + " Mbit/s");

        // adresses : LinkProperties du réseau Wi-Fi
        LinkProperties lp = cm.getLinkProperties(reseau);
        if (lp != null) {
            List<String> ipv4 = new ArrayList<>();
            List<String> ipv6 = new ArrayList<>();
            for (LinkAddress a : lp.getLinkAddresses()) {
                InetAddress ip = a.getAddress();
                if (ip instanceof Inet4Address) ipv4.add(ip.getHostAddress() + "/" + a.getPrefixLength());
                else if (!ip.isLinkLocalAddress()) ipv6.add(ip.getHostAddress());
            }
            if (!ipv4.isEmpty()) lignes.put(getString(R.string.wifi_ipv4), TextUtils.join("\n", ipv4));
            if (!ipv6.isEmpty()) lignes.put(getString(R.string.wifi_ipv6), TextUtils.join("\n", ipv6));
            for (RouteInfo r : lp.getRoutes()) {
                if (r.isDefaultRoute() && r.getGateway() instanceof Inet4Address) {
                    lignes.put(getString(R.string.wifi_passerelle), r.getGateway().getHostAddress());
                    break;
                }
            }
            List<String> dns = new ArrayList<>();
            for (InetAddress d : lp.getDnsServers()) dns.add(d.getHostAddress());
            if (!dns.isEmpty()) lignes.put(getString(R.string.wifi_dns), TextUtils.join("\n", dns));
        }

        resume = (nom.isEmpty() ? "Wi-Fi" : nom) + " · " + signal;
        lignes.put(getString(R.string.wifi_signal), signal);   // gardé aussi dans l'historique
        Map<String, String> reste = new LinkedHashMap<>(lignes);
        reste.remove(getString(R.string.wifi_signal));
        resultat.setText(Bloc.resultat(this, getString(R.string.wifi_signal), signal, couleurNiveau(niveau), reste));
        boutonEnregistrer.setEnabled(true);
    }

    private void erreur(String texte) {
        boutonEnregistrer.setEnabled(false);
        resultat.setText(Bloc.erreur(this, texte));
    }

    private void enregistrer() {
        new Historique(this).ajouter(Resultat.nouveau(Resultat.OUTIL_WIFI, getString(R.string.outil_wifi), resume, lignes));
        Toast.makeText(this, R.string.enregistre, Toast.LENGTH_SHORT).show();
    }

    /** Numéro de norme d'Android → nom commercial (Wi-Fi 4, 5, 6, 7). */
    private String norme(int standard) {
        switch (standard) {
            case 4:
                return "Wi-Fi 4 (802.11n)";
            case 5:
                return "Wi-Fi 5 (802.11ac)";
            case 6:
                return "Wi-Fi 6 (802.11ax)";
            case 8:
                return "Wi-Fi 7 (802.11be)";
            case 1:
                return "802.11a/b/g";
            default:
                return getString(R.string.inconnu);
        }
    }

    private static int texteNiveau(CanalWifi.Niveau n) {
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

    private static int couleurNiveau(CanalWifi.Niveau n) {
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
}
