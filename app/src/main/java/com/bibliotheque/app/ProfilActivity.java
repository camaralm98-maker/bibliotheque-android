package com.bibliotheque.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfilActivity extends AppCompatActivity {

    EditText etNom, etEmail, etAncienMotDePasse, etNouveauMotDePasse;
    Button btnModifier, btnChangerMotDePasse;
    TextView tvEmail;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mon Profil");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        sharedPreferences = getSharedPreferences("BibliothequePrefs", MODE_PRIVATE);

        etNom = findViewById(R.id.etNomProfil);
        etEmail = findViewById(R.id.etEmailProfil);
        etAncienMotDePasse = findViewById(R.id.etAncienMotDePasse);
        etNouveauMotDePasse = findViewById(R.id.etNouveauMotDePasse);
        btnModifier = findViewById(R.id.btnModifierProfil);
        btnChangerMotDePasse = findViewById(R.id.btnChangerMotDePasse);
        tvEmail = findViewById(R.id.tvEmailActuel);

        // Charger les infos actuelles
        String emailActuel = sharedPreferences.getString("userEmail", "admin@bibliotheque.com");
        String nomActuel = sharedPreferences.getString("userName", "Admin");
        tvEmail.setText("Connecté en tant que : " + emailActuel);
        etNom.setText(nomActuel);
        etEmail.setText(emailActuel);

        btnModifier.setOnClickListener(v -> {
            String nom = etNom.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            if (nom.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs !", Toast.LENGTH_SHORT).show();
                return;
            }

            sharedPreferences.edit()
                    .putString("userName", nom)
                    .putString("userEmail", email)
                    .apply();

            Toast.makeText(this, "Profil mis à jour !", Toast.LENGTH_SHORT).show();
            tvEmail.setText("Connecté en tant que : " + email);
        });

        btnChangerMotDePasse.setOnClickListener(v -> {
            String ancien = etAncienMotDePasse.getText().toString().trim();
            String nouveau = etNouveauMotDePasse.getText().toString().trim();

            if (ancien.isEmpty() || nouveau.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir les deux champs !", Toast.LENGTH_SHORT).show();
                return;
            }

            String motDePasseActuel = sharedPreferences.getString("userPassword", "password123");

            if (!ancien.equals(motDePasseActuel)) {
                Toast.makeText(this, "Ancien mot de passe incorrect !", Toast.LENGTH_SHORT).show();
                return;
            }

            if (nouveau.length() < 6) {
                Toast.makeText(this, "Le mot de passe doit avoir au moins 6 caractères !", Toast.LENGTH_SHORT).show();
                return;
            }

            sharedPreferences.edit().putString("userPassword", nouveau).apply();
            etAncienMotDePasse.setText("");
            etNouveauMotDePasse.setText("");
            Toast.makeText(this, "Mot de passe changé avec succès !", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        return true;
    }
}