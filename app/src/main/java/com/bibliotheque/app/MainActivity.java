package com.bibliotheque.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import android.widget.TextView;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    CardView cardLivres, cardMembres, cardEmprunts, cardStats;
    CardView cardAmendes, cardProfil, cardCategories, cardRecherche;
    CardView cardAPropos, cardDeconnexion;
    NotificationHelper notificationHelper;
    EmpruntDAO empruntDAO;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferences = getSharedPreferences("BibliothequePrefs", MODE_PRIVATE);

        cardLivres = findViewById(R.id.cardLivres);
        cardMembres = findViewById(R.id.cardMembres);
        cardEmprunts = findViewById(R.id.cardEmprunts);
        cardStats = findViewById(R.id.cardStats);
        cardAmendes = findViewById(R.id.cardAmendes);
        cardProfil = findViewById(R.id.cardProfil);
        cardCategories = findViewById(R.id.cardCategories);
        cardRecherche = findViewById(R.id.cardRecherche);
        cardAPropos = findViewById(R.id.cardAPropos);
        cardDeconnexion = findViewById(R.id.cardDeconnexion);

        notificationHelper = new NotificationHelper(this);
        empruntDAO = new EmpruntDAO(this);
        empruntDAO.open();
        notificationHelper.verifierRetards(empruntDAO);

        // Badge emprunts en cours
        TextView tvBadge = findViewById(R.id.tvBadgeEmprunts);
        List<Emprunt> tousEmprunts = empruntDAO.getTousLesEmprunts();
        int enCours = 0;
        int enRetard = 0;
        for (Emprunt e : tousEmprunts) {
            if (e.getStatut().equals("en_cours")) enCours++;
            if (e.getStatut().equals("en_retard")) enRetard++;
        }
        int total = enCours + enRetard;
        if (total > 0) {
            tvBadge.setVisibility(android.view.View.VISIBLE);
            tvBadge.setText(String.valueOf(total));
        } else {
            tvBadge.setVisibility(android.view.View.GONE);
        }

        cardLivres.setOnClickListener(v -> {
            startActivity(new Intent(this, LivresActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        cardMembres.setOnClickListener(v -> {
            startActivity(new Intent(this, MembresActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        cardEmprunts.setOnClickListener(v -> {
            startActivity(new Intent(this, EmpruntsActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        cardStats.setOnClickListener(v -> {
            startActivity(new Intent(this, DashboardActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        cardAmendes.setOnClickListener(v -> {
            startActivity(new Intent(this, AmendesActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        cardProfil.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfilActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        cardCategories.setOnClickListener(v -> {
            startActivity(new Intent(this, CategoriesActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        cardRecherche.setOnClickListener(v -> {
            startActivity(new Intent(this, RechercheActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        cardAPropos.setOnClickListener(v -> {
            startActivity(new Intent(this, AProposActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        cardDeconnexion.setOnClickListener(v -> {
            sharedPreferences.edit().putBoolean("isLoggedIn", false).apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        empruntDAO.close();
    }
}