package com.bibliotheque.app;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    TextView tvTotalLivres, tvTotalMembres, tvEmpruntsEnCours, tvEmpruntsRetournes;
    TextView tvTotalAmendes, tvTopLivre, tvTopMembre;
    LivreDAO livreDAO;
    MembreDAO membreDAO;
    EmpruntDAO empruntDAO;
    AmendeDAO amendeDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tableau de bord");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvTotalLivres = findViewById(R.id.tvTotalLivres);
        tvTotalMembres = findViewById(R.id.tvTotalMembres);
        tvEmpruntsEnCours = findViewById(R.id.tvEmpruntsEnCours);
        tvEmpruntsRetournes = findViewById(R.id.tvEmpruntsRetournes);
        tvTotalAmendes = findViewById(R.id.tvTotalAmendes);
        tvTopLivre = findViewById(R.id.tvTopLivre);
        tvTopMembre = findViewById(R.id.tvTopMembre);

        livreDAO = new LivreDAO(this);
        membreDAO = new MembreDAO(this);
        empruntDAO = new EmpruntDAO(this);
        amendeDAO = new AmendeDAO(this);

        livreDAO.open();
        membreDAO.open();
        empruntDAO.open();
        amendeDAO.open();
        amendeDAO.creerTableSiNecessaire();

        chargerStatistiques();
    }

    private void chargerStatistiques() {
        int totalLivres = livreDAO.getTousLesLivres().size();
        int totalMembres = membreDAO.getTousLesMembres().size();
        List<Emprunt> tousEmprunts = empruntDAO.getTousLesEmprunts();

        int empruntsEnCours = 0;
        int empruntsRetournes = 0;

        for (Emprunt e : tousEmprunts) {
            if (e.getStatut().equals("en_cours")) empruntsEnCours++;
            else if (e.getStatut().equals("retourne")) empruntsRetournes++;
        }

        double totalAmendesImpayees = amendeDAO.getTotalAmendesImpayees();

        tvTotalLivres.setText(String.valueOf(totalLivres));
        tvTotalMembres.setText(String.valueOf(totalMembres));
        tvEmpruntsEnCours.setText(String.valueOf(empruntsEnCours));
        tvEmpruntsRetournes.setText(String.valueOf(empruntsRetournes));
        tvTotalAmendes.setText(String.format("%.0f", totalAmendesImpayees) + " GNF");

        // Top livre
        String topLivre = livreDAO.getTopLivre();
        tvTopLivre.setText(topLivre != null ? topLivre : "Aucun emprunt");

        // Top membre
        String topMembre = membreDAO.getTopMembre();
        tvTopMembre.setText(topMembre != null ? topMembre : "Aucun emprunt");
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
        membreDAO.close();
        empruntDAO.close();
        amendeDAO.close();
    }
}