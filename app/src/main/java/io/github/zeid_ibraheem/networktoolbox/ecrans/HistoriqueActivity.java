package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.stockage.Historique;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/** Historique : RecyclerView (cours p. 31-35). Clic = détail, appui long = supprimer. */
public class HistoriqueActivity extends AppCompatActivity implements ResultatAdapter.AuClic {

    private Historique historique;
    private final List<Resultat> resultats = new ArrayList<>();
    private ResultatAdapter adapter;
    private View vide;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        historique = new Historique(this);
        vide = findViewById(R.id.historique_vide);

        RecyclerView liste = findViewById(R.id.liste_historique);
        liste.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ResultatAdapter(resultats, this);
        liste.setAdapter(adapter);
    }

    /** onResume : on recharge en revenant d'un détail (cycle de vie, cours p. 14). */
    @Override
    protected void onResume() {
        super.onResume();
        recharger();
    }

    private void recharger() {
        resultats.clear();
        resultats.addAll(historique.tout());
        adapter.notifyDataSetChanged();
        vide.setVisibility(resultats.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Intent + id seulement : l'autre écran retrouve le résultat (cours p. 39 et p. 41). */
    @Override
    public void clic(Resultat r) {
        Intent intent = new Intent(this, ResultatActivity.class);
        intent.putExtra(ResultatActivity.EXTRA_ID, r.id);
        startActivity(intent);
    }

    /** Boîte de dialogue de confirmation (cours p. 49). */
    @Override
    public void clicLong(Resultat r) {
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirmer_suppression)
                .setPositiveButton(R.string.supprimer, (d, which) -> {
                    historique.supprimer(r.id);
                    recharger();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }
}
