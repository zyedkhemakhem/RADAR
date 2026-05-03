package fr.enac.radar.controleurs;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import fr.enac.radar.modeles.FranceMapModel;
import fr.enac.radar.modeles.Region;
import fr.enac.radar.vues.FranceMapPanel;

public class FranceMapController extends MouseAdapter {

    private final FranceMapModel model;
    private final FranceMapPanel view;

    public FranceMapController(FranceMapModel model, FranceMapPanel view) {
        this.model = model;
        this.view = view;
        view.addMouseListener(this);
        view.addMouseMotionListener(this);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        view.setHoveredRegion(model.getRegionAt(e.getX(), e.getY()));
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            view.setSelectedRegion(model.getRegionAt(e.getX(), e.getY()));
        }
    }

    @Override
    public void mouseExited(MouseEvent e) {
        view.setHoveredRegion(null);
    }
}