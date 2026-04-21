package radar; 

import fr.enac.radar.vues.EcranIFEVue;
import fr.enac.radar.modeles.MatiereModele;


import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainIFE extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialisation du Modèle (Données)
        MatiereModele modele = new MatiereModele("Ienac_SITA S3", 0.65);

        // Initialisation de la Vue (IHM)
        EcranIFEVue vue = new EcranIFEVue(modele);
        
        // Initialisation du Contrôleur (Logique)
        
        
        // 1. On crée la scène
        Scene scene = new Scene(vue, 800, 500);
        
        // 2. On applique la "peinture" (le CSS) sur la scène
        scene.getStylesheets().add(EcranIFEVue.class.getResource("style.css").toExternalForm());

        // 3. On paramètre et on affiche la fenêtre
        primaryStage.setTitle("IFE ENAC - Airbus A320");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args); 
    }
}
