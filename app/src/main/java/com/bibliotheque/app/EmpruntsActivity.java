package com.bibliotheque.app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class EmpruntsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAjouter;
    Button btnTous, btnEnCours, btnEnRetard, btnRetournes;
    EmpruntDAO empruntDAO;
    LivreDAO livreDAO;
    MembreDAO membreDAO;
    List<Emprunt> emprunts;
    List<Emprunt> tousEmprunts;
    EmpruntAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emprunts);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Gestion des Emprunts");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerViewEmprunts);
        fabAjouter = findViewById(R.id.fabAjouterEmprunt);
        btnTous = findViewById(R.id.btnTous);
        btnEnCours = findViewById(R.id.btnEnCours);
        btnEnRetard = findViewById(R.id.btnEnRetard);
        btnRetournes = findViewById(R.id.btnRetournes);

        empruntDAO = new EmpruntDAO(this);
        livreDAO = new LivreDAO(this);
        membreDAO = new MembreDAO(this);

        empruntDAO.open();
        livreDAO.open();
        membreDAO.open();

        empruntDAO.verifierEtMettreAJourRetards();
        chargerEmprunts();

        fabAjouter.setOnClickListener(v -> afficherDialogAjouter());

        btnTous.setOnClickListener(v -> filtrerEmprunts("tous"));
        btnEnCours.setOnClickListener(v -> filtrerEmprunts("en_cours"));
        btnEnRetard.setOnClickListener(v -> filtrerEmprunts("en_retard"));
        btnRetournes.setOnClickListener(v -> filtrerEmprunts("retourne"));
    }

    private void filtrerEmprunts(String filtre) {
        List<Emprunt> listeFiltre = new ArrayList<>();
        if (filtre.equals("tous")) {
            listeFiltre = tousEmprunts;
        } else {
            for (Emprunt e : tousEmprunts) {
                if (e.getStatut().equals(filtre)) {
                    listeFiltre.add(e);
                }
            }
        }
        afficherEmprunts(listeFiltre);
    }

    private void chargerEmprunts() {
        tousEmprunts = empruntDAO.getTousLesEmprunts();
        afficherEmprunts(tousEmprunts);
    }

    private void afficherEmprunts(List<Emprunt> liste) {
        final List<Emprunt> listeFinale = liste;
        adapter = new EmpruntAdapter(liste, emprunt -> retournerEmprunt(emprunt)) {
            @Override
            public void onBindViewHolder(EmpruntAdapter.EmpruntViewHolder holder, int position) {
                super.onBindViewHolder(holder, position);
                Emprunt emprunt = listeFinale.get(position);
                holder.btnRenouveler.setOnClickListener(v -> renouvelerEmprunt(emprunt));
            }
        };
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void afficherDialogAjouter() {
        List<Livre> livresDisponibles = livreDAO.getTousLesLivres();
        List<Membre> membres = membreDAO.getTousLesMembres();

        if (livresDisponibles.isEmpty()) {
            Toast.makeText(this, "Aucun livre disponible !", Toast.LENGTH_SHORT).show();
            return;
        }

        if (membres.isEmpty()) {
            Toast.makeText(this, "Aucun membre trouvé !", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nouvel emprunt");
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_emprunt, null);
        builder.setView(view);

        Spinner spinnerLivre = view.findViewById(R.id.spinnerLivre);
        Spinner spinnerMembre = view.findViewById(R.id.spinnerMembre);
        Button btnDateRetour = view.findViewById(R.id.btnDateRetour);
        TextView tvDateSelectionnee = view.findViewById(R.id.tvDateSelectionnee);

        final String[] dateRetourChoisie = {""};

        List<String> titresLivres = new ArrayList<>();
        for (Livre l : livresDisponibles) {
            titresLivres.add(l.getTitre() + " (" + l.getExemplairesDisponibles() + " dispo.)");
        }

        List<String> nomsMembres = new ArrayList<>();
        for (Membre m : membres) {
            nomsMembres.add(m.getNomComplet() + " - " + m.getNumeroCarte());
        }

        ArrayAdapter<String> adapterLivres = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, titresLivres);
        adapterLivres.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLivre.setAdapter(adapterLivres);

        ArrayAdapter<String> adapterMembres = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nomsMembres);
        adapterMembres.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMembre.setAdapter(adapterMembres);

        btnDateRetour.setOnClickListener(v -> {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                    this,
                    (datePicker, year, month, day) -> {
                        String date = String.format("%02d/%02d/%04d", day, month + 1, year);
                        dateRetourChoisie[0] = date;
                        tvDateSelectionnee.setText("Date choisie : " + date);
                        tvDateSelectionnee.setTextColor(0xFF198754);
                    },
                    cal.get(java.util.Calendar.YEAR),
                    cal.get(java.util.Calendar.MONTH),
                    cal.get(java.util.Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });

        builder.setPositiveButton("Emprunter", (dialog, which) -> {
            if (dateRetourChoisie[0].isEmpty()) {
                Toast.makeText(this, "Veuillez choisir une date de retour !", Toast.LENGTH_SHORT).show();
                return;
            }

            int livreIndex = spinnerLivre.getSelectedItemPosition();
            int membreIndex = spinnerMembre.getSelectedItemPosition();

            Livre livre = livresDisponibles.get(livreIndex);
            Membre membre = membres.get(membreIndex);

            if (!livre.isDisponible()) {
                Toast.makeText(this, "Livre non disponible !", Toast.LENGTH_SHORT).show();
                return;
            }

            int empruntsEnCours = empruntDAO.getNombreEmpruntsEnCours(membre.getId());
            if (empruntsEnCours >= 3) {
                Toast.makeText(this, "Limite de 3 emprunts atteinte !", Toast.LENGTH_SHORT).show();
                return;
            }

            String dateEmprunt = new java.text.SimpleDateFormat("dd/MM/yyyy",
                    java.util.Locale.FRANCE).format(new java.util.Date());

            Emprunt emprunt = new Emprunt(livre.getId(), membre.getId(),
                    dateEmprunt, dateRetourChoisie[0]);
            empruntDAO.ajouterEmprunt(emprunt);

            livre.setExemplairesDisponibles(livre.getExemplairesDisponibles() - 1);
            livreDAO.modifierLivre(livre);

            chargerEmprunts();
            Toast.makeText(this, "Emprunt enregistré !", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void retournerEmprunt(Emprunt emprunt) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmer le retour")
                .setMessage("Retourner " + emprunt.getTitreLivre() + " ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    empruntDAO.retournerLivre(emprunt.getId());

                    List<Livre> livres = livreDAO.getTousLesLivres();
                    for (Livre l : livres) {
                        if (l.getId() == emprunt.getLivreId()) {
                            l.setExemplairesDisponibles(l.getExemplairesDisponibles() + 1);
                            livreDAO.modifierLivre(l);
                            break;
                        }
                    }

                    try {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(
                                "dd/MM/yyyy", java.util.Locale.FRANCE);
                        java.util.Date dateRetourPrevue = sdf.parse(emprunt.getDateRetourPrevue());
                        java.util.Date dateAujourdhui = new java.util.Date();

                        if (dateAujourdhui.after(dateRetourPrevue)) {
                            long diff = dateAujourdhui.getTime() - dateRetourPrevue.getTime();
                            long jours = diff / (1000 * 60 * 60 * 24);
                            double montant = jours * 500;

                            AmendeDAO amendeDAOLocal = new AmendeDAO(EmpruntsActivity.this);
                            amendeDAOLocal.open();
                            amendeDAOLocal.creerTableSiNecessaire();
                            Amende amende = new Amende(emprunt.getId(), montant);
                            amendeDAOLocal.ajouterAmende(amende);
                            amendeDAOLocal.close();

                            Toast.makeText(EmpruntsActivity.this,
                                    "Retour enregistré ! Amende : " +
                                            String.format("%.0f", montant) + " GNF (" + jours + " jours)",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(EmpruntsActivity.this,
                                    "Livre retourné sans amende !",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(EmpruntsActivity.this, "Livre retourné !",
                                Toast.LENGTH_SHORT).show();
                    }

                    chargerEmprunts();
                })
                .setNegativeButton("Non", null)
                .show();
    }

    private void renouvelerEmprunt(Emprunt emprunt) {
        new AlertDialog.Builder(this)
                .setTitle("Renouveler l'emprunt")
                .setMessage("Prolonger de 7 jours ?\nNouvelle date : " +
                        getNouvelleDate(emprunt.getDateRetourPrevue()))
                .setPositiveButton("Oui", (dialog, which) -> {
                    String nouvelleDate = getNouvelleDate(emprunt.getDateRetourPrevue());
                    empruntDAO.renouvelerEmprunt(emprunt.getId(), nouvelleDate);
                    chargerEmprunts();
                    Toast.makeText(this, "Emprunt renouvelé ! Nouvelle date : " + nouvelleDate,
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Non", null)
                .show();
    }

    private String getNouvelleDate(String dateActuelle) {
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(
                    "dd/MM/yyyy", java.util.Locale.FRANCE);
            java.util.Date date = sdf.parse(dateActuelle);
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(date);
            cal.add(java.util.Calendar.DAY_OF_MONTH, 7);
            return sdf.format(cal.getTime());
        } catch (Exception e) {
            return dateActuelle;
        }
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
        empruntDAO.close();
        livreDAO.close();
        membreDAO.close();
    }
}