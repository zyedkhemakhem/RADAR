package radar;

import fr.enac.radar.vues.SeatLayoutView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainIFE extends Application {

    @Override
    public void start(Stage primaryStage) {
        SeatLayoutView root = new SeatLayoutView();

        Scene scene = new Scene(root, 900, 600);

        primaryStage.setTitle("Application RADAR - ENAC");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}   