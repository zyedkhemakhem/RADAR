package fr.enac.radar.modeles; // Vérifie que c'est le bon nom de package !

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnexionBDD {
    // Les identifiants par défaut de XAMPP
    private static final String URL = "jdbc:mysql://localhost:3306/radar?useSSL=false&serverTimezone=UTC";
    private static final String UTILISATEUR = "root";
    private static final String MOT_DE_PASSE = ""; // Vide par défaut sur XAMPP

    public static Connection getConnexion() {
        Connection connexion = null;
        try {
            // Demande à Java d'ouvrir la connexion
            connexion = DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
            System.out.println("✅ Connexion à MySQL réussie !");
        } catch (SQLException e) {
            System.err.println("❌ Erreur de connexion à la base : " + e.getMessage());
        }
        return connexion;
    }
}