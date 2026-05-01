package fr.enac.radar.vues;

import fr.enac.radar.modeles.Matiere;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

public class SeatLayoutView extends BorderPane {

    private Pane seatOverlay;
    private Label infoMatiere;
    private Label infoStats;
    private Label infoModules;
    private Image cabinImage;

    private List<Matiere> allModules = new ArrayList<>();
    private int currentModuleIndex = 0;

    private static final int SEATS_PER_MODULE = 6;

    private static final double CABIN_WIDTH = 1150;
    private static final double CABIN_HEIGHT = 650;

    public SeatLayoutView() {

        cabinImage = loadCabinImage();

        this.setStyle("-fx-background-color: #05070a;");
        this.setPadding(new Insets(15));

        VBox topBox = new VBox(4);
        topBox.setAlignment(Pos.CENTER);
        topBox.setPadding(new Insets(5, 0, 12, 0));

        Label title = new Label("FLIGHT SITA-2026 • CABIN VIEW");
        title.setFont(Font.font("Monospaced", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#58a6ff"));

        Label subtitle = new Label("Module Navigation Through Cabin Aisle");
        subtitle.setFont(Font.font("Monospaced", FontWeight.NORMAL, 12));
        subtitle.setTextFill(Color.web("#8b949e"));

        topBox.getChildren().addAll(title, subtitle);
        this.setTop(topBox);

        StackPane cabinScene = new StackPane();
        cabinScene.setAlignment(Pos.CENTER);
        cabinScene.setPadding(new Insets(10));

        StackPane imageLayer = new StackPane();
        imageLayer.setPrefSize(CABIN_WIDTH, CABIN_HEIGHT);
        imageLayer.setMaxSize(CABIN_WIDTH, CABIN_HEIGHT);

        ImageView backgroundView = new ImageView();

        if (cabinImage != null) {
            backgroundView.setImage(cabinImage);
        }

        backgroundView.setFitWidth(CABIN_WIDTH);
        backgroundView.setFitHeight(CABIN_HEIGHT);
        backgroundView.setPreserveRatio(false);
        backgroundView.setSmooth(true);

        seatOverlay = new Pane();
        seatOverlay.setPrefSize(CABIN_WIDTH, CABIN_HEIGHT);
        seatOverlay.setMaxSize(CABIN_WIDTH, CABIN_HEIGHT);
        seatOverlay.setPickOnBounds(false);

        imageLayer.getChildren().addAll(backgroundView, seatOverlay);
        cabinScene.getChildren().add(imageLayer);

        this.setCenter(cabinScene);

        // ================= BOTTOM =================
        this.setBottom(createIFEPanel());
    }

    public void afficherMatieres(List<Matiere> matieres) {

        if (matieres == null) {
            this.allModules = new ArrayList<>();
        } else {
            this.allModules = matieres;
        }

        this.currentModuleIndex = 0;
        afficherModuleCourant();
    }

    private void afficherModuleCourant() {

        seatOverlay.getChildren().clear();

        if (allModules == null || allModules.isEmpty()) {
            return;
        }

        Matiere currentModule = allModules.get(currentModuleIndex);

        List<String> sousMatieres = currentModule.getSousMatieres();

        if (sousMatieres == null) {
            sousMatieres = new ArrayList<>();
        }

        /*
         * Les sièges représentent les sous-matières du module courant.
         * Tu peux modifier y, w, h, xPositions si tu veux déplacer les zones.
         */
        double y = 120;
        double w = 120;
        double h = 120;

        double[] xPositions = {
            70,
            200,
            330,
            700,
            830,
            960
        };

        for (int i = 0; i < SEATS_PER_MODULE; i++) {

            if (i < sousMatieres.size()) {
                createSeatHotspot(
                        xPositions[i],
                        y,
                        w,
                        h,
                        currentModule,
                        sousMatieres.get(i),
                        true
                );
            } else {
                createSeatHotspot(
                        xPositions[i],
                        y,
                        w,
                        h,
                        currentModule,
                        null,
                        false
                );
            }
        }

        createAisleNavigation(currentModule);
    }

    private void createSeatHotspot(
            double x,
            double y,
            double width,
            double height,
            Matiere module,
            String sousMatiere,
            boolean active
    ) {

        StackPane hotspot = new StackPane();
        hotspot.setLayoutX(x);
        hotspot.setLayoutY(y);
        hotspot.setPrefSize(width, height);
        hotspot.setMaxSize(width, height);
        hotspot.setAlignment(Pos.BOTTOM_CENTER);

        Label seatLabel = new Label();
        seatLabel.setFont(Font.font("System", FontWeight.BOLD, 11));
        seatLabel.setTextAlignment(TextAlignment.CENTER);
        seatLabel.setAlignment(Pos.CENTER);
        seatLabel.setWrapText(true);
        seatLabel.setMaxWidth(width - 16);

        StackPane seatLabelBox = new StackPane(seatLabel);
        seatLabelBox.setAlignment(Pos.CENTER);
        seatLabelBox.setMaxWidth(width - 12);
        seatLabelBox.setPadding(new Insets(5, 7, 5, 7));
        StackPane.setAlignment(seatLabelBox, Pos.BOTTOM_CENTER);
        StackPane.setMargin(seatLabelBox, new Insets(0, 0, 8, 0));

        Label fullNameLabel = new Label();
        fullNameLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        fullNameLabel.setTextFill(Color.WHITE);
        fullNameLabel.setTextAlignment(TextAlignment.CENTER);
        fullNameLabel.setAlignment(Pos.CENTER);
        fullNameLabel.setWrapText(true);
        fullNameLabel.setMaxWidth(260);
        fullNameLabel.setVisible(false);
        fullNameLabel.setMouseTransparent(true);
        fullNameLabel.setStyle(
                "-fx-background-color: rgba(2, 6, 23, 0.96);"
                + "-fx-padding: 8 10 8 10;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: #60a5fa;"
                + "-fx-border-width: 1.5;"
                + "-fx-border-radius: 10;"
        );

        StackPane.setAlignment(fullNameLabel, Pos.TOP_CENTER);
        StackPane.setMargin(fullNameLabel, new Insets(-62, 0, 0, 0));

        if (active && sousMatiere != null) {

            seatLabel.setText(makeSeatText(sousMatiere, 13));
            seatLabel.setTextFill(Color.WHITE);

            fullNameLabel.setText(sousMatiere);

            seatLabelBox.setStyle(
                    "-fx-background-color: rgba(15, 23, 42, 0.90);"
                    + "-fx-background-radius: 9;"
                    + "-fx-border-color: rgba(96, 165, 250, 0.80);"
                    + "-fx-border-width: 1;"
                    + "-fx-border-radius: 9;"
            );

            hotspot.setStyle(
                    "-fx-background-color: rgba(37, 99, 235, 0.13);"
                    + "-fx-border-color: rgba(96, 165, 250, 0.95);"
                    + "-fx-border-width: 3;"
                    + "-fx-border-radius: 18;"
                    + "-fx-background-radius: 18;"
            );

            DropShadow glow = new DropShadow();
            glow.setRadius(18);
            glow.setColor(Color.web("#60a5fa"));
            hotspot.setEffect(glow);

            hotspot.setCursor(Cursor.HAND);

            hotspot.setOnMouseClicked(e -> updateIFE(module, sousMatiere));

            hotspot.setOnMouseEntered(e -> {
                fullNameLabel.setVisible(true);
                hotspot.toFront();

                ScaleTransition st = new ScaleTransition(Duration.millis(150), hotspot);
                st.setToX(1.04);
                st.setToY(1.04);
                st.play();
            });

            hotspot.setOnMouseExited(e -> {
                fullNameLabel.setVisible(false);

                ScaleTransition st = new ScaleTransition(Duration.millis(150), hotspot);
                st.setToX(1.0);
                st.setToY(1.0);
                st.play();
            });

        } else {

            seatLabel.setText("Vide");
            seatLabel.setTextFill(Color.web("#e5e7eb"));

            seatLabelBox.setStyle(
                    "-fx-background-color: rgba(15, 23, 42, 0.45);"
                    + "-fx-background-radius: 9;"
            );

            hotspot.setStyle(
                    "-fx-background-color: rgba(148, 163, 184, 0.04);"
                    + "-fx-border-color: rgba(203, 213, 225, 0.22);"
                    + "-fx-border-width: 2;"
                    + "-fx-border-radius: 18;"
                    + "-fx-background-radius: 18;"
            );
        }

        hotspot.getChildren().addAll(seatLabelBox, fullNameLabel);
        seatOverlay.getChildren().add(hotspot);
    }

    private void createAisleNavigation(Matiere currentModule) {

        int totalModules = allModules == null ? 0 : allModules.size();

        StackPane navigationBox = new StackPane();
        navigationBox.setLayoutX(528);
        navigationBox.setLayoutY(200);
        navigationBox.setPrefSize(110, 230);
        navigationBox.setMaxSize(110, 230);

        navigationBox.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.84);"
                + "-fx-background-radius: 38;"
                + "-fx-border-color: rgba(96, 165, 250, 0.90);"
                + "-fx-border-width: 1.5;"
                + "-fx-border-radius: 38;"
        );

        boolean canGoNext = currentModuleIndex < totalModules - 1;
        boolean canGoPrevious = currentModuleIndex > 0;

        StackPane nextArea = new StackPane();
        nextArea.setPrefSize(95, 60);
        nextArea.setMaxSize(95, 60);
        nextArea.setAlignment(Pos.CENTER);

        Label nextArrow = new Label("↑");
        nextArrow.setFont(Font.font("System", FontWeight.BOLD, 32));
        nextArrow.setTextFill(canGoNext ? Color.WHITE : Color.web("#64748b"));

        Label nextText = new Label("NEXT");
        nextText.setFont(Font.font("System", FontWeight.BOLD, 9));
        nextText.setTextFill(canGoNext ? Color.web("#93c5fd") : Color.web("#64748b"));

        VBox nextBox = new VBox(-2);
        nextBox.setAlignment(Pos.CENTER);
        nextBox.getChildren().addAll(nextArrow, nextText);

        nextArea.getChildren().add(nextBox);

        if (canGoNext) {
            nextArea.setCursor(Cursor.HAND);

            nextArea.setOnMouseClicked(e -> {
                currentModuleIndex++;
                afficherModuleCourant();
            });

            nextArea.setOnMouseEntered(e -> {
                nextArea.setStyle(
                        "-fx-background-color: rgba(96, 165, 250, 0.22);"
                        + "-fx-background-radius: 25;"
                );
            });

            nextArea.setOnMouseExited(e -> {
                nextArea.setStyle("-fx-background-color: transparent;");
            });
        }

        Label moduleName = new Label(makeModuleText(currentModule.getNom(), 12));
        moduleName.setFont(Font.font("System", FontWeight.BOLD, 10));
        moduleName.setTextFill(Color.WHITE);
        moduleName.setWrapText(true);
        moduleName.setTextAlignment(TextAlignment.CENTER);
        moduleName.setAlignment(Pos.CENTER);
        moduleName.setMaxWidth(88);
        moduleName.setLineSpacing(2);

        Label fullModuleNameLabel = new Label(currentModule.getNom());
        fullModuleNameLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        fullModuleNameLabel.setTextFill(Color.WHITE);
        fullModuleNameLabel.setTextAlignment(TextAlignment.CENTER);
        fullModuleNameLabel.setAlignment(Pos.CENTER);
        fullModuleNameLabel.setWrapText(true);
        fullModuleNameLabel.setMaxWidth(280);
        fullModuleNameLabel.setVisible(false);
        fullModuleNameLabel.setMouseTransparent(true);
        fullModuleNameLabel.setStyle(
                "-fx-background-color: rgba(2, 6, 23, 0.96);"
                + "-fx-padding: 8 10 8 10;"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: #60a5fa;"
                + "-fx-border-width: 1.5;"
                + "-fx-border-radius: 10;"
        );

        StackPane moduleNameContainer = new StackPane();
        moduleNameContainer.setAlignment(Pos.CENTER);
        moduleNameContainer.setPrefSize(95, 82);
        moduleNameContainer.setMaxSize(95, 82);
        moduleNameContainer.setStyle(
                "-fx-background-color: rgba(2, 6, 23, 0.25);"
                + "-fx-background-radius: 16;"
                + "-fx-border-color: rgba(96, 165, 250, 0.28);"
                + "-fx-border-width: 1;"
                + "-fx-border-radius: 16;"
        );
        moduleNameContainer.getChildren().addAll(moduleName, fullModuleNameLabel);

        StackPane.setAlignment(fullModuleNameLabel, Pos.TOP_CENTER);
        StackPane.setMargin(fullModuleNameLabel, new Insets(-95, 0, 0, 0));

        moduleNameContainer.setCursor(Cursor.HAND);

        moduleNameContainer.setOnMouseEntered(e -> {
            fullModuleNameLabel.setVisible(true);
            fullModuleNameLabel.toFront();
            navigationBox.toFront();
        });

        moduleNameContainer.setOnMouseExited(e -> {
            fullModuleNameLabel.setVisible(false);
        });

        Label moduleCounter = new Label((currentModuleIndex + 1) + " / " + totalModules);
        moduleCounter.setFont(Font.font("System", FontWeight.BOLD, 11));
        moduleCounter.setTextFill(Color.web("#93c5fd"));

        VBox centerBox = new VBox(7);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.getChildren().addAll(moduleNameContainer, moduleCounter);

        StackPane previousArea = new StackPane();
        previousArea.setPrefSize(95, 60);
        previousArea.setMaxSize(95, 60);
        previousArea.setAlignment(Pos.CENTER);

        Label previousText = new Label("BACK");
        previousText.setFont(Font.font("System", FontWeight.BOLD, 9));
        previousText.setTextFill(canGoPrevious ? Color.web("#93c5fd") : Color.web("#64748b"));

        Label previousArrow = new Label("↓");
        previousArrow.setFont(Font.font("System", FontWeight.BOLD, 32));
        previousArrow.setTextFill(canGoPrevious ? Color.WHITE : Color.web("#64748b"));

        VBox previousBox = new VBox(-2);
        previousBox.setAlignment(Pos.CENTER);
        previousBox.getChildren().addAll(previousText, previousArrow);

        previousArea.getChildren().add(previousBox);

        if (canGoPrevious) {
            previousArea.setCursor(Cursor.HAND);

            previousArea.setOnMouseClicked(e -> {
                currentModuleIndex--;
                afficherModuleCourant();
            });

            previousArea.setOnMouseEntered(e -> {
                previousArea.setStyle(
                        "-fx-background-color: rgba(96, 165, 250, 0.22);"
                        + "-fx-background-radius: 25;"
                );
            });

            previousArea.setOnMouseExited(e -> {
                previousArea.setStyle("-fx-background-color: transparent;");
            });
        }

        VBox navigationContent = new VBox(8);
        navigationContent.setAlignment(Pos.CENTER);
        navigationContent.getChildren().addAll(nextArea, centerBox, previousArea);

        navigationBox.getChildren().add(navigationContent);

        DropShadow shadow = new DropShadow();
        shadow.setRadius(18);
        shadow.setColor(Color.color(0, 0, 0, 0.55));
        navigationBox.setEffect(shadow);

        seatOverlay.getChildren().add(navigationBox);
        navigationBox.toFront();
    }

