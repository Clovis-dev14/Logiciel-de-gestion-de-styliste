package com.mycompany.logiciel.projetlogiciel.services;


import java.time.LocalDateTime;

/**
 * Modèle pour représenter une livraison prochaine dans le dashboard
 */
public class LivraisonProchaine {
    
    private String commandeId;
    private String clientNom;
    private String article;
    private LocalDateTime dateLivraison;
    private String statut;
    
    // Constructeur par défaut
    public LivraisonProchaine() {
    }
    
    // Constructeur complet
    public LivraisonProchaine(String commandeId, String clientNom, String article, 
                             LocalDateTime dateLivraison, String statut) {
        this.commandeId = commandeId;
        this.clientNom = clientNom;
        this.article = article;
        this.dateLivraison = dateLivraison;
        this.statut = statut;
    }
    
    // Getters
    public String getCommandeId() {
        return commandeId;
    }
    
    // Méthode pour compatibilité avec le controller
    public String getNumeroCommande() {
        return commandeId;
    }
    
    public String getClientNom() {
        return clientNom;
    }
    
    // Méthode pour compatibilité avec le controller
    public String getNomClient() {
        return clientNom;
    }
    
    public String getArticle() {
        return article;
    }
    
    // Méthode pour compatibilité avec le controller
    public String getNomProduit() {
        return article;
    }
    
    public LocalDateTime getDateLivraison() {
        return dateLivraison;
    }
    
    // Méthode pour compatibilité avec le controller
    public LocalDateTime getDateLivraisonPrevue() {
        return dateLivraison;
    }
    
    public String getStatut() {
        return statut;
    }
    
    // Setters
    public void setCommandeId(String commandeId) {
        this.commandeId = commandeId;
    }
    
    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }
    
    public void setArticle(String article) {
        this.article = article;
    }
    
    public void setDateLivraison(LocalDateTime dateLivraison) {
        this.dateLivraison = dateLivraison;
    }
    
    public void setStatut(String statut) {
        this.statut = statut;
    }
    
    @Override
    public String toString() {
        return "LivraisonProchaine{" +
                "commandeId='" + commandeId + '\'' +
                ", clientNom='" + clientNom + '\'' +
                ", article='" + article + '\'' +
                ", dateLivraison=" + dateLivraison +
                ", statut='" + statut + '\'' +
                '}';
    }
}