package fr.enac.radar.controleurs;

import fr.enac.radar.modeles.tarmacModel;
import fr.enac.radar.vues.tarmacVue;
import javafx.scene.control.Button;

public class tarmacControler {
    
    private tarmacVue vue;
    private tarmacModel modele;

    public tarmacControler(tarmacVue vue) {
        this.vue = vue;
        initialiserEvenements();
    }

    public void setModele(tarmacModel modele) {
        this.modele = modele;
    }

    private void initialiserEvenements() {
        
        vue.getBtnRetour().setOnAction(evenement -> {
            System.out.println("Navigation : Retour à la page précédente");
        });

        vue.getLinkAccueil().setOnAction(evenement -> {
            System.out.println("Navigation : Retour au menu principal.");
        });

        for (int i = 0; i < vue.getBoutonsAvions().size(); i++) {
            int index = i; 
            Button btnAvion = vue.getBoutonsAvions().get(i);
            
            btnAvion.setOnAction(evenement -> {
                int numeroSemestre = index + 5; 
                
                System.out.println("Action : Sélection du semestre S" + numeroSemestre);
                System.out.println("-> Lancement de l'interface 'Avion de côté'...");
                
                if (modele != null) {
                    System.out.println("Filière concernée : " + modele.getNomFiliere());
                }
            });
        }
    }
}