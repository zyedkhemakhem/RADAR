
package fr.enac.radar.modeles;


public class ModuleModele {
        private int numero;
    private String nom;
    private int posX;
    private int posY;
    
    public ModuleModele(int numero, String nom, int posX, int posY) {
        this.numero = numero;
        this.nom = nom;
        this.posX = posX;
        this.posY = posY;
    }
    
    public int getNumero() { return numero; }
    public String getNom() { return nom; }
    public int getPosX() { return posX; }
    public int getPosY() { return posY; }
}

