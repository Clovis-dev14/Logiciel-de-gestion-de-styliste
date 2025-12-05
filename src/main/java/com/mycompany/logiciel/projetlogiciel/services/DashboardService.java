package com.mycompany.logiciel.projetlogiciel.services;

import com.mycompany.logiciel.projetlogiciel.services.CommandeRecente;
import com.mycompany.logiciel.projetlogiciel.services.LivraisonProchaine;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Service pour gérer les données du tableau de bord
 * Utilise des données mock pour l'instant
 */
public class DashboardService {
    
    /**
     * Récupère la liste des commandes récentes
     * @return Liste des commandes récentes
     */
    public List<CommandeRecente> getCommandesRecentes() {
        return Arrays.asList(
            new CommandeRecente(1, "Nourdine D.", "Boubou traditionnel", 
                new BigDecimal("75000"), LocalDate.now().minusDays(1), "Confirmée"),
            new CommandeRecente(2, "Aminata K.", "Costume 3 pièces", 
                new BigDecimal("120000"), LocalDate.now().minusDays(2), "En cours"),
            new CommandeRecente(3, "Boubacar T.", "Tenue de mariage", 
                new BigDecimal("200000"), LocalDate.now().minusDays(3), "Prête"),
            new CommandeRecente(4, "Fatou S.", "Robe de soirée", 
                new BigDecimal("95000"), LocalDate.now().minusDays(4), "En cours"),
            new CommandeRecente(5, "Mamadou B.", "Costume africain", 
                new BigDecimal("85000"), LocalDate.now().minusDays(5), "Confirmée")
        );
    }
    
    /**
     * Récupère la liste des livraisons prochaines
     * @return Liste des livraisons prochaines
     */
    public List<LivraisonProchaine> getLivraisonsProchaines() {
        return Arrays.asList(
            new LivraisonProchaine("CMD001", "Nourdine", "Boubou traditionnel",
                LocalDateTime.now().plusDays(1), "Prête"),
            new LivraisonProchaine("CMD002", "Aminata K.", "Costume 3 pièces",
                LocalDateTime.now().plusDays(2), "En cours"),
            new LivraisonProchaine("CMD003", "Boubacar T.", "Tenue de mariage",
                LocalDateTime.now().plusDays(3), "En retard")
        );
    }
    
    /**
     * Calcule le nombre total de commandes récentes
     * @return Nombre de commandes récentes
     */
    public int getNombreCommandesRecentes() {
        return getCommandesRecentes().size();
    }
    
    /**
     * Calcule le nombre total de livraisons prochaines
     * @return Nombre de livraisons prochaines
     */
    public int getNombreLivraisonsProchaines() {
        return getLivraisonsProchaines().size();
    }
    
    /**
     * Calcule le montant total des commandes récentes
     * @return Montant total
     */
    public double getMontantTotalCommandesRecentes() {
        return getCommandesRecentes().stream()
                .mapToDouble(CommandeRecente::getMontant)
                .sum();
    }
    
    /**
     * Récupère les commandes récentes par statut
     * @param statut Le statut recherché
     * @return Liste des commandes filtrées
     */
    public List<CommandeRecente> getCommandesRecentesParStatut(String statut) {
        return getCommandesRecentes().stream()
                .filter(commande -> commande.getStatut().equalsIgnoreCase(statut))
                .toList();
    }
    
    /**
     * Récupère les livraisons prochaines par statut
     * @param statut Le statut recherché
     * @return Liste des livraisons filtrées
     */
    public List<LivraisonProchaine> getLivraisonsProchaines(String statut) {
        return getLivraisonsProchaines().stream()
                .filter(livraison -> livraison.getStatut().equalsIgnoreCase(statut))
                .toList();
    }
    
    /**
     * Récupère le nombre de commandes par statut
     * @param statut Le statut recherché
     * @return Nombre de commandes avec ce statut
     */
    public long getNombreCommandesParStatut(String statut) {
        return getCommandesRecentesParStatut(statut).size();
    }
}