package radar; 

import fr.enac.radar.vues.EcranIFEVue;
import fr.enac.radar.modeles.MatiereModele;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainIFE extends Application {

    @Override
    public void start(Stage primaryStage) {
        // --- MODIFICATION ICI ---
        // On initialise le Modèle avec l'ID d'une matière existante dans ta base SQL (ex: 1)
        // Le modèle va maintenant charger tout seul le nom, les dates et la progression.
        MatiereModele modele = new MatiereModele(1); 

        // Initialisation de la Vue (IHM) en lui passant le modèle
        EcranIFEVue vue = new EcranIFEVue(modele);
        
        // 1. On crée la scène avec une taille adaptée au design IFE
        Scene scene = new Scene(vue, 1024, 700);
        
        // 2. On applique le CSS (si tu as un fichier style.css dans le package des vues)
        try {
            scene.getStylesheets().add(EcranIFEVue.class.getResource("style.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("Note : style.css non trouvé, utilisation des styles inline uniquement.");
        }

        // 3. Paramétrage de la fenêtre (Stage)
        primaryStage.setTitle("IFE ENAC - Cockpit Dashboard");
        
        // Optionnel : Forcer une taille minimale pour ne pas casser le design
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args); 
    }
}
