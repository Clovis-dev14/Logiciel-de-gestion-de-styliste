package com.mycompany.logiciel.projetlogiciel.services;

import com.mycompany.logiciel.projetlogiciel.models.Mesure;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Service pour la gestion des mesures de tailleur
 * Contient les templates, validations et calculs
 */
public class MesureService {
    
    // Templates de mesures standards
    public Map<String, Double> getTemplateHomme() {
        Map<String, Double> template = new HashMap<>();
        template.put("tourCou", 40.0);
        template.put("tourPoitrine", 102.0);
        template.put("tourTaille", 88.0);
        template.put("tourHanches", 98.0);
        template.put("largeurEpaules", 45.0);
        template.put("carrure", 42.0);
        template.put("longueurBras", 60.0);
        template.put("longueurManche", 58.0);
        template.put("tourBiceps", 32.0);
        template.put("tourPoignet", 18.0);
        template.put("longueurJambe", 85.0);
        template.put("entrejambe", 78.0);
        template.put("tourCuisse", 58.0);
        template.put("tourGenou", 38.0);
        template.put("tourMollet", 36.0);
        template.put("tourCheville", 24.0);
        template.put("hauteurTotale", 175.0);
        template.put("longueurDos", 72.0);
        template.put("hauteurTaille", 108.0);
        template.put("tourEncolure", 40.0);
        return template;
    }
    
    public Map<String, Double> getTemplateFemme() {
        Map<String, Double> template = new HashMap<>();
        template.put("tourCou", 36.0);
        template.put("tourPoitrine", 92.0);
        template.put("tourTaille", 70.0);
        template.put("tourHanches", 95.0);
        template.put("largeurEpaules", 38.0);
        template.put("carrure", 36.0);
        template.put("longueurBras", 58.0);
        template.put("longueurManche", 56.0);
        template.put("tourBiceps", 28.0);
        template.put("tourPoignet", 16.0);
        template.put("longueurJambe", 82.0);
        template.put("entrejambe", 75.0);
        template.put("tourCuisse", 55.0);
        template.put("tourGenou", 36.0);
        template.put("tourMollet", 34.0);
        template.put("tourCheville", 22.0);
        template.put("hauteurTotale", 165.0);
        template.put("longueurDos", 68.0);
        template.put("hauteurTaille", 100.0);
        template.put("tourEncolure", 36.0);
        return template;
    }
    
    public Map<String, Double> getTemplateEnfant() {
        Map<String, Double> template = new HashMap<>();
        template.put("tourCou", 28.0);
        template.put("tourPoitrine", 72.0);
        template.put("tourTaille", 65.0);
        template.put("tourHanches", 75.0);
        template.put("largeurEpaules", 32.0);
        template.put("carrure", 30.0);
        template.put("longueurBras", 48.0);
        template.put("longueurManche", 46.0);
        template.put("tourBiceps", 24.0);
        template.put("tourPoignet", 14.0);
        template.put("longueurJambe", 68.0);
        template.put("entrejambe", 62.0);
        template.put("tourCuisse", 45.0);
        template.put("tourGenou", 30.0);
        template.put("tourMollet", 28.0);
        template.put("tourCheville", 18.0);
        template.put("hauteurTotale", 140.0);
        template.put("longueurDos", 55.0);
        template.put("hauteurTaille", 85.0);
        template.put("tourEncolure", 28.0);
        return template;
    }
    
    // Validation des mesures
    public List<String> validateMesure(Mesure mesure) {
        List<String> erreurs = new ArrayList<>();
        
        // Vérifications de base
        if (mesure.getClient() == null || mesure.getClient().trim().isEmpty()) {
            erreurs.add("Le client est obligatoire");
        }
        
        if (mesure.getTypeVetement() == null || mesure.getTypeVetement().trim().isEmpty()) {
            erreurs.add("Le type de vêtement est obligatoire");
        }
        
        // Vérifications des valeurs de mesures
        if (mesure.getTourPoitrine() != null && (mesure.getTourPoitrine() < 50 || mesure.getTourPoitrine() > 200)) {
            erreurs.add("Tour de poitrine doit être entre 50 et 200 cm");
        }
        
        if (mesure.getTourTaille() != null && (mesure.getTourTaille() < 40 || mesure.getTourTaille() > 180)) {
            erreurs.add("Tour de taille doit être entre 40 et 180 cm");
        }
        
        if (mesure.getTourHanches() != null && (mesure.getTourHanches() < 50 || mesure.getTourHanches() > 200)) {
            erreurs.add("Tour de hanches doit être entre 50 et 200 cm");
        }
        
        if (mesure.getHauteurTotale() != null && (mesure.getHauteurTotale() < 100 || mesure.getHauteurTotale() > 220)) {
            erreurs.add("Hauteur totale doit être entre 100 et 220 cm");
        }
        
        if (mesure.getLongueurBras() != null && (mesure.getLongueurBras() < 30 || mesure.getLongueurBras() > 90)) {
            erreurs.add("Longueur de bras doit être entre 30 et 90 cm");
        }
        
        if (mesure.getLongueurJambe() != null && (mesure.getLongueurJambe() < 40 || mesure.getLongueurJambe() > 120)) {
            erreurs.add("Longueur de jambe doit être entre 40 et 120 cm");
        }
        
        return erreurs;
    }
    
    public boolean isValid(Mesure mesure) {
        return validateMesure(mesure).isEmpty();
    }
    
    // Calculs et comparaisons
    public double calculerDifferencePoitrine(Mesure mesure1, Mesure mesure2) {
        if (mesure1.getTourPoitrine() == null || mesure2.getTourPoitrine() == null) {
            return 0.0;
        }
        return Math.abs(mesure1.getTourPoitrine() - mesure2.getTourPoitrine());
    }
    
    public String determinerTaille(Mesure mesure) {
        if (mesure.getTourPoitrine() == null) {
            return "Indéterminé";
        }
        
        double poitrine = mesure.getTourPoitrine();
        
        // Barème standard français
        if (poitrine < 86) return "XS";
        else if (poitrine < 90) return "S";
        else if (poitrine < 94) return "M";
        else if (poitrine < 98) return "L";
        else if (poitrine < 102) return "XL";
        else if (poitrine < 106) return "XXL";
        else return "XXXL";
    }
    
    // Formatage
    public String formatMesure(Double valeur, String unite) {
        if (valeur == null) {
            return "N/A";
        }
        return String.format("%.1f %s", valeur, unite != null ? unite : "cm");
    }
    
    public String formatDate(LocalDate date) {
        if (date == null) {
            return "N/A";
        }
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
    
    public String formatStatut(Mesure mesure) {
        if (mesure.estObsolete()) {
            return "⚠️ Obsolète";
        } else if (mesure.getDatePrise().isAfter(LocalDate.now().minusWeeks(1))) {
            return "✅ Récente";
        } else {
            return "📋 Valide";
        }
    }
}