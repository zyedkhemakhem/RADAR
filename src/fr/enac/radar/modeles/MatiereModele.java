package fr.enac.radar.modeles;

 import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.SimpleStringProperty;

public class MatiereModele {
    // Variables encapsulées dans des Properties pour le data-binding (vu en cours)
    private final StringProperty nomEscale = new SimpleStringProperty();
    private final DoubleProperty progressionVol = new SimpleDoubleProperty(0.0);

    public MatiereModele(String nom, double progInitiale) {
        this.nomEscale.set(nom);
        this.progressionVol.set(progInitiale);
    }

    // Getters spécifiques pour JavaFX
    public StringProperty nomEscaleProperty() { return nomEscale; }
    public DoubleProperty progressionVolProperty() { return progressionVol; 
    
    }
    
// Méthode métier pour simuler l'avancée de l'élève
 public void deposerBagageDevoir(double avancement) {
        double nouvelleValeur = progressionVol.get() + avancement;
        if(nouvelleValeur > 1.0) nouvelleValeur = 1.0;
        progressionVol.set(nouvelleValeur);
    }
    
}
//rjfgçiuofdonho^qiedznp
//ethsjqjgàçrqe^hj