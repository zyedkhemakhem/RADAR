package radar.model;

import java.awt.Color;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle de la carte de France avec les 5 régions ENAC.
 * Contient les données des régions et leurs formes géographiques approximatives.
 */
public class FranceMapModel {

    private final List<Region> regions = new ArrayList<>();

    public FranceMapModel() {
        initRegions();
    }

    private void initRegions() {
        // IESSA - Île-de-France (centre-nord, rouge/orange)
        Region iessa = new Region(
            Region.PromoName.IESSA,
            "Paris Charles de Gaulle",
            "CDG",
            new Color(0xE05A2B),
            new Color(0xFF7A4A)
        );
        regions.add(iessa);

        // GSEA - Grand Est (nord-est, vert)
        Region gsea = new Region(
            Region.PromoName.GSEA,
            "Bâle-Mulhouse",
            "BSL",
            new Color(0x4A9C59),
            new Color(0x6AC47A)
        );
        regions.add(gsea);

        // IENAC - Occitanie (sud-ouest, bleu ciel)
        Region ienac = new Region(
            Region.PromoName.IENAC,
            "Toulouse-Blagnac",
            "TLS",
            new Color(0x2E9BB5),
            new Color(0x4EC1D9)
        );
        regions.add(ienac);

        // EPL - Rhône-Alpes (centre-est, jaune/or)
        Region epl = new Region(
            Region.PromoName.EPL,
            "Lyon Saint-Exupéry",
            "LYS",
            new Color(0xD4A820),
            new Color(0xF0CC40)
        );
        regions.add(epl);

        // MCTA - Provence-Alpes-Côte d'Azur (sud-est, magenta)
        Region mcta = new Region(
            Region.PromoName.MCTA,
            "Nice Côte d'Azur",
            "NCE",
            new Color(0xC4359A),
            new Color(0xE455BA)
        );
        regions.add(mcta);
    }

