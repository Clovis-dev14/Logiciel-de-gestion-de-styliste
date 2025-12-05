package com.mycompany.logiciel.projetlogiciel.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import java.io.IOException;
import javafx.scene.layout.BorderPane;
import javafx.scene.Node;
import javafx.animation.FadeTransition;
import javafx.scene.Node;
import javafx.util.Duration;
import java.util.Optional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;


import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import com.mycompany.logiciel.projetlogiciel.services.CommandeRecente;
import com.mycompany.logiciel.projetlogiciel.services.LivraisonProchaine;
import com.mycompany.logiciel.projetlogiciel.services.DashboardService;
import javafx.beans.property.SimpleStringProperty;

public class DashboardController implements Initializable {

    @FXML private Button btnDashboard, btnClients, btnCommandes, btnPaiements, btnStats, btnMesures, btnRdv;
    @FXML private Button btnLogout, btnNewClient, btnNewOrder, btnNewMeasure, btnViewAllOrders;
    @FXML private Label lblCurrentDate, lblTotalClients, lblOrdersActive, lblRevenue, lblPendingOrders;
    @FXML private TableView<CommandeRecente> tableRecents;
    @FXML private TableColumn<CommandeRecente, String> colId, colClient, colDescription, colDateCommande, colDateLivraison, colStatut, colPrix;
    @FXML private ListView<LivraisonProchaine> listUpcomingDeliveries;
    @FXML private BorderPane mainBorderPane;
    
  
    private Timeline timeline;
    private DashboardService dashboardService;
    private ObservableList<CommandeRecente> recentOrders;
    private ObservableList<LivraisonProchaine> upcomingDeliveries;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        dashboardService = new DashboardService();
        recentOrders = FXCollections.observableArrayList();
        upcomingDeliveries = FXCollections.observableArrayList();

        setupCurrentDate();
        setupTableColumns();
        setupNavigationButtons();
        setupQuickActions();
        loadDashboardData();
    
    }

    private void setupCurrentDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        lblCurrentDate.setText(LocalDate.now().format(formatter));
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("numeroCommande"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("nomProduit"));
        colDateCommande.setCellValueFactory(new PropertyValueFactory<>("dateCommande"));
        colDateLivraison.setCellValueFactory(cell -> new SimpleStringProperty("—"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colPrix.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMontant() + " FCFA"));

        colStatut.setCellFactory(column -> new TableCell<CommandeRecente, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                // CORRECTION DE L'ERREUR ICI : || au lieu de |
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item.toLowerCase()) {
                        case "terminé" -> setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #16a34a; -fx-background-radius: 4;");
                        case "en cours" -> setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #d97706; -fx-background-radius: 4;");
                        case "en attente" -> setStyle("-fx-background-color: #fecaca; -fx-text-fill: #dc2626; -fx-background-radius: 4;");
                        case "livré" -> setStyle("-fx-background-color: #dbeafe; -fx-text-fill: #2563eb; -fx-background-radius: 4;");
                        default -> setStyle("");
                    }
                }
            }
        });


tableRecents.setItems(recentOrders);
    }

    private void setupNavigationButtons() {
        btnDashboard.setOnAction(this::handleDashboardClick);
        btnClients.setOnAction(this::handleClientsClick);
        btnMesures.setOnAction(this::handleMesuresClick);
        btnCommandes.setOnAction(this::handleCommandesClick);
        btnPaiements.setOnAction(this::handlePaiementsClick);
        btnStats.setOnAction(this::handleStatsClick);
        btnRdv.setOnAction(this::handleRdvClick);
        btnLogout.setOnAction(this::handleLogout);
        
    }

    private void setupQuickActions() {
        btnNewClient.setOnAction(this::handleNewClient);
        btnNewOrder.setOnAction(this::handleNewOrder);
        btnNewMeasure.setOnAction(this::handleNewMeasure);
        btnViewAllOrders.setOnAction(this::handleViewAllOrders);

        listUpcomingDeliveries.setItems(upcomingDeliveries);
        listUpcomingDeliveries.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(LivraisonProchaine item, boolean empty) {
                super.updateItem(item, empty);
                // CORRECTION DE L'ERREUR ICI : || au lieu de |
                if (empty || item == null) {
                    setText(null);
                } else {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    setText("Commande: " + item.getNumeroCommande() + " | " +
                            item.getNomProduit() + " pour " + item.getNomClient() +
                            " (livraison le " + item.getDateLivraisonPrevue().format(formatter) + ")");
                }
            }
        });
    }
    
    

    private void loadDashboardData() {
        try {
            loadStatistics();
            loadRecentOrders();
            loadUpcomingDeliveries();
        } catch (Exception e) {
            showError("Erreur de chargement", e.getMessage());
        }
    }

    private void loadStatistics() {
        lblTotalClients.setText(String.valueOf(dashboardService.getNombreCommandesRecentes()));
        lblOrdersActive.setText(String.valueOf(dashboardService.getCommandesRecentesParStatut("En traitement").size()));
        lblRevenue.setText(dashboardService.getMontantTotalCommandesRecentes() + " FCFA");
        lblPendingOrders.setText(String.valueOf(dashboardService.getCommandesRecentesParStatut("Expédiée").size()));
    }

    private void loadRecentOrders() {
        recentOrders.clear();
        recentOrders.addAll(dashboardService.getCommandesRecentes());
    }

    private void loadUpcomingDeliveries() {
        upcomingDeliveries.clear();
        upcomingDeliveries.addAll(dashboardService.getLivraisonsProchaines());
    }

    private void handleDashboardClick(ActionEvent event) {
      
    }
    
    
        @FXML
    private void handleClientsClick(ActionEvent event) {
        try {
            URL url = getClass().getResource("/fxml/client.fxml");
            System.out.println("URL FXML : " + url); // ← ça affiche s'il trouve le fichier

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/client.fxml"));
            Parent clientRoot = loader.load();
            
            Stage stage = (Stage) btnClients.getScene().getWindow();
            Scene scene = new Scene(clientRoot);
            
            // Ligne corrigée - plus besoin de CSS externe
            stage.setScene(scene);
            stage.setTitle("Gestion des Clients");
            stage.show();

            setActiveButton(btnClients);
            System.out.println("Navigation vers Clients réussie.");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur de chargement", "Impossible de charger la page client.fxml");
        }
    }
    
