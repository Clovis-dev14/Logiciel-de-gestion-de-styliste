package com.mycompany.logiciel.projetlogiciel.models;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Commande {
    private final IntegerProperty id;
    private final StringProperty clientNom;
    private final StringProperty description;
    private final ObjectProperty<LocalDate> dateCommande;
    private final ObjectProperty<LocalDate> dateLivraison;
    private final StringProperty statut;
    private final DoubleProperty prix;
    private final StringProperty notes;
    private final StringProperty clientId;
    private final BooleanProperty isUrgent;

    // Énumération pour les statuts
    public enum StatutCommande {
        EN_ATTENTE("En Attente"),
        EN_COURS("En Cours"),
        PRET("Prêt"),
        LIVRE("Livré"),
        ANNULE("Annulé"),
        EN_RETARD("En Retard");

        private final String displayName;

        StatutCommande(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    // Constructeur
    public Commande() {
        this.id = new SimpleIntegerProperty();
        this.clientNom = new SimpleStringProperty();
        this.description = new SimpleStringProperty();
        this.dateCommande = new SimpleObjectProperty<>();
        this.dateLivraison = new SimpleObjectProperty<>();
        this.statut = new SimpleStringProperty();
        this.prix = new SimpleDoubleProperty();
        this.notes = new SimpleStringProperty();
        this.clientId = new SimpleStringProperty();
        this.isUrgent = new SimpleBooleanProperty(false);
    }

    // Constructeur avec paramètres
    public Commande(int id, String clientNom, String description, LocalDate dateCommande, 
                   LocalDate dateLivraison, String statut, double prix) {
        this();
        setId(id);
        setClientNom(clientNom);
        setDescription(description);
        setDateCommande(dateCommande);
        setDateLivraison(dateLivraison);
        setStatut(statut);
        setPrix(prix);
    }

    // Getters et Setters pour id
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    // Getters et Setters pour clientNom
    public String getClientNom() { return clientNom.get(); }
    public void setClientNom(String clientNom) { this.clientNom.set(clientNom); }
    public StringProperty clientNomProperty() { return clientNom; }

    // Getters et Setters pour description
    public String getDescription() { return description.get(); }
    public void setDescription(String description) { this.description.set(description); }
    public StringProperty descriptionProperty() { return description; }

    // Getters et Setters pour dateCommande
    public LocalDate getDateCommande() { return dateCommande.get(); }
    public void setDateCommande(LocalDate dateCommande) { this.dateCommande.set(dateCommande); }
    public ObjectProperty<LocalDate> dateCommandeProperty() { return dateCommande; }

    // Getters et Setters pour dateLivraison
    public LocalDate getDateLivraison() { return dateLivraison.get(); }
    public void setDateLivraison(LocalDate dateLivraison) { this.dateLivraison.set(dateLivraison); }
    public ObjectProperty<LocalDate> dateLivraisonProperty() { return dateLivraison; }

    // Getters et Setters pour statut
    public String getStatut() { return statut.get(); }
    public void setStatut(String statut) { this.statut.set(statut); }
    public StringProperty statutProperty() { return statut; }

    // Getters et Setters pour prix
    public double getPrix() { return prix.get(); }
    public void setPrix(double prix) { this.prix.set(prix); }
    public DoubleProperty prixProperty() { return prix; }

    // Getters et Setters pour notes
    public String getNotes() { return notes.get(); }
    public void setNotes(String notes) { this.notes.set(notes); }
    public StringProperty notesProperty() { return notes; }

    // Getters et Setters pour clientId
    public String getClientId() { return clientId.get(); }
    public void setClientId(String clientId) { this.clientId.set(clientId); }
    public StringProperty clientIdProperty() { return clientId; }

    // Getters et Setters pour isUrgent
    public boolean getIsUrgent() { return isUrgent.get(); }
    public void setIsUrgent(boolean isUrgent) { this.isUrgent.set(isUrgent); }
    public BooleanProperty isUrgentProperty() { return isUrgent; }

    // Méthodes utilitaires
    public boolean isEnRetard() {
        if (dateLivraison.get() != null && !getStatut().equals(StatutCommande.LIVRE.getDisplayName())) {
            return LocalDate.now().isAfter(dateLivraison.get());
        }
        return false;
    }

    public long getJoursRestants() {
        if (dateLivraison.get() != null) {
            return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), dateLivraison.get());
        }
        return 0;
    }

    public String getStatutAvecIndicateur() {
        String baseStatut = getStatut();
        if (isEnRetard()) {
            return "🚨 " + baseStatut;
        } else if (getIsUrgent()) {
            return "⚡ " + baseStatut;
        }
        return baseStatut;
    }

    @Override
    public String toString() {
        return String.format("Commande{id=%d, client='%s', description='%s', statut='%s', prix=%.2f}", 
                           getId(), getClientNom(), getDescription(), getStatut(), getPrix());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Commande commande = (Commande) obj;
        return getId() == commande.getId();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(getId());
    }
}