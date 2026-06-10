package com.bibliotheque.app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MembresActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAjouter;
    MembreDAO membreDAO;
    List<Membre> membres;
    MembreAdapter adapter;
    LinearLayout layoutVide;
    EditText etRecherche;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_membres);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("👥 Gestion des Membres");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerViewMembres);
        fabAjouter = findViewById(R.id.fabAjouterMembre);
        layoutVide = findViewById(R.id.layoutVideMembres);
        etRecherche = findViewById(R.id.etRechercheMembre);

        membreDAO = new MembreDAO(this);
        membreDAO.open();

        chargerMembres();

        etRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                rechercherMembres(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        fabAjouter.setOnClickListener(v -> afficherDialogAjouter());
    }

    private void chargerMembres() {
        membres = membreDAO.getTousLesMembres();
        afficherMembres(membres);
    }

    private void rechercherMembres(String query) {
        if (query.isEmpty()) {
            chargerMembres();
        } else {
            List<Membre> resultats = membreDAO.rechercherMembres(query);
            afficherMembres(resultats);
        }
    }

    private void afficherMembres(List<Membre> liste) {
        if (liste.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            layoutVide.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutVide.setVisibility(View.GONE);
            adapter = new MembreAdapter(liste, this::afficherOptionsMembre);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);
        }
    }

    private void afficherDialogAjouter() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ajouter un membre");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_membre, null);
        builder.setView(view);

        EditText etNom = view.findViewById(R.id.etNom);
        EditText etPrenom = view.findViewById(R.id.etPrenom);
        EditText etEmail = view.findViewById(R.id.etEmail);
        EditText etTelephone = view.findViewById(R.id.etTelephone);
        EditText etNumeroCarte = view.findViewById(R.id.etNumeroCarte);
        Spinner spinnerType = view.findViewById(R.id.spinnerType);

        String[] types = {"etudiant", "enseignant", "personnel"};
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, types);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapterSpinner);

        builder.setPositiveButton("Ajouter", (dialog, which) -> {
            String nom = etNom.getText().toString().trim();
            String prenom = etPrenom.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String telephone = etTelephone.getText().toString().trim();
            String numeroCarte = etNumeroCarte.getText().toString().trim();
            String type = spinnerType.getSelectedItem().toString();

            if (nom.isEmpty() || prenom.isEmpty()) {
                Toast.makeText(this, "Nom et prénom obligatoires !", Toast.LENGTH_SHORT).show();
                return;
            }

            Membre membre = new Membre(nom, prenom, email, telephone, numeroCarte, type);
            membreDAO.ajouterMembre(membre);
            chargerMembres();
            Toast.makeText(this, "Membre ajouté !", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void afficherOptionsMembre(Membre membre) {
        String[] options = {"Modifier", "Supprimer"};
        new AlertDialog.Builder(this)
                .setTitle(membre.getNomComplet())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) afficherDialogModifier(membre);
                    else confirmerSuppression(membre);
                }).show();
    }

    private void afficherDialogModifier(Membre membre) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifier le membre");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_membre, null);
        builder.setView(view);

        EditText etNom = view.findViewById(R.id.etNom);
        EditText etPrenom = view.findViewById(R.id.etPrenom);
        EditText etEmail = view.findViewById(R.id.etEmail);
        EditText etTelephone = view.findViewById(R.id.etTelephone);
        EditText etNumeroCarte = view.findViewById(R.id.etNumeroCarte);

        etNom.setText(membre.getNom());
        etPrenom.setText(membre.getPrenom());
        etEmail.setText(membre.getEmail());
        etTelephone.setText(membre.getTelephone());
        etNumeroCarte.setText(membre.getNumeroCarte());

        builder.setPositiveButton("Modifier", (dialog, which) -> {
            membre.setNom(etNom.getText().toString().trim());
            membre.setPrenom(etPrenom.getText().toString().trim());
            membre.setEmail(etEmail.getText().toString().trim());
            membre.setTelephone(etTelephone.getText().toString().trim());
            membre.setNumeroCarte(etNumeroCarte.getText().toString().trim());
            membreDAO.modifierMembre(membre);
            chargerMembres();
            Toast.makeText(this, "Membre modifié !", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void confirmerSuppression(Membre membre) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer")
                .setMessage("Supprimer " + membre.getNomComplet() + " ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    membreDAO.supprimerMembre(membre.getId());
                    chargerMembres();
                    Toast.makeText(this, "Membre supprimé !", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Non", null)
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
        membreDAO.close();
    }
}