    private String makeSeatText(String text, int maxCharsPerLine) {

        if (text == null || text.isEmpty()) {
            return "";
        }

        String[] words = text.split("\\s+");
        StringBuilder result = new StringBuilder();
        StringBuilder line = new StringBuilder();

        int maxLines = 2;
        int lineCount = 1;

        for (String word : words) {

            if (line.length() + word.length() + 1 <= maxCharsPerLine) {
                if (line.length() > 0) {
                    line.append(" ");
                }
                line.append(word);
            } else {
                if (result.length() > 0) {
                    result.append("\n");
                }

                if (line.length() == 0) {
                    result.append(shortText(word, maxCharsPerLine));
                } else {
                    result.append(line);
                }

                line = new StringBuilder(word);
                lineCount++;

                if (lineCount > maxLines) {
                    break;
                }
            }
        }

        if (lineCount <= maxLines && line.length() > 0) {
            if (result.length() > 0) {
                result.append("\n");
            }
            result.append(line);
        }

        String finalText = result.toString();

        if (text.length() > finalText.replace("\n", " ").length()) {
            if (finalText.length() > 3) {
                int end = Math.min(finalText.length(), 24);
                finalText = finalText.substring(0, end).trim() + "...";
            }
        }

        return finalText;
    }

    private String makeModuleText(String text, int maxCharsPerLine) {

        if (text == null || text.isEmpty()) {
            return "";
        }

        String[] words = text.split("\\s+");
        StringBuilder result = new StringBuilder();
        StringBuilder currentLine = new StringBuilder();

        int maxLines = 3;
        int lineCount = 1;

        for (String word : words) {

            String cleanWord = word.trim();

            if (cleanWord.length() > maxCharsPerLine) {
                cleanWord = cleanWord.substring(0, maxCharsPerLine - 3) + "...";
            }

            if (currentLine.length() == 0) {
                currentLine.append(cleanWord);
            } else if (currentLine.length() + 1 + cleanWord.length() <= maxCharsPerLine) {
                currentLine.append(" ").append(cleanWord);
            } else {
                if (result.length() > 0) {
                    result.append("\n");
                }

                result.append(currentLine);
                currentLine = new StringBuilder(cleanWord);
                lineCount++;

                if (lineCount > maxLines) {
                    break;
                }
            }
        }

        if (lineCount <= maxLines && currentLine.length() > 0) {
            if (result.length() > 0) {
                result.append("\n");
            }

            result.append(currentLine);
        }

        String finalText = result.toString();

        if (text.length() > finalText.replace("\n", " ").length()) {
            finalText = finalText + "...";
        }

        return finalText;
    }

