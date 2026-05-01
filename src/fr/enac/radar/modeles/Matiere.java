package fr.enac.radar.modeles;
import java.util.List;

public class Matiere {
    private String nom;
    private String statut;
    private int ects;
    private List<String> sousMatieres;

    public Matiere(String nom, String statut, int ects, List<String> sousMatieres) {
        this.nom = nom;
        this.statut = statut;
        this.ects = ects;
        this.sousMatieres = sousMatieres;
    }

    public String getNom() { return nom; }
    public String getStatut() { return statut; }
    public int getEcts() { return ects; }
    public List<String> getSousMatieres() { return sousMatieres; }
}