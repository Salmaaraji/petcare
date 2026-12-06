/*
 * Projet : PetCare
 * Fichier : Animal.java
 * Description : Modèle de données d'un animal
 * Responsable(s) :
 * - Yamane Malak
 * Raji Salma
 * Radimi Basma
 * Talami Abderrahman
 */
package com.example.petcare;

public class Animal {
    private String nom, espece, sexe, dateNaissance; // "jj/mm/aaaa"
    private double poids;

    public Animal(String nom, String espece, String sexe, String dateNaissance, double poids) {
        this.nom = nom;
        this.espece = espece;
        this.sexe = sexe;
        this.dateNaissance = dateNaissance;
        this.poids = poids;
    }

    public String getNom() { return nom; }
    public String getEspece() { return espece; }
    public String getSexe() { return sexe; }
    public String getDateNaissance() { return dateNaissance; }
    public double getPoids() { return poids; }

    public int getAge() {
        try {
            String[] p = dateNaissance.split("/");
            int annee = Integer.parseInt(p[2]);
            return java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) - annee;
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public String toString() {
        return nom + " - " + espece + " - " + getAge() + " an(s)";
    }
}
