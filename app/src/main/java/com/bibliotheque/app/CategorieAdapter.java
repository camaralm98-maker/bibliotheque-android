package com.bibliotheque.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CategorieAdapter extends RecyclerView.Adapter<CategorieAdapter.CategorieViewHolder> {

    private List<Categorie> categories;
    private OnCategorieClickListener listener;

    public interface OnCategorieClickListener {
        void onCategorieClick(Categorie categorie);
    }

    public CategorieAdapter(List<Categorie> categories, OnCategorieClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategorieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_categorie, parent, false);
        return new CategorieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategorieViewHolder holder, int position) {
        Categorie categorie = categories.get(position);
        holder.tvNom.setText(categorie.getNom());
        holder.tvDescription.setText(categorie.getDescription() != null ?
                categorie.getDescription() : "Aucune description");

        holder.itemView.setOnClickListener(v -> listener.onCategorieClick(categorie));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategorieViewHolder extends RecyclerView.ViewHolder {
        TextView tvNom, tvDescription;

        CategorieViewHolder(View itemView) {
            super(itemView);
            tvNom = itemView.findViewById(R.id.tvNomCategorie);
            tvDescription = itemView.findViewById(R.id.tvDescriptionCategorie);
        }
    }
}