    /**
     * Construit les polygones des 5 régions en partageant exactement les mêmes
     * points de frontière — garantit un assemblage parfait sans trous ni chevauchements.
     *
     * Principe : on définit d'abord tous les "nœuds" de la carte (points clés),
     * puis chaque région est construite en enchaînant ces nœuds partagés.
     *
     * Système de coordonnées : ratios [0..1] par rapport à la zone utile de la carte.
     * Axe X : 0 = bord gauche, 1 = bord droit.
     * Axe Y : 0 = bord haut,   1 = bord bas.
     *
     * Vue d'ensemble des nœuds :
     *
     *   A──────────────────B─────────────────C
     *   │                  │                  │
     *   │    IESSA          F────────G         │
     *   │  (nord+ouest)    │         │  GSEA  │
     *   D──────E           │         H────────I
     *          │     J─────K         │
     *          │    /       \        │  EPL   │
     *   IENAC  │   /         L───────M        │
     *          │  /                   \       │
     *          N──────────────O────────P──────Q
     *          │    IENAC             │ MCTA  │
     *          R──────────────────────S───────T
     */
    public void buildShapes(int width, int height) {
        // Marges de la zone de carte
        double ox = width  * 0.04;
        double oy = height * 0.04;
        double uw = width  * 0.92;
        double uh = height * 0.90;

        // ── Définition des nœuds partagés ─────────────────────────────────
        // Chaque nœud est un point [x, y] en ratios [0..1] dans la zone utile.
        // Les régions voisines utilisent EXACTEMENT les mêmes nœuds pour leurs frontières.

        // Bords extérieurs (contour France simplifié)
        int[] A  = p(0.00, 0.00, ox, oy, uw, uh); // Coin NW
        int[] B  = p(0.50, 0.00, ox, oy, uw, uh); // Nord, limite IESSA/GSEA
        int[] C  = p(1.00, 0.00, ox, oy, uw, uh); // Coin NE
        int[] I  = p(1.00, 0.42, ox, oy, uw, uh); // Est, limite GSEA/EPL
        int[] Q  = p(1.00, 0.75, ox, oy, uw, uh); // Est, limite EPL/MCTA
        int[] T  = p(1.00, 1.00, ox, oy, uw, uh); // Coin SE
        int[] S  = p(0.52, 1.00, ox, oy, uw, uh); // Sud, limite IENAC/MCTA
        int[] R  = p(0.00, 1.00, ox, oy, uw, uh); // Coin SW
        int[] D  = p(0.00, 0.42, ox, oy, uw, uh); // Ouest, limite IESSA/IENAC

        // Bord ouest découpé (côte atlantique / Pyrénées)
        int[] D1 = p(0.00, 0.30, ox, oy, uw, uh); // Côte ouest milieu
        int[] D2 = p(0.04, 0.38, ox, oy, uw, uh); // Golfe de Gascogne
        int[] D3 = p(0.00, 0.52, ox, oy, uw, uh); // Pyrénées côté Atlantique
        int[] D4 = p(0.00, 0.65, ox, oy, uw, uh); // Pied des Pyrénées

        // Bord sud (Méditerranée, Pyrénées, côte)
        int[] S1 = p(0.10, 1.00, ox, oy, uw, uh);
        int[] S2 = p(0.25, 0.96, ox, oy, uw, uh); // Pyrénées est
        int[] S3 = p(0.40, 0.92, ox, oy, uw, uh); // Narbonne zone

        // Frontière IESSA / GSEA (verticale nord, Champagne-Ardenne)
        int[] B1 = p(0.52, 0.06, ox, oy, uw, uh);
        int[] B2 = p(0.54, 0.15, ox, oy, uw, uh);

        // Frontière IESSA / GSEA / EPL (diagonale est, Bourgogne)
        int[] E1 = p(0.56, 0.28, ox, oy, uw, uh);
        int[] E2 = p(0.57, 0.38, ox, oy, uw, uh); // Limite 3 régions IESSA-GSEA-EPL
        int[] E3 = p(0.55, 0.46, ox, oy, uw, uh); // Point triple IESSA-EPL-IENAC

        // Frontière GSEA / EPL (Jura, Alpes du nord)
        int[] F1 = p(0.62, 0.42, ox, oy, uw, uh);
        int[] F2 = p(0.68, 0.50, ox, oy, uw, uh);
        int[] F3 = p(0.70, 0.58, ox, oy, uw, uh);
        int[] F4 = p(0.72, 0.65, ox, oy, uw, uh); // Limite 3 : GSEA-EPL-MCTA

        // Frontière EPL / MCTA (Alpes du sud, Rhône)
        int[] G1 = p(0.68, 0.72, ox, oy, uw, uh);
        int[] G2 = p(0.60, 0.80, ox, oy, uw, uh);
        int[] G3 = p(0.55, 0.86, ox, oy, uw, uh); // Point triple EPL-MCTA-IENAC
        int[] G4 = p(0.52, 0.90, ox, oy, uw, uh);

        // Frontière IESSA / IENAC (Loire, Massif Central)
        int[] H1 = p(0.20, 0.46, ox, oy, uw, uh);
        int[] H2 = p(0.28, 0.48, ox, oy, uw, uh);
        int[] H3 = p(0.38, 0.50, ox, oy, uw, uh);
        int[] H4 = p(0.46, 0.50, ox, oy, uw, uh); // Rejoint E3

        // Frontière IENAC / EPL (Massif Central est, Ardèche)
        int[] J1 = p(0.46, 0.58, ox, oy, uw, uh);
        int[] J2 = p(0.48, 0.66, ox, oy, uw, uh);
        int[] J3 = p(0.50, 0.76, ox, oy, uw, uh);
        // G3 = point triple EPL-MCTA-IENAC (déjà défini)

        // ── Construction des polygones ─────────────────────────────────────
        // Chaque région = liste ordonnée de nœuds partagés, formant un polygone fermé.

        // ── IESSA : nord + ouest de la France ─────────────────────────────
        // Contour : bord nord → limite GSEA → frontière EPL → frontière IENAC → côte ouest
        getRegion(Region.PromoName.IESSA).setShape(polygon(
            A, B, B1, B2, E1, E2, E3, H4, H3, H2, H1, D2, D1, A
        ));

        // ── GSEA : nord-est ────────────────────────────────────────────────
        // Contour : B (nord) → C (NE) → I (est) → F4 (limite EPL) → E2 → B2 → B1 → B
        getRegion(Region.PromoName.GSEA).setShape(polygon(
            B, C, I, F4, F3, F2, F1, E2, E1, B2, B1, B
        ));

        // ── EPL : centre-est / Rhône-Alpes ────────────────────────────────
        // Contour : E2 → F1..F4 → Q (est) → G1..G3 → J2 → J1 → E3 → E2
        getRegion(Region.PromoName.EPL).setShape(polygon(
            E2, F1, F2, F3, F4, I, Q, G1, G2, G3, J3, J2, J1, E3, E2
        ));

        // ── MCTA : sud-est / PACA ──────────────────────────────────────────
        // Contour : G3 → G2 → G1 → Q → T → S → G4 → G3
        getRegion(Region.PromoName.MCTA).setShape(polygon(
            G3, G2, G1, Q, T, S, G4, G3
        ));

        // ── IENAC : sud-ouest / Occitanie ─────────────────────────────────
        // Contour : H1 → D2 → D3 → D4 → R → S1 → S2 → S3 → S → G4 → G3 → J3 → J2 → J1 → E3 → H4 → H3 → H2 → H1
        getRegion(Region.PromoName.IENAC).setShape(polygon(
            H1, D2, D3, D4, R, S1, S2, S3, S, G4, G3, J3, J2, J1, E3, H4, H3, H2, H1
        ));
    }

    /** Crée un point pixel à partir d'un ratio dans la zone utile. */
    private int[] p(double rx, double ry, double ox, double oy, double uw, double uh) {
        return new int[]{ (int)(ox + rx * uw), (int)(oy + ry * uh) };
    }

    /** Construit un Polygon à partir d'une liste de points [x,y]. */
    private Polygon polygon(int[]... pts) {
        int[] xs = new int[pts.length];
        int[] ys = new int[pts.length];
        for (int i = 0; i < pts.length; i++) {
            xs[i] = pts[i][0];
            ys[i] = pts[i][1];
        }
        return new Polygon(xs, ys, pts.length);
    }

    public List<Region> getRegions() { return regions; }

    public Region getRegion(Region.PromoName name) {
        return regions.stream()
            .filter(r -> r.getPromo() == name)
            .findFirst()
            .orElseThrow();
    }

    public Region getRegionAt(int x, int y) {
        // On teste dans l'ordre inverse pour que les régions au premier plan aient la priorité
        for (int i = regions.size() - 1; i >= 0; i--) {
            Region r = regions.get(i);
            if (r.contains(x, y)) return r;
        }
        return null;
    }
}