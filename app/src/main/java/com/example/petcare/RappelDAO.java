/*
 * Projet : PetCare
 * Fichier : RappelDAO.java
 * Description : Accès aux données des rappels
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

import java.util.List;

@Dao
public interface RappelDAO {
    @Insert
    long ajouter(Rappel r);

    @Query("DELETE FROM rappels WHERE id = :id")
    int supprimer(int id);

    @Query("SELECT * FROM rappels WHERE animalId = :animalId ORDER BY id")
    List<Rappel> listerPourAnimal(int animalId);

    @Query("SELECT r.id AS _id, a.nom || ' - ' || r.soin AS titre, "
            + "r.date || ' à ' || r.heure || CASE WHEN r.actif THEN '' ELSE '  (désactivé)' END AS details "
            + "FROM rappels r INNER JOIN animaux a ON a.id = r.animalId ORDER BY r.id")
    Cursor afficher();
}
