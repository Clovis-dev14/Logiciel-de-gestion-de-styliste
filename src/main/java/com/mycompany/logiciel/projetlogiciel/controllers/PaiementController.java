package com.mycompany.logiciel.projetlogiciel.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.stage.Modality;


public class PaiementController implements Initializable {

    // Navigation buttons
    @FXML private Button btnDashboard;
    @FXML private Button btnClients;
    @FXML private Button btnMesures;
    @FXML private Button btnCommandes;
    @FXML private Button btnPaiements;
    @FXML private Button btnStats;
    @FXML private Button btnRdv;
    
    // Top bar elements
    @FXML private Label lblCurrentDate;
    @FXML private Button btnLogout;
    
    // Toolbar elements
    @FXML private Button btnNouveauPaiement;
    @FXML private Button btnRapport;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbMethodeFilter;
    @FXML private ComboBox<String> cbStatutFilter;
    
    // Statistics labels
    @FXML private Label lblTotalEncaisse;
    @FXML private Label lblPaiementsJour;
    @FXML private Label lblEnAttente;
    @FXML private Label lblEnRetard;
    
    // Table and export
    @FXML private TableView<Paiement> tablePaiements;
    @FXML private TableColumn<Paiement, Integer> colId;
    @FXML private TableColumn<Paiement, String> colCommande;
    @FXML private TableColumn<Paiement, String> colClient;
    @FXML private TableColumn<Paiement, String> colMontant;
    @FXML private TableColumn<Paiement, String> colMethode;
    @FXML private TableColumn<Paiement, String> colDate;
    @FXML private TableColumn<Paiement, String> colStatut;
    @FXML private TableColumn<Paiement, String> colReference;
    @FXML private TableColumn<Paiement, Void> colActions;
    @FXML private Button btnExport;
    
