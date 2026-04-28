package fr.enac.radar.modeles;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MatiereModele {

    private int idMatiere;

    private final SimpleStringProperty nomMatiere    = new SimpleStringProperty("--");
    private final SimpleStringProperty dateDebut     = new SimpleStringProperty("--");
    private final SimpleStringProperty datePartiel   = new SimpleStringProperty("--");
    private final SimpleStringProperty chargeTravail = new SimpleStringProperty("0");
    private final SimpleDoubleProperty progressionVol = new SimpleDoubleProperty(0.0);
    private final SimpleStringProperty nomEscale     = new SimpleStringProperty("--");

    // ── Constructeur ──────────────────────────────────────────────────────────
    public MatiereModele(int idMatiereACharger) {
        changerMatiere(idMatiereACharger);
    }

    // ── Accesseur ID ──────────────────────────────────────────────────────────
    public int getIdMatiere() { return idMatiere; }

    // ── Changement de matière à la volée ─────────────────────────────────────
    public void changerMatiere(int nouvelId) {
        this.idMatiere = nouvelId;
        chargerDonneesDepuisMySQL(nouvelId);
    }

    // ── Chargement BDD ───────────────────────────────────────────────────────
    private void chargerDonneesDepuisMySQL(int id) {
        String sql = "SELECT nom_matiere, date_debut, date_partiel, " +
                     "charge_travail_hebdo, progression_actuelle " +
                     "FROM matieres WHERE id_matiere = ?";

        try (Connection conn = ConnexionBDD.getConnexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String nom = rs.getString("nom_matiere");
                nomMatiere.set(nom);
                nomEscale.set(nom);
                dateDebut.set(rs.getString("date_debut"));
                datePartiel.set(rs.getString("date_partiel"));
                chargeTravail.set(rs.getString("charge_travail_hebdo"));
                progressionVol.set(rs.getInt("progression_actuelle") / 100.0);
            }

        } catch (Exception e) {
            System.err.println("Erreur Modèle (Matières) : " + e.getMessage());
        }
    }

    // ── Properties (pour bind JavaFX) ─────────────────────────────────────────
    public SimpleStringProperty nomMatiereProperty()    { return nomMatiere;    }
    public SimpleStringProperty dateDebutProperty()     { return dateDebut;     }
    public SimpleStringProperty datePartielProperty()   { return datePartiel;   }
    public SimpleStringProperty chargeTravailProperty() { return chargeTravail; }
    public SimpleDoubleProperty progressionVolProperty(){ return progressionVol;}
    public SimpleStringProperty nomEscaleProperty()     { return nomEscale;     }
}