/*
 * Projet : PetCare
 * Fichier : AnimalDAO.java
 * Description : Accès aux données des animaux
 * Responsable(s) :
 * - Yamane Malak
 * - Raji Salma
 * - Radimi Basma
 * - Talami Abderrahman
 */
package com.example.petcare;

import android.database.Cursor;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AnimalDAO {
    @Insert
    long ajouter(Animal a);

    @Update
    int modifier(Animal a);

    @Query("DELETE FROM animaux WHERE id = :id")
    int supprimer(int id);

    @Query("SELECT * FROM animaux WHERE id = :id")
    Animal chercher(int id);

    @Query("SELECT * FROM animaux ORDER BY nom")
    List<Animal> lister();

    @Query("SELECT id AS _id, nom, espece, dateNaissance FROM animaux ORDER BY nom")
    Cursor afficher();
}
