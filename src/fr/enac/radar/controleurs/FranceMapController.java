package fr.enac.radar.controleurs;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import fr.enac.radar.modeles.FranceMapModel;
import fr.enac.radar.modeles.Region;
import fr.enac.radar.vues.FranceMapPanel;

/**
 * Contrôleur MVC pour la carte de France.
 * Gère les interactions souris et notifie les observateurs lors d'une sélection de région.
 */
public class FranceMapController extends MouseAdapter {

    private final FranceMapModel model;
    private final FranceMapPanel view;

    // Observateurs notifiés quand une région est cliquée
    private final List<Consumer<Region>> regionClickListeners = new ArrayList<>();

    public FranceMapController(FranceMapModel model, FranceMapPanel view) {
        this.model = model;
        this.view = view;
        view.addMouseListener(this);
        view.addMouseMotionListener(this);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        Region hovered = model.getRegionAt(e.getX(), e.getY());
        view.setHoveredRegion(hovered);
    }

    @Override
public void mouseClicked(MouseEvent e) {
    if (e.getButton() != MouseEvent.BUTTON1) return;
    Region clicked = model.getRegionAt(e.getX(), e.getY());
    if (clicked != null) {
        view.setSelectedRegion(clicked);
        // On ne notifie plus les listeners, donc plus d'ouverture de fenêtre ni d'affichage de matières
        // notifyRegionClicked(clicked); <-- à supprimer ou commenter
    }
}

    @Override
    public void mouseExited(MouseEvent e) {
        view.setHoveredRegion(null);
    }

    public void addRegionClickListener(Consumer<Region> listener) {
        regionClickListeners.add(listener);
    }
}
