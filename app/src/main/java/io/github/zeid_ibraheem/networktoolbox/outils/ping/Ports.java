package io.github.zeid_ibraheem.networktoolbox.outils.ping;

import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * « Ping » TCP et test de ports.
 * Le vrai ping (ICMP) demande des droits qu'une appli n'a pas : on chronomètre l'ouverture d'une
 * connexion TCP sur un port (la poignée de main SYN → SYN-ACK = un aller-retour).
 */
public final class Ports {

    /** État d'un port : ouvert (connexion acceptée), fermé (refusée), filtré (pas de réponse : pare-feu). */
    public enum Etat { OUVERT, FERME, FILTRE }

    /** Ports testés si on ne donne rien. */
    public static final String COURANTS = "21, 22, 23, 25, 53, 80, 110, 143, 443, 445, 3389, 8080";

    /** Au plus 50 ports par test : c'est un outil de vérification, pas un scanner. */
    public static final int MAX_PORTS = 50;

    /** Liste invalide (texte → message dans l'activité). */
    public static final class ListeException extends Exception {
        private static final long serialVersionUID = 1L;

        ListeException(String raison) {
            super(raison);
        }
    }

    private Ports() {
    }

    /** "22, 80,443 8000-8010" → ports triés, sans doublons. */
    public static List<Integer> lire(String texte) throws ListeException {
        TreeSet<Integer> ports = new TreeSet<>();
        for (String morceau : texte.trim().split("[,;\\s]+")) {
            if (morceau.isEmpty()) continue;
            String[] bornes = morceau.split("-", -1);
            if (bornes.length > 2) throw new ListeException("format");
            int debut = port(bornes[0]);
            int fin = bornes.length == 2 ? port(bornes[1]) : debut;
            if (fin < debut) throw new ListeException("ordre");
            if (fin - debut >= MAX_PORTS) throw new ListeException("trop");
            for (int p = debut; p <= fin; p++) ports.add(p);
            if (ports.size() > MAX_PORTS) throw new ListeException("trop");
        }
        if (ports.isEmpty()) throw new ListeException("vide");
        return new ArrayList<>(ports);
    }

    private static int port(String t) throws ListeException {
        try {
            int p = Integer.parseInt(t.trim());
            if (p < 1 || p > 65535) throw new ListeException("plage");
            return p;
        } catch (NumberFormatException e) {
            throw new ListeException("format");
        }
    }

    /** Ouvre puis ferme une connexion TCP ; renvoie la durée en millisecondes. Lent : thread d'arrière-plan. */
    public static double connecter(InetAddress adresse, int port, int delaiMs) throws IOException {
        long debut = System.nanoTime();
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(adresse, port), delaiMs);
        }
        return (System.nanoTime() - debut) / 1e6;
    }

    /** Teste un port et donne son état. */
    public static Etat etat(InetAddress adresse, int port, int delaiMs) {
        try {
            connecter(adresse, port, delaiMs);
            return Etat.OUVERT;
        } catch (ConnectException e) {
            return Etat.FERME;     // la machine a répondu « non » (RST)
        } catch (SocketTimeoutException e) {
            return Etat.FILTRE;    // aucune réponse : pare-feu ou machine absente
        } catch (IOException e) {
            return Etat.FILTRE;
        }
    }

    /** Nom du service habituel sur ce port, ou "". */
    public static String service(int port) {
        switch (port) {
            case 20: case 21: return "FTP";
            case 22: return "SSH";
            case 23: return "Telnet";
            case 25: return "SMTP";
            case 53: return "DNS";
            case 80: return "HTTP";
            case 110: return "POP3";
            case 143: return "IMAP";
            case 389: return "LDAP";
            case 443: return "HTTPS";
            case 445: return "SMB";
            case 465: case 587: return "SMTP (envoi)";
            case 993: return "IMAPS";
            case 995: return "POP3S";
            case 1194: return "OpenVPN";
            case 3306: return "MySQL";
            case 3389: return "RDP";
            case 5432: return "PostgreSQL";
            case 5060: return "SIP";
            case 8080: case 8443: return "HTTP (alt.)";
            default: return "";
        }
    }

    /** Taux de perte en % : essais sans réponse / essais. */
    public static int perte(int reussis, int essais) {
        return essais == 0 ? 0 : Math.round(100f * (essais - reussis) / essais);
    }
}
