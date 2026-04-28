package fr.enac.radar.vues;

import fr.enac.radar.modeles.MatiereModele;
import fr.enac.radar.modeles.ConnexionBDD;
import javafx.animation.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


public class EcranIFEVue extends StackPane {

    // ── Palette "Glass Cockpit" ───────────────────────────────────────────────
    private static final String BG_DARK    = "#0D1117";
    private static final String BG_PANEL   = "#161B27";
    private static final String BG_CARD    = "#1C2333";
    private static final String BORDER     = "rgba(255,255,255,0.07)";
    private static final String BORDER_LIT = "rgba(255,255,255,0.14)";

    private static final String ACCENT     = "#5B8AF5";  
    private static final String TEAL       = "#00D9B5";  
    private static final String AMBER      = "#F0A030";  
    private static final String GREEN      = "#3DCC7A";  

    private static final String TEXT_WHITE = "#E8EDF5";
    
    private static final Color C_TEXT_WHITE = Color.web(TEXT_WHITE);
    private static final Color C_TEXT_DIM   = Color.web(TEXT_WHITE, 0.60);
    private static final Color C_TEXT_SUB   = Color.web(TEXT_WHITE, 0.35);

    // ── État ──────────────────────────────────────────────────────────────────
    private Button      activeNavButton    = null;
    private Runnable    currentScreenAction;
    private Timeline    flightAnimation;

    private final StackPane    centerPane;
    private final MatiereModele modele;

    // ── Modèle de ligne tableau ───────────────────────────────────────────────
    public static class MatiereItem {
        private final int id; public final String nom;
        public MatiereItem(int id, String nom) { this.id = id; this.nom = nom; }
        public int getId() { return id; }
        @Override public String toString() { return nom; }
    }

    public static class LigneTableau {
        public final SimpleStringProperty icon, nom, info1, info2;
        public LigneTableau(String i, String n, String i1, String i2) {
            icon = new SimpleStringProperty(i); nom = new SimpleStringProperty(n);
            info1 = new SimpleStringProperty(i1); info2 = new SimpleStringProperty(i2);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  CONSTRUCTEUR AVEC L'INCRUSTATION IMAGE
    // ════════════════════════════════════════════════════════════════════════
    public EcranIFEVue(MatiereModele modele) {
        this.modele = modele;

        // 1. COUCHE DU FOND : L'image du point de vue passager
        ImageView fondImageView = new ImageView();
        try {
            // Assure-toi que le nom de fichier correspond exactement (attention aux majuscules et à l'extension jpg/png)
            fondImageView.setImage(new Image(getClass().getResourceAsStream("image_fond.png")));
            // L'image s'étirera à la taille de la fenêtre JavaFX
            fondImageView.fitWidthProperty().bind(this.widthProperty());
            fondImageView.fitHeightProperty().bind(this.heightProperty());
        } catch (Exception e) {
            System.err.println("⚠️ Image de fond introuvable. Assure-toi qu'elle est dans le même dossier.");
        }

        // 2. COUCHE DE L'UI : L'écran IFE interactif
        BorderPane mainUI = new BorderPane();
        // On donne un aspect d'écran "physique" avec des bords légèrement arrondis et une bordure sombre
        mainUI.setStyle("-fx-background-color: " + BG_DARK + "; -fx-background-radius: 12; -fx-border-color: #05070A; -fx-border-width: 4; -fx-border-radius: 12;");
        
        mainUI.setTop(createHeader());
        mainUI.setLeft(createLeftNav());

        centerPane = new StackPane();
        centerPane.setStyle("-fx-background-color: transparent;");
        mainUI.setCenter(centerPane);

        // incrustaion de l'image
        StackPane.setMargin(mainUI, new Insets(100, 150, 140, 150));

        // 4. On ajoute les deux couches au panneau principal
        this.getChildren().addAll(fondImageView, mainUI);

        currentScreenAction = this::showPlanDeVolContent;
        currentScreenAction.run();
    }

    public void rafraichirEcranCourant() {
        stopFlightAnimation();
        centerPane.getChildren().clear();
        currentScreenAction.run();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  HEADER
    // ════════════════════════════════════════════════════════════════════════
    private HBox createHeader() {
        HBox header = new HBox(16);
        header.setPadding(new Insets(11, 24, 11, 24));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle(
            "-fx-background-color: " + BG_PANEL + " ;" + // transparent pour les bords arrondis
            "-fx-border-color: " + BORDER_LIT + ";" +
            "-fx-border-width: 0 0 1 0; -fx-background-radius: 10 10 0 0;"
        );

        try {
            ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("logo_enac.png")));
            logo.setFitHeight(34); logo.setPreserveRatio(true);
            header.getChildren().add(logo);
        } catch (Exception e) {
            Label l = new Label("ENAC");
            l.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
            l.setTextFill(Color.web(ACCENT));
            l.setStyle("-fx-background-color: " + toRgba(ACCENT, 0.12) + ";" +
                       "-fx-background-radius: 6; -fx-padding: 5 12 5 12;");
            header.getChildren().add(l);
        }

        header.getChildren().add(vSep());

        ComboBox<MatiereItem> combo = new ComboBox<>();
        combo.setMinWidth(240);
        combo.setStyle(
            "-fx-background-color: " + BG_CARD + ";" +
            "-fx-border-color: " + BORDER_LIT + ";" +
            "-fx-border-radius: 7;" +
            "-fx-background-radius: 7;"
        );
        combo.setButtonCell(styledCell(BG_CARD, TEXT_WHITE, FontWeight.BOLD, 13));
        combo.setCellFactory(lv -> styledCell(BG_PANEL, TEXT_WHITE, FontWeight.NORMAL, 13));

        try (Connection conn = ConnexionBDD.getConnexion()) {
            ResultSet rs = conn.prepareStatement("SELECT id_matiere, nom_matiere FROM matieres ORDER BY nom_matiere").executeQuery();
            while (rs.next()) {
                MatiereItem item = new MatiereItem(rs.getInt("id_matiere"), rs.getString("nom_matiere"));
                combo.getItems().add(item);
                if (item.getId() == modele.getIdMatiere()) combo.setValue(item);
            }
        } catch (Exception e) { e.printStackTrace(); }

        combo.setOnAction(e -> {
            MatiereItem sel = combo.getValue();
            if (sel != null && sel.getId() != modele.getIdMatiere()) {
                modele.changerMatiere(sel.getId());
                rafraichirEcranCourant();
            }
        });

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);

