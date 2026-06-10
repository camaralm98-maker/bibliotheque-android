package com.bibliotheque.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MembreAdapter extends RecyclerView.Adapter<MembreAdapter.MembreViewHolder> {

    private List<Membre> membres;
    private OnMembreClickListener listener;

    public interface OnMembreClickListener {
        void onMembreClick(Membre membre);
    }

    public MembreAdapter(List<Membre> membres, OnMembreClickListener listener) {
        this.membres = membres;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MembreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_membre, parent, false);
        return new MembreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MembreViewHolder holder, int position) {
        Membre membre = membres.get(position);
        holder.tvNom.setText(membre.getNomComplet());
        holder.tvEmail.setText(membre.getEmail());
        holder.tvNumeroCarte.setText(membre.getNumeroCarte());
        holder.tvType.setText(membre.getType());

        switch (membre.getType()) {
            case "enseignant":
                holder.tvType.setBackgroundColor(0xFF198754);
                break;
            case "personnel":
                holder.tvType.setBackgroundColor(0xFF6C757D);
                break;
            default:
                holder.tvType.setBackgroundColor(0xFF0D6EFD);
                break;
        }

        holder.itemView.setOnClickListener(v -> listener.onMembreClick(membre));
    }

    @Override
    public int getItemCount() {
        return membres.size();
    }

    static class MembreViewHolder extends RecyclerView.ViewHolder {
        TextView tvNom, tvEmail, tvNumeroCarte, tvType;

        MembreViewHolder(View itemView) {
            super(itemView);
            tvNom = itemView.findViewById(R.id.tvNomMembre);
            tvEmail = itemView.findViewById(R.id.tvEmailMembre);
            tvNumeroCarte = itemView.findViewById(R.id.tvNumeroCarte);
            tvType = itemView.findViewById(R.id.tvTypeMembre);
        }
    }
}