package com.mycompany.logiciel.projetlogiciel.models;

import java.time.LocalDate;

/**
 * Modèle complet pour les mesures de tailleur professionnel
 * Gère toutes les mesures corporelles nécessaires pour la confection
 */
public class Mesure {
    private int id;
    private String client;
    private String typeVetement;
    private String unite;
    private String ajustement;
    private LocalDate datePrise;
    private String notes;
    
    // Mesures du torse
    private Double tourCou;
    private Double tourPoitrine;
    private Double tourTaille;
    private Double tourHanches;
    private Double largeurEpaules;
    private Double carrure;
    private Double tourEncolure;
    
    // Mesures des bras
    private Double longueurBras;
    private Double longueurManche;
    private Double tourBiceps;
    private Double tourPoignet;
    
    // Mesures des jambes
    private Double longueurJambe;
    private Double entrejambe;
    private Double tourCuisse;
    private Double tourGenou;
    private Double tourMollet;
    private Double tourCheville;
    
    // Mesures générales
    private Double hauteurTotale;
    private Double longueurDos;
    private Double hauteurTaille;
    
    // Constructeurs
    public Mesure() {
        this.datePrise = LocalDate.now();
        this.unite = "cm";
    }
    
    public Mesure(int id, String client, String typeVetement) {
        this();
        this.id = id;
        this.client = client;
        this.typeVetement = typeVetement;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getClient() { return client; }
    public void setClient(String client) { this.client = client; }
    
    public String getTypeVetement() { return typeVetement; }
    public void setTypeVetement(String typeVetement) { this.typeVetement = typeVetement; }
    
    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }
    
    public String getAjustement() { return ajustement; }
    public void setAjustement(String ajustement) { this.ajustement = ajustement; }
    
    public LocalDate getDatePrise() { return datePrise; }
    public void setDatePrise(LocalDate datePrise) { this.datePrise = datePrise; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    // Getters/Setters pour les mesures du torse
    public Double getTourCou() { return tourCou; }
    public void setTourCou(Double tourCou) { this.tourCou = tourCou; }
    
    public Double getTourPoitrine() { return tourPoitrine; }
    public void setTourPoitrine(Double tourPoitrine) { this.tourPoitrine = tourPoitrine; }
    
    public Double getTourTaille() { return tourTaille; }
    public void setTourTaille(Double tourTaille) { this.tourTaille = tourTaille; }
    
    public Double getTourHanches() { return tourHanches; }
    public void setTourHanches(Double tourHanches) { this.tourHanches = tourHanches; }
    
    public Double getLargeurEpaules() { return largeurEpaules; }
    public void setLargeurEpaules(Double largeurEpaules) { this.largeurEpaules = largeurEpaules; }
    
    public Double getCarrure() { return carrure; }
    public void setCarrure(Double carrure) { this.carrure = carrure; }
    
    public Double getTourEncolure() { return tourEncolure; }
    public void setTourEncolure(Double tourEncolure) { this.tourEncolure = tourEncolure; }
    
    // Getters/Setters pour les mesures des bras
    public Double getLongueurBras() { return longueurBras; }
    public void setLongueurBras(Double longueurBras) { this.longueurBras = longueurBras; }
    
    public Double getLongueurManche() { return longueurManche; }
    public void setLongueurManche(Double longueurManche) { this.longueurManche = longueurManche; }
    
    public Double getTourBiceps() { return tourBiceps; }
    public void setTourBiceps(Double tourBiceps) { this.tourBiceps = tourBiceps; }
    
    public Double getTourPoignet() { return tourPoignet; }
    public void setTourPoignet(Double tourPoignet) { this.tourPoignet = tourPoignet; }
    
    // Getters/Setters pour les mesures des jambes
    public Double getLongueurJambe() { return longueurJambe; }
    public void setLongueurJambe(Double longueurJambe) { this.longueurJambe = longueurJambe; }
    
    public Double getEntrejambe() { return entrejambe; }
    public void setEntrejambe(Double entrejambe) { this.entrejambe = entrejambe; }
    
    public Double getTourCuisse() { return tourCuisse; }
    public void setTourCuisse(Double tourCuisse) { this.tourCuisse = tourCuisse; }
    
    public Double getTourGenou() { return tourGenou; }
    public void setTourGenou(Double tourGenou) { this.tourGenou = tourGenou; }
    
    public Double getTourMollet() { return tourMollet; }
    public void setTourMollet(Double tourMollet) { this.tourMollet = tourMollet; }
    
    public Double getTourCheville() { return tourCheville; }
    public void setTourCheville(Double tourCheville) { this.tourCheville = tourCheville; }
    
    // Getters/Setters pour les mesures générales
    public Double getHauteurTotale() { return hauteurTotale; }
    public void setHauteurTotale(Double hauteurTotale) { this.hauteurTotale = hauteurTotale; }
    
    public Double getLongueurDos() { return longueurDos; }
    public void setLongueurDos(Double longueurDos) { this.longueurDos = longueurDos; }
    
    public Double getHauteurTaille() { return hauteurTaille; }
    public void setHauteurTaille(Double hauteurTaille) { this.hauteurTaille = hauteurTaille; }
    
    // Méthodes utilitaires
    public boolean estObsolete() {
        return datePrise.isBefore(LocalDate.now().minusMonths(6));
    }
    
    public String getStatut() {
        if (estObsolete()) {
            return "Obsolète";
        } else if (datePrise.isAfter(LocalDate.now().minusWeeks(1))) {
            return "Récente";
        } else {
            return "Valide";
        }
    }
    
    public boolean estComplete() {
        return tourPoitrine != null && tourTaille != null && tourHanches != null;
    }
    
    public int getNombreMesuresRenseignees() {
        int count = 0;
        if (tourCou != null) count++;
        if (tourPoitrine != null) count++;
        if (tourTaille != null) count++;
        if (tourHanches != null) count++;
        if (largeurEpaules != null) count++;
        if (longueurBras != null) count++;
        if (longueurManche != null) count++;
        if (tourBiceps != null) count++;
        if (tourPoignet != null) count++;
        if (carrure != null) count++;
        if (longueurJambe != null) count++;
        if (entrejambe != null) count++;
        if (tourCuisse != null) count++;
        if (tourGenou != null) count++;
        if (tourMollet != null) count++;
        if (tourCheville != null) count++;
        if (hauteurTotale != null) count++;
        if (longueurDos != null) count++;
        if (hauteurTaille != null) count++;
        if (tourEncolure != null) count++;
        return count;
    }
    
    @Override
    public String toString() {
        return String.format("Mesure[ID=%d, Client=%s, Type=%s, Date=%s, Statut=%s]", 
                           id, client, typeVetement, datePrise, getStatut());
    }
}
    

