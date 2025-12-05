package com.mycompany.logiciel.projetlogiciel.controllers;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.net.URL;
import java.util.ResourceBundle;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class RapportPaiementController implements Initializable {

    // Header
    @FXML private ComboBox<String> cbPeriode;
    @FXML private Button btnExporter;
    @FXML private Button btnClose;
    
    // KPIs
    @FXML private Label lblChiffreAffaires;
    @FXML private Label lblEvolutionCA;
    @FXML private Label lblNbPaiements;
    @FXML private Label lblEvolutionNb;
    @FXML private Label lblTicketMoyen;
    @FXML private Label lblEvolutionTicket;
    @FXML private Label lblEnAttente;
    @FXML private Label lblPourcentageAttente;
    
    // Graphiques (barres de progression pour méthodes)
    @FXML private ProgressBar pbEspeces;
    @FXML private Label lblPourcentEspeces;
    @FXML private ProgressBar pbCarte;
    @FXML private Label lblPourcentCarte;
    @FXML private ProgressBar pbVirement;
    @FXML private Label lblPourcentVirement;
    @FXML private ProgressBar pbMobile;
    @FXML private Label lblPourcentMobile;
    
    // Tableaux
    @FXML private TableView<TopClient> tableTopClients;
    @FXML private TableColumn<TopClient, String> colClientNom;
    @FXML private TableColumn<TopClient, String> colClientCA;
    @FXML private TableColumn<TopClient, Integer> colClientNbCmd;
    @FXML private TableColumn<TopClient, String> colClientMoyenne;
    
    @FXML private TableView<PaiementRetard> tableRetards;
    @FXML private TableColumn<PaiementRetard, String> colRetardClient;
    @FXML private TableColumn<PaiementRetard, String> colRetardCommande;
    @FXML private TableColumn<PaiementRetard, String> colRetardMontant;
    @FXML private TableColumn<PaiementRetard, String> colRetardJours;
    

    
    // Données simulées
    private ObservableList<TopClient> topClients = FXCollections.observableArrayList();
    private ObservableList<PaiementRetard> paiementsRetard = FXCollections.observableArrayList();
    private NumberFormat formatter = NumberFormat.getNumberInstance(Locale.FRANCE);

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initializeData();
        initializeTables();
        initializeEvents();
        loadRapportData();
        cbPeriode.setValue("Ce mois");
    }

    private void initializeData() {
        // Top clients simulés
        topClients.addAll(
            new TopClient("Jean", 125000, 5, 25000),
            new TopClient("Marie", 95000, 4, 23750),
            new TopClient("Pierre", 85000, 3, 28333),
            new TopClient("Sophie", 75000, 6, 12500),
            new TopClient("Ahmed", 65000, 2, 32500)
        );
        
        // Paiements en retard simulés
        paiementsRetard.addAll(
            new PaiementRetard("Fatou", "CMD006", 18000, 15),
            new PaiementRetard("Mamadou", "CMD009", 22000, 8),
            new PaiementRetard("Aisha", "CMD012", 35000, 3),
            new PaiementRetard("Omar", "CMD015", 28000, 12)
        );
    }

    private void initializeTables() {
        // Configuration table top clients
        colClientNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colClientCA.setCellValueFactory(new PropertyValueFactory<>("caFormate"));
        colClientNbCmd.setCellValueFactory(new PropertyValueFactory<>("nbCommandes"));
        colClientMoyenne.setCellValueFactory(new PropertyValueFactory<>("moyenneFormatee"));
        
        tableTopClients.setItems(topClients);
        
        // Configuration table retards
        colRetardClient.setCellValueFactory(new PropertyValueFactory<>("client"));
        colRetardCommande.setCellValueFactory(new PropertyValueFactory<>("commande"));
        colRetardMontant.setCellValueFactory(new PropertyValueFactory<>("montantFormate"));
        colRetardJours.setCellValueFactory(new PropertyValueFactory<>("joursRetardFormate"));
        
        tableRetards.setItems(paiementsRetard);
        
        // Style des lignes de retard
        tableRetards.setRowFactory(tv -> new TableRow<PaiementRetard>() {
            @Override
            protected void updateItem(PaiementRetard item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else {
                    if (item.getJoursRetard() > 10) {
                        setStyle("-fx-background-color: rgba(239, 68, 68, 0.1);");
                    } else if (item.getJoursRetard() > 5) {
                        setStyle("-fx-background-color: rgba(245, 158, 11, 0.1);");
                    }
                }
            }
        });
    }

    private void initializeEvents() {
        cbPeriode.setOnAction(e -> loadRapportData());
        btnClose.setOnAction(e -> fermerRapport());
        btnExporter.setOnAction(e -> exporterRapport());    
    }

    private void loadRapportData() {
        String periode = cbPeriode.getValue();
        
        // Simulation des données selon la période
        double chiffreAffaires = 0;
        int nbPaiements = 0;
        double enAttente = 0;
        
        switch (periode != null ? periode : "Ce mois") {
            case "Cette semaine":
                chiffreAffaires = 85000;
                nbPaiements = 12;
                enAttente = 25000;
                break;
            case "Ce mois":
                chiffreAffaires = 350000;
                nbPaiements = 45;
                enAttente = 75000;
                break;
            case "Ce trimestre":
                chiffreAffaires = 1050000;
                nbPaiements = 135;
                enAttente = 150000;
                break;
            case "Cette année":
                chiffreAffaires = 4200000;
                nbPaiements = 540;
                enAttente = 300000;
                break;
            default:
                chiffreAffaires = 350000;
                nbPaiements = 45;
                enAttente = 75000;
        }
        
        double ticketMoyen = nbPaiements > 0 ? chiffreAffaires / nbPaiements : 0;
        
        // Mise à jour des KPIs
        lblChiffreAffaires.setText(formatter.format(chiffreAffaires) + " FCFA");
        lblNbPaiements.setText(String.valueOf(nbPaiements));
        lblTicketMoyen.setText(formatter.format(ticketMoyen) + " FCFA");
        lblEnAttente.setText(formatter.format(enAttente) + " FCFA");
        
        // Calcul des évolutions (simulation)
        double evolutionCA = Math.random() * 20 - 10; // Entre -10% et +10%
        double evolutionNb = Math.random() * 15 - 7.5; // Entre -7.5% et +7.5%
        double evolutionTicket = Math.random() * 12 - 6; // Entre -6% et +6%
        double pourcentageAttente = (enAttente / chiffreAffaires) * 100;
        
        lblEvolutionCA.setText(String.format("%+.1f%%", evolutionCA));
        lblEvolutionNb.setText(String.format("%+.1f%%", evolutionNb));
        lblEvolutionTicket.setText(String.format("%+.1f%%", evolutionTicket));
        lblPourcentageAttente.setText(String.format("%.1f%%", pourcentageAttente));
        
        // Style des évolutions
        styleEvolutionLabel(lblEvolutionCA, evolutionCA);
        styleEvolutionLabel(lblEvolutionNb, evolutionNb);
        styleEvolutionLabel(lblEvolutionTicket, evolutionTicket);
        
        // Mise à jour des graphiques de méthodes
        updateMethodesGraphique();
    }
    
    private void styleEvolutionLabel(Label label, double evolution) {
        if (evolution > 0) {
            label.setStyle("-fx-text-fill: #10b981; -fx-font-weight: 600; -fx-font-size: 11px;");
        } else if (evolution < 0) {
            label.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: 600; -fx-font-size: 11px;");
        } else {
            label.setStyle("-fx-text-fill: #6b7280; -fx-font-weight: 600; -fx-font-size: 11px;");
        }
    }
    
    private void updateMethodesGraphique() {
        // Simulation des répartitions par méthode
        double totalPaiements = 100.0;
        
        double pourcentEspeces = 45.0;
        double pourcentCarte = 25.0;
        double pourcentVirement = 20.0;
        double pourcentMobile = 10.0;
        
        // Mise à jour des barres de progression
        pbEspeces.setProgress(pourcentEspeces / 100.0);
        lblPourcentEspeces.setText(String.format("%.0f%%", pourcentEspeces));
        
        pbCarte.setProgress(pourcentCarte / 100.0);
        lblPourcentCarte.setText(String.format("%.0f%%", pourcentCarte));
        
        pbVirement.setProgress(pourcentVirement / 100.0);
        lblPourcentVirement.setText(String.format("%.0f%%", pourcentVirement));
        
        pbMobile.setProgress(pourcentMobile / 100.0);
        lblPourcentMobile.setText(String.format("%.0f%%", pourcentMobile));
    }

  private void fermerRapport() {
    Stage stage = (Stage) btnClose.getScene().getWindow();
    stage.close();
}


