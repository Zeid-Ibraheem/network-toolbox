package io.github.zeid_ibraheem.networktoolbox.ecrans.calculs;

import android.content.Context;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.outils.calculs.Formules;

/**
 * Liste de tous les calculateurs : un seul endroit pour en ajouter un.
 * Les formules sont dans outils/calculs/Formules (testées) ; ici, seulement les champs,
 * les conversions d'unités (MHz → Hz, km → m…) et l'affichage.
 */
public final class Calculateurs {

    private Calculateurs() {
    }

    /** Ordre d'affichage dans la liste. */
    public static final List<Calculateur> TOUS = Arrays.asList(
            bases(), decibels(), puissance(), onde(), transfert(),
            shannon(), valence(), entropie(),
            espaceLibre(), liaisonRadio(), fresnel(), parabole(),
            bilanOptique());

    /** Retrouve un calculateur par son id (reçu dans l'Intent), ou null. */
    public static Calculateur trouver(String id) {
        for (Calculateur c : TOUS) {
            if (c.id.equals(id)) return c;
        }
        return null;
    }

    // ---------- Conversions ----------

    /** Décimal ↔ binaire ↔ hexadécimal. Remplir un seul des trois champs. */
    private static Calculateur bases() {
        return new Calculateur("bases", R.string.calc_bases, R.string.desc_bases, new Champ[]{
                Champ.texte(R.string.ch_decimal, "192"),
                Champ.texte(R.string.ch_binaire, ""),
                Champ.texte(R.string.ch_hexadecimal, "")},
                (c, s) -> {
                    long v;
                    try {
                        if (!Nombres.vide(s[0])) v = Formules.lireBase(s[0], 10);
                        else if (!Nombres.vide(s[1])) v = Formules.lireBase(s[1], 2);
                        else v = Formules.lireBase(s[2], 16);
                    } catch (IllegalArgumentException e) {
                        throw new Calculateur.ErreurSaisie(R.string.calc_base_fausse);
                    }
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_binaire), Formules.binaireGroupe(v));
                    l.put(c.getString(R.string.res_decimal), Long.toString(v));
                    l.put(c.getString(R.string.res_hexadecimal), "0x" + Long.toHexString(v).toUpperCase());
                    l.put(c.getString(R.string.res_octal), Long.toOctalString(v));
                    l.put(c.getString(R.string.res_bits), String.valueOf(Formules.bits(v)));
                    return l;
                });
    }

    /** dB ↔ rapport linéaire (R3.06). Remplir un seul des deux champs. */
    private static Calculateur decibels() {
        return new Calculateur("db", R.string.calc_db, R.string.desc_db, new Champ[]{
                Champ.nombre(R.string.ch_valeur_db, "dB", ""),
                Champ.nombre(R.string.ch_rapport, "", "")},
                (c, s) -> {
                    double db;
                    if (!Nombres.vide(s[0])) db = Nombres.lire(s[0]);
                    else db = Formules.lineaireVersDb(Nombres.lire(s[1]));
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_db), Nombres.texte(db, "dB"));
                    l.put(c.getString(R.string.res_rapport), Nombres.texte(Formules.dbVersLineaire(db)));
                    return l;
                });
    }

    /** dBm ↔ mW ↔ W (R3.06). Remplir un seul des deux champs. */
    private static Calculateur puissance() {
        return new Calculateur("dbm", R.string.calc_dbm, R.string.desc_dbm, new Champ[]{
                Champ.nombre(R.string.ch_puissance_dbm, "dBm", ""),
                Champ.nombre(R.string.ch_puissance_mw, "mW", "")},
                (c, s) -> {
                    double dbm;
                    if (!Nombres.vide(s[0])) dbm = Nombres.lire(s[0]);
                    else dbm = Formules.mwVersDbm(Nombres.lire(s[1]));
                    double mw = Formules.dbmVersMw(dbm);
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_dbm), Nombres.texte(dbm, "dBm"));
                    l.put(c.getString(R.string.res_dbw), Nombres.texte(dbm - 30, "dBW"));   // dBW = dBm − 30
                    l.put(c.getString(R.string.res_mw), Nombres.texte(mw, "mW"));
                    l.put(c.getString(R.string.res_w), Nombres.texte(mw / 1000, "W"));
                    return l;
                });
    }

    /** Fréquence ↔ longueur d'onde, λ = c/(n·f) (R3.06). Remplir f ou λ. */
    private static Calculateur onde() {
        return new Calculateur("onde", R.string.calc_onde, R.string.desc_onde, new Champ[]{
                Champ.nombre(R.string.ch_frequence, "MHz", ""),
                Champ.nombre(R.string.ch_longueur_onde, "m", ""),
                Champ.nombre(R.string.ch_indice, "", "1")},
                (c, s) -> {
                    double n = Nombres.lire(s[2]);
                    double f;
                    if (!Nombres.vide(s[0])) f = Nombres.lire(s[0]) * 1e6;          // MHz → Hz
                    else f = Formules.frequence(Nombres.lire(s[1]), n);
                    double lambda = Formules.longueurOnde(f, n);
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_frequence), Nombres.frequence(f));
                    l.put(c.getString(R.string.res_longueur_onde), Nombres.distance(lambda));
                    l.put(c.getString(R.string.res_periode), Nombres.texte(1 / f, "s"));
                    return l;
                });
    }

    /** Temps pour transférer un fichier (R3.07 : débits d'accès). */
    private static Calculateur transfert() {
        return new Calculateur("transfert", R.string.calc_transfert, R.string.desc_transfert, new Champ[]{
                Champ.nombre(R.string.ch_taille, "Mo", "700"),
                Champ.nombre(R.string.ch_vitesse_ligne, "Mbit/s", "100"),
                Champ.nombre(R.string.ch_efficacite, "%", "90")},
                (c, s) -> {
                    double octets = Nombres.lire(s[0]) * 1e6;                       // Mo → octets (1 Mo = 10^6)
                    double utile = Nombres.lire(s[1]) * 1e6 * Nombres.lire(s[2]) / 100;   // débit utile
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_bits), Nombres.texte(octets * 8 / 1e6, "Mbit"));
                    l.put(c.getString(R.string.res_vitesse_utile), Nombres.vitesse(utile));
                    l.put(c.getString(R.string.res_temps), Nombres.duree(Formules.tempsTransfert(octets, utile)));
                    return l;
                });
    }

    // ---------- Débits et information ----------

    /** Shannon : C = B·log2(1 + SNR) (R3.07 xDSL, R3.05). */
    private static Calculateur shannon() {
        return new Calculateur("shannon", R.string.calc_shannon, R.string.desc_shannon, new Champ[]{
                Champ.nombre(R.string.ch_bande, "MHz", "2.2"),
                Champ.nombre(R.string.ch_snr, "dB", "30")},
                (c, s) -> {
                    double b = Nombres.lire(s[0]) * 1e6;
                    double snrDb = Nombres.lire(s[1]);
                    double capacite = Formules.shannon(b, snrDb);
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_snr_lineaire), Nombres.texte(Formules.dbVersLineaire(snrDb)));
                    l.put(c.getString(R.string.res_capacite), Nombres.vitesse(capacite));
                    l.put(c.getString(R.string.res_efficacite_spectrale), Nombres.texte(capacite / b, "bit/s/Hz"));
                    return l;
                });
    }

    /** Débit binaire D = R·log2(M), Nyquist Rmax = 2B (R3.05). */
    private static Calculateur valence() {
        return new Calculateur("valence", R.string.calc_valence, R.string.desc_valence, new Champ[]{
                Champ.nombre(R.string.ch_valence, "", "4"),
                Champ.nombre(R.string.ch_rapidite, "bauds", ""),
                Champ.nombre(R.string.ch_bande_khz, "kHz", "3.1")},
                (c, s) -> {
                    double m = Nombres.lire(s[0]);
                    Double b = Nombres.vide(s[2]) ? null : Nombres.lire(s[2]) * 1e3;
                    double r;
                    if (!Nombres.vide(s[1])) r = Nombres.lire(s[1]);
                    else if (b != null) r = Formules.rapiditeMaxNyquist(b);          // rapidité vide → max de Nyquist
                    else throw new Calculateur.ErreurSaisie(R.string.calc_r_ou_b);
                    double d = Formules.vitesseBinaire(r, m);
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_bits_symbole), Nombres.texte(Math.log(m) / Math.log(2), "bit"));
                    l.put(c.getString(R.string.res_rapidite), Nombres.texte(r, "bauds"));
                    l.put(c.getString(R.string.res_vitesse_binaire), Nombres.vitesse(d));
                    if (b != null) {
                        l.put(c.getString(R.string.res_nyquist), Nombres.texte(Formules.rapiditeMaxNyquist(b), "bauds"));
                        l.put(c.getString(R.string.res_efficacite_spectrale), Nombres.texte(d / b, "bit/s/Hz"));
                    }
                    return l;
                });
    }

    /** Entropie H = −Σ p·log2(p) (R3.05, théorie de l'information). */
    private static Calculateur entropie() {
        return new Calculateur("entropie", R.string.calc_entropie, R.string.desc_entropie, new Champ[]{
                Champ.texte(R.string.ch_probabilites, "0.5 0.25 0.125 0.125")},
                (c, s) -> {
                    String[] morceaux = s[0].trim().split("[\\s;]+");   // séparées par espaces ou ;
                    double[] p = new double[morceaux.length];
                    for (int i = 0; i < morceaux.length; i++) p[i] = Nombres.lire(morceaux[i]);
                    double h = Formules.entropie(p);
                    int n = p.length;
                    double hMax = Math.log(n) / Math.log(2);
                    int bitsFixes = Math.max(1, (int) Math.ceil(hMax - 1e-9));   // code de longueur fixe
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_symboles), String.valueOf(n));
                    l.put(c.getString(R.string.res_entropie), Nombres.texte(h, "bit/symbole"));
                    l.put(c.getString(R.string.res_entropie_max), Nombres.texte(hMax, "bit/symbole"));
                    l.put(c.getString(R.string.res_redondance), hMax == 0 ? "0 %" : Nombres.texte(100 * (1 - h / hMax), "%"));
                    l.put(c.getString(R.string.res_code_fixe), Nombres.texte(bitsFixes, "bit"));
                    l.put(c.getString(R.string.res_efficacite_code), Nombres.texte(100 * h / bitsFixes, "%"));
                    return l;
                });
    }

    // ---------- Radio ----------

    /** Perte en espace libre, FSPL = 20·log(4πd/λ) (R3.06, R3.07). */
    private static Calculateur espaceLibre() {
        return new Calculateur("fspl", R.string.calc_fspl, R.string.desc_fspl, new Champ[]{
                Champ.nombre(R.string.ch_frequence, "MHz", "3500"),
                Champ.nombre(R.string.ch_distance, "km", "1")},
                (c, s) -> {
                    double f = Nombres.lire(s[0]) * 1e6;
                    double d = Nombres.lire(s[1]) * 1e3;
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_longueur_onde), Nombres.distance(Formules.longueurOnde(f, 1)));
                    l.put(c.getString(R.string.res_fspl), Nombres.texte(Formules.fspl(f, d), "dB"));
                    return l;
                });
    }

    /** Bilan de liaison : PIRE, puissance reçue, marge, portée max (R3.06). */
    private static Calculateur liaisonRadio() {
        return new Calculateur("liaison", R.string.calc_liaison, R.string.desc_liaison, new Champ[]{
                Champ.nombre(R.string.ch_puissance_emise, "dBm", "20"),
                Champ.nombre(R.string.ch_gain_emission, "dBi", "18"),
                Champ.nombre(R.string.ch_pertes_emission, "dB", "2"),
                Champ.nombre(R.string.ch_gain_reception, "dBi", "18"),
                Champ.nombre(R.string.ch_pertes_reception, "dB", "2"),
                Champ.nombre(R.string.ch_frequence, "MHz", "5800"),
                Champ.nombre(R.string.ch_distance, "km", "10"),
                Champ.nombre(R.string.ch_sensibilite, "dBm", "-80")},
                (c, s) -> {
                    double pire = Formules.pire(Nombres.lire(s[0]), Nombres.lire(s[1]), Nombres.lire(s[2]));
                    double gr = Nombres.lire(s[3]);
                    double lr = Nombres.lire(s[4]);
                    double f = Nombres.lire(s[5]) * 1e6;
                    double d = Nombres.lire(s[6]) * 1e3;
                    double sensibilite = Nombres.lire(s[7]);
                    double fspl = Formules.fspl(f, d);
                    double recue = pire - fspl + gr - lr;                 // Pr = PIRE − A + Gr − Lr
                    double marge = recue - sensibilite;
                    double perteMax = pire + gr - lr - sensibilite;      // perte qu'on peut encaisser
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_pire), Nombres.texte(pire, "dBm"));
                    l.put(c.getString(R.string.res_fspl), Nombres.texte(fspl, "dB"));
                    l.put(c.getString(R.string.res_puissance_recue), Nombres.texte(recue, "dBm"));
                    l.put(c.getString(R.string.res_marge), Nombres.texte(marge, "dB"));
                    l.put(c.getString(R.string.res_verdict), c.getString(marge >= 0 ? R.string.res_ok : R.string.res_ko));
                    l.put(c.getString(R.string.res_portee_max), Nombres.distance(Formules.distancePourPerte(f, perteMax)));
                    return l;
                });
    }

    /** Rayon de la 1re zone de Fresnel, r = √(λ·d1·d2/(d1+d2)) (R3.06). */
    private static Calculateur fresnel() {
        return new Calculateur("fresnel", R.string.calc_fresnel, R.string.desc_fresnel, new Champ[]{
                Champ.nombre(R.string.ch_frequence, "MHz", "5800"),
                Champ.nombre(R.string.ch_d1, "km", "5"),
                Champ.nombre(R.string.ch_d2, "km", "5")},
                (c, s) -> {
                    double f = Nombres.lire(s[0]) * 1e6;
                    double r = Formules.rayonFresnel(f, Nombres.lire(s[1]) * 1e3, Nombres.lire(s[2]) * 1e3);
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_longueur_onde), Nombres.distance(Formules.longueurOnde(f, 1)));
                    l.put(c.getString(R.string.res_rayon_fresnel), Nombres.texte(r, "m"));
                    l.put(c.getString(R.string.res_degagement), Nombres.texte(0.6 * r, "m"));   // règle des 60 %
                    return l;
                });
    }

    /** Antenne parabolique : gain G = 10·log(η(πD/λ)²), ouverture θ ≈ 70λ/D (R3.06). */
    private static Calculateur parabole() {
        return new Calculateur("parabole", R.string.calc_parabole, R.string.desc_parabole, new Champ[]{
                Champ.nombre(R.string.ch_diametre, "m", "1.2"),
                Champ.nombre(R.string.ch_frequence_ghz, "GHz", "10"),
                Champ.nombre(R.string.ch_rendement, "", "0.55")},
                (c, s) -> {
                    double diametre = Nombres.lire(s[0]);
                    double f = Nombres.lire(s[1]) * 1e9;
                    double eta = Nombres.lire(s[2]);
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_longueur_onde), Nombres.distance(Formules.longueurOnde(f, 1)));
                    l.put(c.getString(R.string.res_gain), Nombres.texte(Formules.gainParabole(diametre, f, eta), "dBi"));
                    l.put(c.getString(R.string.res_ouverture), Nombres.texte(Formules.ouvertureParabole(diametre, f), "°"));
                    return l;
                });
    }

    // ---------- Fibre ----------

    /** Bilan optique FTTH : budget = Ptx − Srx, pertes = α·L + connecteurs + soudures + splitter (R3.07). */
    private static Calculateur bilanOptique() {
        return new Calculateur("optique", R.string.calc_optique, R.string.desc_optique, new Champ[]{
                Champ.nombre(R.string.ch_ptx, "dBm", "3"),
                Champ.nombre(R.string.ch_srx, "dBm", "-28"),
                Champ.nombre(R.string.ch_longueur, "km", "10"),
                Champ.nombre(R.string.ch_alpha, "dB/km", "0.35"),
                Champ.nombre(R.string.ch_nb_connecteurs, "", "4"),
                Champ.nombre(R.string.ch_perte_connecteur, "dB", "0.5"),
                Champ.nombre(R.string.ch_nb_soudures, "", "6"),
                Champ.nombre(R.string.ch_perte_soudure, "dB", "0.1"),
                Champ.nombre(R.string.ch_splitter, "1:N", "32"),
                Champ.nombre(R.string.ch_marge, "dB", "3")},
                (c, s) -> {
                    double budget = Nombres.lire(s[0]) - Nombres.lire(s[1]);
                    double alpha = Nombres.lire(s[3]);
                    double fibre = alpha * Nombres.lire(s[2]);
                    double connecteurs = Nombres.lire(s[4]) * Nombres.lire(s[5]);
                    double soudures = Nombres.lire(s[6]) * Nombres.lire(s[7]);
                    double splitter = Formules.perteSplitter((int) Math.round(Nombres.lire(s[8])), 0);
                    double marge = Nombres.lire(s[9]);
                    double total = fibre + connecteurs + soudures + splitter;
                    double reste = budget - total - marge;
                    Map<String, String> l = new LinkedHashMap<>();
                    l.put(c.getString(R.string.res_budget), Nombres.texte(budget, "dB"));
                    l.put(c.getString(R.string.res_pertes_fibre), Nombres.texte(fibre, "dB"));
                    l.put(c.getString(R.string.res_pertes_connecteurs), Nombres.texte(connecteurs, "dB"));
                    l.put(c.getString(R.string.res_pertes_soudures), Nombres.texte(soudures, "dB"));
                    l.put(c.getString(R.string.res_pertes_splitter), Nombres.texte(splitter, "dB"));
                    l.put(c.getString(R.string.res_pertes_totales), Nombres.texte(total, "dB"));
                    l.put(c.getString(R.string.res_reste), Nombres.texte(reste, "dB"));
                    l.put(c.getString(R.string.res_verdict), c.getString(reste >= 0 ? R.string.res_ok : R.string.res_ko));
                    if (alpha > 0) {
                        // longueur max : tout le reste du budget passe dans la fibre
                        double max = (budget - connecteurs - soudures - splitter - marge) / alpha;
                        l.put(c.getString(R.string.res_longueur_max), max > 0 ? Nombres.texte(max, "km") : "0 km");
                    }
                    return l;
                });
    }
}
