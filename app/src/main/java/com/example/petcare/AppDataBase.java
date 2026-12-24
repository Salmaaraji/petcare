/*
 * Projet : PetCare
 * Fichier : AppDataBase.java
 * Description : Base de données Room (petcare.db)
 * Responsable(s) :
 * - Yamane Malak
 * - Raji Salma
 * - Radimi Basma
 * - Talami Abderrahman
 */
package com.example.petcare;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Animal.class, Rappel.class}, version = 1, exportSchema = false)
public abstract class AppDataBase extends RoomDatabase {

    private static AppDataBase instance;

    public abstract AnimalDAO animalDAO();

    public abstract RappelDAO rappelDAO();

    // Une seule instance partagée par toutes les activités
    public static synchronized AppDataBase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDataBase.class, "petcare.db")
                    .addCallback(new Callback() {
                        // Données d'exemple, insérées une seule fois à la création de la base
                        @Override
                        public void onCreate(@NonNull SupportSQLiteDatabase db) {
                            String sql = "INSERT INTO animaux (nom, espece, sexe, dateNaissance, poids) VALUES ";
                            db.execSQL(sql + "('Max', 'Chien', 'Mâle', '12/03/2022', 24.5)");
                            db.execSQL(sql + "('Luna', 'Chat', 'Femelle', '05/07/2021', 4.2)");
                            db.execSQL(sql + "('Coco', 'Oiseau', 'Mâle', '20/01/2023', 0.4)");
                        }
                    })
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}
