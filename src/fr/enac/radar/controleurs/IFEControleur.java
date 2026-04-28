package fr.enac.radar.controleurs;

import fr.enac.radar.modeles.MatiereModele;
import fr.enac.radar.vues.EcranIFEVue;

/**
 * Contrôleur MVC — fait le lien entre le Modèle et la Vue.
 * Il réagit aux actions de l'utilisateur et met à jour le Modèle.
 */
public class IFEControleur {

    private final MatiereModele modele;
    private final EcranIFEVue   vue;

    // ── Constructeur ──────────────────────────────────────────────────────────
    public IFEControleur(MatiereModele modele, EcranIFEVue vue) {
        this.modele = modele;
        this.vue    = vue;
        attacherEvenements();
    }

    // ── Branchement des événements Vue → Modèle ───────────────────────────────
    private void attacherEvenements() {
        // Le ComboBox de la Vue appelle déjà modele.changerMatiere() directement ;
        // on peut centraliser ici d'autres actions si nécessaire.

        // Exemple : écoute du changement de matière pour logguer
        modele.nomMatiereProperty().addListener((obs, ancien, nouveau) -> {
            System.out.println("[Controleur] Matière changée : " + ancien + " → " + nouveau);
        });
    }

    // ── Actions métier exposées à la Vue ──────────────────────────────────────

    /**
     * Change la matière active (appelable depuis n'importe quel composant).
     * Le Modèle recharge les données, la Vue est mise à jour via les bindings.
     */
    public void changerMatiere(int idMatiere) {
        modele.changerMatiere(idMatiere);
        vue.rafraichirEcranCourant();
    }

    // ── Accesseurs ────────────────────────────────────────────────────────────
    public MatiereModele getModele() { return modele; }
    public EcranIFEVue   getVue()    { return vue;    }
}