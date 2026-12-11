package io.github.zeid_ibraheem.networktoolbox.ecrans.calculs;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import io.github.zeid_ibraheem.networktoolbox.R;

/** Adaptateur de la liste des calculateurs (même principe que l'historique, cours p. 33-35). */
public class CalculateurAdapter extends RecyclerView.Adapter<CalculateurAdapter.ViewHolder> {

    /** Clic sur un calculateur : défini par l'activité. */
    public interface AuClic {
        void clic(Calculateur c);
    }

    private final List<Calculateur> calculateurs;
    private final AuClic auClic;

    public CalculateurAdapter(List<Calculateur> calculateurs, AuClic auClic) {
        this.calculateurs = calculateurs;
        this.auClic = auClic;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView titre;
        final TextView description;

        ViewHolder(View ligne) {
            super(ligne);
            titre = ligne.findViewById(R.id.titre_calculateur);
            description = ligne.findViewById(R.id.description_calculateur);
        }
    }

    @Override
    public int getItemCount() {
        return calculateurs.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View ligne = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_calculateur, parent, false);
        return new ViewHolder(ligne);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Calculateur c = calculateurs.get(position);
        holder.titre.setText(c.titre);
        holder.description.setText(c.description);
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) auClic.clic(calculateurs.get(pos));
        });
    }
}
