package io.github.zeid_ibraheem.networktoolbox.ecrans.calculs;

/** Un champ à remplir dans un calculateur. */
public final class Champ {

    public final int nom;          // texte affiché (ressource string)
    public final String unite;     // ex. "MHz", "" si aucune
    public final String defaut;    // valeur pré-remplie, "" = vide
    public final boolean texte;    // true = texte libre (ex. liste de probabilités), false = nombre

    private Champ(int nom, String unite, String defaut, boolean texte) {
        this.nom = nom;
        this.unite = unite;
        this.defaut = defaut;
        this.texte = texte;
    }

    /** Champ nombre. */
    public static Champ nombre(int nom, String unite, String defaut) {
        return new Champ(nom, unite, defaut, false);
    }

    /** Champ texte libre. */
    public static Champ texte(int nom, String defaut) {
        return new Champ(nom, "", defaut, true);
    }
}
