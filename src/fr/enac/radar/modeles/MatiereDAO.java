package fr.enac.radar.modeles;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class MatiereDAO {

    public List<Matiere> chargerDepuisJSON() {
        List<Matiere> liste = new ArrayList<>();
        try {
            File file = new File("matieres.json");
            if (!file.exists()) return liste;

            Scanner scanner = new Scanner(file);
            StringBuilder sb = new StringBuilder();
            while (scanner.hasNextLine()) sb.append(scanner.nextLine());
            scanner.close();

            String data = sb.toString();
            // On sépare par chaque objet JSON { ... }
            String[] items = data.split("\\}");

            for (String item : items) {
                if (item.contains("\"nom\"")) {
                    String nom = extractString(item, "nom");
                    String statut = extractString(item, "statut");
                    
                    int ects = 0;
                    try {
                        ects = Integer.parseInt(extractValue(item, "ects"));
                    } catch (Exception e) { ects = 0; }

                    List<String> sousMatieres = extractList(item, "sous_matieres");

                    liste.add(new Matiere(nom, statut, ects, sousMatieres));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    private String extractString(String input, String key) {
        try {
            int keyIndex = input.indexOf("\"" + key + "\"");
            int valueStart = input.indexOf(":", keyIndex);
            int quoteStart = input.indexOf("\"", valueStart);
            int quoteEnd = input.indexOf("\"", quoteStart + 1);
            return input.substring(quoteStart + 1, quoteEnd);
        } catch (Exception e) { return ""; }
    }

    private String extractValue(String input, String key) {
        try {
            int keyIndex = input.indexOf("\"" + key + "\"");
            int valueStart = input.indexOf(":", keyIndex);
            int commaEnd = input.indexOf(",", valueStart);
            if (commaEnd == -1) commaEnd = input.indexOf(" ", valueStart + 1);
            return input.substring(valueStart + 1, commaEnd).trim();
        } catch (Exception e) { return "0"; }
    }

    private List<String> extractList(String input, String key) {
        try {
            int keyIndex = input.indexOf("\"" + key + "\"");
            int listStart = input.indexOf("[", keyIndex);
            int listEnd = input.indexOf("]", listStart);
            String rawList = input.substring(listStart + 1, listEnd);
            String[] elements = rawList.replace("\"", "").split(",");
            return Arrays.asList(elements);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}