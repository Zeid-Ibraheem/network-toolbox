package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.outils.ip.AdresseIpv4;

/**
 * Une fiche : le contenu vient de res/values/strings.xml (tableaux string-array, traduits),
 * chaque ligne au format "valeur|explication". La fiche des masques est calculée.
 */
public class FicheActivity extends AppCompatActivity {

    public static final String EXTRA_FICHE = "fiche";
    public static final String PORTS = "ports";
    public static final String MASQUES = "masques";
    public static final String OSI = "osi";
    public static final String HTTP = "http";
    public static final String BANDES = "bandes";
    public static final String WIFI = "wifi";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fiche);
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran

        String fiche = getIntent().getStringExtra(EXTRA_FICHE);
        if (fiche == null) fiche = PORTS;
        SpannableStringBuilder t = new SpannableStringBuilder();
        switch (fiche) {
            case MASQUES:
                setTitle(R.string.fiche_masques);
                masques(t);
                break;
            case OSI:
                setTitle(R.string.fiche_osi);
                lignes(t, R.array.fiche_osi);
                break;
            case HTTP:
                setTitle(R.string.fiche_http);
                lignes(t, R.array.fiche_http);
                break;
            case BANDES:
                setTitle(R.string.fiche_bandes);
                lignes(t, R.array.fiche_bandes);
                break;
            case WIFI:
                setTitle(R.string.fiche_wifi);
                lignes(t, R.array.fiche_wifi);
                break;
            default:
                setTitle(R.string.fiche_ports);
                lignes(t, R.array.fiche_ports);
                break;
        }
        ((TextView) findViewById(R.id.contenu_fiche)).setText(t);
        Ecran.ressources(this, coursDe(fiche));
    }

    /** Ressources du BUT en lien avec chaque fiche. */
    private static String[] coursDe(String fiche) {
        switch (fiche) {
            case MASQUES:
            case OSI:
                return new String[]{"R1.02"};
            case BANDES:
                return new String[]{"R3.06", "R3.07"};
            case WIFI:
                return new String[]{"R1.03", "R3.07"};
            default:
                return new String[]{"R2.03"};   // ports, HTTP
        }
    }

    /** Chaque ligne "valeur|explication" → valeur en gras, explication en petit gris au-dessus. */
    private void lignes(SpannableStringBuilder t, int tableau) {
        for (String ligne : getResources().getStringArray(tableau)) {
            int barre = ligne.indexOf('|');
            Bloc.ligne(this, t, ligne.substring(barre + 1), ligne.substring(0, barre));
        }
    }

    /** /8 à /32 : masque et nombre de machines, calculés avec AdresseIpv4. */
    private void masques(SpannableStringBuilder t) {
        for (int prefixe = 8; prefixe <= 32; prefixe++) {
            AdresseIpv4 a = new AdresseIpv4(0, prefixe);
            Bloc.ligne(this, t, getString(R.string.fiche_machines, a.nbMachines()),
                    "/" + prefixe + "  " + AdresseIpv4.texte(a.masque()));
        }
    }
}