    // Liste des paiements (simulation sans BD)
    private ObservableList<Paiement> paiements = FXCollections.observableArrayList();
    private ObservableList<Paiement> paiementsFiltres = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initializeDate();
        initializeComboBoxes();
        initializeTable();
        initializeButtons();
        loadSampleData();
        updateStatistics();
        setupSearch();
    }

    private void initializeDate() {
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        lblCurrentDate.setText(today.format(formatter));
    }

    private void initializeComboBoxes() {
        // Méthodes de paiement
        cbMethodeFilter.getItems().addAll(
            "Toutes les méthodes",
            "Espèces",
            "Carte bancaire",
            "Virement",
            "Mobile Money",
            "Chèque"
        );
        cbMethodeFilter.setValue("Toutes les méthodes");
        
        // Statuts de paiement
        cbStatutFilter.getItems().addAll(
            "Tous les statuts",
            "Payé",
            "En attente",
            "Partiellement payé",
            "Annulé",
            "Remboursé"
        );
        cbStatutFilter.setValue("Tous les statuts");
        
        // Écouteurs pour les filtres
        cbMethodeFilter.setOnAction(e -> filterPaiements());
        cbStatutFilter.setOnAction(e -> filterPaiements());
    }

    private void initializeTable() {
        // Configuration des colonnes
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCommande.setCellValueFactory(new PropertyValueFactory<>("numeroCommande"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montantFormate"));
        colMethode.setCellValueFactory(new PropertyValueFactory<>("methode"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateFormatee"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colReference.setCellValueFactory(new PropertyValueFactory<>("reference"));

        // Colonne des actions
        colActions.setCellFactory(param -> new TableCell<Paiement, Void>() {
            private final Button btnVoir = new Button("👁️");
            private final Button btnModifier = new Button("✏️");
            private final Button btnSupprimer = new Button("🗑️");
            private final HBox actionBox = new HBox(5);

            {
                // Style des boutons
                btnVoir.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 8;");
                btnModifier.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 8;");
                btnSupprimer.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 8;");
                
                actionBox.setAlignment(Pos.CENTER);
                actionBox.getChildren().addAll(btnVoir, btnModifier, btnSupprimer);

                // Actions des boutons
                btnVoir.setOnAction(e -> {
                    Paiement paiement = getTableView().getItems().get(getIndex());
                    voirDetailsPaiement(paiement);
                });

                btnModifier.setOnAction(e -> {
                    Paiement paiement = getTableView().getItems().get(getIndex());
                    modifierPaiement(paiement);
                });

                btnSupprimer.setOnAction(e -> {
                    Paiement paiement = getTableView().getItems().get(getIndex());
                    supprimerPaiement(paiement);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(actionBox);
                }
            }
        });

        // Style des colonnes de statut
        colStatut.setCellFactory(column -> new TableCell<Paiement, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "Payé":
                            setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-alignment: center; -fx-background-radius: 12; -fx-font-weight: bold;");
                            break;
                        case "En attente":
                            setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-alignment: center; -fx-background-radius: 12; -fx-font-weight: bold;");
                            break;
                        case "Partiellement payé":
                            setStyle("-fx-background-color: #dbeafe; -fx-text-fill: #1e40af; -fx-alignment: center; -fx-background-radius: 12; -fx-font-weight: bold;");
                            break;
                        case "Annulé":
                        case "Remboursé":
                            setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-alignment: center; -fx-background-radius: 12; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("-fx-alignment: center;");
                    }
                }
            }
        });

        tablePaiements.setItems(paiementsFiltres);
    }

    private void initializeButtons() {
        // Boutons de navigation - CORRIGÉ
        btnDashboard.setOnAction(e -> navigateToPage("/fxml/dashboard.fxml", "Dashboard", btnDashboard));
        btnClients.setOnAction(e -> navigateToPage("/fxml/client.fxml", "Clients", btnClients));
        btnMesures.setOnAction(e -> navigateToPage("/fxml/mesure.fxml", "Mesures", btnMesures));
        btnCommandes.setOnAction(e -> navigateToPage("/fxml/commande.fxml", "Commandes", btnCommandes));
        btnStats.setOnAction(e -> navigateToPage("/fxml/statistique.fxml", "Statistiques", btnStats));
        btnRdv.setOnAction(e -> navigateToPage("/fxml/rendezvous.fxml", "Rdv", btnRdv));
        btnNouveauPaiement.setOnAction(e -> ouvrirNouveauPaiement());
        btnRapport.setOnAction(e -> ouvrirRapportPaiements());
        btnExport.setOnAction(e -> exporterPaiements());
        btnLogout.setOnAction(e -> logout());
    }

    // MÉTHODE GÉNÉRIQUE POUR LA NAVIGATION - AJOUTÉE
    private void navigateToPage(String fxmlPath, String title, Button sourceButton) {
        try {
            Parent newView = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) sourceButton.getScene().getWindow();
            
            // Sauvegarder l'état actuel de la fenêtre
            boolean wasMaximized = stage.isMaximized();
            double width = stage.getWidth();
            double height = stage.getHeight();
            double x = stage.getX();
            double y = stage.getY();
            
            // Changer la scène
            Scene newScene = new Scene(newView);
            stage.setScene(newScene);
            stage.setTitle(title);
            
            // Restaurer l'état de la fenêtre
            if (wasMaximized) {
                stage.setMaximized(true);
            } else {
                stage.setWidth(width);
                stage.setHeight(height);
                stage.setX(x);
                stage.setY(y);
            }
            
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de " + fxmlPath + " : " + e.getMessage());
            showAlert("Erreur", "Impossible de charger la page : " + fxmlPath + "\nErreur : " + e.getMessage());
        }
    }

    private void setupSearch() {
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filterPaiements();
        });
    }

    private void loadSampleData() {
        // Données d'exemple (simulation sans BD)
        paiements.addAll(
            new Paiement(1, "CMD001", "Jean", 25000, "Espèces", "2024-01-15", "Payé", "REF001"),
            new Paiement(2, "CMD002", "Marie", 15000, "Carte bancaire", "2024-01-14", "Payé", "REF002"),
            new Paiement(3, "CMD003", "Pierre", 30000, "Virement", "2024-01-13", "En attente", "REF003"),
            new Paiement(4, "CMD004", "Sophie", 20000, "Mobile Money", "2024-01-12", "Partiellement payé", "REF004"),
            new Paiement(5, "CMD005", "Ahmed", 35000, "Espèces", "2024-01-11", "Payé", "REF005"),
            new Paiement(6, "CMD006", "Fatou", 18000, "Chèque", "2024-01-10", "En attente", "REF006"),
            new Paiement(7, "CMD007", "Mamadou", 22000, "Carte bancaire", "2024-01-09", "Annulé", "REF007"),
            new Paiement(8, "CMD008", "Aisha", 28000, "Mobile Money", "2024-01-08", "Payé", "REF008")
        );
        
        paiementsFiltres.setAll(paiements);
    }

    private void filterPaiements() {
        String searchText = txtSearch.getText().toLowerCase();
        String methodeFilter = cbMethodeFilter.getValue();
        String statutFilter = cbStatutFilter.getValue();

        paiementsFiltres.clear();
        
        for (Paiement paiement : paiements) {
            boolean matchSearch = searchText.isEmpty() || 
                paiement.getNomClient().toLowerCase().contains(searchText) ||
                paiement.getNumeroCommande().toLowerCase().contains(searchText) ||
                paiement.getReference().toLowerCase().contains(searchText);
                
            boolean matchMethode = "Toutes les méthodes".equals(methodeFilter) || 
                paiement.getMethode().equals(methodeFilter);
                
            boolean matchStatut = "Tous les statuts".equals(statutFilter) || 
                paiement.getStatut().equals(statutFilter);

            if (matchSearch && matchMethode && matchStatut) {
                paiementsFiltres.add(paiement);
            }
        }
        
        updateStatistics();
    }

    private void updateStatistics() {
        double totalEncaisse = 0;
        int paiementsJour = 0;
        double enAttente = 0;
        int enRetard = 0;
        
        LocalDate today = LocalDate.now();
        
        for (Paiement paiement : paiements) {
            if (paiement.getStatut().equals("Payé")) {
                totalEncaisse += paiement.getMontant();
            }
            
            if (paiement.getDate().equals(today.toString())) {
                paiementsJour++;
            }
            
            if (paiement.getStatut().equals("En attente")) {
                enAttente += paiement.getMontant();
                // Simulation des retards (plus de 7 jours)
                if (paiement.getDate().compareTo(today.minusDays(7).toString()) < 0) {
                    enRetard++;
                }
            }
        }
        
        lblTotalEncaisse.setText(String.format("%.0f FCFA", totalEncaisse));
        lblPaiementsJour.setText(String.valueOf(paiementsJour));
        lblEnAttente.setText(String.format("%.0f FCFA", enAttente));
        lblEnRetard.setText(String.valueOf(enRetard));
    }

    // MÉTHODE showAlert CORRIGÉE
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void ouvrirRapportPaiements() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/RapportPaiement.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Rapport des Paiements - Tailleur Pro");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setMaximized(false);
            stage.setResizable(true);
            stage.centerOnScreen();
            stage.showAndWait();
            
        } catch (IOException e) {
            System.err.println("Erreur lors de l'ouverture de RapportPaiement.fxml : " + e.getMessage());
            showAlert("Erreur", "Impossible d'ouvrir le rapport des paiements.\nVérifiez que le fichier /fxml/RapportPaiement.fxml existe.");
        }
    }

    private void ouvrirNouveauPaiement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/NouveauPaiement.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Nouveau Paiement - Tailleur Pro");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setMaximized(false);
            stage.setResizable(true);
            stage.centerOnScreen();
            stage.showAndWait();
            
        } catch (IOException e) {
            System.err.println("Erreur lors de l'ouverture de NouveauPaiement.fxml : " + e.getMessage());
            showAlert("Erreur", "Impossible d'ouvrir le formulaire de nouveau paiement.\nVérifiez que le fichier /fxml/NouveauPaiement.fxml existe.");
        }
    }

    @FXML
    private void exporterPaiements() {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Exporter les paiements (CSV)");
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv")
            );

            File file = fileChooser.showSaveDialog(btnExport.getScene().getWindow());
            if (file != null) {
                try (FileWriter writer = new FileWriter(file)) {

                    // ===== 🎨 En-têtes =====
                    writer.write("ID;COMMANDE;CLIENT;MONTANT;METHODE;DATE;STATUT;REFERENCE\n");

                    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                    // ===== 🎨 Données =====
                    for (Paiement paiement : paiementsFiltres) {
                        String date = paiement.getDate() != null ? paiement.getDateFormatee() : "";

                        writer.write(String.format(
                            "%d;%s;%s;%.2f;%s;%s;%s;%s\n",
                            paiement.getId(),
                            paiement.getNumeroCommande(),
                            paiement.getNomClient(),
                            paiement.getMontant(),
                            paiement.getMethode(),
                            date,
                            paiement.getStatut(),
                            paiement.getReference()
                        ));
                    }
                }

                // Message succès
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Succès");
                alert.setHeaderText(null);
                alert.setContentText("Export CSV créé avec succès : " + file.getAbsolutePath());
                alert.showAndWait();
            }
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Erreur lors de l'export CSV : " + e.getMessage());
            alert.showAndWait();
        }
    }

  private void logout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Déconnexion");
        alert.setHeaderText("Confirmer la déconnexion");
        alert.setContentText("Êtes-vous sûr de vouloir vous déconnecter ?");
        
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                Parent view = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
                Stage stage = (Stage) btnLogout.getScene().getWindow();
                stage.setScene(new Scene(view));
                stage.show();
            } catch (IOException e) {
                showAlert("Erreur", "Erreur lors de la déconnexion : " + e.getMessage());
            }
        }
    }

    // Actions sur les paiements
    private void voirDetailsPaiement(Paiement paiement) {
        System.out.println("Voir détails du paiement : " + paiement.getId());
        // TODO: Ouvrir la fenêtre de détails du paiement
    }

    private void modifierPaiement(Paiement paiement) {
        System.out.println("Modifier le paiement : " + paiement.getId());
        // TODO: Ouvrir la fenêtre de modification du paiement
    }

    private void supprimerPaiement(Paiement paiement) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le paiement");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer ce paiement ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                paiements.remove(paiement);
                paiementsFiltres.remove(paiement);
                updateStatistics();
                System.out.println("Paiement supprimé : " + paiement.getId());
            }
        });
    }

    // Classe interne pour les données de paiement (simulation sans BD)
    public static class Paiement {
        private int id;
        private String numeroCommande;
        private String nomClient;
        private double montant;
        private String methode;
        private String date;
        private String statut;
        private String reference;

        public Paiement(int id, String numeroCommande, String nomClient, double montant, 
                       String methode, String date, String statut, String reference) {
            this.id = id;
            this.numeroCommande = numeroCommande;
            this.nomClient = nomClient;
            this.montant = montant;
            this.methode = methode;
            this.date = date;
            this.statut = statut;
            this.reference = reference;
        }

        // Getters
        public int getId() { return id; }
        public String getNumeroCommande() { return numeroCommande; }
        public String getNomClient() { return nomClient; }
        public double getMontant() { return montant; }
        public String getMontantFormate() { return String.format("%.0f FCFA", montant); }
        public String getMethode() { return methode; }
        public String getDate() { return date; }
        public String getDateFormatee() { 
            try {
                LocalDate localDate = LocalDate.parse(date);
                return localDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (Exception e) {
                return date;
            }
        }
        public String getStatut() { return statut; }
        public String getReference() { return reference; }

        // Setters
        public void setId(int id) { this.id = id; }
        public void setNumeroCommande(String numeroCommande) { this.numeroCommande = numeroCommande; }
        public void setNomClient(String nomClient) { this.nomClient = nomClient; }
        public void setMontant(double montant) { this.montant = montant; }
        public void setMethode(String methode) { this.methode = methode; }
        public void setDate(String date) { this.date = date; }
        public void setStatut(String statut) { this.statut = statut; }
        public void setReference(String reference) { this.reference = reference; }
    }
}