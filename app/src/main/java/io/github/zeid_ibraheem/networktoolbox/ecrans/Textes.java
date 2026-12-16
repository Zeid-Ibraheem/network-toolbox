package io.github.zeid_ibraheem.networktoolbox.ecrans;

import org.json.JSONException;

import java.net.SocketTimeoutException;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.reseau.Reseau;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/** Petites correspondances → texte à afficher (ressources string, cours p. 19). */
public final class Textes {

    private Textes() {
    }

    /** Nom de l'outil, pour l'historique. */
    public static int nomOutil(String outil) {
        switch (outil) {
            case Resultat.OUTIL_IP:
                return R.string.outil_ip;
            case Resultat.OUTIL_DOMAINE:
                return R.string.outil_domaine;
            case Resultat.OUTIL_ANTENNES:
                return R.string.outil_antennes;
            case Resultat.OUTIL_CALCULS:
                return R.string.outil_calculs;
            case Resultat.OUTIL_FAILLES:
                return R.string.outil_failles;
            case Resultat.OUTIL_VITESSE:
                return R.string.outil_vitesse;
            case Resultat.OUTIL_WIFI:
                return R.string.outil_wifi;
            case Resultat.OUTIL_PING:
                return R.string.outil_ping;
            case Resultat.OUTIL_SITE:
                return R.string.outil_site;
            default:
                return R.string.resultat;
        }
    }

    /** Erreur réseau → phrase simple. L'appli ne doit pas planter (cours p. 43). */
    public static int erreur(Exception e) {
        if (e instanceof SocketTimeoutException) return R.string.erreur_lent;
        if (e instanceof Reseau.ErreurServeur) return R.string.erreur_serveur;
        if (e instanceof JSONException) return R.string.erreur_reponse;
        return R.string.erreur_connexion;
    }
}
