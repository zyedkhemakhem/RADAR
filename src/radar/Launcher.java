package radar;

public class Launcher {
    
    // Ce "main" est standard, Java 25 ne le bloquera pas
    public static void main(String[] args) {
        System.out.println("Lancement via le bypass Launcher...");
        
        // On appelle le vrai main de votre interface
        MainIFE.main(args); 
    }
}
