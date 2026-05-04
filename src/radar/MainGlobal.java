/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package radar;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 *
 * @author onurmese
 */


public class MainGlobal extends Application {

    @Override
    public void start(Stage primaryStage) {
        Navigateur.setStage(primaryStage);
        
        primaryStage.setTitle("RADAR ENAC");
        
        Navigateur.allerVersTarmac("IENAC");
    }

    public static void main(String[] args) {
        launch(args);
    }
}