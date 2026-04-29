
package radar;

import javafx.application.Application;
import javafx.stage.Stage;
import fr.enac.radar.vues.ModuleVue;
import fr.enac.radar.controleurs.ModuleControlleur;

public class MainModule extends Application {
        
    @Override
    public void start(Stage stage) {
        ModuleVue vue = new ModuleVue(stage);
        ModuleControlleur controlleur = new ModuleControlleur(vue);
        vue.afficher();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}