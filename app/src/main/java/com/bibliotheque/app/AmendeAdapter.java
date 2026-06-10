package com.bibliotheque.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AmendeAdapter extends RecyclerView.Adapter<AmendeAdapter.AmendeViewHolder> {

    private List<Amende> amendes;
    private OnAmendeClickListener listener;

    public interface OnAmendeClickListener {
        void onAmendeClick(Amende amende);
    }

    public AmendeAdapter(List<Amende> amendes, OnAmendeClickListener listener) {
        this.amendes = amendes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AmendeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_amende, parent, false);
        return new AmendeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AmendeViewHolder holder, int position) {
        Amende amende = amendes.get(position);
        holder.tvNomMembre.setText(amende.getNomMembre());
        holder.tvTitreLivre.setText(amende.getTitreLivre());
        holder.tvMontant.setText(String.format("%.0f", amende.getMontant()) + " GNF");

        if (amende.isPaye()) {
            holder.tvStatut.setText("Payée");
            holder.tvStatut.setBackgroundColor(0xFF198754);
        } else {
            holder.tvStatut.setText("Impayée");
            holder.tvStatut.setBackgroundColor(0xFFDC3545);
        }

        holder.itemView.setOnClickListener(v -> listener.onAmendeClick(amende));
    }

    @Override
    public int getItemCount() {
        return amendes.size();
    }

    static class AmendeViewHolder extends RecyclerView.ViewHolder {
        TextView tvNomMembre, tvTitreLivre, tvMontant, tvStatut;

        AmendeViewHolder(View itemView) {
            super(itemView);
            tvNomMembre = itemView.findViewById(R.id.tvNomMembreAmende);
            tvTitreLivre = itemView.findViewById(R.id.tvTitreLivreAmende);
            tvMontant = itemView.findViewById(R.id.tvMontantAmende);
            tvStatut = itemView.findViewById(R.id.tvStatutAmende);
        }
    }
}