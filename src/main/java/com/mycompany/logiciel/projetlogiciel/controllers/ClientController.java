package com.mycompany.logiciel.projetlogiciel.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import javafx.scene.control.TableCell;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.Node;


import com.mycompany.logiciel.projetlogiciel.models.Client;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;

public class ClientController implements Initializable {

    // Champs de formulaire
    @FXML private TextField txtNom;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtAdresse;

    // Boutons
    @FXML private Button btnAjouterClient;
    @FXML private Button btnSupprimerClient;
    @FXML private ComboBox<String> filterStatus;
   
    @FXML private Button navMesures;
    @FXML private Button navDashboard;

    @FXML private Button navPaiements;
    @FXML private Button navCommandes;
    @FXML private Button navStats;
    @FXML private Button btnLogout;
    @FXML private Button btnRdv;
    @FXML private Label lblCurrentDate;


    // Tableau
    @FXML private TableView<Client> tableClients;
    @FXML private TableColumn<Client, String> colNom;
    @FXML private TableColumn<Client, String> colTelephone;
    @FXML private TableColumn<Client, String> colAdresse;
    @FXML private TableColumn<Client, String> colStatut;
    @FXML private TableColumn<Client, String> colDerniereVisite;
    @FXML private TableColumn<Client, Void> colActions;

    // Statistiques
    @FXML private Label totalClientsLabel;
    @FXML private Label newClientsLabel;
    @FXML private Label pendingClientsLabel;

    private ObservableList<Client> clients = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        loadDummyData();
        setupFilterCombo();
         setupCurrentDate();

        btnAjouterClient.setOnAction(e -> ajouterClient());
        btnSupprimerClient.setOnAction(e -> supprimerClientSelectionne());
        navDashboard.setOnMouseClicked(e -> handleDashboardClick());
        navCommandes.setOnMouseClicked(e -> handleCommandeClick());
        navStats.setOnMouseClicked(e -> handleStatistiqueClick());
        navMesures.setOnMouseClicked(e -> handleNavMesuresClick());
        navPaiements.setOnMouseClicked(e -> handleNavPaiementsClick());
        btnRdv.setOnMouseClicked(e -> handleRdvClick());
        btnLogout.setOnAction(e -> logout());
    }

    private void setupCurrentDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        lblCurrentDate.setText(LocalDate.now().format(formatter));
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
    private void setupTable() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colDerniereVisite.setCellValueFactory(new PropertyValueFactory<>("derniereVisite"));
        colActions.setCellFactory(getActionCellFactory());

        tableClients.setItems(clients);
    }

    private Callback<TableColumn<Client, Void>, TableCell<Client, Void>> getActionCellFactory() {
        return new Callback<>() {
            @Override
            public TableCell<Client, Void> call(final TableColumn<Client, Void> param) {
                return new TableCell<>() {
                    private final Button btn = new Button("🗑 Supprimer");

                    {
                        btn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;");
                        btn.setOnAction(event -> {
                            Client client = getTableView().getItems().get(getIndex());
                            clients.remove(client);
                            updateStats();
                        });
                    }

                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        setGraphic(empty ? null : btn);
                    }
                };
            }
        };
    }

    private void setupFilterCombo() {
        filterStatus.setItems(FXCollections.observableArrayList("Tous", "Actif", "Inactif", "En attente"));
        filterStatus.getSelectionModel().selectFirst();
    }

    private void ajouterClient() {
        String nom = txtNom.getText();
        String tel = txtTelephone.getText();
        String adresse = txtAdresse.getText();

        if (nom.isEmpty() || tel.isEmpty() || adresse.isEmpty()) {
            showAlert("Champs requis", "Veuillez remplir tous les champs.");
            return;
        }

        if (!tel.matches("^\\d{8,15}$")) {
            showAlert("Téléphone invalide", "Le numéro de téléphone doit contenir uniquement des chiffres (entre 8 et 15 caractères).");
            return;
        }

        Client nouveau = new Client(nom, tel, adresse, "Actif", "Aujourd'hui");
        clients.add(nouveau);

        txtNom.clear();
        txtTelephone.clear();
        txtAdresse.clear();

        updateStats();
    }

    private void supprimerClientSelectionne() {
        Client selection = tableClients.getSelectionModel().getSelectedItem();
        if (selection == null) {
            showAlert("Aucun client sélectionné", "Veuillez sélectionner un client dans le tableau.");
            return;
        }

        clients.remove(selection);
        updateStats();
    }

    private void loadDummyData() {
        clients.addAll(
            new Client("TANOU", "0601020304", "Ouagadougou", "Actif", "10/07/2025"),
            new Client("Fatou", "0776543210", "Bobo Dioulasso", "En attente", "05/07/2025")
        );
        updateStats();
    }

    private void updateStats() {
        totalClientsLabel.setText(String.valueOf(clients.size()));
        long newClients = clients.stream().filter(c -> c.getStatut().equalsIgnoreCase("Actif")).count();
        long pending = clients.stream().filter(c -> c.getStatut().equalsIgnoreCase("En attente")).count();

        newClientsLabel.setText(String.valueOf(newClients));
        pendingClientsLabel.setText(String.valueOf(pending));
    }

    private void showAlert(String titre, String contenu) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(contenu);
        alert.showAndWait();
    }

    // Méthode générique pour la navigation avec conservation de l'état de la fenêtre
private void navigateToPage(String fxmlPath, String title, Node navElement) {
    try {
        Parent newView = FXMLLoader.load(getClass().getResource(fxmlPath));
        Stage stage = (Stage) navElement.getScene().getWindow();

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
    }
}


    private void handleDashboardClick() {
        navigateToPage("/fxml/dashboard.fxml", "Dashboard", navDashboard);
    }

    private void handleCommandeClick() {
        navigateToPage("/fxml/commande.fxml", "Commandes", navCommandes);
    }

    private void handleNavMesuresClick() {
        navigateToPage("/fxml/mesure.fxml", "Mesures", navMesures);
    }

    private void handleStatistiqueClick() {
        navigateToPage("/fxml/statistique.fxml", "Statistiques", navStats);
    }

    private void handleNavPaiementsClick() {
        navigateToPage("/fxml/paiement.fxml", "Paiements", navPaiements);
    }
    private void handleRdvClick() {
        navigateToPage("/fxml/rendezvous.fxml", "Rdv", btnRdv);
    }
}