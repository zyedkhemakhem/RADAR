/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fr.enac.radar.modeles;
import javafx.beans.property.StringProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author onurmese
 */


public class tarmacModel {
    
    private final StringProperty nomFiliere = new SimpleStringProperty();

    // Constructeur
    public tarmacModel(String nom) {
        this.nomFiliere.set(nom);
    }

    // Getters pour JavaFX
    public StringProperty nomFiliereProperty() { 
        return nomFiliere; 
    }
    
    public String getNomFiliere() {
        return nomFiliere.get();
    }
    
    public void setNomFiliere(String nom) {
        this.nomFiliere.set(nom);
    }
}
