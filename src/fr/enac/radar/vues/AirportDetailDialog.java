/* package fr.enac.radar.vues;

import fr.enac.radar.modeles.Region;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * Fenêtre modale affichant les détails de l'aéroport sélectionné.
 * Style tableau d'affichage d'aéroport (FIDS - Flight Information Display System).
 */
/*public class AirportDetailDialog extends JDialog {

    private static final Color BG       = new Color(0x0A0E1A);
    private static final Color AMBER    = new Color(0xFFB800);
    private static final Color DIM      = new Color(0x8A7020);
    private static final Color GREEN_OK = new Color(0x00FF88);
    private static final Color WHITE    = new Color(0xF0F0F0);

    public AirportDetailDialog(Frame parent, Region region) {
        super(parent, "Aéroport — " + region.getAirportName(), true);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        JPanel content = new AirportPanel(region);
        content.setPreferredSize(new Dimension(520, 400));
        add(content);
        pack();
        setLocationRelativeTo(parent);

        // Fermer en cliquant en dehors ou en appuyant sur Échap
        content.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { dispose(); }
        });
        getRootPane().registerKeyboardAction(
            e -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    // ── Panneau FIDS ───────────────────────────────────────────────────────

    private static class AirportPanel extends JPanel {

        private final Region region;
        private final Font fontMono   = new Font("Monospaced", Font.BOLD, 14);
        private final Font fontLarge  = new Font("Monospaced", Font.BOLD, 26);
        private final Font fontSmall  = new Font("Monospaced", Font.PLAIN, 11);
        private final Font fontTitle  = new Font("Serif", Font.BOLD | Font.ITALIC, 16);

        // Animation flip pour effet tableau d'affichage
        private int flipRow = 0;
        private Timer flipTimer;
        private float flipAlpha = 1f;

        AirportPanel(Region region) {
            this.region = region;
            setOpaque(false);

            flipTimer = new Timer(80, e -> {
                flipRow = (flipRow + 1) % 5;
                flipAlpha = flipAlpha > 0.5f ? 0.5f : 1f;
                repaint();
            });
            flipTimer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            // Fond avec bords arrondis
            g2.setColor(BG);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 20, 20));

            // Bordure colorée de la région
            g2.setColor(region.getBaseColor());
            g2.setStroke(new BasicStroke(3f));
            g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3, h - 3, 20, 20));

            // ── Header ──────────────────────────────────────────────
            g2.setColor(region.getBaseColor());
            g2.fillRoundRect(0, 0, w, 65, 20, 20);
            g2.fillRect(0, 45, w, 20);

            // Icône avion
            g2.setFont(new Font("Dialog", Font.PLAIN, 28));
            g2.setColor(Color.WHITE);
            g2.drawString("✈", 20, 46);

            // Nom de l'aéroport
            g2.setFont(fontLarge);
            g2.setColor(Color.WHITE);
            g2.drawString(region.getAirportName(), 65, 46);

            // Code IATA
            g2.setFont(fontSmall);
            g2.setColor(new Color(255, 255, 255, 180));
            g2.drawString("Code IATA : " + region.getAirportCode(), 65, 60);

            // ── Promotion ──────────────────────────────────────────
            int y = 90;
            g2.setFont(fontTitle);
            g2.setColor(AMBER);
            g2.drawString("◈  " + region.getPromo().getLabel(), 24, y);

            g2.setFont(fontSmall);
            g2.setColor(DIM);
            g2.drawString("Région : " + region.getPromo().getRegion(), 28, y + 18);

            // Séparateur
            g2.setColor(new Color(0x2A3A5A));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(20, y + 30, w - 20, y + 30);

            // ── Tableau de départs FIDS ────────────────────────────
            y += 45;
            String[][] flights = getFakeFlights();
            String[] headers = {"VOL", "DESTINATION", "HEURE", "STATUT"};
            int[] colX = {24, 100, 310, 395};

            // En-têtes
            g2.setFont(fontSmall);
            g2.setColor(new Color(0x4A7A9B));
            for (int i = 0; i < headers.length; i++) {
                g2.drawString(headers[i], colX[i], y);
            }
            g2.setColor(new Color(0x2A4A6A));
            g2.drawLine(20, y + 5, w - 20, y + 5);

            // Lignes de vols
            y += 20;
            for (int row = 0; row < flights.length; row++) {
                boolean isFlipping = (row == flipRow);
                float alpha = isFlipping ? flipAlpha : 1f;

                g2.setFont(fontMono);
                for (int col = 0; col < flights[row].length; col++) {
                    Color c;
                    if (col == 3) {
                        c = flights[row][col].equals("ON TIME") ? GREEN_OK :
                            flights[row][col].equals("BOARDING") ? AMBER : new Color(0xFF6060);
                    } else {
                        c = col == 0 ? WHITE : new Color(0xCCCCCC);
                    }
                    g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(),
                        (int)(alpha * 255)));
                    g2.drawString(flights[row][col], colX[col], y);
                }

                // Séparateur entre lignes
                g2.setColor(new Color(0x1A2A3A));
                g2.setStroke(new BasicStroke(0.5f));
                g2.drawLine(20, y + 8, w - 20, y + 8);
                y += 24;
            }

            // ── Pied de page ───────────────────────────────────────
            g2.setFont(fontSmall);
            g2.setColor(new Color(0x3A5A7A));
            String hint = "[ Cliquer pour fermer  •  Appuyer sur Échap ]";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(hint, (w - fm.stringWidth(hint)) / 2, h - 14);

            g2.dispose();
        }

        private String[][] getFakeFlights() {
            // Données fictives cohérentes avec le projet RADAR
            String apt = region.getAirportCode();
            return new String[][] {
                {apt + "101", "Mathématiques [CDG]",   "08:00", "ON TIME"},
                {apt + "202", "Informatique [LYS]",    "09:30", "BOARDING"},
                {apt + "303", "Physique [BSL]",         "11:00", "ON TIME"},
                {apt + "404", "Anglais [NCE]",          "14:15", "DELAYED"},
                {apt + "505", "Projet interne [" + apt + "]", "16:00", "ON TIME"},
                
            };
        }
    }
}
*/

