package io.github.zeid_ibraheem.networktoolbox.outils.ip;

import java.util.ArrayList;
import java.util.List;

/**
 * Adresse IPv4 + préfixe, et tous les calculs (cours de réseau : masque, réseau, diffusion).
 * Java pur, aucune classe Android : testable sur un PC (voir AdresseIpv4Test).
 *
 * L'adresse est gardée dans un int (32 bits), comme dans un routeur.
 */
public final class AdresseIpv4 {

    /** Pourquoi une saisie est refusée. */
    public enum Erreur { VIDE, ADRESSE, PREFIXE, MASQUE }

    /** Type d'adresse (registre IANA des adresses spéciales). */
    public enum Type { PRIVEE, PUBLIQUE, BOUCLAGE, LIEN_LOCAL, NAT_OPERATEUR, MULTIDIFFUSION, RESERVEE, CE_RESEAU }

    /** Pourquoi un découpage est refusé. */
    public enum ErreurDecoupage { NOMBRE, MACHINES, PAS_LA_PLACE }

    /** Nombre max de sous-réseaux affichés. */
    public static final int MAX_SOUS_RESEAUX = 256;

    public static final class SaisieException extends Exception {
        private static final long serialVersionUID = 1L;
        public final Erreur erreur;

        SaisieException(Erreur erreur) {
            super(erreur.name());
            this.erreur = erreur;
        }
    }

    public static final class DecoupageException extends Exception {
        private static final long serialVersionUID = 1L;
        public final ErreurDecoupage erreur;

        DecoupageException(ErreurDecoupage erreur) {
            super(erreur.name());
            this.erreur = erreur;
        }
    }

    private final int adresse;
    private final int prefixe;

    public AdresseIpv4(int adresse, int prefixe) {
        if (prefixe < 0 || prefixe > 32) throw new IllegalArgumentException("préfixe " + prefixe);
        this.adresse = adresse;
        this.prefixe = prefixe;
    }

    // ---------- Lecture d'une saisie ----------

    /**
     * Accepte : "192.168.10.37/26", "192.168.10.37 255.255.255.192",
     * "192.168.10.37/255.255.255.192", ou une adresse seule (= /32).
     */
    public static AdresseIpv4 lire(String texte) throws SaisieException {
        if (texte == null || texte.trim().isEmpty()) throw new SaisieException(Erreur.VIDE);

        // coupe sur "/" ou sur les espaces
        String[] morceaux = texte.trim().split("\\s*/\\s*|\\s+", -1);
        if (morceaux.length > 2) throw new SaisieException(Erreur.ADRESSE);

        int adresse = lireAdresse(morceaux[0], Erreur.ADRESSE);
        if (morceaux.length == 1) return new AdresseIpv4(adresse, 32);

        String deuxieme = morceaux[1];
        if (deuxieme.contains(".")) {
            // masque écrit en entier
            int masque = lireAdresse(deuxieme, Erreur.MASQUE);
            int prefixe = prefixeDuMasque(masque);
            if (prefixe < 0) throw new SaisieException(Erreur.MASQUE);
            return new AdresseIpv4(adresse, prefixe);
        }
        // préfixe : 0 à 32
        if (!deuxieme.matches("\\d{1,2}")) throw new SaisieException(Erreur.PREFIXE);
        int prefixe = Integer.parseInt(deuxieme);
        if (prefixe > 32) throw new SaisieException(Erreur.PREFIXE);
        return new AdresseIpv4(adresse, prefixe);
    }

    /** Vrai si le texte est une adresse IPv4 valide. */
    public static boolean estUneAdresse(String texte) {
        try {
            lireAdresse(texte, Erreur.ADRESSE);
            return true;
        } catch (SaisieException e) {
            return false;
        }
    }

    /** "a.b.c.d" → int. Zéros en tête refusés (certains outils les lisent en octal). */
    private static int lireAdresse(String texte, Erreur erreur) throws SaisieException {
        if (texte == null) throw new SaisieException(erreur);
        String[] octets = texte.trim().split("\\.", -1);
        if (octets.length != 4) throw new SaisieException(erreur);
        int valeur = 0;
        for (String octet : octets) {
            if (!octet.matches("0|[1-9]\\d{0,2}")) throw new SaisieException(erreur);
            int n = Integer.parseInt(octet);
            if (n > 255) throw new SaisieException(erreur);
            valeur = (valeur << 8) | n;   // décale de 8 bits, ajoute l'octet
        }
        return valeur;
    }

    /** Masque → préfixe, ou -1 si les 1 ne sont pas tous à gauche (masque non continu). */
    static int prefixeDuMasque(int masque) {
        int prefixe = Integer.bitCount(masque);
        return masqueDe(prefixe) == masque ? prefixe : -1;
    }