private void handleMesuresClick(ActionEvent event) {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/mesure.fxml"));
        Parent mesureRoot = loader.load();

        Stage stage = (Stage) btnMesures.getScene().getWindow(); // navMesures ici est correct
        Scene scene = new Scene(mesureRoot);

        stage.setScene(scene);
        stage.setTitle("Gestion des Mesures");
        stage.show();

        setActiveButton(btnMesures);
        System.out.println("Navigation vers Mesures réussie.");
    } catch (Exception e) {
        e.printStackTrace();
        showError("Erreur de chargement", "Impossible de charger la page mesure.fxml");
    }
}


private void handleCommandesClick(ActionEvent event) {
    try {
        // Charger le fichier FXML de la page commandes
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/commande.fxml"));
        Parent root = loader.load();
        
        // Obtenir la scène actuelle depuis le bouton
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        
        // Créer une nouvelle scène avec la page commandes
        Scene scene = new Scene(root);
        
        // Changer la scène
        stage.setScene(scene);
        stage.setTitle("Tailleur Pro - Gestion des Commandes");
        
        System.out.println("Navigation vers Commandes réussie");
        
    } catch (IOException e) {
        System.err.println("Erreur lors du chargement de la page Commandes: " + e.getMessage());
        e.printStackTrace();
        
        // Afficher une alerte à l'utilisateur
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur de Navigation");
        alert.setHeaderText("Impossible d'ouvrir la page Commandes");
        alert.setContentText("Veuillez vérifier que le fichier commandes.fxml existe dans le dossier fxml.\nErreur: " + e.getMessage());
        alert.showAndWait();
    }
}

  private void handlePaiementsClick(ActionEvent event) {
    try {
        // Charger le fichier FXML de la page paiements
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/paiement.fxml"));
        Parent root = loader.load();
        
        // Obtenir la scène actuelle depuis le bouton
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        
        // Créer une nouvelle scène avec la page paiements
        Scene scene = new Scene(root);
        
        // Changer la scène
        stage.setScene(scene);
        stage.setTitle("Tailleur Pro - Gestion des Paiements");
        
        System.out.println("Navigation vers Paiements réussie");
        
    } catch (IOException e) {
        System.err.println("Erreur lors du chargement de la page Paiements: " + e.getMessage());
        e.printStackTrace();
        
        // Afficher une alerte à l'utilisateur
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur de Navigation");
        alert.setHeaderText("Impossible d'ouvrir la page Paiements");
        alert.setContentText("Veuillez vérifier que le fichier paiement.fxml existe dans le dossier fxml.\nErreur: " + e.getMessage());
        alert.showAndWait();
    }
}

    private void handleStatsClick(ActionEvent event) {
            try {
        // Charger le fichier FXML de la page paiements
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/statistique.fxml"));
        Parent root = loader.load();
        
        // Obtenir la scène actuelle depuis le bouton
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        
        // Créer une nouvelle scène avec la page paiements
        Scene scene = new Scene(root);
        
        // Changer la scène
        stage.setScene(scene);
        stage.setTitle("Tailleur Pro - Gestion des Statistiques");
        
        System.out.println("Navigation vers statistique réussie");
        
    } catch (IOException e) {
        System.err.println("Erreur lors du chargement de la page  statistique : " + e.getMessage());
        e.printStackTrace();
        
        // Afficher une alerte à l'utilisateur
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur de Navigation");
        alert.setHeaderText("Impossible d'ouvrir la page  statistique ");
        alert.setContentText("Veuillez vérifier que le fichier  statistique.fxml existe dans le dossier fxml.\nErreur: " + e.getMessage());
        alert.showAndWait();
    }
    }

 
    
    
    private void handleRdvClick(ActionEvent event) {
            try {
        // Charger le fichier FXML de la page paiements
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/rendezvous.fxml"));
        Parent root = loader.load();
        
        // Obtenir la scène actuelle depuis le bouton
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        
        // Créer une nouvelle scène avec la page paiements
        Scene scene = new Scene(root);
        
        // Changer la scène
        stage.setScene(scene);
        stage.setTitle("Tailleur Pro - Gestion des RDV");
        
        System.out.println("Navigation vers RDV réussie");
        
    } catch (IOException e) {
        System.err.println("Erreur lors du chargement de la page  RDV : " + e.getMessage());
        e.printStackTrace();
        
        // Afficher une alerte à l'utilisateur
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur de Navigation");
        alert.setHeaderText("Impossible d'ouvrir la page RDV ");
        alert.setContentText("Veuillez vérifier que le fichier  rendezvous.fxml existe dans le dossier fxml.\nErreur: " + e.getMessage());
        alert.showAndWait();
    }
    }


