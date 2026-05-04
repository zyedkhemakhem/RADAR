/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package radar;

import fr.enac.radar.modeles.*;
import fr.enac.radar.vues.*;
import fr.enac.radar.controleurs.*;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.Pane;

/**
 *
 * @author onurmese
 */


public class Navigateur {

    private static Stage stage;
    private static Scene scene;

    public static void setStage(Stage primaryStage) {
        stage = primaryStage;
    }

    private static void changerVue(Pane nouvelleVue) {
        if (scene == null) {
            scene = new Scene(nouvelleVue, 1024, 720);
            stage.setScene(scene);
        } else {
            scene.setRoot(nouvelleVue);
        }
        stage.show();
    }


    public static void allerVersCarteFrance() {
        System.out.println("Navigation : Chargement de la Carte de France");
    }

    public static void allerVersTarmac(String nomFiliere) {
        tarmacModel modele = new tarmacModel(nomFiliere);
        tarmacVue vue = new tarmacVue(modele);
        tarmacControler ctrl = new tarmacControler(vue);
        ctrl.setModele(modele); 
        
        changerVue(vue);
    }

    public static void allerVersAvionCote(String nomSemestre) {
        ModuleVue vue = new ModuleVue(stage); 
        new ModuleControlleur(vue); 
        
      
    }

    public static void allerVersIFE(String nomMatiere) {
        MatiereModele modele = new MatiereModele(nomMatiere, 0.4);
        EcranIFEVue vue = new EcranIFEVue(modele);
        changerVue(vue);
    }
}