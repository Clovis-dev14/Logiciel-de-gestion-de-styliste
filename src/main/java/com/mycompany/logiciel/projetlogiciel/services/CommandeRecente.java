package com.mycompany.logiciel.projetlogiciel.services;

import java.time.LocalDate;
import java.math.BigDecimal;

/**
 * Modèle simplifié pour afficher les commandes récentes dans le dashboard
 * Contient uniquement les informations essentielles pour l'affichage
 */
public class CommandeRecente {
    
    private int id;
    private String clientNom;
    private String article;
    private BigDecimal prix;
    private LocalDate dateCommande;
    private String statut;
    
    // Constructeur par défaut
    public CommandeRecente() {
    }
    
    // Constructeur complet
    public CommandeRecente(int id, String clientNom, String article, 
                          BigDecimal prix, LocalDate dateCommande, String statut) {
        this.id = id;
        this.clientNom = clientNom;
        this.article = article;
        this.prix = prix;
        this.dateCommande = dateCommande;
        this.statut = statut;
    }
    
    // Getters
    public int getId() {
        return id;
    }
    
    public String getClientNom() {
        return clientNom;
    }
    
    public String getArticle() {
        return article;
    }
    
    public BigDecimal getPrix() {
        return prix;
    }
    
    // Méthode getMontant() pour compatibilité avec DashboardService
    public double getMontant() {
        return prix != null ? prix.doubleValue() : 0.0;
    }
    
    public LocalDate getDateCommande() {
        return dateCommande;
    }
    
    public String getStatut() {
        return statut;
    }
    
    // Setters
    public void setId(int id) {
        this.id = id;
    }
    
    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }
    
    public void setArticle(String article) {
        this.article = article;
    }
    
    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }
    
    public void setDateCommande(LocalDate dateCommande) {
        this.dateCommande = dateCommande;
    }
    
    public void setStatut(String statut) {
        this.statut = statut;
    }
    
    @Override
    public String toString() {
        return "CommandeRecente{" +
                "id=" + id +
                ", clientNom='" + clientNom + '\'' +
                ", article='" + article + '\'' +
                ", prix=" + prix +
                ", dateCommande=" + dateCommande +
                ", statut='" + statut + '\'' +
                '}';
    }
}