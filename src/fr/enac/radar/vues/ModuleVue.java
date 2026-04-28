
package fr.enac.radar.vues;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.Duration;
import fr.enac.radar.modeles.ModuleModele;

public class ModuleVue {
    private Stage stage;
    private Pane pane;
    
    public ModuleVue(Stage stage) {
        this.stage = stage;
        
        Image image = new Image("file:docs/jet_tarmac.png", 1200, 680, true, true);
        ImageView imageView = new ImageView(image);
        pane = new Pane(imageView);
        
        stage.setTitle("Moodle – Modules");
        stage.setScene(new Scene(pane, 1200, 680));
        stage.setResizable(false);
    }
    
    public void ajouterBouton(ModuleModele module) {
        Button btn = new Button(String.valueOf(module.getNumero()));
        btn.setLayoutX(module.getPosX());
        btn.setLayoutY(module.getPosY());
        btn.setPrefSize(30, 30);
        btn.setStyle(
            "-fx-background-color: rgba(100,180,255,0.5);" +
            "-fx-border-color: #3399ff;" +
            "-fx-border-radius: 50;" +
            "-fx-background-radius: 50;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;"
        );
        
        Tooltip tooltip = new Tooltip(module.getNom());
        tooltip.setShowDelay(Duration.millis(100));
        btn.setTooltip(tooltip);
        
        pane.getChildren().add(btn);
    }
    
    public void afficher() {
        stage.show();
    }
}
