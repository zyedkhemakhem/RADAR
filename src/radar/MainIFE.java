package radar;

import fr.enac.radar.modeles.MatiereDAO;
import fr.enac.radar.vues.SeatLayoutView;
import fr.enac.radar.controleurs.RadarControleur;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainIFE extends Application {

    @Override
    public void start(Stage primaryStage) {
        SeatLayoutView vue = new SeatLayoutView();
        MatiereDAO dao = new MatiereDAO();
        RadarControleur controleur = new RadarControleur(vue, dao);
        
        controleur.demarrer();

        Scene scene = new Scene(vue, 1100, 750);
        primaryStage.setTitle("RADAR ENAC - Système MVC JSON");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}