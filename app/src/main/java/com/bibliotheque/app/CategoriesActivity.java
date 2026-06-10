package com.bibliotheque.app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class CategoriesActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAjouter;
    CategorieDAO categorieDAO;
    List<Categorie> categories;
    CategorieAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Gestion des Catégories");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerViewCategories);
        fabAjouter = findViewById(R.id.fabAjouterCategorie);

        categorieDAO = new CategorieDAO(this);
        categorieDAO.open();
        categorieDAO.creerTableSiNecessaire();

        chargerCategories();

        fabAjouter.setOnClickListener(v -> afficherDialogAjouter());
    }

    private void chargerCategories() {
        categories = categorieDAO.getToutesLesCategories();
        adapter = new CategorieAdapter(categories, this::afficherOptionsCategorie);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void afficherDialogAjouter() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ajouter une catégorie");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_categorie, null);
        builder.setView(view);

        EditText etNom = view.findViewById(R.id.etNomCategorie);
        EditText etDescription = view.findViewById(R.id.etDescriptionCategorie);

        builder.setPositiveButton("Ajouter", (dialog, which) -> {
            String nom = etNom.getText().toString().trim();
            String description = etDescription.getText().toString().trim();

            if (nom.isEmpty()) {
                Toast.makeText(this, "Le nom est obligatoire !", Toast.LENGTH_SHORT).show();
                return;
            }

            Categorie categorie = new Categorie(nom, description);
            categorieDAO.ajouterCategorie(categorie);
            chargerCategories();
            Toast.makeText(this, "Catégorie ajoutée !", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void afficherOptionsCategorie(Categorie categorie) {
        String[] options = {"Modifier", "Supprimer"};
        new AlertDialog.Builder(this)
                .setTitle(categorie.getNom())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) afficherDialogModifier(categorie);
                    else confirmerSuppression(categorie);
                }).show();
    }

    private void afficherDialogModifier(Categorie categorie) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifier la catégorie");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_categorie, null);
        builder.setView(view);

        EditText etNom = view.findViewById(R.id.etNomCategorie);
        EditText etDescription = view.findViewById(R.id.etDescriptionCategorie);

        etNom.setText(categorie.getNom());
        etDescription.setText(categorie.getDescription());

        builder.setPositiveButton("Modifier", (dialog, which) -> {
            categorie.setNom(etNom.getText().toString().trim());
            categorie.setDescription(etDescription.getText().toString().trim());
            categorieDAO.modifierCategorie(categorie);
            chargerCategories();
            Toast.makeText(this, "Catégorie modifiée !", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void confirmerSuppression(Categorie categorie) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer")
                .setMessage("Supprimer " + categorie.getNom() + " ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    categorieDAO.supprimerCategorie(categorie.getId());
                    chargerCategories();
                    Toast.makeText(this, "Catégorie supprimée !", Toast.LENGTH_SHORT).show();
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
        categorieDAO.close();
    }
}