/*
 * Projet : PetCare
 * Fichier : AddAnimalActivity.java
 * Description : Formulaire d'ajout et de modification d'un animal
 * Responsable(s) :
 * - Yamane Malak
 */
package com.example.petcare;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddAnimalActivity extends AppCompatActivity {

    private static final String[] ESPECES =
            {"Chien", "Chat", "Oiseau", "Lapin", "Rongeur", "Poisson", "Autre"};

    private EditText etNom, etDate, etPoids;
    private Spinner spEspece;
    private RadioGroup rgSexe;
    private RadioButton rbMale, rbFemelle;

    private int position = -1;      // -1 = mode ajout, sinon index de l'animal à modifier
    private String ancienNom = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_animal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etNom = findViewById(R.id.etNom);
        etDate = findViewById(R.id.etDate);
        etPoids = findViewById(R.id.etPoids);
        spEspece = findViewById(R.id.spEspece);
        rgSexe = findViewById(R.id.rgSexe);
        rbMale = findViewById(R.id.rbMale);
        rbFemelle = findViewById(R.id.rbFemelle);
        Button btnDate = findViewById(R.id.btnDate);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);
        Button btnAnnuler = findViewById(R.id.btnAnnuler);

        // Mode modification si une position valide est transmise
        int pos = getIntent().getIntExtra("position", -1);
        boolean modification = pos >= 0 && pos < AnimalStore.animaux.size();

        ArrayList<String> especes = new ArrayList<>(Arrays.asList(ESPECES));
        Animal aModifier = null;
        if (modification) {
            position = pos;
            aModifier = AnimalStore.animaux.get(pos);
            if (!especes.contains(aModifier.getEspece())) {
                especes.add(aModifier.getEspece());
            }
        }

        ArrayAdapter<String> adapterEspece = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, especes);
        adapterEspece.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEspece.setAdapter(adapterEspece);

        if (aModifier != null) {
            ancienNom = aModifier.getNom();
            etNom.setText(aModifier.getNom());
            spEspece.setSelection(especes.indexOf(aModifier.getEspece()));
            if ("Femelle".equalsIgnoreCase(aModifier.getSexe())) {
                rbFemelle.setChecked(true);
            } else {
                rbMale.setChecked(true);
            }
            etDate.setText(aModifier.getDateNaissance());
            etPoids.setText(String.valueOf(aModifier.getPoids()));
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Modifier un animal");
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Ajouter un animal");
        }

        btnDate.setOnClickListener(v -> ouvrirCalendrier());
        btnEnregistrer.setOnClickListener(v -> enregistrer());
        btnAnnuler.setOnClickListener(v -> finish());
    }

    private void ouvrirCalendrier() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (dp, an, mo, jo) ->
                etDate.setText(String.format(Locale.FRANCE, "%02d/%02d/%04d", jo, mo + 1, an)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private boolean dateValide(String date) {
        if (!date.matches("\\d{2}/\\d{2}/\\d{4}")) return false;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
        sdf.setLenient(false);
        try {
            Date d = sdf.parse(date);
            return d != null && !d.after(new Date()); // pas de date dans le futur
        } catch (ParseException e) {
            return false;
        }
    }

    private void enregistrer() {
        String nom = etNom.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String poidsTxt = etPoids.getText().toString().trim().replace(',', '.');

        // Nom obligatoire et unique
        if (nom.isEmpty()) {
            etNom.setError("Le nom est obligatoire");
            etNom.requestFocus();
            return;
        }
        for (int i = 0; i < AnimalStore.animaux.size(); i++) {
            if (i != position && AnimalStore.animaux.get(i).getNom().equalsIgnoreCase(nom)) {
                etNom.setError("Un animal portant ce nom existe déjà");
                etNom.requestFocus();
                return;
            }
        }

        // Sexe obligatoire
        if (rgSexe.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Choisissez le sexe de l'animal", Toast.LENGTH_SHORT).show();
            return;
        }

        // Date de naissance : obligatoire + format jj/mm/aaaa
        if (date.isEmpty()) {
            etDate.setError("La date de naissance est obligatoire");
            etDate.requestFocus();
            return;
        }
        if (!dateValide(date)) {
            etDate.setError("Date invalide (format jj/mm/aaaa, pas dans le futur)");
            etDate.requestFocus();
            return;
        }

        // Poids : obligatoire, nombre, > 0
        if (poidsTxt.isEmpty()) {
            etPoids.setError("Le poids est obligatoire");
            etPoids.requestFocus();
            return;
        }
        double poids;
        try {
            poids = Double.parseDouble(poidsTxt);
        } catch (NumberFormatException e) {
            etPoids.setError("Poids invalide");
            etPoids.requestFocus();
            return;
        }
        if (poids <= 0) {
            etPoids.setError("Le poids doit être supérieur à 0");
            etPoids.requestFocus();
            return;
        }

        String espece = spEspece.getSelectedItem().toString();
        String sexe = rbFemelle.isChecked() ? "Femelle" : "Mâle";
        Animal animal = new Animal(nom, espece, sexe, date, poids);

        if (position >= 0) {
            AnimalStore.animaux.set(position, animal);
            // Si le nom a changé, on répercute sur les rappels de cet animal
            if (ancienNom != null && !ancienNom.equals(nom)) {
                for (RappelActivity.Rappel r : RappelActivity.rappels) {
                    if (r.animal.equals(ancienNom)) r.animal = nom;
                }
            }
            Toast.makeText(this, "Animal modifié", Toast.LENGTH_SHORT).show();
        } else {
            AnimalStore.animaux.add(animal);
            Toast.makeText(this, "Animal ajouté", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
