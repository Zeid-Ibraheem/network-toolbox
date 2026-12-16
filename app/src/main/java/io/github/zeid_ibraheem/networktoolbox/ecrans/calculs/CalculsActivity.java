package io.github.zeid_ibraheem.networktoolbox.ecrans.calculs;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.ecrans.Ecran;

/** Liste des conversions et calculateurs (RecyclerView, cours p. 31-35). */
public class CalculsActivity extends AppCompatActivity implements CalculateurAdapter.AuClic {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculs);
        Ecran.preparer(this, true);   // barre du haut + bords de l'écran
        Ecran.ressources(this, "R3.05", "R3.06", "R3.07");   // cours en lien, sous le titre

        RecyclerView liste = findViewById(R.id.liste_calculateurs);
        liste.setLayoutManager(new LinearLayoutManager(this));
        liste.setAdapter(new CalculateurAdapter(Calculateurs.TOUS, this));
    }

    /** On passe juste l'id du calculateur dans l'Intent (cours p. 39). */
    @Override
    public void clic(Calculateur c) {
        Intent intent = new Intent(this, CalculActivity.class);
        intent.putExtra(CalculActivity.EXTRA_CALCUL, c.id);
        startActivity(intent);
    }
}
