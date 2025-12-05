package com.mycompany.logiciel.projetlogiciel.controllers;

import com.mycompany.logiciel.projetlogiciel.models.Commande;
import com.mycompany.logiciel.projetlogiciel.services.CommandeService;
import com.mycompany.logiciel.projetlogiciel.services.CommandeRecente;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;

public class CommandeController implements Initializable {

    // Navigation
    @FXML private Button btnDashboard;
    @FXML private Button btnClients;
    @FXML private Button btnMesures;
    @FXML private Button btnCommandes;
    @FXML private Button btnPaiements;
    @FXML private Button btnStats;
    @FXML private Button btnLogout;
    @FXML private Button btnRdv;


    // Header
    @FXML private Label lblCurrentDate;

    // Barre d'outils
    @FXML private Button btnNewOrder;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbStatutFilter;
    @FXML private Button btnExport;

    // Statistiques
    @FXML private Label lblTotalCommandes;
    @FXML private Label lblEnCours;
    @FXML private Label lblTerminees;
    @FXML private Label lblEnRetard;

    // Tableau - Utilisant CommandeRecente
    @FXML private TableView<CommandeRecente> tableCommandes;
    @FXML private TableColumn<CommandeRecente, Integer> colId;
    @FXML private TableColumn<CommandeRecente, String> colClient;
    @FXML private TableColumn<CommandeRecente, String> colDescription;
    @FXML private TableColumn<CommandeRecente, LocalDate> colDateCommande;
    @FXML private TableColumn<CommandeRecente, String> colStatut;
    @FXML private TableColumn<CommandeRecente, BigDecimal> colPrix;
    @FXML private TableColumn<CommandeRecente, Void> colActions;

    private CommandeService commandeService;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        commandeService = new CommandeService();
        
