package io.github.zeid_ibraheem.networktoolbox.outils.ip;

import java.math.BigInteger;

/**
 * Calculs sur une adresse IPv6 (Java pur, testé sur PC).
 * Une adresse = 128 bits ; on la garde dans un BigInteger (un long ne fait que 64 bits).
 * Saisie : "2001:db8::1/64", ou sans préfixe (= /128).
 */
public final class AdresseIpv6 {

    /** Types d'adresse (registre IANA des adresses IPv6 spéciales). */
    public enum Type { GLOBALE, LOCALE_UNIQUE, LIEN_LOCAL, MULTIDIFFUSION, BOUCLAGE, NON_SPECIFIEE, DOCUMENTATION, IPV4_MAPPEE }

    private static final BigInteger TOUT_A_UN = BigInteger.ONE.shiftLeft(128).subtract(BigInteger.ONE);

    private final BigInteger adresse;
    private final int prefixe;

    public AdresseIpv6(BigInteger adresse, int prefixe) {
        this.adresse = adresse;
        this.prefixe = prefixe;
    }

    /** "2001:db8::1/64" → adresse. Erreurs : VIDE, ADRESSE, PREFIXE (mêmes que l'IPv4). */
    public static AdresseIpv6 lire(String texte) throws AdresseIpv4.SaisieException {
        String t = texte.trim().toLowerCase();
        if (t.isEmpty()) throw new AdresseIpv4.SaisieException(AdresseIpv4.Erreur.VIDE);
        int prefixe = 128;
        int barre = t.indexOf('/');
        if (barre >= 0) {
            try {
                prefixe = Integer.parseInt(t.substring(barre + 1).trim());
            } catch (NumberFormatException e) {
                throw new AdresseIpv4.SaisieException(AdresseIpv4.Erreur.PREFIXE);
            }
            if (prefixe < 0 || prefixe > 128) throw new AdresseIpv4.SaisieException(AdresseIpv4.Erreur.PREFIXE);
            t = t.substring(0, barre).trim();
        }
        BigInteger a = valeur(t);
        if (a == null) throw new AdresseIpv4.SaisieException(AdresseIpv4.Erreur.ADRESSE);
        return new AdresseIpv6(a, prefixe);
    }

    /** Texte → 128 bits, ou null si ce n'est pas une adresse IPv6. Gère "::" et une fin en IPv4 (::ffff:1.2.3.4). */
    static BigInteger valeur(String t) {
        if (t.isEmpty() || t.length() > 45 || !t.matches("[0-9a-f:.]+")) return null;
        // fin en IPv4 → deux groupes hexadécimaux
        int dernier = t.lastIndexOf(':');
        if (t.indexOf('.') >= 0) {
            if (dernier < 0) return null;
            String v4 = t.substring(dernier + 1);
            if (!AdresseIpv4.estUneAdresse(v4)) return null;
            int ip;
            try {
                ip = AdresseIpv4.lire(v4).adresse();
            } catch (AdresseIpv4.SaisieException e) {
                return null;
            }
            t = t.substring(0, dernier + 1) + Integer.toHexString(ip >>> 16) + ":" + Integer.toHexString(ip & 0xFFFF);
        }
        // "::" = une suite de groupes à zéro (une seule fois)
        int doubles = t.indexOf("::");
        if (doubles != t.lastIndexOf("::")) return null;
        String[] groupes;
        if (doubles >= 0) {
            String[] avant = t.substring(0, doubles).isEmpty() ? new String[0] : t.substring(0, doubles).split(":", -1);
            String[] apres = t.substring(doubles + 2).isEmpty() ? new String[0] : t.substring(doubles + 2).split(":", -1);
            int manque = 8 - avant.length - apres.length;
            if (manque < 1) return null;
            groupes = new String[8];
            int i = 0;
            for (String g : avant) groupes[i++] = g;
            for (int k = 0; k < manque; k++) groupes[i++] = "0";
            for (String g : apres) groupes[i++] = g;
        } else {
            groupes = t.split(":", -1);
            if (groupes.length != 8) return null;
        }
        BigInteger a = BigInteger.ZERO;
        for (String g : groupes) {
            if (g.isEmpty() || g.length() > 4) return null;
            a = a.shiftLeft(16).or(BigInteger.valueOf(Integer.parseInt(g, 16)));
        }
        return a;
    }

