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
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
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

    // static : survit au changement d'orientation (l'activité est recréée)
    private static boolean donneesInitialisees = false;

    private ArrayAdapter<Animal> adapter;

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

        // Données fictives (une seule fois)
        if (!donneesInitialisees) {
            AnimalStore.animaux.add(new Animal("Max", "Chien", "Mâle", "12/03/2022", 24.5));
            AnimalStore.animaux.add(new Animal("Luna", "Chat", "Femelle", "05/07/2021", 4.2));
            AnimalStore.animaux.add(new Animal("Coco", "Oiseau", "Mâle", "20/01/2023", 0.4));
            donneesInitialisees = true;
        }

        ListView listAnimaux = findViewById(R.id.listAnimaux);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, AnimalStore.animaux);
        listAnimaux.setAdapter(adapter);
        listAnimaux.setEmptyView(findViewById(R.id.tvVide));

        // Clic : ouvrir la fiche de l'animal (position transmise avec putExtra)
        listAnimaux.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(MainActivity.this, AnimalDetailActivity.class);
            intent.putExtra("position", position);
            startActivity(intent);
        });

        // Appui long : PopupMenu (modifier / supprimer)
        listAnimaux.setOnItemLongClickListener((parent, view, position, id) -> {
            afficherPopup(view, position);
            return true;
        });

        findViewById(R.id.btnAjouter).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddAnimalActivity.class)));
    }

    // ---------- PopupMenu ----------
    private void afficherPopup(View ancre, int position) {
        PopupMenu popup = new PopupMenu(this, ancre);
        popup.getMenuInflater().inflate(R.menu.menu_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_modifier) {
                Intent intent = new Intent(MainActivity.this, AddAnimalActivity.class);
                intent.putExtra("position", position);
                startActivity(intent);
                return true;
            } else if (id == R.id.popup_supprimer) {
                confirmerSuppression(position);
                return true;
            }
            return false;
        });
        popup.show();
    }

    // ---------- AlertDialog de confirmation ----------
    private void confirmerSuppression(int position) {
        if (position < 0 || position >= AnimalStore.animaux.size()) return;
        final String nom = AnimalStore.animaux.get(position).getNom();
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_supprimer_titre)
                .setMessage(getString(R.string.dialog_supprimer_msg, nom))
                .setPositiveButton(R.string.btn_oui, (dialog, which) -> {
                    AnimalStore.animaux.remove(position);
                    RappelActivity.rappels.removeIf(r -> r.animal.equals(nom));
                    adapter.notifyDataSetChanged();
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
        adapter.notifyDataSetChanged();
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
        super.onDestroy();
        Log.d(TAG, "onDestroy() - isChangingConfigurations=" + isChangingConfigurations());
    }
}