    private String shortText(String text, int maxLength) {

        if (text == null || text.isEmpty()) {
            return "";
        }

        if (text.length() <= maxLength) {
            return text;
        }

        return text.substring(0, maxLength - 3) + "...";
    }

    private VBox createIFEPanel() {

        VBox panel = new VBox(10);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(20));

        panel.setStyle(
                "-fx-background-color: #0b1220;"
                + "-fx-border-color: #1e293b;"
                + "-fx-border-width: 2 0 0 0;"
        );

        infoMatiere = new Label("SELECT A SUB-MODULE SEAT");
        infoMatiere.setFont(Font.font("Monospaced", FontWeight.BOLD, 18));
        infoMatiere.setTextFill(Color.web("#58a6ff"));

        infoStats = new Label("Use the arrows in the aisle to change module");
        infoStats.setFont(Font.font("Monospaced", FontWeight.NORMAL, 12));
        infoStats.setTextFill(Color.web("#94a3b8"));

        infoModules = new Label("");
        infoModules.setFont(Font.font("System", FontWeight.NORMAL, 13));
        infoModules.setTextFill(Color.WHITE);
        infoModules.setWrapText(true);
        infoModules.setAlignment(Pos.CENTER);

        panel.getChildren().addAll(infoMatiere, infoStats, infoModules);

        return panel;
    }

    private void updateIFE(Matiere module, String sousMatiere) {

        infoMatiere.setText("MODULE : " + module.getNom().toUpperCase());

        infoStats.setText(
                "SUB-MODULE : " + sousMatiere
                + " | CREDITS: " + module.getEcts()
                + " ECTS | STATUS: " + module.getStatut()
        );

        if (module.getStatut() != null && module.getStatut().equalsIgnoreCase("Actif")) {
            infoStats.setTextFill(Color.LIMEGREEN);
        } else {
            infoStats.setTextFill(Color.ORANGE);
        }

        infoModules.setText("Current display shows only the sub-modules of: " + module.getNom());
    }

    private Image loadCabinImage() {
        try {
            InputStream resourceStream = getClass().getResourceAsStream("/images/cabin_bg.png");

            if (resourceStream != null) {
                return new Image(resourceStream);
            }

            File file = new File("cabin_bg.png");

            if (file.exists()) {
                return new Image(new FileInputStream(file));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Image cabin_bg.png introuvable. Mets cabin_bg.png dans src/main/resources/images ou à la racine du projet.");
        return null;
    }
}