    /** Vrai si le texte est une adresse IPv6 seule (sans préfixe). */
    public static boolean estUneAdresse(String texte) {
        return valeur(texte.trim().toLowerCase()) != null;
    }

    public BigInteger adresse() { return adresse; }

    public int prefixe() { return prefixe; }

    /** Masque : « prefixe » bits à 1 puis des 0. */
    public BigInteger masque() {
        return TOUT_A_UN.shiftRight(prefixe).xor(TOUT_A_UN);
    }

    /** Première adresse du préfixe (= le réseau). */
    public BigInteger reseau() { return adresse.and(masque()); }

    /** Dernière adresse du préfixe (pas de diffusion en IPv6). */
    public BigInteger derniere() { return reseau().or(masque().xor(TOUT_A_UN)); }

    /** Nombre d'adresses = 2^(128 − préfixe) ; on donne l'exposant (2^64, c'est énorme). */
    public int bitsHote() { return 128 - prefixe; }

    /** Combien de /64 (taille normale d'un réseau local) dans le préfixe, ou -1 si plus petit qu'un /64. */
    public BigInteger nbReseaux64() {
        return prefixe > 64 ? BigInteger.ONE.negate() : BigInteger.ONE.shiftLeft(64 - prefixe);
    }

    public Type type() {
        if (adresse.signum() == 0) return Type.NON_SPECIFIEE;
        if (adresse.equals(BigInteger.ONE)) return Type.BOUCLAGE;
        if (dans("ffff:0:0", 96, true)) return Type.IPV4_MAPPEE;
        if (dans("2001:db8::", 32, false)) return Type.DOCUMENTATION;
        if (dans("fe80::", 10, false)) return Type.LIEN_LOCAL;
        if (dans("fc00::", 7, false)) return Type.LOCALE_UNIQUE;
        if (dans("ff00::", 8, false)) return Type.MULTIDIFFUSION;
        return Type.GLOBALE;
    }

    private boolean dans(String debut, int longueur, boolean mappee) {
        BigInteger r = mappee ? valeur("::ffff:0:0") : valeur(debut);
        return new AdresseIpv6(adresse, longueur).reseau().equals(r);
    }

    /** Forme complète : 8 groupes de 4 chiffres. */
    public static String complete(BigInteger a) {
        StringBuilder t = new StringBuilder();
        for (int i = 7; i >= 0; i--) {
            t.append(String.format("%04x", a.shiftRight(16 * i).intValue() & 0xFFFF));
            if (i > 0) t.append(':');
        }
        return t.toString();
    }

    /** Forme courte (RFC 5952) : zéros de tête retirés, la plus longue suite de groupes à 0 (2 ou plus) devient "::". */
    public static String courte(BigInteger a) {
        int[] g = new int[8];
        for (int i = 0; i < 8; i++) g[i] = a.shiftRight(16 * (7 - i)).intValue() & 0xFFFF;
        int debut = -1, longueur = 0;
        for (int i = 0; i < 8; ) {
            if (g[i] != 0) { i++; continue; }
            int j = i;
            while (j < 8 && g[j] == 0) j++;
            if (j - i > longueur) { debut = i; longueur = j - i; }
            i = j;
        }
        if (longueur < 2) debut = -1;
        StringBuilder t = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            if (i == debut) {
                t.append("::");
                i += longueur - 1;
                continue;
            }
            if (t.length() > 0 && t.charAt(t.length() - 1) != ':') t.append(':');
            t.append(Integer.toHexString(g[i]));
        }
        return t.toString();
    }

    @Override
    public String toString() {
        return courte(adresse) + "/" + prefixe;
    }
}
