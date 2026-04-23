# RADAR — Carte des Promotions ENAC
## Interface : Carte interactive de France

---

### Structure MVC

```
src/
└── radar/
    ├── model/
    │   ├── Region.java            ← Données d'une région (promo, aéroport, couleur, polygone)
    │   └── FranceMapModel.java    ← Modèle global : 5 régions, formes géographiques
    ├── view/
    │   ├── FranceMapPanel.java    ← Vue principale : carte dessinée en Java2D
    │   ├── AirportDetailDialog.java ← Dialog FIDS (tableau départs style aéroport)
    │   └── MainWindow.java        ← Fenêtre principale + main()
    └── controller/
        └── FranceMapController.java ← Gestion souris, hover, clic, notification
```

---

### Fonctionnalités

- **5 régions cliquables** : GSEA (Grand Est), MCTA (PACA), IENAC (Occitanie), IESSA (Île-de-France), EPL (Rhône-Alpes)
- **Hover** : nom de la promotion brille avec effet glow animé + affiche le nom de l'aéroport
- **Clic** : ouvre un dialog style FIDS (tableau d'affichage aéroport) avec les vols fictifs
- **Style** : mi-dessin (hachures, polygones) mi-radar (grille, cercles concentriques)
- **Barre de statut** en bas : affiche l'aéroport cible de la région survolée/sélectionnée

### Aéroports associés

| Promotion  | Région                    | Aéroport              | IATA |
|------------|---------------------------|-----------------------|------|
| PROMO IESSA | Île-de-France            | Paris Charles de Gaulle | CDG |
| PROMO GSEA  | Grand Est                | Bâle-Mulhouse         | BSL  |
| PROMO IENAC | Occitanie                | Toulouse-Blagnac      | TLS  |
| PROMO EPL   | Rhône-Alpes              | Lyon Saint-Exupéry    | LYS  |
| PROMO MCTA  | Provence-Alpes-Côte d'Azur | Nice Côte d'Azur   | NCE  |

---

### Compilation et lancement

```bash
# Depuis la racine du projet
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out radar.view.MainWindow
```

Ou avec un IDE (IntelliJ, Eclipse) :
1. Ouvrir le projet, marquer `src/` comme Sources Root
2. Run → `radar.view.MainWindow`

**Prérequis** : Java 17+

---

### Intégration dans le projet RADAR global

Ce module correspond à la **vue globale [A1]** du cahier des charges.
Lors d'un clic sur une région, vous pouvez connecter l'événement à votre vue aéroport [A2]
en remplaçant le `AirportDetailDialog` par votre propre panneau d'aéroport.

Dans `MainWindow.java`, la ligne :
```java
controller.addRegionClickListener(region -> {
    AirportDetailDialog dialog = new AirportDetailDialog(this, region);
    dialog.setVisible(true);
});
```
peut être remplacée par l'appel à votre contrôleur de navigation [A3].
