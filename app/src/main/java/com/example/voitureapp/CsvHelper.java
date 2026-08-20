package com.example.voitureapp;

import java.util.List;

/**
 * Conversion des voitures vers/depuis le format CSV, utilisee pour l'export
 * et l'import de sauvegarde depuis l'ecran Parametres.
 */
public class CsvHelper {

    private static final String SEPARATEUR = ";";
    private static final String ENTETE = "nom;marque;carburant;couleur;immatriculation;prix;kilometrage;datenais;favori;prochain_controle";

    /** Genere le contenu CSV complet a partir d'une liste de voitures */
    public static String exporter(List<Voiture> voitures) {
        StringBuilder sb = new StringBuilder();
        sb.append(ENTETE).append("\n");
        for (Voiture v : voitures) {
            sb.append(champ(v.getNom())).append(SEPARATEUR)
              .append(champ(v.getMarque())).append(SEPARATEUR)
              .append(champ(v.getCarburant())).append(SEPARATEUR)
              .append(champ(v.getCouleur())).append(SEPARATEUR)
              .append(champ(v.getImmatriculation())).append(SEPARATEUR)
              .append(v.getPrix()).append(SEPARATEUR)
              .append(v.getKilometrage()).append(SEPARATEUR)
              .append(champ(v.getDatenais())).append(SEPARATEUR)
              .append(v.isFavori() ? 1 : 0).append(SEPARATEUR)
              .append(champ(v.getProchainControle()))
              .append("\n");
        }
        return sb.toString();
    }

    /** Parse un contenu CSV (genere par exporter(), ou compatible) en liste de voitures */
    public static List<Voiture> importer(String contenu) {
        List<Voiture> resultat = new java.util.ArrayList<>();
        if (contenu == null || contenu.trim().isEmpty()) return resultat;

        String[] lignes = contenu.split("\\r?\\n");
        boolean premiere = true;
        for (String ligne : lignes) {
            if (ligne.trim().isEmpty()) continue;
            if (premiere) {
                premiere = false;
                if (ligne.toLowerCase(java.util.Locale.ROOT).startsWith("nom" + SEPARATEUR)) {
                    continue; // on saute l'entete
                }
            }
            String[] champs = ligne.split(SEPARATEUR, -1);
            if (champs.length < 8) continue; // ligne invalide, on l'ignore

            Voiture v = new Voiture();
            v.setNom(devalorise(champs[0]));
            v.setMarque(devalorise(champs[1]));
            v.setCarburant(devalorise(champs[2]));
            v.setCouleur(devalorise(champs[3]));
            v.setImmatriculation(devalorise(champs[4]));
            v.setPrix(parseDouble(champs[5]));
            v.setKilometrage(parseInt(champs[6]));
            v.setDatenais(devalorise(champs[7]));
            v.setFavori(champs.length > 8 && "1".equals(champs[8].trim()));
            v.setProchainControle(champs.length > 9 ? devalorise(champs[9]) : null);

            if (v.getNom() != null && !v.getNom().isEmpty()) {
                resultat.add(v);
            }
        }
        return resultat;
    }

    private static String champ(String valeur) {
        return valeur == null ? "" : valeur.replace(";", ",").replace("\n", " ");
    }

    private static String devalorise(String champ) {
        String s = champ == null ? "" : champ.trim();
        return s.isEmpty() ? null : s;
    }

    private static double parseDouble(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private static int parseInt(String s) {
        try {
            return (int) Double.parseDouble(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }
}
