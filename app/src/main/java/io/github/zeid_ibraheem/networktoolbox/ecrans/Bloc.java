package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;

import androidx.core.content.ContextCompat;

import java.util.Map;

import io.github.zeid_ibraheem.networktoolbox.R;

/**
 * Mise en forme des résultats (texte « enrichi » = spans) :
 * - l'info principale en gros, en gras et en couleur
 * - puis chaque ligne : nom en petit gris, valeur en gras
 * - ✓ en vert, ! en orange, ✗ en rouge.
 */
public final class Bloc {

    private Bloc() {
    }

    /** La 1re ligne est mise en avant, les autres en dessous. */
    public static CharSequence resultat(Context c, Map<String, String> lignes) {
        SpannableStringBuilder t = new SpannableStringBuilder();
        boolean premiere = true;
        for (Map.Entry<String, String> l : lignes.entrySet()) {
            if (premiere) {
                enAvant(c, t, l.getKey(), l.getValue(), R.color.accent);
                premiere = false;
            } else {
                ligne(c, t, l.getKey(), l.getValue());
            }
        }
        return fin(t);
    }

    /** Info principale choisie (ex. note du domaine), puis toutes les lignes. */
    public static CharSequence resultat(Context c, String titre, String valeur, int couleur, Map<String, String> lignes) {
        SpannableStringBuilder t = new SpannableStringBuilder();
        enAvant(c, t, titre, valeur, couleur);
        for (Map.Entry<String, String> l : lignes.entrySet()) ligne(c, t, l.getKey(), l.getValue());
        return fin(t);
    }

    /** Message d'erreur : ✗ en rouge et en gras. */
    public static CharSequence erreur(Context c, String texte) {
        SpannableStringBuilder t = new SpannableStringBuilder();
        ajouter(t, "✗ " + texte, couleur(c, R.color.probleme), new StyleSpan(Typeface.BOLD));
        return t;
    }

    /** Texte d'attente ou d'aide : gris, en italique. */
    public static CharSequence attente(Context c, String texte) {
        SpannableStringBuilder t = new SpannableStringBuilder();
        ajouter(t, texte, couleur(c, R.color.texte_secondaire), new StyleSpan(Typeface.ITALIC));
        return t;
    }

    // --- morceaux ---

    /** Petit titre gris + grosse valeur colorée. */
    public static void enAvant(Context c, SpannableStringBuilder t, String titre, String valeur, int couleur) {
        ajouter(t, titre.toUpperCase(), couleur(c, R.color.texte_secondaire), new RelativeSizeSpan(0.8f), new StyleSpan(Typeface.BOLD));
        t.append('\n');
        ajouter(t, valeur, couleur(c, couleur), new RelativeSizeSpan(1.6f), new StyleSpan(Typeface.BOLD), new TypefaceSpan("monospace"));
        t.append("\n\n");
    }

    /** Nom en petit gris (coloré s'il commence par ✓ ! ✗), valeur en gras dessous. */
    public static void ligne(Context c, SpannableStringBuilder t, String nom, String valeur) {
        ajouter(t, nom, couleur(c, couleurEtat(nom, R.color.texte_secondaire)), new RelativeSizeSpan(0.85f));
        t.append('\n');
        ajouter(t, valeur, couleur(c, couleurEtat(valeur, R.color.texte)), new StyleSpan(Typeface.BOLD), new TypefaceSpan("monospace"));
        t.append("\n\n");
    }

    /** ✓ vert, ! orange, ✗ rouge, sinon la couleur donnée. */
    public static int couleurEtat(String texte, int parDefaut) {
        if (texte.startsWith("✓")) return R.color.bon;
        if (texte.startsWith("!")) return R.color.attention;
        if (texte.startsWith("✗")) return R.color.probleme;
        return parDefaut;
    }

    /** Ajoute un texte avec ses styles (spans) à la fin. */
    public static void ajouter(SpannableStringBuilder t, String texte, Object... styles) {
        int debut = t.length();
        t.append(texte);
        for (Object s : styles) t.setSpan(s, debut, t.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private static ForegroundColorSpan couleur(Context c, int id) {
        return new ForegroundColorSpan(ContextCompat.getColor(c, id));
    }

    /** Retire les retours à la ligne de la fin. */
    private static CharSequence fin(SpannableStringBuilder t) {
        while (t.length() > 0 && t.charAt(t.length() - 1) == '\n') t.delete(t.length() - 1, t.length());
        return t;
    }
}
