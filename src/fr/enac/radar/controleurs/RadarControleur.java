package fr.enac.radar.controleurs;

import fr.enac.radar.modeles.MatiereDAO;
import fr.enac.radar.vues.SeatLayoutView;

public class RadarControleur {
    private SeatLayoutView vue;
    private MatiereDAO dao;

    public RadarControleur(SeatLayoutView vue, MatiereDAO dao) {
        this.vue = vue;
        this.dao = dao;
    }

    public void demarrer() {
        vue.afficherMatieres(dao.chargerDepuisJSON());
    }
}