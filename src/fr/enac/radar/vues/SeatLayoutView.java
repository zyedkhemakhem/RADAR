package fr.enac.radar.vues;

import java.io.File;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class SeatLayoutView extends BorderPane {

    private Label infoMatiere, infoStatus;

    public SeatLayoutView() {
        this.setStyle("-fx-background-color: #0b0e14;"); 
        this.setPadding(new Insets(50));

        VBox topBox = new VBox(5);
        topBox.setAlignment(Pos.CENTER);
        
        Label title = new Label("RADAR : RÉSEAU D'APPRENTISSAGE");
        title.setFont(Font.font("System", FontWeight.BOLD, 30));
        title.setTextFill(Color.web("#00ff41")); 
        
        topBox.getChildren().add(title);
        topBox.setPadding(new Insets(0, 0, 60, 0));
        this.setTop(topBox);

        HBox seatsRow = new HBox(30); 
        seatsRow.setAlignment(Pos.CENTER);
        
        seatsRow.getChildren().addAll(
            createInteractiveSeat("Mathématiques", "Actif"),
            createInteractiveSeat("Physique", "Actif"),
            createInteractiveSeat("Informatique", "Inactif"),
            createInteractiveSeat("Anglais", "Actif"),
            createInteractiveSeat("Droit", "Inactif")
        );
        
        this.setCenter(seatsRow);
        this.setBottom(createControlPanel());
    }

    private VBox createInteractiveSeat(String nom, String statut) {
        VBox seatContainer = new VBox(15);
        seatContainer.setAlignment(Pos.CENTER);
        seatContainer.setPadding(new Insets(20));
        seatContainer.setCursor(Cursor.HAND);
        
        String colorBase = statut.equals("Actif") ? "rgba(0, 255, 65, 0.08)" : "rgba(255, 255, 255, 0.03)";
        seatContainer.setStyle("-fx-background-color: " + colorBase + "; -fx-background-radius: 15; -fx-border-color: rgba(255,255,255,0.1); -fx-border-radius: 15;");

        Circle statusDot = new Circle(6, statut.equals("Actif") ? Color.LIME : Color.web("#444444"));

        ImageView seatImgView = new ImageView();
        File file = new File("siege.png");
        if (file.exists()) {
            seatImgView.setImage(new Image(file.toURI().toString()));
            seatImgView.setFitWidth(100);
            seatImgView.setPreserveRatio(true);
        }

        Label nameLabel = new Label(nom);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 15));
        nameLabel.setTextFill(Color.WHITE);

        seatContainer.getChildren().addAll(statusDot, seatImgView, nameLabel);

        ScaleTransition st = new ScaleTransition(Duration.millis(150), seatContainer);
        seatContainer.setOnMouseEntered(e -> {
            st.setToX(1.1); st.setToY(1.1); st.play();
            seatContainer.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-border-color: #00ff41; -fx-background-radius: 15; -fx-border-radius: 15;");
        });
        seatContainer.setOnMouseExited(e -> {
            st.setToX(1.0); st.setToY(1.0); st.play();
            seatContainer.setStyle("-fx-background-color: " + colorBase + "; -fx-border-color: rgba(255,255,255,0.1); -fx-background-radius: 15; -fx-border-radius: 15;");
        });

        seatContainer.setOnMouseClicked(e -> updateDisplay(nom, statut));

        return seatContainer;
    }

    private VBox createControlPanel() {
        VBox panel = new VBox(10);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(40, 0, 0, 0));
        
        infoMatiere = new Label("SÉLECTIONNEZ UNE MATIÈRE");
        infoMatiere.setFont(Font.font("Monospaced", FontWeight.BOLD, 24));
        infoMatiere.setTextFill(Color.web("#00ff41"));

        infoStatus = new Label("");
        infoStatus.setFont(Font.font("Monospaced", 16));
        infoStatus.setTextFill(Color.LIGHTGRAY);

        panel.getChildren().addAll(infoMatiere, infoStatus);
        return panel;
    }

    private void updateDisplay(String nom, String statut) {
        infoMatiere.setText("MATIÈRE : " + nom.toUpperCase());
        infoStatus.setText("STATUT ACTUEL : " + statut.toUpperCase());
        
        if (statut.equals("Actif")) {
            infoStatus.setTextFill(Color.LIME);
        } else {
            infoStatus.setTextFill(Color.web("#ff4444")); 
        }
    }
}