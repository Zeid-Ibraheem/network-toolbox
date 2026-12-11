package io.github.zeid_ibraheem.networktoolbox.ecrans.calculs;

import android.content.Context;

import java.util.Map;

/** Un calculateur : un titre, des champs, et le calcul. Tous sont listés dans Calculateurs. */
public final class Calculateur {

    /** Le calcul : textes des champs (même ordre) → lignes "nom → valeur". */
    public interface Calcul {
        Map<String, String> faire(Context c, String[] saisies) throws ErreurSaisie;
    }

    /** Saisie impossible à calculer : message à afficher (ressource string). */
    public static final class ErreurSaisie extends Exception {
        private static final long serialVersionUID = 1L;
        public final int message;

        public ErreurSaisie(int message) {
            super("saisie");
            this.message = message;
        }
    }

    public final String id;          // passé dans l'Intent (cours p. 39)
    public final int titre;
    public final int description;    // une phrase + la ressource du cours
    public final Champ[] champs;
    public final Calcul calcul;

    public Calculateur(String id, int titre, int description, Champ[] champs, Calcul calcul) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.champs = champs;
        this.calcul = calcul;
    }
}
