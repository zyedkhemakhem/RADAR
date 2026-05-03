package fr.enac.radar.modeles;

import java.awt.Color;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.List;

public class FranceMapModel {

    private final List<Region> regions = new ArrayList<>();

    public FranceMapModel() {
        initRegions();
    }

    private void initRegions() {
    regions.add(new Region(
        Region.PromoName.IESSA,
        "Paris-Charles de Gaulle",
        "CDG",
        0.52, 0.33,
        new Color(0x183A72),   // bleu marine
        new Color(0x2E6FD1)    // bleu clair hover
    ));

    regions.add(new Region(
        Region.PromoName.GSEA,
        "Strasbourg-Entzheim",
        "SXB",
        0.76, 0.32,
        new Color(0x2457C5),   // bleu royal
        new Color(0x5E8FFF)
    ));

    regions.add(new Region(
        Region.PromoName.IENAC,
        "Toulouse-Blagnac",
        "TLS",
        0.36, 0.74,
        new Color(0x0D6E9E),   // bleu cyan foncé
        new Color(0x38BDF8)
    ));

    regions.add(new Region(
        Region.PromoName.EPL,
        "Lyon-Saint Exupéry",
        "LYS",
        0.65, 0.57,
        new Color(0x3B4CCA),   // bleu-violet
        new Color(0x8596FF)
    ));

    regions.add(new Region(
        Region.PromoName.MCTA,
        "Nice Côte d'Azur",
        "NCE",
        0.76, 0.79,
        new Color(0x0B5C86),   // bleu pétrole
        new Color(0x34AADC)
    ));
}

    public void buildShapes(int width, int height) {
        double ox = width * 0.08;
        double oy = height * 0.17;
        double uw = width * 0.84;
        double uh = height * 0.68;

        int[] A  = p(0.00, 0.00, ox, oy, uw, uh);
        int[] B  = p(0.50, 0.00, ox, oy, uw, uh);
        int[] C  = p(1.00, 0.00, ox, oy, uw, uh);
        int[] I  = p(1.00, 0.42, ox, oy, uw, uh);
        int[] Q  = p(1.00, 0.75, ox, oy, uw, uh);
        int[] T  = p(1.00, 1.00, ox, oy, uw, uh);
        int[] S  = p(0.52, 1.00, ox, oy, uw, uh);
        int[] R  = p(0.00, 1.00, ox, oy, uw, uh);
        int[] D1 = p(0.00, 0.30, ox, oy, uw, uh);
        int[] D2 = p(0.04, 0.38, ox, oy, uw, uh);
        int[] D3 = p(0.00, 0.52, ox, oy, uw, uh);
        int[] D4 = p(0.00, 0.65, ox, oy, uw, uh);
        int[] S1 = p(0.10, 1.00, ox, oy, uw, uh);
        int[] S2 = p(0.25, 0.96, ox, oy, uw, uh);
        int[] S3 = p(0.40, 0.92, ox, oy, uw, uh);
        int[] B1 = p(0.52, 0.06, ox, oy, uw, uh);
        int[] B2 = p(0.54, 0.15, ox, oy, uw, uh);
        int[] E1 = p(0.56, 0.28, ox, oy, uw, uh);
        int[] E2 = p(0.57, 0.38, ox, oy, uw, uh);
        int[] E3 = p(0.55, 0.46, ox, oy, uw, uh);
        int[] F1 = p(0.62, 0.42, ox, oy, uw, uh);
        int[] F2 = p(0.68, 0.50, ox, oy, uw, uh);
        int[] F3 = p(0.70, 0.58, ox, oy, uw, uh);
        int[] F4 = p(0.72, 0.65, ox, oy, uw, uh);
        int[] G1 = p(0.68, 0.72, ox, oy, uw, uh);
        int[] G2 = p(0.60, 0.80, ox, oy, uw, uh);
        int[] G3 = p(0.55, 0.86, ox, oy, uw, uh);
        int[] G4 = p(0.52, 0.90, ox, oy, uw, uh);
        int[] H1 = p(0.20, 0.46, ox, oy, uw, uh);
        int[] H2 = p(0.28, 0.48, ox, oy, uw, uh);
        int[] H3 = p(0.38, 0.50, ox, oy, uw, uh);
        int[] H4 = p(0.46, 0.50, ox, oy, uw, uh);
        int[] J1 = p(0.46, 0.58, ox, oy, uw, uh);
        int[] J2 = p(0.48, 0.66, ox, oy, uw, uh);
        int[] J3 = p(0.50, 0.76, ox, oy, uw, uh);

        getRegion(Region.PromoName.IESSA).setShape(polygon(
            A, B, B1, B2, E1, E2, E3, H4, H3, H2, H1, D2, D1, A
        ));

        getRegion(Region.PromoName.GSEA).setShape(polygon(
            B, C, I, F4, F3, F2, F1, E2, E1, B2, B1, B
        ));

        getRegion(Region.PromoName.EPL).setShape(polygon(
            E2, F1, F2, F3, F4, I, Q, G1, G2, G3, J3, J2, J1, E3, E2
        ));

        getRegion(Region.PromoName.MCTA).setShape(polygon(
            G3, G2, G1, Q, T, S, G4, G3
        ));

        getRegion(Region.PromoName.IENAC).setShape(polygon(
            H1, D2, D3, D4, R, S1, S2, S3, S, G4, G3, J3, J2, J1, E3, H4, H3, H2, H1
        ));
    }

    private int[] p(double rx, double ry, double ox, double oy, double uw, double uh) {
        return new int[]{(int)(ox + rx * uw), (int)(oy + ry * uh)};
    }

    private Polygon polygon(int[]... pts) {
        int[] xs = new int[pts.length];
        int[] ys = new int[pts.length];
        for (int i = 0; i < pts.length; i++) {
            xs[i] = pts[i][0];
            ys[i] = pts[i][1];
        }
        return new Polygon(xs, ys, pts.length);
    }

    public List<Region> getRegions() {
        return regions;
    }

    public Region getRegion(Region.PromoName name) {
        return regions.stream()
            .filter(region -> region.getPromo() == name)
            .findFirst()
            .orElseThrow();
    }

    public Region getRegionAt(int x, int y) {
        for (int i = regions.size() - 1; i >= 0; i--) {
            Region region = regions.get(i);
            if (region.contains(x, y)) {
                return region;
            }
        }
        return null;
    }
}