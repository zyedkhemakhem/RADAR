package fr.enac.radar.vues;
import java.awt.*;
import javax.swing.*;
import java.awt.geom.Path2D;
import fr.enac.radar.modeles.FranceMapModel;
import fr.enac.radar.modeles.Region;

/**
 * Vue principale : panneau de la carte de France avec les 5 régions ENAC.
 * Style mi-dessin mi-réel, avec effets de survol et animations de texte.
 */
public class FranceMapPanel extends JPanel {

    private final FranceMapModel model;
    private Region hoveredRegion = null;
    private Region selectedRegion = null;

    // Couleurs de l'interface
    private static final Color BG_DARK      = new Color(0x1A1C2A);
    private static final Color BG_OCEAN     = new Color(0x1E3A5F);
    private static final Color BORDER_COLOR = new Color(0xFFFFFF, true); // semi-transparent
    private static final Color TEXT_SHADOW  = new Color(0x00000088, true);
    private static final Color GLOW_COLOR   = new Color(0xFFFFAA);

    // Fonts
    private Font fontPromo;
    private Font fontRegion;
    private Font fontAirport;
    private Font fontTitle;

    // Animation timer pour le glow
    private float glowPhase = 0f;
    private Timer glowTimer;

    public FranceMapPanel(FranceMapModel model) {
        this.model = model;
        setBackground(BG_DARK);
        setPreferredSize(new Dimension(900, 700));

        // Chargement des fonts
        fontPromo   = new Font("Serif", Font.BOLD | Font.ITALIC, 18);
        fontRegion  = new Font("SansSerif", Font.PLAIN, 11);
        fontAirport = new Font("Monospaced", Font.BOLD, 12);
        fontTitle   = new Font("Serif", Font.BOLD, 28);

        // Timer pour l'animation de glow sur hover (~30fps)
        glowTimer = new Timer(33, e -> {
            glowPhase = (glowPhase + 0.08f) % (float)(Math.PI * 2);
            if (hoveredRegion != null || selectedRegion != null) repaint();
        });
        glowTimer.start();
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        // Anti-aliasing
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();

        // Rebuild shapes en cas de redimensionnement
        model.buildShapes(w, h);

        // ── Fond : dégradé marin sombre
        drawBackground(g2, w, h);

        // ── Dessin des régions (remplissage + contours)
        drawRegions(g2);

        // ── Contours et détails décoratifs
        drawMapDecorations(g2, w, h);

        // ── Labels des régions
        drawLabels(g2);

        // ── Titre
        drawTitle(g2, w);

        // ── Légende / status bar
        drawStatusBar(g2, w, h);

        g2.dispose();
    }

    private void drawBackground(Graphics2D g2, int w, int h) {
        // Dégradé de fond (ciel nocturne → mer)
        GradientPaint bg = new GradientPaint(0, 0, new Color(0x0D1B2A), w, h, new Color(0x1A3A5C));
        g2.setPaint(bg);
        g2.fillRect(0, 0, w, h);

        // Grille subtile style radar
        g2.setColor(new Color(0x2A4060));
        g2.setStroke(new BasicStroke(0.5f));
        for (int x = 0; x < w; x += 40) g2.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 40) g2.drawLine(0, y, w, y);

