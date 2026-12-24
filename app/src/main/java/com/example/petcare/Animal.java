/*
 * Projet : PetCare
 * Fichier : Animal.java
 * Description : Entité Room : table animaux
 * Responsable(s) :
 * - Yamane Malak
 * - Raji Salma
 * - Radimi Basma
 * - Talami Abderrahman
 */
package com.example.petcare;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Calendar;

@Entity(tableName = "animaux")
public class Animal {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String nom, espece, sexe, dateNaissance; // "jj/mm/aaaa"
    private double poids;

    public Animal(String nom, String espece, String sexe, String dateNaissance, double poids) {
        this.nom = nom;
        this.espece = espece;
        this.sexe = sexe;
        this.dateNaissance = dateNaissance;
        this.poids = poids;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public String getEspece() { return espece; }
    public String getSexe() { return sexe; }
    public String getDateNaissance() { return dateNaissance; }
    public double getPoids() { return poids; }

    public int getAge() {
        return calculerAge(dateNaissance);
    }

    // Âge en années révolues
    public static int calculerAge(String date) {
        try {
            String[] p = date.split("/");
            int jour = Integer.parseInt(p[0]);
            int mois = Integer.parseInt(p[1]);
            int annee = Integer.parseInt(p[2]);
            Calendar c = Calendar.getInstance();
            int age = c.get(Calendar.YEAR) - annee;
            int moisActuel = c.get(Calendar.MONTH) + 1;
            if (moisActuel < mois || (moisActuel == mois && c.get(Calendar.DAY_OF_MONTH) < jour)) {
                age--;
            }
            return Math.max(age, 0);
        } catch (Exception e) {
            return 0;
        }
    }

    // Utilisé par le Spinner des rappels
    @NonNull
    @Override
    public String toString() {
        return nom;
    }
}
