package com.example.voitureapp;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Modele representant la table VOITURE :
 * VOITURE(idvoit, nom, marque, carburant, couleur, immatriculation, prix, kilometrage,
 *         datenais, favori, prochain_controle, photo)
 */
public class Voiture {

    private int idvoit;
    private String nom;              // modele, obligatoire
    private String marque;           // obligatoire
    private String carburant;        // Essence / Diesel / Electrique / Hybride
    private String couleur;          // optionnel
    private String immatriculation;  // optionnel
    private double prix;             // optionnel, 0 si non renseigne
    private int kilometrage;         // optionnel, 0 si non renseigne
    private String datenais;         // date de mise en circulation, obligatoire, dd/MM/yyyy
    private boolean favori;
    private String prochainControle; // date du prochain controle technique, optionnel, dd/MM/yyyy
    private String photo;            // URI de la photo, peut etre null

    public Voiture() {
    }

    public Voiture(String nom, String marque, String carburant, String couleur,
                    String immatriculation, double prix, int kilometrage,
                    String datenais, boolean favori, String prochainControle, String photo) {
        this.nom = nom;
        this.marque = marque;
        this.carburant = carburant;
        this.couleur = couleur;
        this.immatriculation = immatriculation;
        this.prix = prix;
        this.kilometrage = kilometrage;
        this.datenais = datenais;
        this.favori = favori;
        this.prochainControle = prochainControle;
        this.photo = photo;
    }

    public int getIdvoit() { return idvoit; }
    public void setIdvoit(int idvoit) { this.idvoit = idvoit; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }

    public String getCouleur() { return couleur; }
    public void setCouleur(String couleur) { this.couleur = couleur; }

    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public int getKilometrage() { return kilometrage; }
    public void setKilometrage(int kilometrage) { this.kilometrage = kilometrage; }

    public String getDatenais() { return datenais; }
    public void setDatenais(String datenais) { this.datenais = datenais; }

    public boolean isFavori() { return favori; }
    public void setFavori(boolean favori) { this.favori = favori; }

    public String getProchainControle() { return prochainControle; }
    public void setProchainControle(String prochainControle) { this.prochainControle = prochainControle; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    /** Retourne le libelle "Marque Modele", pratique pour l'affichage et le partage */
    public String getTitreComplet() {
        if (marque != null && !marque.isEmpty()) {
            return marque + " " + nom;
        }
        return nom;
    }

    /** Indique si la date du prochain controle technique est deja depassee (renvoie false si non renseignee) */
    public boolean isControleDepasse() {
        if (prochainControle == null || prochainControle.trim().isEmpty()) return false;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
            sdf.setLenient(false);
            Date date = sdf.parse(prochainControle);
            return date != null && date.before(new Date());
        } catch (ParseException e) {
            return false;
        }
    }
}