        // Cercles radar concentriques
        g2.setColor(new Color(0x1E4A70));
        g2.setStroke(new BasicStroke(0.8f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10, new float[]{6, 6}, 0));
        int cx = w / 2, cy = h / 2;
        for (int r = 80; r < Math.max(w, h); r += 80) {
            g2.drawOval(cx - r, cy - r, r * 2, r * 2);
        }
    }

    private void drawRegions(Graphics2D g2) {
        float glow = (float)(0.5 + 0.5 * Math.sin(glowPhase));

        for (Region region : model.getRegions()) {
            Polygon shape = region.getShape();
            if (shape == null) continue;

            boolean isHovered  = region == hoveredRegion;
            boolean isSelected = region == selectedRegion;

            Color base = region.getBaseColor();
            Color hover = region.getHoverColor();

            // Couleur de remplissage
            Color fill;
            if (isSelected) {
                fill = interpolate(hover, Color.WHITE, 0.25f + glow * 0.15f);
            } else if (isHovered) {
                fill = interpolate(base, hover, 0.4f + glow * 0.3f);
            } else {
                fill = base;
            }

            // Ombre portée pour profondeur
            g2.setColor(new Color(0, 0, 0, 80));
            g2.translate(4, 4);
            g2.fillPolygon(shape);
            g2.translate(-4, -4);

            // Remplissage principal avec texture légère
            g2.setColor(fill);
            g2.fillPolygon(shape);

            // Hachures légères (style dessin) pour texture
            drawHatchTexture(g2, shape, new Color(0, 0, 0, 18));

            // Contour extérieur
            float strokeW = (isHovered || isSelected) ? 3.5f : 1.5f;
            Color strokeColor = (isHovered || isSelected)
                ? new Color(255, 255, 200, 220)
                : new Color(255, 255, 255, 100);
            g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(strokeColor);
            g2.drawPolygon(shape);

            // Halo de sélection / hover
            if (isHovered || isSelected) {
                float alpha = isSelected ? (0.3f + glow * 0.3f) : (0.15f + glow * 0.2f);
                Color glowFill = new Color(
                    hover.getRed() / 255f, hover.getGreen() / 255f, hover.getBlue() / 255f, alpha
                );
                g2.setColor(glowFill);
                g2.setStroke(new BasicStroke(isSelected ? 12f : 8f,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolygon(shape);
            }
        }
    }

    /**
     * Dessine des hachures légères pour donner un effet "dessin" à la région.
     */
    private void drawHatchTexture(Graphics2D g2, Polygon shape, Color color) {
        Rectangle bounds = shape.getBounds();
        g2.setColor(color);
        g2.setStroke(new BasicStroke(0.7f));
        Shape oldClip = g2.getClip();
        g2.setClip(shape);
        for (int i = bounds.x; i < bounds.x + bounds.width + bounds.height; i += 12) {
            g2.drawLine(i, bounds.y, bounds.x, i - bounds.x + bounds.y);
        }
        g2.setClip(oldClip);
    }

    private void drawMapDecorations(Graphics2D g2, int w, int h) {
        // Cadre élégant autour de la carte
        g2.setColor(new Color(0x4A7A9B));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRect(15, 15, w - 30, h - 30);

        // Coins décoratifs style carte ancienne
        int cs = 20;
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(new Color(0x6AABCC));
        // Coin haut-gauche
        g2.drawLine(15, 15, 15 + cs, 15);
        g2.drawLine(15, 15, 15, 15 + cs);
        // Coin haut-droit
        g2.drawLine(w - 15, 15, w - 15 - cs, 15);
        g2.drawLine(w - 15, 15, w - 15, 15 + cs);
        // Coin bas-gauche
        g2.drawLine(15, h - 15, 15 + cs, h - 15);
        g2.drawLine(15, h - 15, 15, h - 15 - cs);
        // Coin bas-droit
        g2.drawLine(w - 15, h - 15, w - 15 - cs, h - 15);
        g2.drawLine(w - 15, h - 15, w - 15, h - 15 - cs);
    }

    private void drawLabels(Graphics2D g2) {
        float glow = (float)(0.5 + 0.5 * Math.sin(glowPhase));

        for (Region region : model.getRegions()) {
            Polygon shape = region.getShape();
            if (shape == null) continue;

            boolean isHovered  = region == hoveredRegion;
            boolean isSelected = region == selectedRegion;

            // Centre approximatif du polygone (centroïde des bornes)
            Rectangle bounds = shape.getBounds();
            int cx = bounds.x + bounds.width / 2;
            int cy = bounds.y + bounds.height / 2;

            String promoLabel  = region.getPromo().getLabel();
            String regionLabel = "(" + region.getPromo().getRegion() + ")";

            // Airport icon - always visible
            int iconY = cy - 42;
            drawAirportIcon(g2, cx, iconY, isHovered || isSelected, region.getBaseColor(), region.getHoverColor(), glow);

            // ── Effet glow animé sur hover / sélection ──────────────────
            if (isHovered || isSelected) {
                float glowAlpha = isSelected ? (0.5f + glow * 0.5f) : (0.25f + glow * 0.45f);
                // Halo multi-passes autour du texte
                for (int pass = 7; pass >= 1; pass--) {
                    Font bigFont = fontPromo.deriveFont((float)(fontPromo.getSize() + pass * 1.2f));
                    g2.setFont(bigFont);
                    FontMetrics fmG = g2.getFontMetrics();
                    int twG = fmG.stringWidth(promoLabel);
                    int alpha = (int)(glowAlpha * 255 / (pass + 1));
                    g2.setColor(new Color(255, 240, 120, alpha));
                    g2.drawString(promoLabel, cx - twG / 2, cy - 2);
                }
                g2.setFont(fontPromo);
            }

            // ── Ombre portée du titre ────────────────────────────────────
            g2.setFont(fontPromo);
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(promoLabel);

            g2.setColor(new Color(0, 0, 0, 130));
            g2.drawString(promoLabel, cx - tw / 2 + 2, cy - 2 + 2);

            // ── Titre de la promotion — TOUJOURS VISIBLE ─────────────────
            Color titleColor = (isHovered || isSelected)
                ? Color.WHITE
                : new Color(255, 255, 255, 230);
            g2.setColor(titleColor);
            g2.drawString(promoLabel, cx - tw / 2, cy - 2);

            // ── Sous-titre région — TOUJOURS VISIBLE ─────────────────────
            g2.setFont(fontRegion);
            FontMetrics fmR = g2.getFontMetrics();
            int rw = fmR.stringWidth(regionLabel);

            // Ombre
            g2.setColor(new Color(0, 0, 0, 100));
            g2.drawString(regionLabel, cx - rw / 2 + 1, cy + 15 + 1);

            Color subColor = (isHovered || isSelected)
                ? new Color(255, 255, 255, 220)
                : new Color(255, 255, 255, 170);
            g2.setColor(subColor);
            g2.drawString(regionLabel, cx - rw / 2, cy + 15);

            // ── Badge aéroport — uniquement sur hover / sélection ────────
            if (isHovered || isSelected) {
                g2.setFont(fontAirport);
                FontMetrics fmA = g2.getFontMetrics();
                String aptLabel = "✈ " + region.getAirportName() + " [" + region.getAirportCode() + "]";
                int aw = fmA.stringWidth(aptLabel);

                int px = cx - aw / 2 - 10;
                int py = cy + 24;
                int pw = aw + 20;
                int ph = fmA.getHeight() + 10;

                // Fond du badge
                g2.setColor(new Color(0, 0, 0, 170));
                g2.fillRoundRect(px, py, pw, ph, 10, 10);

                // Bordure colorée de la région
                g2.setColor(region.getHoverColor());
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(px, py, pw, ph, 10, 10);

                // Texte
                float aptAlpha = isSelected ? 1f : (0.75f + glow * 0.25f);
                g2.setColor(new Color(1f, 0.95f, 0.55f, aptAlpha));
                g2.drawString(aptLabel, cx - aw / 2, py + fmA.getAscent() + 5);
            }
        }
    }


    /**
     * Dessine une icone avion stylisee en Java2D, centree en (cx, cy).
     * Forme : fuselage + ailes + empennage.
     */
    private void drawAirportIcon(Graphics2D g2, int cx, int cy,
                                  boolean highlighted, Color base, Color hover, float glow) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(cx, cy);

        int s = highlighted ? 14 : 11; // taille de licone

        // Halo si survol
        if (highlighted) {
            float ha = 0.3f + glow * 0.4f;
            g.setColor(new Color(hover.getRed(), hover.getGreen(), hover.getBlue(), (int)(ha * 255)));
            g.fillOval(-s - 4, -s - 4, (s + 4) * 2, (s + 4) * 2);
        }

        // Cercle de fond
        Color bgCircle = highlighted
            ? new Color(hover.getRed(), hover.getGreen(), hover.getBlue(), 220)
            : new Color(base.getRed(), base.getGreen(), base.getBlue(), 160);
        g.setColor(bgCircle);
        g.fillOval(-s - 2, -s - 2, (s + 2) * 2, (s + 2) * 2);

        // Contour du cercle
        g.setColor(new Color(255, 255, 255, highlighted ? 230 : 140));
        g.setStroke(new BasicStroke(highlighted ? 1.8f : 1.2f));
        g.drawOval(-s - 2, -s - 2, (s + 2) * 2, (s + 2) * 2);

        // Dessin de lavion (rotation 45 deg = cap NE comme sur FlightRadar)
        g.rotate(Math.toRadians(-35));
        g.setColor(Color.WHITE);

        int fw = s / 4;  // demi-largeur fuselage
        int fh = s;      // demi-longueur fuselage

        // Fuselage
        int[] fx = {-fw, fw, fw*2, fw, -fw, -fw*2};
        int[] fy = {-fh, -fh, -fh/2, fh*3/4, fh*3/4, -fh/2};
        g.fillPolygon(fx, fy, fx.length);

        // Aile gauche
        int[] wx = {-fw, -s - 2, -s, -fw};
        int[] wy = {-fw, fw/2, fw*2, fw*2};
        g.fillPolygon(wx, wy, wx.length);

        // Aile droite
        int[] wx2 = {fw, s + 2, s, fw};
        int[] wy2 = {-fw, fw/2, fw*2, fw*2};
        g.fillPolygon(wx2, wy2, wx2.length);

        // Empennage
        int[] tx = {-fw, -s/2, 0, s/2, fw};
        int[] ty = {fh*3/4, fh, fh*3/4, fh, fh*3/4};
        g.fillPolygon(tx, ty, tx.length);

        g.dispose();
    }

    private void drawTitle(Graphics2D g2, int w) {
        g2.setFont(fontTitle);
        String title = "RADAR — Carte des Promotions ENAC";
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(title);

        // Fond du titre
        g2.setColor(new Color(0x000000AA, true));
        g2.fillRoundRect(w / 2 - tw / 2 - 20, 22, tw + 40, fm.getHeight() + 12, 12, 12);

        // Texte
        g2.setColor(new Color(0xFFD700));
        g2.drawString(title, w / 2 - tw / 2, 22 + fm.getAscent() + 4);
    }

    private void drawStatusBar(Graphics2D g2, int w, int h) {
        // Barre de statut en bas
        g2.setColor(new Color(0x00000088, true));
        g2.fillRect(0, h - 40, w, 40);

        g2.setFont(fontAirport);
        FontMetrics fm = g2.getFontMetrics();

        String status;
        if (selectedRegion != null) {
            status = "✈  Destination : " + selectedRegion.getAirportName()
                + " (" + selectedRegion.getAirportCode() + ")  —  "
                + selectedRegion.getPromo().getLabel();
        } else if (hoveredRegion != null) {
            status = "Survolez pour sélectionner  •  "
                + hoveredRegion.getPromo().getLabel()
                + " → " + hoveredRegion.getAirportName();
        } else {
            status = "Cliquez sur une région pour accéder à son aéroport principal";
        }

        g2.setColor(new Color(0xAADDFF));
        g2.drawString(status, 20, h - 40 + (40 + fm.getAscent()) / 2 - 2);
    }

    // ── Setters appelés par le contrôleur ──────────────────────────────────

    public void setHoveredRegion(Region region) {
        if (this.hoveredRegion != region) {
            this.hoveredRegion = region;
            setCursor(region != null
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
            repaint();
        }
    }

    public void setSelectedRegion(Region region) {
        this.selectedRegion = region;
        repaint();
    }

    public Region getSelectedRegion() { return selectedRegion; }

    // ── Utilitaires ────────────────────────────────────────────────────────

    private Color interpolate(Color a, Color b, float t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
            (int)(a.getRed()   + (b.getRed()   - a.getRed())   * t),
            (int)(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
            (int)(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t)
        );
    }
}
