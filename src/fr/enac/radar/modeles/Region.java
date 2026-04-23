package radar.model;

import java.awt.Color;
import java.awt.Polygon;

/**
 * Modèle représentant une région de France avec sa promotion ENAC associée.
 */
public class Region {

    public enum PromoName {
        GSEA("PROMO GSEA", "Grand Est"),
        MCTA("PROMO MCTA", "Provence-Alpes-Côte d'Azur"),
        IENAC("PROMO IENAC", "Occitanie"),
        IESSA("PROMO IESSA", "Île-de-France"),
        EPL("PROMO EPL", "Rhône-Alpes");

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
