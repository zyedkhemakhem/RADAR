
package fr.enac.radar.controleurs;

import fr.enac.radar.modeles.ModuleModele;
import fr.enac.radar.vues.ModuleVue;

public class ModuleControlleur {
       
    public ModuleControlleur(ModuleVue vue) {
        String[] noms = {
            "Module 1 – Mathématiques",
            "Module 2 – Programmation",
            "Module 3 – Bases de données",
            "Module 4 – Réseaux",
            "Module 5 – Systèmes d'exploitation",
            "Module 6 – Anglais"
        };
        
        int[][] positions = {
            {342, 343}, {382, 343}, {422, 343},
            {462, 343}, {502, 343}, {540, 343}
        };
        
        for (int i = 0; i < noms.length; i++) {
            ModuleModele module = new ModuleModele(i + 1, noms[i], positions[i][0], positions[i][1]);
            vue.ajouterBouton(module);
        }
    }
}

