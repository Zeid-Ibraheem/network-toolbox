package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

import io.github.zeid_ibraheem.networktoolbox.R;

/**
 * Réglages communs à tous les écrans, appelé juste après setContentView.
 * - la barre du haut (Toolbar « barre ») devient la barre de l'activité : titre = android:label du manifeste
 * - un drapeau en haut à droite change la langue de l'appli (français ↔ anglais)
 * - depuis Android 15, l'appli est dessinée jusqu'aux bords : on décale le contenu (barres du système, clavier)
 */
public final class Ecran {

    private Ecran() {
    }

    public static void preparer(AppCompatActivity activite, boolean flecheRetour) {
        Toolbar barre = activite.findViewById(R.id.barre);
        activite.setSupportActionBar(barre);
        if (flecheRetour && activite.getSupportActionBar() != null) {
            // flèche ← : retour à l'activité parente (parentActivityName du manifeste)
            activite.getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        ajouterDrapeau(activite, barre);

        // racine du layout = premier enfant de la zone de contenu
        View racine = ((ViewGroup) activite.findViewById(android.R.id.content)).getChildAt(0);
        ViewCompat.setOnApplyWindowInsetsListener(racine, (vue, insets) -> {
            Insets barres = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets clavier = insets.getInsets(WindowInsetsCompat.Type.ime());
            vue.setPadding(barres.left, barres.top, barres.right, Math.max(barres.bottom, clavier.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /** Langue affichée en ce moment : "fr" ou autre (anglais). */
    private static boolean enFrancais(AppCompatActivity a) {
        Locale l = a.getResources().getConfiguration().getLocales().get(0);
        return "fr".equals(l.getLanguage());
    }

    /**
     * Drapeau de la langue actuelle, à droite de la barre. Un appui passe à l'autre langue :
     * AppCompatDelegate.setApplicationLocales (hors cours) recrée l'écran dans la nouvelle langue et s'en souvient.
     */
    private static void ajouterDrapeau(AppCompatActivity a, Toolbar barre) {
        boolean fr = enFrancais(a);
        ImageButton drapeau = new ImageButton(a);
        drapeau.setImageResource(fr ? R.drawable.drapeau_fr : R.drawable.drapeau_gb);
        drapeau.setContentDescription(a.getString(R.string.changer_langue));
        drapeau.setScaleType(ImageButton.ScaleType.FIT_CENTER);
        TypedValue fond = new TypedValue();
        a.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, fond, true);
        drapeau.setBackgroundResource(fond.resourceId);
        int marge = (int) (12 * a.getResources().getDisplayMetrics().density);
        drapeau.setPadding(marge, marge, marge, marge);
        int taille = (int) (52 * a.getResources().getDisplayMetrics().density);
        Toolbar.LayoutParams place = new Toolbar.LayoutParams(taille, taille, Gravity.END | Gravity.CENTER_VERTICAL);
        barre.addView(drapeau, place);
        drapeau.setOnClickListener(v ->
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(fr ? "en" : "fr")));
    }

    /**
     * Ressources du BUT en lien avec l'écran, sous le titre (ex. « Cours : R1.02 · R2.01 »).
     * Un appui sur la barre affiche leurs noms complets.
     */
    public static void ressources(AppCompatActivity a, String... codes) {
        if (codes.length == 0 || a.getSupportActionBar() == null) return;
        a.getSupportActionBar().setSubtitle(a.getString(R.string.cours_lien, TextUtils.join(" · ", codes)));
        StringBuilder noms = new StringBuilder();
        for (String code : codes) noms.append(code).append("  ").append(Ressources.nom(a, code)).append("\n\n");
        Toolbar barre = a.findViewById(R.id.barre);
        barre.setOnClickListener(v -> new AlertDialog.Builder(a)
                .setTitle(R.string.cours_titre)
                .setMessage(noms.toString().trim())
                .setPositiveButton(android.R.string.ok, null)
                .show());
    }
}