        initializeUI();
        setupTableColumns();
        setupEventHandlers();
        loadData();
        updateStatistics();
    }

    private void initializeUI() {
        // Date actuelle
        lblCurrentDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
        
        // ComboBox des statuts
        cbStatutFilter.getItems().add("Tous les statuts");
        for (Commande.StatutCommande statut : Commande.StatutCommande.values()) {
            cbStatutFilter.getItems().add(statut.getDisplayName());
        }
        cbStatutFilter.setValue("Tous les statuts");
        
        // Style des boutons de navigation
        styleNavigationButtons();
    }

    private void setupTableColumns() {
        // Configuration des colonnes pour CommandeRecente
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientNom"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("article"));
        colDateCommande.setCellValueFactory(new PropertyValueFactory<>("dateCommande"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));

        // Formatage des dates
        colDateCommande.setCellFactory(col -> new TableCell<CommandeRecente, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(date.format(dateFormatter));
                }
            }
        });

        // Formatage du prix
        colPrix.setCellFactory(col -> new TableCell<CommandeRecente, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal prix, boolean empty) {
                super.updateItem(prix, empty);
                if (empty || prix == null) {
                    setText(null);
                } else {
                    setText(String.format("%.0f FCFA", prix.doubleValue()));
                }
            }
        });

        // Formatage du statut avec couleurs
        colStatut.setCellFactory(col -> new TableCell<CommandeRecente, String>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(statut);
                    String style = getStatutStyle(statut);
                    setStyle(style);
                }
            }
        });

        // Colonne d'actions
        setupActionColumn();
    }

    private void setupActionColumn() {
        colActions.setCellFactory(new Callback<TableColumn<CommandeRecente, Void>, TableCell<CommandeRecente, Void>>() {
            @Override
            public TableCell<CommandeRecente, Void> call(TableColumn<CommandeRecente, Void> param) {
                return new TableCell<CommandeRecente, Void>() {
                    private final Button btnEdit = new Button("✏️");
                    private final Button btnDelete = new Button("🗑️");
                    private final Button btnView = new Button("👁️");

                    {
                        // Style des boutons
                        btnEdit.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 8;");
                        btnDelete.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 8;");
                        btnView.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 8;");

                        // Actions
                        btnEdit.setOnAction(e -> {
                            CommandeRecente commande = getTableView().getItems().get(getIndex());
                            editCommande(commande);
                        });

                        btnDelete.setOnAction(e -> {
                            CommandeRecente commande = getTableView().getItems().get(getIndex());
                            deleteCommande(commande);
                        });

                        btnView.setOnAction(e -> {
                            CommandeRecente commande = getTableView().getItems().get(getIndex());
                            viewCommande(commande);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(new javafx.scene.layout.HBox(5, btnView, btnEdit, btnDelete));
                        }
                    }
                };
            }
        });
    }

    private void setupEventHandlers() {
        // Navigation
        btnDashboard.setOnAction(this::handleDashboardClick);
        btnClients.setOnAction(e -> navigateTo("client.fxml"));
        btnMesures.setOnAction(e -> navigateTo("mesure.fxml"));
        btnPaiements.setOnAction(e -> navigateTo("paiement.fxml"));
        btnStats.setOnAction(e -> navigateTo("statistique.fxml"));
        btnRdv.setOnAction(e -> navigateTo("rendezvous.fxml"));
        btnLogout.setOnAction(e -> logout());

        // Actions principales
        btnNewOrder.setOnAction(e -> createNewCommande());
        btnExport.setOnAction(e -> exportCommandes());

        // Recherche et filtrage
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> filterCommandes());
        cbStatutFilter.setOnAction(e -> filterCommandes());

        // Double-clic sur le tableau
        tableCommandes.setRowFactory(tv -> {
            TableRow<CommandeRecente> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    viewCommande(row.getItem());
                }
            });
            return row;
        });
    }

    private void handleDashboardClick(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Tailleur Pro - Dashboard");
        } catch (IOException e) {
            showAlert("Erreur", "Impossible de charger le dashboard", Alert.AlertType.ERROR);
        }
    }

    private void loadData() {
        // Charger toutes les commandes converties en CommandeRecente
        ObservableList<CommandeRecente> commandesRecentes = commandeService.getAllCommandesRecentes();
        tableCommandes.setItems(commandesRecentes);
    }

    private void updateStatistics() {
        lblTotalCommandes.setText(String.valueOf(commandeService.getTotalCommandes()));
        lblEnCours.setText(String.valueOf(commandeService.getCommandesEnCours()));
        lblTerminees.setText(String.valueOf(commandeService.getCommandesTerminees()));
        lblEnRetard.setText(String.valueOf(commandeService.getCommandesEnRetard()));
    }

    private void filterCommandes() {
        String searchText = txtSearch.getText();
        String selectedStatut = cbStatutFilter.getValue();
        
        ObservableList<CommandeRecente> filteredList;
        
        // Commencer par tous les éléments
        if (searchText != null && !searchText.trim().isEmpty()) {
            // Filtrer par texte de recherche
            filteredList = commandeService.searchCommandesRecentes(searchText);
        } else {
            // Prendre tous les éléments
            filteredList = commandeService.getAllCommandesRecentes();
        }
        
        // Puis filtrer par statut si nécessaire
        if (selectedStatut != null && !selectedStatut.equals("Tous les statuts")) {
            filteredList = commandeService.filterCommandesRecentesByStatut(selectedStatut);
        }
        
        tableCommandes.setItems(filteredList);
    }

    private void createNewCommande() {
       
        // Ajouter cette méthode dans votre CommandeController.java
    try {
        // Charger le FXML
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/NouvelleCommande.fxml"));
        Parent root = loader.load();
        
        
        // Créer la fenêtre modale
        Stage modalStage = new Stage();
        modalStage.setTitle("✨ Nouvelle Commande - Tailleur Pro");
        modalStage.setScene(new Scene(root));
        modalStage.initModality(Modality.APPLICATION_MODAL);
        modalStage.initOwner(btnNewOrder.getScene().getWindow());
        modalStage.setResizable(false);
        
        // Centrer la fenêtre
        modalStage.centerOnScreen();
        
        // Afficher et attendre la fermeture
        modalStage.showAndWait();
        
        // Rafraîchir les données après fermeture
        loadData();
        updateStatistics();
        
        // Message de confirmation
        showAlert("✅ Succès", "Les données ont été mises à jour !", Alert.AlertType.INFORMATION);
        
    } 
    
    catch (IOException e) {
    e.printStackTrace(); // Cela va afficher la cause exacte dans la console

    Throwable cause = e.getCause();
    if (cause != null) {
        cause.printStackTrace(); // Affiche la cause interne (souvent un LoadException)
    }

    showAlert("❌ Erreur", 
             "Impossible d'ouvrir le formulaire de nouvelle commande.\n\n" +
             "Détails : " + e.getMessage(), 
             Alert.AlertType.ERROR);
}
 catch (Exception e) {
        e.printStackTrace();
        showAlert("❌ Erreur inattendue", 
                 "Une erreur est survenue : " + e.getMessage(), 
                 Alert.AlertType.ERROR);
    }

    }

    private void editCommande(CommandeRecente commande) {
        showAlert("Info", "Modification de la commande #" + commande.getId(), Alert.AlertType.INFORMATION);
    }

    private void deleteCommande(CommandeRecente commande) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la commande");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer cette commande ?");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            commandeService.deleteCommande(commande.getId());
            loadData();
            updateStatistics();
            showAlert("Succès", "Commande supprimée avec succès", Alert.AlertType.INFORMATION);
        }
    }

    private void viewCommande(CommandeRecente commande) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails de la commande");
        alert.setHeaderText("Commande #" + commande.getId());
        
        String details = String.format(
            "Client: %s\n" +
            "Article: %s\n" +
            "Date de commande: %s\n" +
            "Statut: %s\n" +
            "Prix: %.0f FCFA",
            commande.getClientNom(),
            commande.getArticle(),
            commande.getDateCommande().format(dateFormatter),
            commande.getStatut(),
            commande.getMontant()
        );
        
        alert.setContentText(details);
        alert.showAndWait();
    }

    private void exportCommandes() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter les commandes");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv")
        );
        
        Stage stage = (Stage) btnExport.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);
        
        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(commandeService.exportToCSV());
                showAlert("Succès", "Données exportées avec succès", Alert.AlertType.INFORMATION);
            } catch (IOException e) {
                showAlert("Erreur", "Erreur lors de l'exportation: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private String getStatutStyle(String statut) {
        switch (statut) {
            case "En Attente":
                return "-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-background-radius: 12; -fx-padding: 4 8;";
            case "En Cours":
                return "-fx-background-color: #dbeafe; -fx-text-fill: #1e40af; -fx-background-radius: 12; -fx-padding: 4 8;";
            case "Prêt":
                return "-fx-background-color: #d1fae5; -fx-text-fill: #065f46; -fx-background-radius: 12; -fx-padding: 4 8;";
            case "Livré":
                return "-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-background-radius: 12; -fx-padding: 4 8;";
            case "En Retard":
                return "-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-background-radius: 12; -fx-padding: 4 8;";
            case "Annulé":
                return "-fx-background-color: #f3f4f6; -fx-text-fill: #374151; -fx-background-radius: 12; -fx-padding: 4 8;";
            default:
                return "";
        }
    }

    private void styleNavigationButtons() {
        // Le bouton Commandes est actif
        btnCommandes.setStyle("-fx-background-color: rgba(255, 255, 255, 0.2); -fx-text-fill: #ffffff; -fx-font-size: 14px; -fx-font-weight: 700; -fx-alignment: CENTER_LEFT; -fx-padding: 16 20; -fx-cursor: hand; -fx-border-radius: 12; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(99, 102, 241, 0.3), 12, 0.0, 0, 0); -fx-border-color: rgba(255, 255, 255, 0.3); -fx-border-width: 1px;");
    }

private void navigateTo(String fxml) {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxml));
        Parent root = loader.load();
        Stage stage = (Stage) btnDashboard.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("Tailleur Pro - " + fxml.replace(".fxml", ""));
    } catch (IOException e) {
        showAlert("Erreur", "Impossible de charger la page : " + fxml, Alert.AlertType.ERROR);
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
                              showAlert("Erreur", "Erreur lors de l'exportation: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    
}