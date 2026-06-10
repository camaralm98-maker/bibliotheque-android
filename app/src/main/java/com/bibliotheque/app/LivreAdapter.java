package com.bibliotheque.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LivreAdapter extends RecyclerView.Adapter<LivreAdapter.LivreViewHolder> {

    private List<Livre> livres;
    private OnLivreClickListener listener;

    public interface OnLivreClickListener {
        void onLivreClick(Livre livre);
    }

    public LivreAdapter(List<Livre> livres, OnLivreClickListener listener) {
        this.livres = livres;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LivreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_livre, parent, false);
        return new LivreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LivreViewHolder holder, int position) {
        Livre livre = livres.get(position);
        holder.tvTitre.setText(livre.getTitre());
        holder.tvAuteur.setText(livre.getAuteur());
        holder.tvCategorie.setText(livre.getCategorie());
        holder.tvDisponibilite.setText(
                livre.getExemplairesDisponibles() + "/" + livre.getNombreExemplaires()
        );

        if (livre.isDisponible()) {
            holder.tvDisponibilite.setTextColor(0xFF198754);
        } else {
            holder.tvDisponibilite.setTextColor(0xFFDC3545);
        }

        holder.itemView.setOnClickListener(v -> listener.onLivreClick(livre));
    }

    @Override
    public int getItemCount() {
        return livres.size();
    }

    static class LivreViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitre, tvAuteur, tvCategorie, tvDisponibilite;

        LivreViewHolder(View itemView) {
            super(itemView);
            tvTitre = itemView.findViewById(R.id.tvTitreLivre);
            tvAuteur = itemView.findViewById(R.id.tvAuteurLivre);
            tvCategorie = itemView.findViewById(R.id.tvCategorieLivre);
            tvDisponibilite = itemView.findViewById(R.id.tvDisponibilite);
        }
    }
}