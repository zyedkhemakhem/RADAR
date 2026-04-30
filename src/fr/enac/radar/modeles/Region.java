package fr.enac.radar.modeles;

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
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.Timer;
/**
 * Modèle représentant une région de France avec sa promotion ENAC associée.
 */
public class Region {

    public enum PromoName {
        GSEA("PROMO GSEA","Gestionnaire de la Sécurité Aérienne"),
        MCTA("PROMO MCTA","Manager du Contrôle du Trafic Aérien"),
        IENAC("PROMO IENAC","Ingénieur ENAC"),
        IESSA("PROMO IESSA", "Ingénieur Électronicien des Systèmes de la Sécurité Aérienne"),
        EPL("PROMO EPL", "Élève Pilote de Ligne");

        private final String label;
        private final String region;

        PromoName(String label, String region) {
            this.label = label;
            this.region = region;
        }

        public String getLabel() { return label; }
        public String getRegion() { return region; }
    }
    
    

    private final PromoName promo;
    private final String airportName;
    private final String airportCode;
    private final Color baseColor;
    private final Color hoverColor;
    private Polygon shape;

    public Region(PromoName promo, String airportName, String airportCode,
                  Color baseColor, Color hoverColor) {
        this.promo = promo;
        this.airportName = airportName;
        this.airportCode = airportCode;
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
    }

    public PromoName getPromo() { return promo; }
    public String getAirportName() { return airportName; }
    public String getAirportCode() { return airportCode; }
    public Color getBaseColor() { return baseColor; }
    public Color getHoverColor() { return hoverColor; }
    public Polygon getShape() { return shape; }
    public void setShape(Polygon shape) { this.shape = shape; }

    public boolean contains(int x, int y) {
        return shape != null && shape.contains(x, y);
    }

    @Override
    public String toString() {
        return promo.getLabel() + " (" + promo.getRegion() + ") → " + airportName;
    }
}
