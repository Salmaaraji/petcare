/*
 * Projet : PetCare
 * Fichier : AnimalDetailActivity.java
 * Description : Fiche détaillée d'un animal et accès aux rappels
 * Responsable(s) :
- Yamane Malak
 * Raji Salma
 * Radimi Basma
 * Talami Abderrahman */
package com.example.petcare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AnimalDetailActivity extends AppCompatActivity {

    private int position = -1;
    private TextView tvNomTitre, tvEspece, tvSexe, tvNaissance, tvAge, tvPoids, tvRappels;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_animal_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.titre_fiche);
        }

        tvNomTitre = findViewById(R.id.tvNomTitre);
        tvEspece = findViewById(R.id.tvEspece);
        tvSexe = findViewById(R.id.tvSexe);
        tvNaissance = findViewById(R.id.tvNaissance);
        tvAge = findViewById(R.id.tvAge);
        tvPoids = findViewById(R.id.tvPoids);
        tvRappels = findViewById(R.id.tvRappels);

        // Donnée reçue de MainActivity
        position = getIntent().getIntExtra("position", -1);

        findViewById(R.id.btnRappel).setOnClickListener(v -> {
            if (position < 0 || position >= AnimalStore.animaux.size()) return;
            Intent intent = new Intent(this, RappelActivity.class);
            intent.putExtra("animal", AnimalStore.animaux.get(position).getNom());
            startActivity(intent);
        });

        findViewById(R.id.btnModifier).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddAnimalActivity.class);
            intent.putExtra("position", position);
            startActivity(intent);
        });

        findViewById(R.id.btnRetour).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        afficherAnimal(); // actualise l'affichage après une modification ou un rappel ajouté
    }

    private void afficherAnimal() {
        if (position < 0 || position >= AnimalStore.animaux.size()) {
            finish();
            return;
        }
        Animal a = AnimalStore.animaux.get(position);
        tvNomTitre.setText(a.getNom());
        tvEspece.setText(a.getEspece());
        tvSexe.setText(a.getSexe());
        tvNaissance.setText(a.getDateNaissance());
        tvAge.setText(getString(R.string.age_format, a.getAge()));
        tvPoids.setText(getString(R.string.poids_format, a.getPoids()));

        StringBuilder sb = new StringBuilder();
        for (RappelActivity.Rappel r : RappelActivity.rappels) {
            if (r.animal.equals(a.getNom())) {
                if (sb.length() > 0) sb.append("\n");
                sb.append("• ").append(r.soin).append(" - ").append(r.date)
                        .append(" ").append(r.heure);
            }
        }
        tvRappels.setText(sb.length() == 0 ? getString(R.string.aucun_rappel) : sb.toString());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
