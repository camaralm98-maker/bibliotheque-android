package com.bibliotheque.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class EmpruntAdapter extends RecyclerView.Adapter<EmpruntAdapter.EmpruntViewHolder> {

    private List<Emprunt> emprunts;
    private OnEmpruntClickListener listener;

    public interface OnEmpruntClickListener {
        void onEmpruntClick(Emprunt emprunt);
    }

    public EmpruntAdapter(List<Emprunt> emprunts, OnEmpruntClickListener listener) {
        this.emprunts = emprunts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EmpruntViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_emprunt, parent, false);
        return new EmpruntViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmpruntViewHolder holder, int position) {
        Emprunt emprunt = emprunts.get(position);
        holder.tvTitre.setText(emprunt.getTitreLivre());
        holder.tvMembre.setText(emprunt.getNomMembre());
        holder.tvDateRetour.setText("Retour : " + emprunt.getDateRetourPrevue());
        holder.tvStatut.setText(emprunt.getStatut().replace("_", " "));

        // Couleur statut
        switch (emprunt.getStatut()) {
            case "retourne":
                holder.tvStatut.setBackgroundColor(0xFF198754);
                holder.layoutBoutons.setVisibility(View.GONE);
                break;
            case "en_retard":
                holder.tvStatut.setBackgroundColor(0xFFDC3545);
                holder.layoutBoutons.setVisibility(View.VISIBLE);
                holder.btnRenouveler.setVisibility(View.GONE);
                break;
            default:
                holder.tvStatut.setBackgroundColor(0xFFFFC107);
                holder.layoutBoutons.setVisibility(View.VISIBLE);
                holder.btnRenouveler.setVisibility(View.VISIBLE);
                break;
        }

        // Bouton retourner
        holder.btnRetourner.setOnClickListener(v -> listener.onEmpruntClick(emprunt));

        // Bouton renouveler
        holder.btnRenouveler.setOnClickListener(v -> {
            if (listener instanceof OnEmpruntRenouvelerListener) {
                ((OnEmpruntRenouvelerListener) listener).onEmpruntRenouveler(emprunt);
            }
        });
    }

    @Override
    public int getItemCount() {
        return emprunts.size();
    }

    public interface OnEmpruntRenouvelerListener {
        void onEmpruntRenouveler(Emprunt emprunt);
    }

    static class EmpruntViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitre, tvMembre, tvDateRetour, tvStatut;
        Button btnRetourner, btnRenouveler;
        LinearLayout layoutBoutons;

        EmpruntViewHolder(View itemView) {
            super(itemView);
            tvTitre = itemView.findViewById(R.id.tvTitreEmprunt);
            tvMembre = itemView.findViewById(R.id.tvMembreEmprunt);
            tvDateRetour = itemView.findViewById(R.id.tvDateRetour);
            tvStatut = itemView.findViewById(R.id.tvStatutEmprunt);
            btnRetourner = itemView.findViewById(R.id.btnRetourner);
            btnRenouveler = itemView.findViewById(R.id.btnRenouveler);
            layoutBoutons = itemView.findViewById(R.id.layoutBoutons);
        }
    }
}