package radar;

import fr.enac.radar.modeles.tarmacModel;
import fr.enac.radar.vues.tarmacVue;
import fr.enac.radar.controleurs.tarmacControler;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class mainTarmac extends Application {

    @Override
    public void start(Stage primaryStage) {
        tarmacModel modele = new tarmacModel("IENAC");

        tarmacVue vue = new tarmacVue(modele);
        
        tarmacControler controleur = new tarmacControler(vue);
        controleur.setModele(modele); 

        Scene scene = new Scene(vue, 1024, 576);

        primaryStage.setTitle("RADAR ENAC - Vue Tarmac");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}