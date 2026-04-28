package fr.enac.radar.vues;

import fr.enac.radar.modeles.tarmacModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Tooltip;

public class tarmacVue extends AnchorPane {

    private List<Button> boutonsAvions;
    private Button btnRetour;
    private Hyperlink linkAccueil;

    public tarmacVue(tarmacModel modele) {
        this.boutonsAvions = new ArrayList<>();

        String imagePath = getClass().getResource("fond_tarmac.jpg").toExternalForm();
        Image imageFond = new Image(imagePath);
        
        BackgroundImage bgImage = new BackgroundImage(
                imageFond,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true)
        );
        this.setBackground(new Background(bgImage));


        HBox navBar = new HBox(20);
        navBar.setAlignment(Pos.CENTER_LEFT);
        
        navBar.setPadding(new Insets(0, 20, 0, 20));
        
        navBar.setPrefHeight(38); 
        navBar.setStyle("-fx-background-color: rgba(44, 62, 80, 0.7); -fx-background-radius: 0 0 15 15;");


        btnRetour = new Button("← Retour");
        btnRetour.setStyle(
            "-fx-background-color: #e74c3c;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;"
        );


        HBox filDAriane = new HBox(5);
        filDAriane.setAlignment(Pos.CENTER_LEFT);
        
        linkAccueil = new Hyperlink("Accueil");
        linkAccueil.setTextFill(Color.LIGHTBLUE);
        linkAccueil.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        Label separator = new Label(" > ");
        separator.setTextFill(Color.WHITE);
        

        Label lblFiliere = new Label();
        lblFiliere.textProperty().bind(modele.nomFiliereProperty());
        lblFiliere.setTextFill(Color.WHITE);
        lblFiliere.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        filDAriane.getChildren().addAll(linkAccueil, separator, lblFiliere);
        

        navBar.getChildren().addAll(btnRetour, filDAriane);


        AnchorPane.setTopAnchor(navBar, 0.0);
        AnchorPane.setLeftAnchor(navBar, 0.0);
        AnchorPane.setRightAnchor(navBar, 0.0);


        Label titreFiliere = new Label();
        titreFiliere.textProperty().bind(modele.nomFiliereProperty());
        titreFiliere.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titreFiliere.setTextFill(Color.WHITE);
        titreFiliere.setStyle(
            "-fx-background-color: rgba(44, 62, 80, 0.8);" + 
            "-fx-background-radius: 10;" +                   
            "-fx-padding: 10 20 10 20;" +                    
            "-fx-border-color: #3498db;" +                  
            "-fx-border-width: 2;" +                         
            "-fx-border-radius: 10;"                         
        );

        AnchorPane.setBottomAnchor(titreFiliere, 20.0);
        AnchorPane.setLeftAnchor(titreFiliere, 20.0);

        // 4. CRÉATION DES ZONES CLIQUABLES
        HBox zoneAvions = new HBox();
        zoneAvions.setAlignment(Pos.CENTER);
        
        zoneAvions.setSpacing(30); 
        AnchorPane.setLeftAnchor(zoneAvions, 40.0);
        AnchorPane.setRightAnchor(zoneAvions, 0.0);
        AnchorPane.setBottomAnchor(zoneAvions, 150.0);

        for (int i = 1; i <= 6; i++) {
            Button btnAvion = new Button();
            
            // 1. Création du Tooltip
            int numeroSemestre = i + 4; // Si i=1 -> S5, si i=2 -> S6, etc.
            Tooltip bulleInfo = new Tooltip("Semestre " + numeroSemestre);
            
            // On réduit le délai d'affichage à 200 millisecondes pour un effet instantané
            bulleInfo.setShowDelay(javafx.util.Duration.millis(10)); 
            btnAvion.setTooltip(bulleInfo);
            
            // 2. CORRECTION CRITIQUE : On réduit la largeur du bouton (130 au lieu de 400)
            btnAvion.setPrefSize(130, 250); 
            
            btnAvion.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
            
            btnAvion.setOnMouseEntered(e -> btnAvion.setStyle("-fx-background-color: rgba(255, 255, 255, 0.25); -fx-cursor: hand; -fx-background-radius: 15;"));
            btnAvion.setOnMouseExited(e -> btnAvion.setStyle("-fx-background-color: transparent; -fx-cursor: hand;"));

            boutonsAvions.add(btnAvion);
            zoneAvions.getChildren().add(btnAvion);
        }

        // 5. ASSEMBLAGE
        this.getChildren().addAll(navBar, titreFiliere, zoneAvions);
    }

    public List<Button> getBoutonsAvions() { return boutonsAvions; }
    public Button getBtnRetour() { return btnRetour; }
    public Hyperlink getLinkAccueil() { return linkAccueil; }
}