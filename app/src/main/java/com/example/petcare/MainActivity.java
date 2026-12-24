/*
 * Projet : PetCare
 * Fichier : MainActivity.java
 * Description : Interface d'accueil - liste des animaux, menus et cycle de vie
 * Responsable(s) :
- Yamane Malak
 * Raji Salma
 * Radimi Basma
 * Talami Abderrahman
 */
package com.example.petcare;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "PetCare-Main";

    private AnimalDAO animalDAO;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate()");
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        animalDAO = AppDataBase.getInstance(this).animalDAO();

        ListView listAnimaux = findViewById(R.id.listAnimaux);
        adapter = new SimpleCursorAdapter(this, R.layout.item_liste, null,
                new String[]{"nom", "espece"},
                new int[]{android.R.id.text1, android.R.id.text2}, 0);
        // Deuxième ligne : espèce et âge
        adapter.setViewBinder((view, cursor, column) -> {
            if (view.getId() != android.R.id.text2) return false;
            String date = cursor.getString(cursor.getColumnIndexOrThrow("dateNaissance"));
            ((TextView) view).setText(cursor.getString(column) + " - "
                    + getString(R.string.age_format, Animal.calculerAge(date)));
            return true;
        });
        listAnimaux.setAdapter(adapter);
        listAnimaux.setEmptyView(findViewById(R.id.tvVide));

        // Clic : ouvrir la fiche de l'animal (identifiant transmis avec putExtra)
        listAnimaux.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(MainActivity.this, AnimalDetailActivity.class);
            intent.putExtra("animalId", (int) id);
            startActivity(intent);
        });

        // Appui long : PopupMenu (modifier / supprimer)
        listAnimaux.setOnItemLongClickListener((parent, view, position, id) -> {
            afficherPopup(view, (int) id);
            return true;
        });

        findViewById(R.id.btnAjouter).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddAnimalActivity.class)));
    }

    // ---------- PopupMenu ----------
    private void afficherPopup(View ancre, int animalId) {
        PopupMenu popup = new PopupMenu(this, ancre);
        popup.getMenuInflater().inflate(R.menu.menu_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_modifier) {
                Intent intent = new Intent(MainActivity.this, AddAnimalActivity.class);
                intent.putExtra("animalId", animalId);
                startActivity(intent);
                return true;
            } else if (id == R.id.popup_supprimer) {
                confirmerSuppression(animalId);
                return true;
            }
            return false;
        });
        popup.show();
    }

    // ---------- AlertDialog de confirmation ----------
    private void confirmerSuppression(int animalId) {
        Animal animal = animalDAO.chercher(animalId);
        if (animal == null) return;
        final String nom = animal.getNom();
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_supprimer_titre)
                .setMessage(getString(R.string.dialog_supprimer_msg, nom))
                .setPositiveButton(R.string.btn_oui, (dialog, which) -> {
                    animalDAO.supprimer(animalId); // ses rappels sont supprimés (CASCADE)
                    actualiserListe();
                    Toast.makeText(this, R.string.msg_animal_supprime, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.btn_non, null)
                .show();
    }

    private void afficherApropos() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_apropos_titre)
                .setMessage(R.string.dialog_apropos_msg)
                .setPositiveButton(R.string.btn_ok, null)
                .show();
    }

    // ---------- Menu d'options ----------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_ajouter) {
            startActivity(new Intent(this, AddAnimalActivity.class));
            return true;
        } else if (id == R.id.action_rappels) {
            startActivity(new Intent(this, RappelActivity.class));
            return true;
        } else if (id == R.id.action_apropos) {
            afficherApropos();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ---------- Cycle de vie ----------
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart()");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume()");
        // Actualiser l'affichage après un ajout / une modification
        actualiserListe();
    }

    private void actualiserListe() {
        adapter.changeCursor(animalDAO.afficher());
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause()");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop()");
    }

    @Override
    protected void onDestroy() {
        adapter.changeCursor(null); // ferme le Cursor
        super.onDestroy();
        Log.d(TAG, "onDestroy() - isChangingConfigurations=" + isChangingConfigurations());
    }
}
