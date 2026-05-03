package fr.enac.radar.vues;

import fr.enac.radar.modeles.FranceMapModel;
import fr.enac.radar.modeles.Region;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class FranceMapPanel extends JPanel {

    private static final Color BACKGROUND_TOP = new Color(0x06172B);
    private static final Color BACKGROUND_MID = new Color(0x0A2547);
    private static final Color BACKGROUND_BOTTOM = new Color(0x123C6B);

    private static final Color CARD_TOP = new Color(8, 28, 55, 225);
    private static final Color CARD_BOTTOM = new Color(12, 48, 90, 210);

    private static final Color TEXT_MAIN = new Color(245, 248, 255);
    private static final Color TEXT_SOFT = new Color(190, 214, 235);
    private static final Color GRID_COLOR = new Color(120, 170, 220, 26);
    private static final Color PIN_CORE = new Color(255, 255, 255, 235);

    private final FranceMapModel model;
    private final Map<String, BufferedImage> imageCache = new HashMap<>();

    private Region hoveredRegion;
    private Region selectedRegion;

    private final Font fontTitle = new Font("SansSerif", Font.BOLD, 26);
    private final Font fontSubtitle = new Font("SansSerif", Font.PLAIN, 13);
    private final Font fontPromo = new Font("SansSerif", Font.BOLD, 17);
    private final Font fontInfo = new Font("SansSerif", Font.PLAIN, 12);
    private final Font fontStatus = new Font("SansSerif", Font.PLAIN, 13);

    private float pulse = 0f;

    public FranceMapPanel(FranceMapModel model) {
        this.model = model;
        setBackground(BACKGROUND_TOP);
        setPreferredSize(new Dimension(980, 720));

        Timer timer = new Timer(35, e -> {
            pulse = (pulse + 0.08f) % (float)(Math.PI * 2);
            if (hoveredRegion != null || selectedRegion != null) {
                repaint();
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();

        model.buildShapes(w, h);

        drawBackground(g2, w, h);
        drawHeader(g2, w);
        drawRegions(g2);
        drawPins(g2, w, h);
        drawRegionOverlays(g2);
        drawStatusBar(g2, w, h);

        g2.dispose();
    }

    private void drawBackground(Graphics2D g2, int w, int h) {
        g2.setPaint(new GradientPaint(0, 0, BACKGROUND_TOP, 0, h / 2, BACKGROUND_MID));
        g2.fillRect(0, 0, w, h / 2);

        g2.setPaint(new GradientPaint(0, h / 2, BACKGROUND_MID, 0, h, BACKGROUND_BOTTOM));
        g2.fillRect(0, h / 2, w, h / 2);

        g2.setColor(GRID_COLOR);
        for (int x = 0; x < w; x += 45) {
            g2.drawLine(x, 0, x, h);
        }
        for (int y = 0; y < h; y += 45) {
            g2.drawLine(0, y, w, y);
        }

        int cx = w / 2;
        int cy = h / 2 + 40;

        g2.setStroke(new BasicStroke(1f));
        for (int r = 90; r < Math.max(w, h); r += 90) {
            g2.setColor(new Color(150, 200, 255, 18));
            g2.drawOval(cx - r, cy - r, r * 2, r * 2);
        }
    }

    private void drawHeader(Graphics2D g2, int w) {
        int cardX = 24;
        int cardY = 18;
        int cardW = w - 48;
        int cardH = 92;

        g2.setPaint(new GradientPaint(cardX, cardY, CARD_TOP, cardX, cardY + cardH, CARD_BOTTOM));
        g2.fillRoundRect(cardX, cardY, cardW, cardH, 26, 26);

        g2.setColor(new Color(255, 255, 255, 50));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(cardX, cardY, cardW, cardH, 26, 26);

        BufferedImage enacLogo = loadImage("/logos/enac_logo.png");
        int textX = cardX + 26;

        if (enacLogo != null) {
            g2.drawImage(enacLogo, cardX + 22, cardY + 18, 88, 52, null);
            textX = cardX + 130;
        }

        g2.setFont(fontTitle);
        g2.setColor(TEXT_MAIN);
        g2.drawString("Carte des promotions ENAC", textX, cardY + 35);

        g2.setFont(fontSubtitle);
        g2.setColor(TEXT_SOFT);
        g2.drawString("Sélectionne une région pour voir la promo et son aéroport de référence", textX, cardY + 60);
    }

    private void drawRegions(Graphics2D g2) {
        float pulseValue = (float)(0.5 + 0.5 * Math.sin(pulse));

        for (Region region : model.getRegions()) {
            Polygon shape = region.getShape();
            if (shape == null) continue;

            boolean highlighted = region == hoveredRegion || region == selectedRegion;
            Color base = region.getBaseColor();
            Color hover = region.getHoverColor();
            Color fill = highlighted ? mix(base, hover, 0.55f + pulseValue * 0.15f) : base;

            Rectangle bounds = shape.getBounds();

            g2.setColor(new Color(0, 0, 0, 65));
            g2.translate(4, 5);
            g2.fillPolygon(shape);
            g2.translate(-4, -5);

            g2.setPaint(new GradientPaint(
                bounds.x, bounds.y, fill.brighter(),
                bounds.x, bounds.y + bounds.height, fill.darker()
            ));
            g2.fillPolygon(shape);

            drawTexture(g2, shape);

            if (highlighted) {
                g2.setColor(new Color(hover.getRed(), hover.getGreen(), hover.getBlue(), 80));
                g2.setStroke(new BasicStroke(
                    region == selectedRegion ? 10f : 7f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
                ));
                g2.drawPolygon(shape);
            }

            g2.setColor(new Color(255, 255, 255, highlighted ? 225 : 145));
            g2.setStroke(new BasicStroke(
                highlighted ? 2.5f : 1.4f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
            ));
            g2.drawPolygon(shape);
        }
    }

    private void drawTexture(Graphics2D g2, Polygon shape) {
        Rectangle bounds = shape.getBounds();
        Shape oldClip = g2.getClip();

        g2.setClip(shape);
        g2.setColor(new Color(255, 255, 255, 14));

        for (int i = bounds.x - bounds.height; i < bounds.x + bounds.width + bounds.height; i += 16) {
            g2.drawLine(i, bounds.y, i + bounds.height, bounds.y + bounds.height);
        }

        g2.setClip(oldClip);
    }

    private void drawPins(Graphics2D g2, int w, int h) {
        for (Region region : model.getRegions()) {
            int x = (int)(region.getPinX() * w);
            int y = (int)(region.getPinY() * h);
            boolean highlighted = region == hoveredRegion || region == selectedRegion;
            drawPin(g2, x, y, region.getHoverColor(), highlighted);
        }
    }

    private void drawPin(Graphics2D g2, int x, int y, Color color, boolean highlighted) {
        Graphics2D g = (Graphics2D) g2.create();

        float pulseValue = (float)(0.5 + 0.5 * Math.sin(pulse));
        int size = highlighted ? 20 : 16;

        if (highlighted) {
            int halo = (int)(18 + pulseValue * 10);
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));
            g.fillOval(x - halo / 2, y - halo / 2 - 8, halo, halo);
        }

        GeneralPath pin = new GeneralPath();
        pin.moveTo(x, y + size);
        pin.curveTo(x - size, y + 3, x - size + 1, y - size + 2, x, y - size + 1);
        pin.curveTo(x + size - 1, y - size + 2, x + size, y + 3, x, y + size);

        g.setColor(color);
        g.fill(pin);

        g.setColor(new Color(255, 255, 255, 220));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(pin);

        g.setColor(PIN_CORE);
        g.fill(new Ellipse2D.Double(x - 4, y - 6, 8, 8));

        g.dispose();
    }

    private void drawRegionOverlays(Graphics2D g2) {
        for (Region region : model.getRegions()) {
            Polygon shape = region.getShape();
            if (shape == null) continue;

            Rectangle bounds = shape.getBounds();

            int cx = bounds.x + bounds.width / 2;
            int cy = bounds.y + bounds.height / 2;

            // Positions ajustées à la main pour éviter que les logos se marchent dessus.
            int logoX = cx + getLogoOffsetX(region);
            int logoY = cy + getLogoOffsetY(region);

            boolean highlighted = region == hoveredRegion || region == selectedRegion;

            BufferedImage promoLogo = loadImage(region.getPromo().getLogoPath());
            if (promoLogo != null) {
                int logoSize = highlighted ? 66 : 58;

                int imgX = logoX - logoSize / 2;
                int imgY = logoY - logoSize / 2;

                // Fond derrière les logos réduit : juste un petit coussin sombre.
                int padX = 5;
                int padY = 4;
                int bgX = imgX - padX;
                int bgY = imgY - padY;
                int bgW = logoSize + padX * 2;
                int bgH = logoSize + padY * 2;

                g2.setColor(new Color(0, 0, 0, highlighted ? 95 : 70));
                g2.fillRoundRect(bgX, bgY, bgW, bgH, 14, 14);

                g2.setColor(new Color(255, 255, 255, highlighted ? 70 : 45));
                g2.setStroke(new BasicStroke(1.1f));
                g2.drawRoundRect(bgX, bgY, bgW, bgH, 14, 14);

                g2.drawImage(promoLogo, imgX, imgY, logoSize, logoSize, null);
            }

            drawPromoText(g2, region, cx, cy, highlighted);
            drawAirportBadge(g2, region, cx, cy, highlighted);
        }
    }

    private int getLogoOffsetX(Region region) {
        switch (region.getPromo()) {
            case IESSA:
                return -120;
            case GSEA:
                return 10;
            case IENAC:
                return -92;
            case EPL:
                return -120;
            case MCTA:
                return 150;
            default:
                return 0;
        }
    }

    private int getLogoOffsetY(Region region) {
        switch (region.getPromo()) {
            case IESSA:
                return -72;
            case GSEA:
                return -82;
            case IENAC:
                return -78;
            case EPL:
                return 0;
            case MCTA:
                return 10;
            default:
                return -80;
        }
    }

    private void drawPromoText(Graphics2D g2, Region region, int cx, int cy, boolean highlighted) {
        g2.setFont(fontPromo);
        FontMetrics fmPromo = g2.getFontMetrics();

        String promoText = region.getPromo().getCode();
        int promoWidth = fmPromo.stringWidth(promoText);

        g2.setColor(new Color(0, 0, 0, 150));
        g2.drawString(promoText, cx - promoWidth / 2 + 2, cy - 10 + 2);

        g2.setColor(highlighted ? Color.WHITE : new Color(245, 248, 255, 240));
        g2.drawString(promoText, cx - promoWidth / 2, cy - 10);
    }

    private void drawAirportBadge(Graphics2D g2, Region region, int cx, int cy, boolean highlighted) {
        g2.setFont(fontInfo);
        FontMetrics fmInfo = g2.getFontMetrics();

        String airportText = region.getAirportCode() + " • " + region.getAirportName();
        int infoWidth = fmInfo.stringWidth(airportText);

        int x = cx - infoWidth / 2 - 9;
        int y = cy + 4;
        int w = infoWidth + 18;
        int h = 23;

        g2.setColor(new Color(7, 16, 28, highlighted ? 215 : 180));
        g2.fillRoundRect(x, y, w, h, 12, 12);

        g2.setColor(new Color(255, 255, 255, 70));
        g2.drawRoundRect(x, y, w, h, 12, 12);

        g2.setColor(new Color(235, 243, 255));
        g2.drawString(airportText, cx - infoWidth / 2, cy + 20);
    }

    private void drawStatusBar(Graphics2D g2, int w, int h) {
        int barH = 42;
        int y = h - barH;

        g2.setColor(new Color(8, 15, 26, 205));
        g2.fillRect(0, y, w, barH);

        g2.setColor(new Color(255, 255, 255, 40));
        g2.drawLine(0, y, w, y);

        String text = "Survole une région pour voir son aéroport associé";

        if (selectedRegion != null) {
            text = selectedRegion.getPromo().getCode() + " — "
                + selectedRegion.getPromo().getDescription()
                + "  •  " + selectedRegion.getAirportName()
                + " (" + selectedRegion.getAirportCode() + ")";
        } else if (hoveredRegion != null) {
            text = hoveredRegion.getPromo().getCode() + "  •  "
                + hoveredRegion.getAirportName()
                + " (" + hoveredRegion.getAirportCode() + ")";
        }

        g2.setFont(fontStatus);
        g2.setColor(TEXT_MAIN);
        g2.drawString(text, 18, y + 26);
    }

    private BufferedImage loadImage(String path) {
        if (path == null || path.isBlank()) return null;

        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }

        BufferedImage image = null;
        String normalized = path.startsWith("/") ? path : "/" + path;

        try (InputStream stream = getClass().getResourceAsStream(normalized)) {
            if (stream != null) {
                image = ImageIO.read(stream);
            }
        } catch (IOException ignored) {
        }

        if (image == null) {
            String clean = normalized.startsWith("/") ? normalized.substring(1) : normalized;
            String fileName = new File(clean).getName();

            String[] candidates = {
                clean,
                "./" + clean,
                "src/" + clean,
                "./src/" + clean,
                "logos/" + fileName,
                "./logos/" + fileName,
                "src/logos/" + fileName,
                "./src/logos/" + fileName
            };

            for (String candidate : candidates) {
                File file = new File(candidate);
                if (file.exists()) {
                    try {
                        image = ImageIO.read(file);
                        break;
                    } catch (IOException ignored) {
                    }
                }
            }
        }

        if (image != null) {
            image = removeBlackBackground(image);
        }

        imageCache.put(path, image);
        return image;
    }

    private BufferedImage removeBlackBackground(BufferedImage source) {
        BufferedImage clean = new BufferedImage(
            source.getWidth(),
            source.getHeight(),
            BufferedImage.TYPE_INT_ARGB
        );

        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int argb = source.getRGB(x, y);
                Color color = new Color(argb, true);

                if (color.getRed() < 20 && color.getGreen() < 20 && color.getBlue() < 20) {
                    clean.setRGB(x, y, 0x00000000);
                } else {
                    clean.setRGB(x, y, argb);
                }
            }
        }

        return clean;
    }

    private Color mix(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));

        return new Color(
            (int)(a.getRed() + (b.getRed() - a.getRed()) * t),
            (int)(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
            (int)(a.getBlue() + (b.getBlue() - a.getBlue()) * t)
        );
    }

    public void setHoveredRegion(Region region) {
        if (hoveredRegion != region) {
            hoveredRegion = region;
            setCursor(region == null
                ? Cursor.getDefaultCursor()
                : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );
            repaint();
        }
    }

    public void setSelectedRegion(Region region) {
        selectedRegion = region;
        repaint();
    }

    public Region getSelectedRegion() {
        return selectedRegion;
    }
}