        Label modLabel = new Label();
        modLabel.textProperty().bind(modele.nomEscaleProperty());
        modLabel.setFont(Font.font("Segoe UI", 12));
        modLabel.setTextFill(C_TEXT_DIM);

        header.getChildren().addAll(combo, spacer, modLabel, vSep(),
            createChip("⏱  " + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")) + " UTC", null),
            createChip("● Connecté", TEAL));
        return header;
    }

    private ListCell<MatiereItem> styledCell(String bg, String fg, FontWeight fw, int size) {
        return new ListCell<>() {
            @Override protected void updateItem(MatiereItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setGraphic(null); }
                else { setText(item.nom); setTextFill(Color.web(fg)); setFont(Font.font("Segoe UI", fw, size)); }
                setStyle("-fx-background-color: " + bg + "; -fx-padding: 7 12 7 12;");
            }
        };
    }

    private Label createChip(String text, String accentColor) {
        Label chip = new Label(text);
        chip.setFont(Font.font("Segoe UI", 11));
        chip.setTextFill(accentColor != null ? Color.web(accentColor) : C_TEXT_DIM);
        chip.setStyle(
            "-fx-background-color: " + (accentColor != null ? toRgba(accentColor, 0.10) : toRgba("#ffffff", 0.04)) + ";" +
            "-fx-border-color: " + (accentColor != null ? toRgba(accentColor, 0.25) : BORDER) + ";" +
            "-fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 4 12 4 12;"
        );
        return chip;
    }

