package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import androidx.appcompat.widget.AppCompatTextView;

/** Zone de résultat (un bloc) : un TextView qui se cache tant qu'il est vide, pour ne pas montrer un bloc vide. */
public class BlocTexte extends AppCompatTextView {

    public BlocTexte(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onTextChanged(CharSequence texte, int debut, int avant, int apres) {
        super.onTextChanged(texte, debut, avant, apres);
        setVisibility(texte == null || texte.length() == 0 ? View.GONE : View.VISIBLE);
    }
}
