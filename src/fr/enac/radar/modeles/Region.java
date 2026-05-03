package fr.enac.radar.modeles;

import java.awt.Color;
import java.awt.Polygon;

public class Region {

    public enum PromoName {
        GSEA("GSEA", "Gestionnaire de la Sécurité Aérienne", "/logos/gsea.png"),
        MCTA("MCTA", "Manager du Contrôle du Trafic Aérien", "/logos/mcta.png"),
        IENAC("IENAC", "Ingénieur ENAC", "/logos/ienac.png"),
        IESSA("IESSA", "Ingénieur Électronicien des Systèmes de la Sécurité Aérienne", "/logos/iessa.png"),
        EPL("EPL", "Élève Pilote de Ligne", "/logos/epl.png");

        private final String code;
        private final String description;
        private final String logoPath;

        PromoName(String code, String description, String logoPath) {
            this.code = code;
            this.description = description;
            this.logoPath = logoPath;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public String getLogoPath() {
            return logoPath;
        }
    }

    private final PromoName promo;
    private final String airportName;
    private final String airportCode;
    private final double pinX;
    private final double pinY;
    private final Color baseColor;
    private final Color hoverColor;
    private Polygon shape;

    public Region(PromoName promo, String airportName, String airportCode,
                  double pinX, double pinY,
                  Color baseColor, Color hoverColor) {
        this.promo = promo;
        this.airportName = airportName;
        this.airportCode = airportCode;
        this.pinX = pinX;
        this.pinY = pinY;
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
    }

    public PromoName getPromo() {
        return promo;
    }

    public String getAirportName() {
        return airportName;
    }

    public String getAirportCode() {
        return airportCode;
    }

    public double getPinX() {
        return pinX;
    }

    public double getPinY() {
        return pinY;
    }

    public Color getBaseColor() {
        return baseColor;
    }

    public Color getHoverColor() {
        return hoverColor;
    }

    public Polygon getShape() {
        return shape;
    }

    public void setShape(Polygon shape) {
        this.shape = shape;
    }

    public boolean contains(int x, int y) {
        return shape != null && shape.contains(x, y);
    }

    @Override
    public String toString() {
        return promo.getCode() + " - " + airportName + " (" + airportCode + ")";
    }
}