private void handleLogout(ActionEvent event) {
    // Boîte de confirmation
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Déconnexion");
    alert.setHeaderText("Êtes-vous sûr de vouloir vous déconnecter ?");
    alert.setContentText("Toutes les données non sauvegardées seront perdues.");
    
    // Boutons personnalisés
    ButtonType buttonTypeOui = new ButtonType("Oui, me déconnecter");
    ButtonType buttonTypeNon = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
    alert.getButtonTypes().setAll(buttonTypeOui, buttonTypeNon);
    
    Optional<ButtonType> result = alert.showAndWait();
    
    if (result.isPresent() && result.get() == buttonTypeOui) {
        try {
            // Nettoyer les données de session si nécessaire
            clearUserSession();
            
            // Charger la page de connexion
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Connexion - Gestion Tailleur");
            stage.setMaximized(false); // Taille normale pour la connexion
            stage.centerOnScreen();
            
            // Animation de transition
            FadeTransition fadeOut = new FadeTransition(Duration.millis(200), stage.getScene().getRoot());
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(e -> {
                stage.setScene(scene);
                FadeTransition fadeIn = new FadeTransition(Duration.millis(300), root);
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.play();
            });
            fadeOut.play();
            
        } catch (IOException e) {
            showErrorAlert("Erreur", "Impossible de charger la page de connexion.");
            e.printStackTrace();
        }
    }
}

private void showErrorAlert(String titre, String message) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle(titre);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
}

/**
 * Nettoie les données de session utilisateur
 */
private void clearUserSession() {
    // Arrêter les timers/animations en cours
    if (timeline != null) {
        timeline.stop();
    }
    
    // Nettoyer le cache si nécessaire
    // UserSession.getInstance().clear();
    
    // Log de déconnexion
    System.out.println("Utilisateur déconnecté à " + LocalDateTime.now());
}

// N'oubliez pas d'ajouter les imports nécessaires en haut du fichier :
/*
import javafx.animation.FadeTransition;
import javafx.scene.Node;
import javafx.util.Duration;
import java.util.Optional;
*/

  private void handleNewClient(ActionEvent event) {
    navigateTo("/fxml/client.fxml");
}

private void handleNewOrder(ActionEvent event) {
    navigateTo("/fxml/commande.fxml");
}

private void handleNewMeasure(ActionEvent event) {
    navigateTo("/fxml/mesure.fxml");
}

private void navigateTo(String fxmlPath) {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();
        Stage stage = (Stage) btnNewClient.getScene().getWindow(); // ou btnNewOrder, ça marche pareil
        stage.setScene(new Scene(root));
        stage.show();
    } catch (IOException e) {
        e.printStackTrace();
        showError("Erreur de navigation", "Impossible de charger : " + fxmlPath);
    }
}




private void handleViewAllOrders(ActionEvent event) {
        System.out.println("Voir toutes les commandes...");
    }

    private void refreshDashboard() {
        loadDashboardData();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setActiveButton(Button activeButton) {
        Button[] allButtons = {
            btnDashboard, btnClients, btnMesures, btnCommandes, btnPaiements, btnStats
        };

        for (Button btn : allButtons) {
            btn.getStyleClass().remove("active");
        }

        if (!activeButton.getStyleClass().contains("active")) {
            activeButton.getStyleClass().add("active");
        }
    }



}