    private Region vSep() {
        Region sep = new Region(); sep.setPrefWidth(1); sep.setPrefHeight(28);
        sep.setStyle("-fx-background-color: " + BORDER_LIT + ";");
        return sep;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  NAVIGATION GAUCHE
    // ════════════════════════════════════════════════════════════════════════
    private VBox createLeftNav() {
        VBox nav = new VBox(3);
        nav.setPadding(new Insets(12, 8, 12, 8));
        nav.setPrefWidth(215);
        nav.setStyle(
            "-fx-background-color: " + BG_PANEL + ";" +
            "-fx-border-color: " + BORDER_LIT + ";" +
            "-fx-border-width: 0 1 0 0; -fx-background-radius: 0 0 0 10;"
        );

        Label navTitle = new Label("MODULES");
        navTitle.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 10));
        navTitle.setTextFill(C_TEXT_SUB);
        navTitle.setPadding(new Insets(4, 0, 8, 8));
        navTitle.setStyle("-fx-letter-spacing: 1.5;");
        nav.getChildren().add(navTitle);

        Button b1 = createNavButton("Plan de vol",  "✈", ACCENT, true,  this::showPlanDeVolContent);
        Button b2 = createNavButton("Multimédia",   "▶", TEAL,   false, this::showMultimediaContent);
        Button b3 = createNavButton("Bibliothèque", "📚", AMBER,  false, this::showDutyFreeContent);
        Button b4 = createNavButton("Exercices",    "⚡", GREEN,  false, this::showGamesContent);

