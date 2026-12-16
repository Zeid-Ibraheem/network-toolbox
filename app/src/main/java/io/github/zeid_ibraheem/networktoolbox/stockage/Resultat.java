package io.github.zeid_ibraheem.networktoolbox.stockage;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Un résultat enregistré, quel que soit l'outil. */
public final class Resultat {

    public static final String OUTIL_IP = "ip";
    public static final String OUTIL_DOMAINE = "domaine";
    public static final String OUTIL_ANTENNES = "antennes";
    public static final String OUTIL_CALCULS = "calculs";
    public static final String OUTIL_FAILLES = "failles";
    public static final String OUTIL_VITESSE = "vitesse";
    public static final String OUTIL_WIFI = "wifi";
    public static final String OUTIL_PING = "ping";
    public static final String OUTIL_SITE = "site";

    public final String id;
    public final String outil;
    public final long date;        // en millisecondes
    public final String saisie;    // ce que l'utilisateur a tapé
    public final String resume;    // une ligne, pour la liste
    /** nom → valeur, dans l'ordre d'affichage (LinkedHashMap garde l'ordre). */
    public final Map<String, String> lignes;

    public Resultat(String id, String outil, long date, String saisie, String resume, Map<String, String> lignes) {
        this.id = id;
        this.outil = outil;
        this.date = date;
        this.saisie = saisie;
        this.resume = resume;
        this.lignes = new LinkedHashMap<>(lignes);
    }

    /** Nouveau résultat : identifiant unique, daté de maintenant. */
    public static Resultat nouveau(String outil, String saisie, String resume, Map<String, String> lignes) {
        return new Resultat(UUID.randomUUID().toString(), outil, System.currentTimeMillis(), saisie, resume, lignes);
    }

    /** Tout le résultat en texte, pour le partage. */
    public String enTexte(String nomOutil, String dateTexte) {
        StringBuilder t = new StringBuilder(nomOutil + " · " + dateTexte + "\n" + saisie + "\n");
        for (Map.Entry<String, String> l : lignes.entrySet()) {
            t.append(l.getKey()).append(" : ").append(l.getValue()).append('\n');
        }
        return t.toString().trim();
    }
}
