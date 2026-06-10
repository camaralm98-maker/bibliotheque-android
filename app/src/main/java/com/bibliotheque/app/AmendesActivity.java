package com.bibliotheque.app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AmendesActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    AmendeDAO amendeDAO;
    List<Amende> amendes;
    AmendeAdapter adapter;
    TextView tvTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_amendes);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Gestion des Amendes");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        try {
            recyclerView = findViewById(R.id.recyclerViewAmendes);
            tvTotal = findViewById(R.id.tvTotalAmendes);

            amendeDAO = new AmendeDAO(this);
            amendeDAO.open();

            // Créer la table si elle n'existe pas
            amendeDAO.creerTableSiNecessaire();

            chargerAmendes();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    private void chargerAmendes() {
        amendes = amendeDAO.getToutesLesAmendes();
        adapter = new AmendeAdapter(amendes, this::afficherOptionsAmende);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        double total = amendeDAO.getTotalAmendesImpayees();
        tvTotal.setText("Total impayé : " + String.format("%.0f", total) + " GNF");
    }

    private void afficherOptionsAmende(Amende amende) {
        if (amende.isPaye()) {
            Toast.makeText(this, "Cette amende est déjà payée !", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Amende — " + amende.getNomMembre())
                .setMessage("Livre : " + amende.getTitreLivre() +
                        "\nMontant : " + String.format("%.0f", amende.getMontant()) + " GNF")
                .setPositiveButton("Marquer payée", (dialog, which) -> {
                    amendeDAO.payerAmende(amende.getId());
                    chargerAmendes();
                    Toast.makeText(this, "Amende payée !", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        amendeDAO.close();
    }
}