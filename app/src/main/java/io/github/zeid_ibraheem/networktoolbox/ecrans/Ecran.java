package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import io.github.zeid_ibraheem.networktoolbox.R;

/**
 * Réglages communs à tous les écrans, appelé juste après setContentView.
 * - la barre du haut (Toolbar « barre » du layout) devient la barre de l'activité : titre = android:label du manifeste
 * - depuis Android 15, l'appli est dessinée jusqu'aux bords (sous l'heure et sous la barre de navigation) :
 *   on décale le contenu de la taille de ces barres, et du clavier quand il est ouvert.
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

        // racine du layout = premier enfant de la zone de contenu
        View racine = ((ViewGroup) activite.findViewById(android.R.id.content)).getChildAt(0);
        ViewCompat.setOnApplyWindowInsetsListener(racine, (vue, insets) -> {
            Insets barres = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets clavier = insets.getInsets(WindowInsetsCompat.Type.ime());
            vue.setPadding(barres.left, barres.top, barres.right, Math.max(barres.bottom, clavier.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
