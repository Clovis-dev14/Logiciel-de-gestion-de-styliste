package com.mycompany.logiciel.projetlogiciel.models;

import java.time.LocalDate;
import java.time.LocalTime;

public class RendezVous {
    private int id;
    private String client;
    private LocalDate date;
    private LocalTime heure;
    private String service;
    private String statut;
    private String notes;
    
    // Constructeur par défaut
    public RendezVous() {}
    
    // Constructeur complet
    public RendezVous(int id, String client, LocalDate date, LocalTime heure, 
                      String service, String statut, String notes) {
        this.id = id;
        this.client = client;
        this.date = date;
        this.heure = heure;
        this.service = service;
        this.statut = statut;
        this.notes = notes;
    }
    
    // Getters
    public int getId() {
        return id;
    }
    
    public String getClient() {
        return client;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public LocalTime getHeure() {
        return heure;
    }
    
    public String getService() {
        return service;
    }
    
    public String getStatut() {
        return statut;
    }
    
    public String getNotes() {
        return notes;
    }
    
    // Setters
    public void setId(int id) {
        this.id = id;
    }
    
    public void setClient(String client) {
        this.client = client;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public void setHeure(LocalTime heure) {
        this.heure = heure;
    }
    
    public void setService(String service) {
        this.service = service;
    }
    
    public void setStatut(String statut) {
        this.statut = statut;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    @Override
    public String toString() {
        return "RendezVous{" +
                "id=" + id +
                ", client='" + client + '\'' +
                ", date=" + date +
                ", heure=" + heure +
                ", service='" + service + '\'' +
                ", statut='" + statut + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        RendezVous that = (RendezVous) obj;
        return id == that.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}