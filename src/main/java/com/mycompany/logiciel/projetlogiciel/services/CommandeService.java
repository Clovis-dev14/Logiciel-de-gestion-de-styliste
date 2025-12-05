package com.mycompany.logiciel.projetlogiciel.services;

import com.mycompany.logiciel.projetlogiciel.models.Commande;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class CommandeService {
    private ObservableList<Commande> commandes;
    private int nextId = 1;

    public CommandeService() {
        this.commandes = FXCollections.observableArrayList();
        initializeTestData();
    }

    
    // Initialisation avec des données de test
    private void initializeTestData() {
        addCommande(new Commande(nextId++, "TANOU", "Costume 3 pièces", 
                   LocalDate.now().minusDays(5), LocalDate.now().plusDays(10), 
                   Commande.StatutCommande.EN_COURS.getDisplayName(), 150000));
        
        addCommande(new Commande(nextId++, "DEMS", "Robe de soirée", 
                   LocalDate.now().minusDays(3), LocalDate.now().plusDays(7), 
                   Commande.StatutCommande.EN_ATTENTE.getDisplayName(), 80000));
        
        addCommande(new Commande(nextId++, "Pierre", "Pantalon sur mesure", 
                   LocalDate.now().minusDays(10), LocalDate.now().minusDays(2), 
                   Commande.StatutCommande.EN_RETARD.getDisplayName(), 45000));
        
        addCommande(new Commande(nextId++, "Sophia", "Veste femme", 
                   LocalDate.now().minusDays(15), LocalDate.now().minusDays(1), 
                   Commande.StatutCommande.LIVRE.getDisplayName(), 95000));
        
        addCommande(new Commande(nextId++, "Michel", "Costume mariage", 
                   LocalDate.now().minusDays(2), LocalDate.now().plusDays(14), 
                   Commande.StatutCommande.PRET.getDisplayName(), 200000));
    }

    // CRUD Operations
    public void addCommande(Commande commande) {
    if (commande != null) {
        commandes.add(commande);
        System.out.println("✅ Commande ajoutée : " + commande.toString());
    }
}


public boolean updateCommande(Commande commandeModifiee) {
    for (int i = 0; i < commandes.size(); i++) {
        if (commandes.get(i).getId() == commandeModifiee.getId()) {
            commandes.set(i, commandeModifiee);
            System.out.println("📝 Commande mise à jour : " + commandeModifiee.toString());
            return true;
        }
    }
    return false;
}
    
    
    public boolean deleteCommande(int id) {
    boolean removed = commandes.removeIf(c -> c.getId() == id);
    if (removed) {
        System.out.println("🗑️ Commande supprimée : ID " + id);
    }
    return removed;
}


    public Commande getCommandeById(int id) {
    return commandes.stream()
            .filter(c -> c.getId() == id)
            .findFirst()
            .orElse(null);
}
    
    
    public int getNextAvailableId() {
    return commandes.stream()
            .mapToInt(Commande::getId)
            .max()
            .orElse(0) + 1;
}
    
    public ObservableList<Commande> getAllCommandes() {
        return commandes;
    }

    // Méthodes de recherche et filtrage
    public ObservableList<Commande> searchCommandes(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return commandes;
        }
        
        String lowerSearchTerm = searchTerm.toLowerCase();
        List<Commande> filtered = commandes.stream()
                .filter(commande -> 
                    commande.getClientNom().toLowerCase().contains(lowerSearchTerm) ||
                    commande.getDescription().toLowerCase().contains(lowerSearchTerm) ||
                    String.valueOf(commande.getId()).contains(lowerSearchTerm))
                .collect(Collectors.toList());
        
        return FXCollections.observableArrayList(filtered);
    }

    public ObservableList<Commande> filterByStatut(String statut) {
        if (statut == null || statut.trim().isEmpty()) {
            return commandes;
        }
        
        List<Commande> filtered = commandes.stream()
                .filter(commande -> commande.getStatut().equals(statut))
                .collect(Collectors.toList());
        
        return FXCollections.observableArrayList(filtered);
    }

    public ObservableList<Commande> getCommandesByStatut(Commande.StatutCommande statut) {
        List<Commande> filtered = commandes.stream()
                .filter(commande -> commande.getStatut().equals(statut.getDisplayName()))
                .collect(Collectors.toList());
        
        return FXCollections.observableArrayList(filtered);
    }

   
    
    
    // Méthodes statistiques
    public long getTotalCommandes() {
        return commandes.size();
    }

    public long getCommandesEnCours() {
        return commandes.stream()
                .filter(c -> c.getStatut().equals(Commande.StatutCommande.EN_COURS.getDisplayName()))
                .count();
    }

    public long getCommandesTerminees() {
        return commandes.stream()
                .filter(c -> c.getStatut().equals(Commande.StatutCommande.LIVRE.getDisplayName()))
                .count();
    }

    public long getCommandesEnRetard() {
        return commandes.stream()
                .filter(Commande::isEnRetard)
                .count();
    }

    public double getChiffreAffaireMensuel() {
        LocalDate debutMois = LocalDate.now().withDayOfMonth(1);
        return commandes.stream()
                .filter(c -> c.getDateCommande() != null && 
                           !c.getDateCommande().isBefore(debutMois) &&
                           c.getStatut().equals(Commande.StatutCommande.LIVRE.getDisplayName()))
                .mapToDouble(Commande::getPrix)
                .sum();
    }

    // ========== MÉTHODES POUR COMMANDERECENTE ==========
    
    // Méthode pour convertir Commande vers CommandeRecente (pour le dashboard)
    public CommandeRecente toCommandeRecente(Commande commande) {
        return new CommandeRecente(
            commande.getId(),
            commande.getClientNom(),
            commande.getDescription(), // article = description
            BigDecimal.valueOf(commande.getPrix()),
            commande.getDateCommande(),
            commande.getStatut()
        );
    }

    // Méthode pour obtenir les commandes récentes au format CommandeRecente
    public ObservableList<CommandeRecente> getCommandesRecentesForDashboard(int limite) {
        List<CommandeRecente> recentes = commandes.stream()
                .sorted((c1, c2) -> c2.getDateCommande().compareTo(c1.getDateCommande()))
                .limit(limite)
                .map(this::toCommandeRecente)
                .collect(Collectors.toList());
        
        return FXCollections.observableArrayList(recentes);
    }

    // Toutes les commandes au format CommandeRecente
    public ObservableList<CommandeRecente> getAllCommandesRecentes() {
        List<CommandeRecente> toutesCommandes = commandes.stream()
                .map(this::toCommandeRecente)
                .collect(Collectors.toList());
        
        return FXCollections.observableArrayList(toutesCommandes);
    }

    // Recherche avec CommandeRecente
    public ObservableList<CommandeRecente> searchCommandesRecentes(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllCommandesRecentes();
        }
        
        String lowerSearchTerm = searchTerm.toLowerCase();
        List<CommandeRecente> filtered = commandes.stream()
                .filter(commande -> 
                    commande.getClientNom().toLowerCase().contains(lowerSearchTerm) ||
                    commande.getDescription().toLowerCase().contains(lowerSearchTerm) ||
                    String.valueOf(commande.getId()).contains(lowerSearchTerm))
                .map(this::toCommandeRecente)
                .collect(Collectors.toList());
        
        return FXCollections.observableArrayList(filtered);
    }

    // Filtrage par statut avec CommandeRecente
    public ObservableList<CommandeRecente> filterCommandesRecentesByStatut(String statut) {
        if (statut == null || statut.trim().isEmpty() || statut.equals("Tous les statuts")) {
            return getAllCommandesRecentes();
        }
        
        List<CommandeRecente> filtered = commandes.stream()
                .filter(commande -> commande.getStatut().equals(statut))
                .map(this::toCommandeRecente)
                .collect(Collectors.toList());
        
        return FXCollections.observableArrayList(filtered);
    }

    // ====================================================

    // Méthodes utilitaires
    private int findCommandeIndex(int id) {
        for (int i = 0; i < commandes.size(); i++) {
            if (commandes.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    public ObservableList<Commande> getCommandeEnRetard() {
        List<Commande> enRetard = commandes.stream()
                .filter(Commande::isEnRetard)
                .collect(Collectors.toList());
        
        return FXCollections.observableArrayList(enRetard);
    }

    public ObservableList<Commande> getProchaines​Livraisons() {
        LocalDate aujourdhui = LocalDate.now();
        LocalDate dansSeptJours = aujourdhui.plusDays(7);
        
        List<Commande> prochaines = commandes.stream()
                .filter(c -> c.getDateLivraison() != null &&
                           !c.getStatut().equals(Commande.StatutCommande.LIVRE.getDisplayName()) &&
                           !c.getDateLivraison().isBefore(aujourdhui) &&
                           !c.getDateLivraison().isAfter(dansSeptJours))
                .sorted((c1, c2) -> c1.getDateLivraison().compareTo(c2.getDateLivraison()))
                .collect(Collectors.toList());
        
        return FXCollections.observableArrayList(prochaines);
    }

    public void changerStatutCommande(int commandeId, Commande.StatutCommande nouveauStatut) {
        Commande commande = getCommandeById(commandeId);
        if (commande != null) {
            commande.setStatut(nouveauStatut.getDisplayName());
        }
    }

    public ObservableList<Commande> getCommandesRecentes(int limite) {
        List<Commande> recentes = commandes.stream()
                .sorted((c1, c2) -> c2.getDateCommande().compareTo(c1.getDateCommande()))
                .limit(limite)
                .collect(Collectors.toList());
        
        return FXCollections.observableArrayList(recentes);
    }

    // Validation
    public boolean isValidCommande(Commande commande) {
        return commande != null &&
               commande.getClientNom() != null && !commande.getClientNom().trim().isEmpty() &&
               commande.getDescription() != null && !commande.getDescription().trim().isEmpty() &&
               commande.getDateCommande() != null &&
               commande.getDateLivraison() != null &&
               commande.getPrix() > 0;
    }

    // Export
    public String exportToCSV() {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Client,Description,Date Commande,Date Livraison,Statut,Prix\n");
        
       for (Commande cmd : commandes) {
        csv.append(String.format("%d,\"%s\",\"%s\",%s,%s,\"%s\",%.2f,%s,\"%s\"\n",
            cmd.getId(),
            cmd.getClientNom(),
            cmd.getDescription(),
            cmd.getDateCommande(),
            cmd.getDateLivraison(),
            cmd.getStatut(),
            cmd.getPrix(),
            cmd.getIsUrgent() ? "Oui" : "Non",
            cmd.getNotes() != null ? cmd.getNotes() : ""
        ));
    }
        return csv.toString();
    }
    
    /**
 * Exporte les commandes en CSV
 */
}