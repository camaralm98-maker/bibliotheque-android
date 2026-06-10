package com.bibliotheque.app;

import android.app.AlertDialog;
import java.util.ArrayList;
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
import com.bibliotheque.app.EmpruntDAO;

public class LivresActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAjouter;
    LivreDAO livreDAO;
    List<Livre> livres;
    LivreAdapter adapter;
    LinearLayout layoutVide;
    EditText etRecherche;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_livres);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("📚 Gestion des Livres");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerViewLivres);
        fabAjouter = findViewById(R.id.fabAjouterLivre);
        layoutVide = findViewById(R.id.layoutVideLivres);
        etRecherche = findViewById(R.id.etRecherche);

        livreDAO = new LivreDAO(this);
        livreDAO.open();

        chargerLivres();

        // Recherche en temps réel
        etRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                rechercherLivres(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        fabAjouter.setOnClickListener(v -> afficherDialogAjouter());
    }

    private void chargerLivres() {
        livres = livreDAO.getTousLesLivres();
        afficherLivres(livres);
    }

    private void rechercherLivres(String query) {
        if (query.isEmpty()) {
            chargerLivres();
        } else {
            List<Livre> resultats = livreDAO.rechercherLivres(query);
            afficherLivres(resultats);
        }
    }

    private void afficherLivres(List<Livre> liste) {
        if (liste.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            layoutVide.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutVide.setVisibility(View.GONE);
            adapter = new LivreAdapter(liste, this::afficherOptionsLivre);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);
        }
    }

    private void afficherDialogAjouter() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ajouter un livre");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_livre, null);
        builder.setView(view);

        EditText etTitre = view.findViewById(R.id.etTitre);
        EditText etAuteur = view.findViewById(R.id.etAuteur);
        EditText etIsbn = view.findViewById(R.id.etIsbn);
        EditText etExemplaires = view.findViewById(R.id.etExemplaires);
        Spinner spinnerCategorie = view.findViewById(R.id.spinnerCategorie);

        String[] categories = {"Informatique", "Mathématiques", "Physique", "Droit", "Economie", "Littérature", "Histoire", "Autre"};
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(adapterSpinner);

        builder.setPositiveButton("Ajouter", (dialog, which) -> {
            String titre = etTitre.getText().toString().trim();
            String auteur = etAuteur.getText().toString().trim();
            String isbn = etIsbn.getText().toString().trim();
            String categorie = spinnerCategorie.getSelectedItem().toString();
            int exemplaires = etExemplaires.getText().toString().isEmpty() ? 1 :
                    Integer.parseInt(etExemplaires.getText().toString());

            if (titre.isEmpty() || auteur.isEmpty()) {
                Toast.makeText(this, "Titre et auteur obligatoires !", Toast.LENGTH_SHORT).show();
                return;
            }

            Livre livre = new Livre(titre, auteur, isbn, categorie, exemplaires);
            livreDAO.ajouterLivre(livre);
            chargerLivres();
            Toast.makeText(this, "Livre ajouté !", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void afficherOptionsLivre(Livre livre) {
        String[] options = {"Modifier", "Historique", "Supprimer"};
        new AlertDialog.Builder(this)
                .setTitle(livre.getTitre())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) afficherDialogModifier(livre);
                    else if (which == 1) afficherHistorique(livre);
                    else confirmerSuppression(livre);
                }).show();
    }
    private void afficherHistorique(Livre livre) {
        try {
            EmpruntDAO empruntDAOLocal = new EmpruntDAO(this);
            empruntDAOLocal.open();
            List<Emprunt> tousEmprunts = empruntDAOLocal.getTousLesEmprunts();
            empruntDAOLocal.close();

            List<Emprunt> empruntsLivre = new ArrayList<>();
            for (Emprunt e : tousEmprunts) {
                if (e.getLivreId() == livre.getId()) {
                    empruntsLivre.add(e);
                }
            }

            if (empruntsLivre.isEmpty()) {
                new AlertDialog.Builder(this)
                        .setTitle("Historique — " + livre.getTitre())
                        .setMessage("Aucun emprunt pour ce livre.")
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (Emprunt e : empruntsLivre) {
                sb.append("Membre : ").append(e.getNomMembre()).append("\n");
                sb.append("Date : ").append(e.getDateEmprunt()).append("\n");
                sb.append("Statut : ").append(e.getStatut()).append("\n");
                sb.append("------------------\n");
            }

            new AlertDialog.Builder(this)
                    .setTitle("Historique — " + livre.getTitre())
                    .setMessage(sb.toString())
                    .setPositiveButton("OK", null)
                    .show();

        } catch (Exception e) {
            Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void afficherDialogModifier(Livre livre) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifier le livre");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_livre, null);
        builder.setView(view);

        EditText etTitre = view.findViewById(R.id.etTitre);
        EditText etAuteur = view.findViewById(R.id.etAuteur);
        EditText etIsbn = view.findViewById(R.id.etIsbn);
        EditText etExemplaires = view.findViewById(R.id.etExemplaires);

        etTitre.setText(livre.getTitre());
        etAuteur.setText(livre.getAuteur());
        etIsbn.setText(livre.getIsbn());
        etExemplaires.setText(String.valueOf(livre.getNombreExemplaires()));

        builder.setPositiveButton("Modifier", (dialog, which) -> {
            livre.setTitre(etTitre.getText().toString().trim());
            livre.setAuteur(etAuteur.getText().toString().trim());
            livre.setIsbn(etIsbn.getText().toString().trim());
            livre.setNombreExemplaires(Integer.parseInt(etExemplaires.getText().toString()));
            livreDAO.modifierLivre(livre);
            chargerLivres();
            Toast.makeText(this, "Livre modifié !", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void confirmerSuppression(Livre livre) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer")
                .setMessage("Supprimer " + livre.getTitre() + " ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    livreDAO.supprimerLivre(livre.getId());
                    chargerLivres();
                    Toast.makeText(this, "Livre supprimé !", Toast.LENGTH_SHORT).show();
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
        livreDAO.close();
    }
}