package com.mycompany.logiciel.projetlogiciel.models;

public class Client {
    private String nom;
    private String telephone;
    private String adresse;
    private String statut;
    private String derniereVisite;

    public Client(String nom, String telephone, String adresse, String statut, String derniereVisite) {
        this.nom = nom;
        this.telephone = telephone;
        this.adresse = adresse;
        this.statut = statut;
        this.derniereVisite = derniereVisite;
    }

    public String getNom() {
        return nom;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getStatut() {
        return statut;
    }

    public String getDerniereVisite() {
        return derniereVisite;
    }
}
