/*
 * Projet : PetCare
 * Fichier : RappelActivity.java
 * Description : Programmation et liste des rappels de soins (DatePicker / TimePicker)
 * Responsable(s) :
- Yamane Malak
 * Raji Salma
 * Radimi Basma
 * Talami Abderrahman
 */
package com.example.petcare;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class RappelActivity extends AppCompatActivity {

    private Spinner spAnimal, spSoin;
    private Button btnDate, btnHeure;
    private CheckBox cbActif;
    private SimpleCursorAdapter adapter;
    private AppDataBase dataBase;
    private String dateChoisie = null;
    private String heureChoisie = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_rappel);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.titre_rappels);
        }

        spAnimal = findViewById(R.id.spAnimal);
        spSoin = findViewById(R.id.spSoin);
        btnDate = findViewById(R.id.btnDate);
        btnHeure = findViewById(R.id.btnHeure);
        cbActif = findViewById(R.id.cbActif);
        ListView listRappels = findViewById(R.id.listRappels);
        TextView tvAucunRappel = findViewById(R.id.tvAucunRappel);

        dataBase = AppDataBase.getInstance(this);

        // Spinner des animaux
        List<Animal> animaux = dataBase.animalDAO().lister();
        ArrayAdapter<Animal> adapterAnimal = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, animaux);
        adapterAnimal.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAnimal.setAdapter(adapterAnimal);

        // Animal présélectionné (donnée reçue avec putExtra / getIntExtra)
        int animalRecu = getIntent().getIntExtra("animalId", -1);
        for (int i = 0; i < animaux.size(); i++) {
            if (animaux.get(i).getId() == animalRecu) spAnimal.setSelection(i);
        }

        // Spinner des types de soin
        ArrayAdapter<CharSequence> adapterSoin = ArrayAdapter.createFromResource(this,
                R.array.soins_array, android.R.layout.simple_spinner_item);
        adapterSoin.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSoin.setAdapter(adapterSoin);

        // Restaurer la date / l'heure après une rotation
        if (savedInstanceState != null) {
            dateChoisie = savedInstanceState.getString("date");
            heureChoisie = savedInstanceState.getString("heure");
            if (dateChoisie != null) btnDate.setText(dateChoisie);
            if (heureChoisie != null) btnHeure.setText(heureChoisie);
        }

        // Liste des rappels
        adapter = new SimpleCursorAdapter(this, R.layout.item_liste,
                dataBase.rappelDAO().afficher(), new String[]{"titre", "details"},
                new int[]{android.R.id.text1, android.R.id.text2}, 0);
        listRappels.setAdapter(adapter);
        listRappels.setEmptyView(tvAucunRappel);
        listRappels.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmerSuppression((int) id);
            return true;
        });

        btnDate.setOnClickListener(v -> choisirDate());
        btnHeure.setOnClickListener(v -> choisirHeure());
        findViewById(R.id.btnAjouterRappel).setOnClickListener(v -> ajouterRappel());
    }

    private void choisirDate() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, an, mois, jour) -> {
            dateChoisie = String.format(Locale.FRANCE, "%02d/%02d/%04d", jour, mois + 1, an);
            btnDate.setText(dateChoisie);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void choisirHeure() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, heure, minute) -> {
            heureChoisie = String.format(Locale.FRANCE, "%02d:%02d", heure, minute);
            btnHeure.setText(heureChoisie);
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void ajouterRappel() {
        if (spAnimal.getSelectedItem() == null) {
            Toast.makeText(this, R.string.msg_aucun_animal, Toast.LENGTH_SHORT).show();
            return;
        }
        if (dateChoisie == null || heureChoisie == null) {
            Toast.makeText(this, R.string.msg_choisir_date_heure, Toast.LENGTH_SHORT).show();
            return;
        }
        Animal animal = (Animal) spAnimal.getSelectedItem();
        String soin = spSoin.getSelectedItem().toString();
        dataBase.rappelDAO().ajouter(new Rappel(animal.getId(), soin, dateChoisie,
                heureChoisie, cbActif.isChecked()));
        actualiserListe();

        dateChoisie = null;
        heureChoisie = null;
        btnDate.setText(R.string.btn_date);
        btnHeure.setText(R.string.btn_heure);
        Toast.makeText(this, R.string.msg_rappel_ajoute, Toast.LENGTH_SHORT).show();
    }

    private void confirmerSuppression(int rappelId) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_supprimer_rappel_titre)
                .setMessage(R.string.dialog_supprimer_rappel_msg)
                .setPositiveButton(R.string.btn_oui, (dialog, which) -> {
                    dataBase.rappelDAO().supprimer(rappelId);
                    actualiserListe();
                    Toast.makeText(this, R.string.msg_rappel_supprime, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.btn_non, null)
                .show();
    }

    private void actualiserListe() {
        adapter.changeCursor(dataBase.rappelDAO().afficher());
    }

    @Override
    protected void onDestroy() {
        adapter.changeCursor(null); // ferme le Cursor
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("date", dateChoisie);
        outState.putString("heure", heureChoisie);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
