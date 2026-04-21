package fr.enac.radar.vues;

import fr.enac.radar.modeles.MatiereModele;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class EcranIFEVue extends BorderPane {
    
    // composants accessibles par le controleur
    private ProgressBar jaugeVol;
    private Button btnRendreDevoir;
    
    private StackPane zoneCentrale;

    public EcranIFEVue(MatiereModele modele) {
        this.setStyle("-fx-background-color: #f4f6f8;");

        // --- Panneau Haut : Titre et Moving Map ---
        VBox panneauHaut = new VBox(15);
        panneauHaut.setAlignment(Pos.CENTER);
        panneauHaut.setPadding(new Insets(20));
        panneauHaut.setStyle("-fx-background-color: #2c3e50;");

        Label titreLabel = new Label();
        titreLabel.textProperty().bind(modele.nomEscaleProperty());
        titreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titreLabel.setStyle("-fx-text-fill: white;");

        HBox panneauMap = new HBox(15);
        panneauMap.setAlignment(Pos.CENTER);
        
        Label lblDecollage = new Label("Décollage");
        lblDecollage.setStyle("-fx-text-fill: #bdc3c7;");
        
        jaugeVol = new ProgressBar();
        jaugeVol.progressProperty().bind(modele.progressionVolProperty());
        jaugeVol.setPrefWidth(400);
        jaugeVol.setPrefHeight(20);
        jaugeVol.setStyle("-fx-accent: #3498db;");
        
        Label lblAtterrissage = new Label("Atterrissage");
        lblAtterrissage.setStyle("-fx-text-fill: #bdc3c7;");

        panneauMap.getChildren().addAll(lblDecollage, jaugeVol, lblAtterrissage);
        panneauHaut.getChildren().addAll(titreLabel, panneauMap);
        this.setTop(panneauHaut);

        // --- Menu Lateral (Services IFE) ---
        Button btnVideo = new Button("🎬 Médias en Vol");
        btnVideo.getStyleClass().add("ife-button");
        btnVideo.setMaxWidth(Double.MAX_VALUE);

        Button btnDevoir = new Button("💼 Enregistrement Fret");
        btnDevoir.getStyleClass().add("ife-button");
        btnDevoir.setMaxWidth(Double.MAX_VALUE);

        Button btnPlan = new Button("📜 Plan de Vol");
        btnPlan.getStyleClass().add("ife-button");
        btnPlan.setMaxWidth(Double.MAX_VALUE);

        VBox panneauGauche = new VBox(15, btnVideo, btnDevoir, btnPlan);
        panneauGauche.setPadding(new Insets(20));
        panneauGauche.setPrefWidth(260);
        panneauGauche.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-border-width: 0 1 0 0;");
        this.setLeft(panneauGauche);

        // --- Zone d'affichage au centre ---
        zoneCentrale = new StackPane();
        zoneCentrale.setPadding(new Insets(20));
        zoneCentrale.setStyle("-fx-background-color: white;");
        this.setCenter(zoneCentrale);

        // Instanciation du bouton pour le controleur
        btnRendreDevoir = new Button("✅ Enregistrer le bagage (+10%)");
        btnRendreDevoir.getStyleClass().add("ife-button");

        // Gestion des evenements du menu
        btnVideo.setOnAction(e -> changerVueCentrale("video"));
        btnDevoir.setOnAction(e -> changerVueCentrale("devoir"));
        btnPlan.setOnAction(e -> changerVueCentrale("plan"));
        
        // Affichage par defaut au demarrage
        changerVueCentrale("devoir"); 
    }

    // Mise a jour de la vue centrale selon le menu selectionne
    private void changerVueCentrale(String typeMenu) {
        zoneCentrale.getChildren().clear();
        VBox contenu = new VBox(20);
        contenu.setAlignment(Pos.CENTER);

        switch (typeMenu) {
            case "video":
                Button btnPlay = new Button("▶ Lancer la lecture");
                btnPlay.getStyleClass().add("ife-button");
                contenu.getChildren().addAll(
                    new Label("🎬 Vidéo de cours : L'Aérodynamique pour les nuls"),
                    btnPlay
                );
                break;
                
            case "devoir":
                Button btnParcourir = new Button("Parcourir les fichiers...");
                btnParcourir.getStyleClass().add("ife-button");
                contenu.getChildren().addAll(
                    new Label("🛄 Comptoir d'enregistrement des Devoirs"),
                    btnParcourir,
                    btnRendreDevoir
                );
                break;
                
            case "plan":
                contenu.getChildren().add(new Label("📜 Liste de vos compétences (En cours d'embarquement...)"));
                break;
        }

        zoneCentrale.getChildren().add(contenu);
    }

    public Button getBtnRendreDevoir() {
        return btnRendreDevoir;
    }
}