        activeNavButton = b1;
        nav.getChildren().addAll(b1, b2, b3, b4);
        for (Node n : nav.getChildren()) if (n instanceof Button) VBox.setVgrow(n, Priority.ALWAYS);
        return nav;
    }

    private Button createNavButton(String label, String icon, String color, boolean active, Runnable action) {
        Label iconL = new Label(icon);
        iconL.setFont(Font.font("Segoe UI Emoji", 14));
        iconL.setMinWidth(28); iconL.setAlignment(Pos.CENTER);
        iconL.setStyle("-fx-background-color: " + toRgba(color, 0.18) + ";" +
                       "-fx-background-radius: 7; -fx-padding: 5 7 5 7;");
        iconL.setTextFill(Color.web(color));

        Label txtL = new Label(label);
        txtL.setFont(Font.font("Segoe UI", active ? FontWeight.BOLD : FontWeight.NORMAL, 13));
        txtL.setTextFill(active ? C_TEXT_WHITE : C_TEXT_DIM);

        HBox content = new HBox(10, iconL, txtL);
        content.setAlignment(Pos.CENTER_LEFT);

        Button btn = new Button(); btn.setGraphic(content);
        btn.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        btn.setPadding(new Insets(10, 12, 10, 12));
        applyNavStyle(btn, active, color);

        btn.setOnAction(e -> {
            if (activeNavButton != null) applyNavStyle(activeNavButton, false, "");
            activeNavButton = btn;
            applyNavStyle(btn, true, color);
            txtL.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            txtL.setTextFill(C_TEXT_WHITE);
            stopFlightAnimation();
            centerPane.getChildren().clear();
            currentScreenAction = action;
            currentScreenAction.run();
        });
        return btn;
    }

    private void applyNavStyle(Button b, boolean active, String color) {
        b.setStyle(
            "-fx-background-color: " + (active ? toRgba(color, 0.12) : "transparent") + ";" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: " + (active ? color : "transparent") + ";" +
            "-fx-border-width: 0 0 0 3;" +
            "-fx-cursor: hand;"
        );
    }

    // ════════════════════════════════════════════════════════════════════════
    //  ÉCRAN : PLAN DE VOL
    // ════════════════════════════════════════════════════════════════════════
    private void showPlanDeVolContent() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox root = new VBox(20);
        root.setPadding(new Insets(30, 36, 30, 36));

        root.getChildren().add(sectionHeader("PROGRESSION DANS LA MATIÈRE", null));
        root.getChildren().add(buildFlightPathCard());

        HBox stats = new HBox(14);
        stats.getChildren().addAll(
            statCard("DATE DÉBUT",      modele.dateDebutProperty().get(),     "Ouverture du module",    ACCENT),
            statCard("CHARGE / SEM.",   modele.chargeTravailProperty().get(), "Heures de travail",      TEAL),
            statCard("DATE PARTIEL",    modele.datePartielProperty().get(),   "Examen intermédiaire",   AMBER)
        );
        for (Node n : stats.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        root.getChildren().add(sectionHeader("DOCUMENTS RÉCENTS", AMBER));

        HBox docsRow = new HBox(14);
        try (Connection conn = ConnexionBDD.getConnexion()) {
            PreparedStatement st = conn.prepareStatement(
                "SELECT nom_fichier, type_document, taille_mo FROM documents " +
                "WHERE id_matiere = ? ORDER BY date_ajout DESC LIMIT 3");
            st.setInt(1, modele.getIdMatiere());
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                docsRow.getChildren().add(docCard(
                    rs.getString("type_document"),
                    rs.getString("nom_fichier"),
                    rs.getDouble("taille_mo") + " Mo"
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        for (Node n : docsRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        root.getChildren().addAll(stats, docsRow);
        scroll.setContent(root);
        centerPane.getChildren().add(scroll);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  ANIMATION : AVION SUR TRAJECTOIRE
    // ════════════════════════════════════════════════════════════════════════
    private VBox buildFlightPathCard() {
        VBox card = createCard();
        card.setSpacing(0);

        double paneW = 680;
        double paneH = 170;

        Pane flightPane = new Pane();
        flightPane.setPrefSize(paneW, paneH);
        flightPane.setStyle("-fx-background-color: transparent;");

        for (int i = 1; i <= 4; i++) {
            Line hLine = new Line(0, paneH * i / 5.0, paneW, paneH * i / 5.0);
            hLine.setStroke(Color.web("#FFFFFF", 0.04));
            hLine.setStrokeWidth(1);
            flightPane.getChildren().add(hLine);
        }

        double[] waypointX = { 70, 210, 370, 500, 620 };
        double baseY = paneH * 0.60;
        double[] waypointY = { baseY + 30, baseY - 20, baseY - 40, baseY - 15, baseY + 25 };

        Path flightPath = new Path();
        flightPath.setStroke(Color.web(ACCENT, 0.25));
        flightPath.setStrokeWidth(2);
        flightPath.setFill(Color.TRANSPARENT);
        flightPath.getStrokeDashArray().addAll(6.0, 5.0);
        flightPath.getElements().add(new MoveTo(waypointX[0], waypointY[0]));
        for (int i = 1; i < waypointX.length; i++) {
            double cpX1 = (waypointX[i - 1] + waypointX[i]) / 2.0;
            flightPath.getElements().add(new CubicCurveTo(
                cpX1, waypointY[i - 1], cpX1, waypointY[i], waypointX[i], waypointY[i]
            ));
        }

        double progress = modele.progressionVolProperty().get();
        int lastWpIdx = (int)(progress * (waypointX.length - 1));
        double fracInSeg = (progress * (waypointX.length - 1)) - lastWpIdx;

        Path donePath = new Path();
        donePath.setStrokeWidth(3);
        donePath.setFill(Color.TRANSPARENT);
        donePath.setStroke(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web(ACCENT)),
            new Stop(1, Color.web(TEAL))
        ));
        donePath.getElements().add(new MoveTo(waypointX[0], waypointY[0]));
        for (int i = 1; i <= Math.min(lastWpIdx, waypointX.length - 1); i++) {
            double cpX1 = (waypointX[i - 1] + waypointX[i]) / 2.0;
            donePath.getElements().add(new CubicCurveTo(
                cpX1, waypointY[i - 1], cpX1, waypointY[i], waypointX[i], waypointY[i]
            ));
        }

        String[] wpLabels = { "Début", "W1", "Croisière", "W3", "Partiel" };
        for (int i = 0; i < waypointX.length; i++) {
            boolean done = i <= lastWpIdx;
            Circle dot = new Circle(waypointX[i], waypointY[i], 6);
            dot.setFill(done ? Color.web(TEAL) : Color.web(BG_CARD));
            dot.setStroke(done ? Color.web(TEAL) : Color.web("#FFFFFF", 0.14));
            dot.setStrokeWidth(2);

            Label wpLbl = new Label(wpLabels[i]);
            wpLbl.setFont(Font.font("Segoe UI", 10));
            wpLbl.setTextFill(done ? C_TEXT_DIM : C_TEXT_SUB);
            wpLbl.setLayoutX(waypointX[i] - 18);
            wpLbl.setLayoutY(waypointY[i] + 12);

            flightPane.getChildren().addAll(dot, wpLbl);
        }

        double planeX = interpolate(waypointX, lastWpIdx, fracInSeg, true);
        double planeY = interpolate(waypointY, lastWpIdx, fracInSeg, false);

        Label planeLabel = new Label("✈");
        planeLabel.setFont(Font.font("Segoe UI Emoji", 22));
        planeLabel.setTextFill(C_TEXT_WHITE);
        planeLabel.setStyle("-fx-effect: dropshadow(gaussian, " + ACCENT + ", 12, 0.6, 0, 0);");
        planeLabel.setLayoutX(planeX - 12);
        planeLabel.setLayoutY(planeY - 16);

        Circle halo = new Circle(planeX, planeY - 4, 14);
        halo.setFill(Color.TRANSPARENT);
        halo.setStroke(Color.web(ACCENT));
        halo.setStrokeWidth(1.5);
        halo.setOpacity(0.5);

        ScaleTransition haloAnim = new ScaleTransition(Duration.seconds(1.8), halo);
        haloAnim.setFromX(0.8); haloAnim.setFromY(0.8);
        haloAnim.setToX(1.6);   haloAnim.setToY(1.6);
        FadeTransition haloFade = new FadeTransition(Duration.seconds(1.8), halo);
        haloFade.setFromValue(0.6); haloFade.setToValue(0.0);
        ParallelTransition haloFull = new ParallelTransition(haloAnim, haloFade);
        haloFull.setCycleCount(Animation.INDEFINITE);
        haloFull.play();

        flightAnimation = new Timeline();
        int steps = 120;
        for (int s = 0; s <= steps; s++) {
            final double t = progress + (1.0 - progress) * s / (double) steps;
            int segIdx  = (int)(t * (waypointX.length - 1));
            double frac = (t * (waypointX.length - 1)) - segIdx;
            double px = interpolate(waypointX, segIdx, frac, true);
            double py = interpolate(waypointY, segIdx, frac, false);
            KeyFrame kf = new KeyFrame(Duration.millis(s * 30),
                new KeyValue(planeLabel.layoutXProperty(), px - 12),
                new KeyValue(planeLabel.layoutYProperty(), py - 16),
                new KeyValue(halo.centerXProperty(),       px),
                new KeyValue(halo.centerYProperty(),       py - 4)
            );
            flightAnimation.getKeyFrames().add(kf);
        }
        flightAnimation.setCycleCount(Animation.INDEFINITE);
        flightAnimation.setAutoReverse(true);
        flightAnimation.play();

        flightPane.getChildren().addAll(flightPath, donePath, halo, planeLabel);

        VBox leftLabel  = airportBox("DÉBUT",   modele.dateDebutProperty().get());
        VBox rightLabel = airportBox("PARTIEL", modele.datePartielProperty().get());

        int pctInt = (int)(progress * 100);
        Label pctLabel = new Label(pctInt + "% du programme parcouru");
        pctLabel.setFont(Font.font("Segoe UI", 12));
        pctLabel.setTextFill(C_TEXT_DIM);

        ProgressBar pb = new ProgressBar();
        pb.progressProperty().bind(modele.progressionVolProperty());
        pb.setPrefWidth(Double.MAX_VALUE); pb.setPrefHeight(5);
        pb.setStyle("-fx-accent: " + TEAL + "; -fx-background-color: rgba(255,255,255,0.07); -fx-background-radius: 3;");

        HBox routeRow = new HBox(12, leftLabel, flightPane, rightLabel);
        routeRow.setAlignment(Pos.CENTER);
        HBox.setHgrow(flightPane, Priority.ALWAYS);

        HBox pbRow = new HBox(10, pb, pctLabel);
        pbRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(pb, Priority.ALWAYS);

        card.setPadding(new Insets(22, 26, 22, 26));
        card.getChildren().addAll(routeRow, pbRow);
        return card;
    }

    private double interpolate(double[] coords, int segIdx, double frac, boolean clamp) {
        if (segIdx >= coords.length - 1) return coords[coords.length - 1];
        double p0 = coords[segIdx], p3 = coords[segIdx + 1];
        double p1 = p0, p2 = p3; 
        double t = frac;
        return Math.pow(1-t,3)*p0 + 3*Math.pow(1-t,2)*t*p1 + 3*(1-t)*t*t*p2 + Math.pow(t,3)*p3;
    }

    private void stopFlightAnimation() {
        if (flightAnimation != null) { flightAnimation.stop(); flightAnimation = null; }
    }

    private VBox airportBox(String code, String date) {
        Label codeL = new Label(code);
        codeL.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        codeL.setTextFill(C_TEXT_WHITE);
        Label dateL = new Label(date);
        dateL.setFont(Font.font("Segoe UI", 10));
        dateL.setTextFill(C_TEXT_SUB);
        VBox b = new VBox(4, codeL, dateL);
        b.setAlignment(Pos.CENTER); b.setMinWidth(70);
        return b;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  ÉCRAN : MULTIMÉDIA
    // ════════════════════════════════════════════════════════════════════════
    private void showMultimediaContent() {
        VBox root = new VBox(20); root.setPadding(new Insets(30, 36, 30, 36));
        root.getChildren().add(sectionHeader("MULTIMÉDIA — VIDÉOS & SUPPORTS", null));

        TableView<LigneTableau> table = createStyledTable();
        TableColumn<LigneTableau, String> colIcon = iconCol();
        TableColumn<LigneTableau, String> colNom  = textCol("Titre", c -> c.getValue().nom);
        TableColumn<LigneTableau, String> colFmt  = textCol("Format", c -> c.getValue().info1);
        colFmt.setCellFactory(c -> createBadgeCell(ACCENT, toRgba(ACCENT, 0.15)));
        TableColumn<LigneTableau, String> colDur  = textCol("Durée", c -> c.getValue().info2);

        table.getColumns().addAll(colIcon, colNom, colFmt, colDur);
        ObservableList<LigneTableau> data = FXCollections.observableArrayList();

        try (Connection conn = ConnexionBDD.getConnexion()) {
            PreparedStatement st = conn.prepareStatement("SELECT titre, format, duree FROM multimedia WHERE id_matiere = ?");
            st.setInt(1, modele.getIdMatiere());
            ResultSet rs = st.executeQuery();
            while (rs.next()) data.add(new LigneTableau("▶", rs.getString("titre"), rs.getString("format"), rs.getString("duree")));
        } catch (Exception e) { e.printStackTrace(); }

        table.setItems(data);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.getChildren().add(table);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        centerPane.getChildren().add(scroll);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  ÉCRAN : BIBLIOTHÈQUE (Duty-Free)
    // ════════════════════════════════════════════════════════════════════════
    private void showDutyFreeContent() {
        VBox root = new VBox(20); root.setPadding(new Insets(30, 36, 30, 36));
        root.getChildren().add(sectionHeader("BIBLIOTHÈQUE — COURS & ANNALES", null));

        TableView<LigneTableau> table = createStyledTable();
        TableColumn<LigneTableau, String> colIcon = iconCol();
        TableColumn<LigneTableau, String> colNom  = textCol("Ressource", c -> c.getValue().nom);
        TableColumn<LigneTableau, String> colCat  = textCol("Catégorie", c -> c.getValue().info1);
        colCat.setCellFactory(c -> createBadgeCell(TEAL, toRgba(TEAL, 0.12)));
        TableColumn<LigneTableau, String> colSz   = textCol("Taille", c -> c.getValue().info2);

        table.getColumns().addAll(colIcon, colNom, colCat, colSz);
        ObservableList<LigneTableau> data = FXCollections.observableArrayList();

        try (Connection conn = ConnexionBDD.getConnexion()) {
            PreparedStatement st = conn.prepareStatement("SELECT nom_fichier, type_document, taille_mo FROM documents WHERE id_matiere = ?");
            st.setInt(1, modele.getIdMatiere());
            ResultSet rs = st.executeQuery();
            while (rs.next()) data.add(new LigneTableau("📄", rs.getString("nom_fichier"), rs.getString("type_document"), rs.getDouble("taille_mo") + " Mo"));
        } catch (Exception e) { e.printStackTrace(); }

        table.setItems(data);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.getChildren().add(table);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        centerPane.getChildren().add(scroll);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  ÉCRAN : EXERCICES (Games)
    // ════════════════════════════════════════════════════════════════════════
    private void showGamesContent() {
        VBox root = new VBox(20); root.setPadding(new Insets(30, 36, 30, 36));
        root.getChildren().add(sectionHeader("EXERCICES — QUIZ, TP & TD", null));

        TableView<LigneTableau> table = createStyledTable();
        TableColumn<LigneTableau, String> colIcon  = iconCol();
        TableColumn<LigneTableau, String> colNom   = textCol("Activité", c -> c.getValue().nom);
        TableColumn<LigneTableau, String> colType  = textCol("Type", c -> c.getValue().info1);
        colType.setCellFactory(c -> createBadgeCell(AMBER, toRgba(AMBER, 0.12)));
        TableColumn<LigneTableau, String> colDiff  = textCol("Difficulté", c -> c.getValue().info2);

        table.getColumns().addAll(colIcon, colNom, colType, colDiff);
        ObservableList<LigneTableau> data = FXCollections.observableArrayList();

        try (Connection conn = ConnexionBDD.getConnexion()) {
            PreparedStatement st = conn.prepareStatement("SELECT titre, type_activite, difficulte FROM games_resources WHERE id_matiere = ?");
            st.setInt(1, modele.getIdMatiere());
            ResultSet rs = st.executeQuery();
            while (rs.next()) data.add(new LigneTableau("⚡", rs.getString("titre"), rs.getString("type_activite"), rs.getString("difficulte")));
        } catch (Exception e) { e.printStackTrace(); }

        table.setItems(data);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.getChildren().add(table);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        centerPane.getChildren().add(scroll);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  HELPERS — Composants réutilisables
    // ════════════════════════════════════════════════════════════════════════

    private HBox sectionHeader(String title, String badgeColor) {
        HBox h = new HBox(10); h.setAlignment(Pos.CENTER_LEFT); h.setPadding(new Insets(0, 0, 4, 0));
        Label titleL = new Label(title);
        titleL.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        titleL.setTextFill(C_TEXT_WHITE);
        h.getChildren().add(titleL);
        if (badgeColor != null) {
            Label badge = new Label("NOUVEAU");
            badge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
            badge.setTextFill(Color.web(badgeColor));
            badge.setStyle("-fx-background-color: " + toRgba(badgeColor, 0.12) + ";" +
                           "-fx-background-radius: 4; -fx-padding: 3 8 3 8;");
            h.getChildren().add(badge);
        }
        Region line = new Region(); line.setPrefHeight(1);
        line.setStyle("-fx-background-color: " + BORDER_LIT + ";");
        HBox.setHgrow(line, Priority.ALWAYS);
        h.getChildren().add(line);
        return h;
    }

    private VBox createCard() {
        VBox v = new VBox(14);
        v.setStyle("-fx-background-color: " + BG_CARD + "; -fx-background-radius: 12; -fx-border-color: " + BORDER_LIT + "; -fx-border-radius: 12;");
        return v;
    }

    private VBox statCard(String labelTxt, String valueTxt, String subTxt, String color) {
        Label lbl = new Label(labelTxt);
        lbl.setFont(Font.font("Segoe UI", 10));
        lbl.setTextFill(C_TEXT_SUB);

        Label val = new Label(valueTxt);
        val.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        val.setTextFill(C_TEXT_WHITE);

        Label sub = new Label(subTxt);
        sub.setFont(Font.font("Segoe UI", 11));
        sub.setTextFill(C_TEXT_DIM);

        VBox inner = new VBox(5, lbl, val, sub);
        inner.setPadding(new Insets(16, 18, 16, 16));
        HBox.setHgrow(inner, Priority.ALWAYS);

        Rectangle accentBar = new Rectangle(3, 70, Color.web(color));
        accentBar.setArcWidth(3); accentBar.setArcHeight(3);

        HBox wrap = new HBox(accentBar, inner);
        wrap.setStyle("-fx-background-color: " + BG_CARD + "; -fx-background-radius: 12; -fx-border-color: " + BORDER_LIT + "; -fx-border-radius: 12;");

        VBox outer = new VBox(wrap);
        HBox.setHgrow(outer, Priority.ALWAYS);
        return outer;
    }

    private VBox docCard(String typeDoc, String nomFichier, String meta) {
        String color = typeDoc != null && typeDoc.toLowerCase().contains("annales") ? TEAL : ACCENT;
        Label typeBadge = new Label(typeDoc != null ? typeDoc : "Document");
        typeBadge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        typeBadge.setTextFill(Color.web(color));
        typeBadge.setStyle("-fx-background-color: " + toRgba(color, 0.12) + "; -fx-background-radius: 10; -fx-padding: 3 10 3 10;");

        Label nomL = new Label(nomFichier);
        nomL.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        nomL.setTextFill(C_TEXT_WHITE);
        nomL.setWrapText(true);

        Label metaL = new Label(meta);
        metaL.setFont(Font.font("Segoe UI", 11));
        metaL.setTextFill(C_TEXT_SUB);

        VBox card = new VBox(10, typeBadge, nomL, metaL);
        card.setPadding(new Insets(16, 18, 16, 18));
        card.setStyle("-fx-background-color: " + BG_CARD + "; -fx-background-radius: 10; -fx-border-color: " + toRgba(color, 0.20) + "; -fx-border-radius: 10; -fx-cursor: hand;");
        return card;
    }

    private <T> TableView<T> createStyledTable() {
        TableView<T> t = new TableView<>();
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setFixedCellSize(44);
        t.setStyle("-fx-background-color: " + BG_CARD + "; -fx-control-inner-background: " + BG_CARD + "; -fx-control-inner-background-alt: " + BG_PANEL + "; -fx-table-cell-border-color: " + BORDER + "; -fx-background-radius: 10; -fx-border-radius: 10; -fx-border-color: " + BORDER_LIT + ";");
        return t;
    }

    private TableColumn<LigneTableau, String> iconCol() {
        TableColumn<LigneTableau, String> col = new TableColumn<>("");
        col.setCellValueFactory(c -> c.getValue().icon);
        col.setPrefWidth(44); col.setResizable(false);
        col.setCellFactory(c -> {
            TableCell<LigneTableau, String> cell = new TableCell<>() {
                @Override protected void updateItem(String s, boolean empty) {
                    super.updateItem(s, empty);
                    if (s == null || empty) { setText(null); } else {
                        setText(s); setFont(Font.font("Segoe UI Emoji", 16));
                        setTextFill(C_TEXT_DIM);
                    }
                }
            };
            cell.setAlignment(Pos.CENTER);
            return cell;
        });
        return col;
    }

    private TableColumn<LigneTableau, String> textCol(String header, javafx.util.Callback<TableColumn.CellDataFeatures<LigneTableau, String>, javafx.beans.value.ObservableValue<String>> vf) {
        TableColumn<LigneTableau, String> col = new TableColumn<>(header);
        col.setCellValueFactory(vf);
        col.setCellFactory(c -> {
            TableCell<LigneTableau, String> cell = new TableCell<>() {
                @Override protected void updateItem(String s, boolean empty) {
                    super.updateItem(s, empty);
                    if (s == null || empty) { setText(null); }
                    else { setText(s); setTextFill(C_TEXT_WHITE); setFont(Font.font("Segoe UI", 13)); }
                }
            };
            cell.setAlignment(Pos.CENTER_LEFT);
            cell.setPadding(new Insets(0, 10, 0, 10));
            return cell;
        });
        return col;
    }

    private TableCell<LigneTableau, String> createBadgeCell(String textColor, String bgColor) {
        return new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) { setGraphic(null); setText(null); }
                else {
                    Label badge = new Label(item);
                    badge.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: " + textColor + "; -fx-background-radius: 10; -fx-padding: 3 10 3 10; -fx-font-size: 11;");
                    setGraphic(badge); setText(null);
                }
            }
        };
    }

    private static String toRgba(String hex, double alpha) {
        if (hex == null || hex.length() < 7 || !hex.startsWith("#")) return hex;
        int r = Integer.parseInt(hex.substring(1, 3), 16);
        int g = Integer.parseInt(hex.substring(3, 5), 16);
        int b = Integer.parseInt(hex.substring(5, 7), 16);
        return String.format(java.util.Locale.US, "rgba(%d,%d,%d,%.2f)", r, g, b, alpha);
    }
}