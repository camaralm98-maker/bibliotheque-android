package com.bibliotheque.app;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class RechercheActivity extends AppCompatActivity {

    EditText etRecherche;
    LinearLayout layoutResultats;
    LivreDAO livreDAO;
    MembreDAO membreDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recherche);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Recherche globale");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etRecherche = findViewById(R.id.etRechercheGlobale);
        layoutResultats = findViewById(R.id.layoutResultats);

        livreDAO = new LivreDAO(this);
        membreDAO = new MembreDAO(this);
        livreDAO.open();
        membreDAO.open();

        etRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                rechercherTout(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void rechercherTout(String query) {
        layoutResultats.removeAllViews();

        if (query.isEmpty()) return;

        // Rechercher livres
        List<Livre> livres = livreDAO.rechercherLivres(query);
        if (!livres.isEmpty()) {
            ajouterTitreSSection("📚 Livres (" + livres.size() + ")");
            for (Livre l : livres) {
                ajouterItem("• " + l.getTitre() + " — " + l.getAuteur() +
                        " (" + l.getExemplairesDisponibles() + " dispo.)");
            }
        }

        // Rechercher membres
        List<Membre> membres = membreDAO.rechercherMembres(query);
        if (!membres.isEmpty()) {
            ajouterTitreSSection("👥 Membres (" + membres.size() + ")");
            for (Membre m : membres) {
                ajouterItem("• " + m.getNomComplet() + " — " + m.getNumeroCarte());
            }
        }

        if (livres.isEmpty() && membres.isEmpty()) {
            ajouterItem("Aucun résultat trouvé pour : " + query);
        }
    }

    private void ajouterTitreSSection(String titre) {
        TextView tv = new TextView(this);
        tv.setText(titre);
        tv.setTextSize(16);
        tv.setTextColor(0xFF198754);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setPadding(16, 20, 16, 8);
        layoutResultats.addView(tv);
    }

    private void ajouterItem(String texte) {
        TextView tv = new TextView(this);
        tv.setText(texte);
        tv.setTextSize(14);
        tv.setTextColor(0xFF1A1A2E);
        tv.setPadding(24, 8, 16, 8);
        layoutResultats.addView(tv);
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
    }
}