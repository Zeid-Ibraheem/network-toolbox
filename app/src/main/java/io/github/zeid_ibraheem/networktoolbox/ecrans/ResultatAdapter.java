package io.github.zeid_ibraheem.networktoolbox.ecrans;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.stockage.Resultat;

/** Adaptateur de la liste de l'historique (cours p. 33-34). */
public class ResultatAdapter extends RecyclerView.Adapter<ResultatAdapter.ViewHolder> {

    /** Ce qu'on fait quand on touche une ligne : défini par l'activité. */
    public interface AuClic {
        void clic(Resultat r);

        void clicLong(Resultat r);
    }

    private final List<Resultat> resultats;
    private final AuClic auClic;

    public ResultatAdapter(List<Resultat> resultats, AuClic auClic) {
        this.resultats = resultats;
        this.auClic = auClic;
    }

    /** Une ligne : garde les références de ses éléments. */
    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView titre;
        final TextView date;

        ViewHolder(View ligne) {
            super(ligne);
            titre = ligne.findViewById(R.id.titre_resultat);
            date = ligne.findViewById(R.id.date_resultat);
        }
    }

    @Override
    public int getItemCount() {
        return resultats.size();   // nombre de lignes
    }

    /** Crée une ligne vide à partir de item_resultat.xml. */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View ligne = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_resultat, parent, false);
        return new ViewHolder(ligne);
    }

    /** Remplit la ligne avec le résultat à cette position. */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Resultat r = resultats.get(position);
        String outil = holder.itemView.getContext().getString(Textes.nomOutil(r.outil));
        holder.titre.setText(outil + " · " + r.resume);
        holder.date.setText(DateUtils.getRelativeTimeSpanString(r.date));   // "il y a 5 minutes"

        // clic sur la ligne (cours p. 35)
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) auClic.clic(resultats.get(pos));
        });
        holder.itemView.setOnLongClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) auClic.clicLong(resultats.get(pos));
            return true;
        });
    }
}
