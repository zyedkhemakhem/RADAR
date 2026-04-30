package fr.enac.radar.vues;
import java.awt.*;
import javax.swing.*;
import fr.enac.radar.controleurs.FranceMapController;
import fr.enac.radar.modeles.FranceMapModel;
import fr.enac.radar.vues.FranceMapPanel;

/**
 * Point d'entrée de l'application RADAR.
 * Configure la fenêtre principale et assemble le MVC.
 */
public class MainWindow extends JFrame {

    public MainWindow() {
        super("RADAR — Représentation Aérienne De l'Apprentissage en Réseau");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(700, 550));

        // ── Modèle
        FranceMapModel model = new FranceMapModel();

        // ── Vue
        FranceMapPanel mapPanel = new FranceMapPanel(model);

        // ── Contrôleur
        FranceMapController controller = new FranceMapController(model, mapPanel);

        // Layout
        setLayout(new BorderLayout());
        add(mapPanel, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

    // ── Main ──────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        // Activer le rendu subpixel sur macOS / HiDPI
        System.setProperty("sun.java2d.uiScale", "1");

        SwingUtilities.invokeLater(() -> {
            setLookAndFeel();
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }

    private static void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
    }
}