private void exporterRapport() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Exporter le rapport de paiements");
    fileChooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv")
    );

    Stage stage = (Stage) btnExporter.getScene().getWindow();
    File file = fileChooser.showSaveDialog(stage);

    if (file != null) {
        try (FileWriter writer = new FileWriter(file)) {

            // === 1. Section KPI (utilise uniquement les labels existants) ===
            writer.write("=== Indicateurs Clés ===\n");
            writer.write("Chiffre d'affaires;" + safe(lblChiffreAffaires.getText()) + "\n");
            writer.write("Évolution CA;" + safe(lblEvolutionCA.getText()) + "\n");
            writer.write("Nb paiements;" + safe(lblNbPaiements.getText()) + "\n");
            writer.write("Évolution Nb;" + safe(lblEvolutionNb.getText()) + "\n");
            writer.write("Ticket moyen;" + safe(lblTicketMoyen.getText()) + "\n");
            writer.write("Évolution Ticket;" + safe(lblEvolutionTicket.getText()) + "\n");
            writer.write("En attente;" + safe(lblEnAttente.getText()) + "\n");
            writer.write("Pourcentage attente;" + safe(lblPourcentageAttente.getText()) + "\n");
            writer.write("\n");

            // === 2. Top Clients (depuis tableTopClients) ===
            writer.write("=== Top Clients ===\n");
            writer.write("Nom;Chiffre d'affaires;Nb Commandes;Moyenne\n");
            for (TopClient client : tableTopClients.getItems()) {
                writer.write(
                    safe(client.getNom()) + ";" +
                    safe(client.getCaFormate()) + ";" +
                    client.getNbCommandes() + ";" +
                    safe(client.getMoyenneFormatee()) + "\n"
                );
            }
            writer.write("\n");

            // === 3. Paiements en retard (depuis tableRetards) ===
            writer.write("=== Paiements en Retard ===\n");
            writer.write("Client;Commande;Montant;Jours de Retard\n");
            for (PaiementRetard retard : tableRetards.getItems()) {
                writer.write(
                    safe(retard.getClient()) + ";" +
                    safe(retard.getCommande()) + ";" +
                    safe(retard.getMontantFormate()) + ";" +
                    safe(retard.getJoursRetardFormate()) + "\n"
                );
            }

            showAlert("Succès", "Rapport exporté avec succès", Alert.AlertType.INFORMATION);

        } catch (IOException e) {
            showAlert("Erreur", "Erreur lors de l'exportation: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
}


private String safe(String s) {
    if (s == null) return "";
    return s.replace(";", ",");
}

/** Si tu n'as pas déjà showAlert(...) */
private void showAlert(String title, String message, Alert.AlertType type) {
    Alert alert = new Alert(type);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
}



  
  

    // Classes internes pour les données des tableaux
    
    public static class TopClient {
        private String nom;
        private double chiffreAffaires;
        private int nbCommandes;
        private double moyenne;

        public TopClient(String nom, double chiffreAffaires, int nbCommandes, double moyenne) {
            this.nom = nom;
            this.chiffreAffaires = chiffreAffaires;
            this.nbCommandes = nbCommandes;
            this.moyenne = moyenne;
        }

        // Getters
        public String getNom() { return nom; }
        public double getChiffreAffaires() { return chiffreAffaires; }
        public int getNbCommandes() { return nbCommandes; }
        public double getMoyenne() { return moyenne; }
        
        public String getCaFormate() {
            NumberFormat formatter = NumberFormat.getNumberInstance(Locale.FRANCE);
            return formatter.format(chiffreAffaires);
        }
        
        public String getMoyenneFormatee() {
            NumberFormat formatter = NumberFormat.getNumberInstance(Locale.FRANCE);
            return formatter.format(moyenne);
        }

        // Setters
        public void setNom(String nom) { this.nom = nom; }
        public void setChiffreAffaires(double chiffreAffaires) { this.chiffreAffaires = chiffreAffaires; }
        public void setNbCommandes(int nbCommandes) { this.nbCommandes = nbCommandes; }
        public void setMoyenne(double moyenne) { this.moyenne = moyenne; }
    }

    public static class PaiementRetard {
        private String client;
        private String commande;
        private double montant;
        private int joursRetard;

        public PaiementRetard(String client, String commande, double montant, int joursRetard) {
            this.client = client;
            this.commande = commande;
            this.montant = montant;
            this.joursRetard = joursRetard;
        }

        // Getters
        public String getClient() { return client; }
        public String getCommande() { return commande; }
        public double getMontant() { return montant; }
        public int getJoursRetard() { return joursRetard; }
        
        public String getMontantFormate() {
            NumberFormat formatter = NumberFormat.getNumberInstance(Locale.FRANCE);
            return formatter.format(montant);
        }
        
        public String getJoursRetardFormate() {
            return joursRetard + " j";
        }

        // Setters
        public void setClient(String client) { this.client = client; }
        public void setCommande(String commande) { this.commande = commande; }
        public void setMontant(double montant) { this.montant = montant; }
        public void setJoursRetard(int joursRetard) { this.joursRetard = joursRetard; }
    }
}