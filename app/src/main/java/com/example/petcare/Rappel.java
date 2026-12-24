/*
 * Projet : PetCare
 * Fichier : Rappel.java
 * Description : Entité Room : table rappels, liée à un animal
 * Responsable(s) :
 * - Yamane Malak
 * - Raji Salma
 * - Radimi Basma
 * - Talami Abderrahman
 */
package com.example.petcare;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "rappels",
        foreignKeys = @ForeignKey(entity = Animal.class, parentColumns = "id",
                childColumns = "animalId", onDelete = ForeignKey.CASCADE),
        indices = @Index("animalId"))
public class Rappel {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int animalId;
    public String soin;
    public String date;
    public String heure;
    public boolean actif;

    public Rappel(int animalId, String soin, String date, String heure, boolean actif) {
        this.animalId = animalId;
        this.soin = soin;
        this.date = date;
        this.heure = heure;
        this.actif = actif;
    }
}