    /** Préfixe → masque : "prefixe" bits à 1 à gauche. */
    static int masqueDe(int prefixe) {
        return prefixe == 0 ? 0 : (int) (0xFFFFFFFFL << (32 - prefixe));
    }

    /** int → "a.b.c.d". */
    public static String texte(int ip) {
        return ((ip >>> 24) & 0xFF) + "." + ((ip >>> 16) & 0xFF) + "." + ((ip >>> 8) & 0xFF) + "." + (ip & 0xFF);
    }

    // ---------- Calculs ----------

    public int adresse() { return adresse; }

    public int prefixe() { return prefixe; }

    public int masque() { return masqueDe(prefixe); }

    /** Masque inverse (wildcard) : 0 et 1 échangés. */
    public int masqueInverse() { return ~masque(); }

    /** Adresse réseau = adresse ET masque. */
    public int reseau() { return adresse & masque(); }

    /** Diffusion = réseau OU masque inverse (tous les bits machine à 1). */
    public int diffusion() { return reseau() | masqueInverse(); }

    /** Machines utilisables : 2^(32-préfixe) - 2. Cas spéciaux : /31 = 2 (lien point à point), /32 = 1. */
    public long nbMachines() {
        if (prefixe == 32) return 1;
        if (prefixe == 31) return 2;
        return (1L << (32 - prefixe)) - 2;
    }

    public int premiereMachine() {
        return prefixe >= 31 ? reseau() : reseau() + 1;
    }

    public int derniereMachine() {
        return prefixe >= 31 ? diffusion() : diffusion() - 1;
    }

    /** Le réseau seul, ex. 192.168.10.0/26 pour 192.168.10.37/26. */
    public AdresseIpv4 seulementReseau() {
        return new AdresseIpv4(reseau(), prefixe);
    }

    public Type type() {
        int a = adresse;
        if (dans(a, 0x7F000000, 8)) return Type.BOUCLAGE;         // 127.0.0.0/8
        if (dans(a, 0x0A000000, 8)) return Type.PRIVEE;           // 10.0.0.0/8
        if (dans(a, 0xAC100000, 12)) return Type.PRIVEE;          // 172.16.0.0/12
        if (dans(a, 0xC0A80000, 16)) return Type.PRIVEE;          // 192.168.0.0/16
        if (dans(a, 0x64400000, 10)) return Type.NAT_OPERATEUR;   // 100.64.0.0/10
        if (dans(a, 0xA9FE0000, 16)) return Type.LIEN_LOCAL;      // 169.254.0.0/16
        if (dans(a, 0xE0000000, 4)) return Type.MULTIDIFFUSION;   // 224.0.0.0/4
        if (dans(a, 0xF0000000, 4)) return Type.RESERVEE;         // 240.0.0.0/4
        if (dans(a, 0x00000000, 8)) return Type.CE_RESEAU;        // 0.0.0.0/8
        return Type.PUBLIQUE;
    }

    private static boolean dans(int ip, int base, int bits) {
        return (ip & masqueDe(bits)) == base;
    }

    /**
     * Découpe en "nombre" sous-réseaux d'au moins "machinesMin" machines,
     * avec la plus petite taille qui convient (comme en TD de réseau).
     */
    public List<AdresseIpv4> decouper(int nombre, long machinesMin) throws DecoupageException {
        if (nombre < 1 || nombre > MAX_SOUS_RESEAUX) throw new DecoupageException(ErreurDecoupage.NOMBRE);
        if (machinesMin < 1) throw new DecoupageException(ErreurDecoupage.MACHINES);

        // bits machine : le plus petit n tel que 2^n - 2 >= machinesMin
        int bitsMachine = 2;
        while (bitsMachine <= 32 && (1L << bitsMachine) - 2 < machinesMin) bitsMachine++;
        int nouveauPrefixe = 32 - bitsMachine;
        if (nouveauPrefixe < prefixe) throw new DecoupageException(ErreurDecoupage.PAS_LA_PLACE);

        // combien de sous-réseaux de cette taille rentrent
        long possibles = 1L << (nouveauPrefixe - prefixe);
        if (possibles < nombre) throw new DecoupageException(ErreurDecoupage.PAS_LA_PLACE);

        List<AdresseIpv4> sousReseaux = new ArrayList<>();
        long taille = 1L << bitsMachine;
        long debut = reseau() & 0xFFFFFFFFL;   // en long : pas de nombre négatif
        for (int i = 0; i < nombre; i++) {
            sousReseaux.add(new AdresseIpv4((int) (debut + i * taille), nouveauPrefixe));
        }
        return sousReseaux;
    }

    @Override
    public String toString() {
        return texte(adresse) + "/" + prefixe;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof AdresseIpv4)) return false;
        AdresseIpv4 autre = (AdresseIpv4) o;
        return adresse == autre.adresse && prefixe == autre.prefixe;
    }

    @Override
    public int hashCode() {
        return 31 * adresse + prefixe;
    }
}
