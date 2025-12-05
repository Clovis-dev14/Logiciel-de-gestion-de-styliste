package com.mycompany.logiciel.projetlogiciel.controllers;

import java.io.IOException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class RendezVousController implements Initializable {

    // FXML Elements - Navigation
    @FXML private BorderPane root;
    @FXML private VBox sidebar;
    @FXML private Button navDashboard;
    @FXML private Button navClients;
    @FXML private Button navMesures;
    @FXML private Button btnRendezVous;
    @FXML private Button navCommandes;
    @FXML private Button navPaiements;
    @FXML private Button navStats;
    @FXML private Button btnLogout;
    @FXML private Label lblCurrentDate;

    // FXML Elements - Statistics
    @FXML private Label totalRendezVousLabel;
    @FXML private Label todayRendezVousLabel;
    @FXML private Label pendingRendezVousLabel;
    @FXML private Label confirmedRendezVousLabel;

    // FXML Elements - Form
    @FXML private ComboBox<String> cbClient;
    @FXML private DatePicker dpDate;
    @FXML private ComboBox<String> cbHeure;
    @FXML private ComboBox<String> cbMinute;
    @FXML private ComboBox<String> cbTypeRendezVous;
    @FXML private TextArea txtDescription;
    @FXML private ComboBox<String> cbStatut;

    // FXML Elements - Buttons
    @FXML private Button btnAjouterRendezVous;
    @FXML private Button btnModifierRendezVous;
    @FXML private Button btnSupprimerRendezVous;
    @FXML private Button btnViderChamps;

    // FXML Elements - Filters and Table
    @FXML private ComboBox<String> filterStatut;
    @FXML private DatePicker filterDate;
    @FXML private TableView<RendezVous> tableRendezVous;
    @FXML private TableColumn<RendezVous, String> colClient;
    @FXML private TableColumn<RendezVous, String> colDate;
    @FXML private TableColumn<RendezVous, String> colHeure;
    @FXML private TableColumn<RendezVous, String> colType;
    @FXML private TableColumn<RendezVous, String> colDescription;
    @FXML private TableColumn<RendezVous, String> colStatutRdv;
    @FXML private TableColumn<RendezVous, Void> colActions;

    // Data Collections
    private ObservableList<RendezVous> rendezVousList;
    private ObservableList<RendezVous> filteredList;
    private RendezVous selectedRendezVous;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeData();
        setupComboBoxes();
        setupTable();
        setupEventHandlers();
        updateStatistics();
        updateCurrentDate();
        
        // Désactiver les boutons de modification au démarrage
        btnModifierRendezVous.setDisable(true);
        btnSupprimerRendezVous.setDisable(true);
    }

    private void initializeData() {
        rendezVousList = FXCollections.observableArrayList();
        filteredList = FXCollections.observableArrayList();
        
        // Données simulées pour les tests
        addSampleData();
        initializeButtons();
    }

    private void addSampleData() {
        rendezVousList.addAll(
            new RendezVous(1, "Jean", LocalDateTime.now().plusDays(1), 
                          "Consultation", "Première consultation pour costume", "EN_ATTENTE"),
            new RendezVous(2, "Marie", LocalDateTime.now().plusDays(2), 
                          "Essayage", "Essayage robe de soirée", "CONFIRME"),
            new RendezVous(3, "Pierre", LocalDateTime.now(), 
                          "Livraison", "Livraison costume terminé", "CONFIRME"),
            new RendezVous(4, "Sophie", LocalDateTime.now().plusDays(3), 
                          "Retouches", "Retouches pantalon", "EN_ATTENTE"),
            new RendezVous(5, "Antoine", LocalDateTime.now().minusDays(1), 
                          "Consultation", "Consultation costume mariage", "TERMINE")
        );
        
        filteredList.setAll(rendezVousList);
    }

        private void initializeButtons() {
        // Boutons de navigation - CORRIGÉ
        navDashboard.setOnAction(e -> navigateToPage("/fxml/dashboard.fxml", "Dashboard", navDashboard));
        navClients.setOnAction(e -> navigateToPage("/fxml/client.fxml", "Clients", navClients));
        navMesures.setOnAction(e -> navigateToPage("/fxml/mesure.fxml", "Mesures", navMesures));
        navCommandes.setOnAction(e -> navigateToPage("/fxml/commande.fxml", "Commandes", navCommandes));
        navStats.setOnAction(e -> navigateToPage("/fxml/statistique.fxml", "Statistiques", navStats));
        btnRendezVous.setOnAction(e -> navigateToPage("/fxml/rendezvous.fxml", "Rdv", btnRendezVous));
        btnLogout.setOnAction(e -> logout());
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
        
    private void setupComboBoxes() {
        // Clients (données simulées)
        cbClient.setItems(FXCollections.observableArrayList(
            "Jean", "Marie", "Pierre", "Sophie", 
            "Antoine", "Tanou", "Clovis"
        ));

        // Heures
        ObservableList<String> heures = FXCollections.observableArrayList();
        for (int i = 8; i <= 18; i++) {
            heures.add(String.format("%02d", i));
        }
        cbHeure.setItems(heures);

        // Minutes
        ObservableList<String> minutes = FXCollections.observableArrayList(
            "00", "15", "30", "45"
        );
        cbMinute.setItems(minutes);

        // Types de rendez-vous
        cbTypeRendezVous.setItems(FXCollections.observableArrayList(
            "Consultation", "Prise de mesures", "Essayage", "Retouches", "Livraison"
        ));

        // Statuts
        ObservableList<String> statuts = FXCollections.observableArrayList(
            "EN_ATTENTE", "CONFIRME", "TERMINE", "ANNULE"
        );
        cbStatut.setItems(statuts);
        filterStatut.setItems(FXCollections.observableArrayList("Tous", "EN_ATTENTE", "CONFIRME", "TERMINE", "ANNULE"));
        filterStatut.setValue("Tous");
    }

    private void setupTable() {
        // Configuration des colonnes
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientNom"));
        colDate.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getDateRendezVous().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        colHeure.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getDateRendezVous().format(DateTimeFormatter.ofPattern("HH:mm"))));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeRendezVous"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colStatutRdv.setCellValueFactory(new PropertyValueFactory<>("statut"));

        // Colonne Actions avec boutons
        setupActionsColumn();

        // Données initiales
        tableRendezVous.setItems(filteredList);

        // Sélection de ligne
        tableRendezVous.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedRendezVous = newSelection;
                populateForm(newSelection);
                btnModifierRendezVous.setDisable(false);
                btnSupprimerRendezVous.setDisable(false);
            } else {
                selectedRendezVous = null;
                btnModifierRendezVous.setDisable(true);
                btnSupprimerRendezVous.setDisable(true);
            }
        });
    }

    private void setupActionsColumn() {
        colActions.setCellFactory(new Callback<TableColumn<RendezVous, Void>, TableCell<RendezVous, Void>>() {
            @Override
            public TableCell<RendezVous, Void> call(TableColumn<RendezVous, Void> param) {
                return new TableCell<RendezVous, Void>() {
                    private final Button btnEdit = new Button("✏️");
                    private final Button btnDelete = new Button("🗑️");
                    
                    {
                        btnEdit.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-background-radius: 5;");
                        btnDelete.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-background-radius: 5;");
                        
                        btnEdit.setOnAction(event -> {
                            RendezVous rdv = getTableView().getItems().get(getIndex());
                            tableRendezVous.getSelectionModel().select(rdv);
                        });
                        
                        btnDelete.setOnAction(event -> {
                            RendezVous rdv = getTableView().getItems().get(getIndex());
                            supprimerRendezVous(rdv);
                        });
                    }
                    
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(new javafx.scene.layout.HBox(5, btnEdit, btnDelete));
                        }
                    }
                };
            }
        });
    }

    private void setupEventHandlers() {
        // Boutons principaux
        btnAjouterRendezVous.setOnAction(event -> ajouterRendezVous());
        btnModifierRendezVous.setOnAction(event -> modifierRendezVous());
        btnSupprimerRendezVous.setOnAction(event -> supprimerRendezVousSelectionne());
        btnViderChamps.setOnAction(event -> viderChamps());

        // Filtres
        filterStatut.setOnAction(event -> applyFilters());
        filterDate.setOnAction(event -> applyFilters());

       
    }

    @FXML
    private void ajouterRendezVous() {
        if (validateForm()) {
            try {
               LocalDateTime dateTime = LocalDateTime.of(
    dpDate.getValue(),
    java.time.LocalTime.of(
        Integer.parseInt(cbHeure.getValue()),
        Integer.parseInt(cbMinute.getValue())
    )
);


                RendezVous nouveauRdv = new RendezVous(
                    getNextId(),
                    cbClient.getValue(),
                    dateTime,
                    cbTypeRendezVous.getValue(),
                    txtDescription.getText(),
                    cbStatut.getValue()
                );

                rendezVousList.add(nouveauRdv);
                applyFilters();
                updateStatistics();
                viderChamps();
                
                showAlert("Succès", "Rendez-vous ajouté avec succès!");

            } catch (Exception e) {
                showAlert("Erreur", "Erreur lors de l'ajout du rendez-vous: " + e.getMessage());
            }
        }
    }

    @FXML
    private void modifierRendezVous() {
        if (selectedRendezVous != null && validateForm()) {
            try {
               LocalDateTime dateTime = LocalDateTime.of(
    dpDate.getValue(),
    java.time.LocalTime.of(
        Integer.parseInt(cbHeure.getValue()),
        Integer.parseInt(cbMinute.getValue())
    )
);

                selectedRendezVous.setClientNom(cbClient.getValue());
                selectedRendezVous.setDateRendezVous(dateTime);
                selectedRendezVous.setTypeRendezVous(cbTypeRendezVous.getValue());
                selectedRendezVous.setDescription(txtDescription.getText());
                selectedRendezVous.setStatut(cbStatut.getValue());

                tableRendezVous.refresh();
                applyFilters();
                updateStatistics();
                viderChamps();
                
                showAlert("Succès", "Rendez-vous modifié avec succès!");

            } catch (Exception e) {
                showAlert("Erreur", "Erreur lors de la modification: " + e.getMessage());
            }
        }
    }

    @FXML
    private void supprimerRendezVousSelectionne() {
        if (selectedRendezVous != null) {
            supprimerRendezVous(selectedRendezVous);
        }
    }

    private void supprimerRendezVous(RendezVous rdv) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer le rendez-vous");
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer ce rendez-vous?");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            rendezVousList.remove(rdv);
            applyFilters();
            updateStatistics();
            viderChamps();
            showAlert("Succès", "Rendez-vous supprimé avec succès!");
        }
    }

    @FXML
    private void viderChamps() {
        cbClient.setValue(null);
        dpDate.setValue(null);
        cbHeure.setValue(null);
        cbMinute.setValue(null);
        cbTypeRendezVous.setValue(null);
        txtDescription.clear();
        cbStatut.setValue(null);
        
        tableRendezVous.getSelectionModel().clearSelection();
        selectedRendezVous = null;
        btnModifierRendezVous.setDisable(true);
        btnSupprimerRendezVous.setDisable(true);
    }

    private void populateForm(RendezVous rdv) {
        cbClient.setValue(rdv.getClientNom());
        dpDate.setValue(rdv.getDateRendezVous().toLocalDate());
        cbHeure.setValue(String.format("%02d", rdv.getDateRendezVous().getHour()));
        cbMinute.setValue(String.format("%02d", rdv.getDateRendezVous().getMinute()));
        cbTypeRendezVous.setValue(rdv.getTypeRendezVous());
        txtDescription.setText(rdv.getDescription());
        cbStatut.setValue(rdv.getStatut());
    }

    private boolean validateForm() {
        if (cbClient.getValue() == null || cbClient.getValue().isEmpty()) {
            showAlert("Erreur de validation", "Veuillez sélectionner un client.");
            return false;
        }
        if (dpDate.getValue() == null) {
            showAlert("Erreur de validation", "Veuillez sélectionner une date.");
            return false;
        }
        if (cbHeure.getValue() == null) {
            showAlert("Erreur de validation", "Veuillez sélectionner une heure.");
            return false;
        }
        if (cbMinute.getValue() == null) {
            showAlert("Erreur de validation", "Veuillez sélectionner les minutes.");
            return false;
        }
        if (cbTypeRendezVous.getValue() == null || cbTypeRendezVous.getValue().isEmpty()) {
            showAlert("Erreur de validation", "Veuillez sélectionner un type de rendez-vous.");
            return false;
        }
        if (cbStatut.getValue() == null || cbStatut.getValue().isEmpty()) {
            showAlert("Erreur de validation", "Veuillez sélectionner un statut.");
            return false;
        }
        return true;
    }

    private void applyFilters() {
        List<RendezVous> filtered = new ArrayList<>(rendezVousList);

        // Filtre par statut
        if (filterStatut.getValue() != null && !filterStatut.getValue().equals("Tous")) {
            filtered = filtered.stream()
                    .filter(rdv -> rdv.getStatut().equals(filterStatut.getValue()))
                    .collect(Collectors.toList());
        }

        // Filtre par date
        if (filterDate.getValue() != null) {
            filtered = filtered.stream()
                    .filter(rdv -> rdv.getDateRendezVous().toLocalDate().equals(filterDate.getValue()))
                    .collect(Collectors.toList());
        }

        filteredList.setAll(filtered);
    }

    private void updateStatistics() {
        int total = rendezVousList.size();
        long today = rendezVousList.stream()
                .filter(rdv -> rdv.getDateRendezVous().toLocalDate().equals(LocalDate.now()))
                .count();
        long pending = rendezVousList.stream()
                .filter(rdv -> "EN_ATTENTE".equals(rdv.getStatut()))
                .count();
        long confirmed = rendezVousList.stream()
                .filter(rdv -> "CONFIRME".equals(rdv.getStatut()))
                .count();

        totalRendezVousLabel.setText(String.valueOf(total));
        todayRendezVousLabel.setText(String.valueOf(today));
        pendingRendezVousLabel.setText(String.valueOf(pending));
        confirmedRendezVousLabel.setText(String.valueOf(confirmed));
    }

    private void updateCurrentDate() {
        lblCurrentDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
    }

    private int getNextId() {
        return rendezVousList.stream()
                .mapToInt(RendezVous::getId)
                .max()
                .orElse(0) + 1;
    }

    private void handleLogout() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Déconnexion");
        confirmation.setHeaderText("Confirmer la déconnexion");
        confirmation.setContentText("Êtes-vous sûr de vouloir vous déconnecter?");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            // Ici, vous pourrez ajouter la logique de déconnexion
            showAlert("Information", "Déconnexion effectuée");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Classe interne pour représenter un Rendez-vous
    public static class RendezVous {
        private int id;
        private String clientNom;
        private LocalDateTime dateRendezVous;
        private String typeRendezVous;
        private String description;
        private String statut;

        public RendezVous(int id, String clientNom, LocalDateTime dateRendezVous, 
                         String typeRendezVous, String description, String statut) {
            this.id = id;
            this.clientNom = clientNom;
            this.dateRendezVous = dateRendezVous;
            this.typeRendezVous = typeRendezVous;
            this.description = description;
            this.statut = statut;
        }

        // Getters et Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public String getClientNom() { return clientNom; }
        public void setClientNom(String clientNom) { this.clientNom = clientNom; }

        public LocalDateTime getDateRendezVous() { return dateRendezVous; }
        public void setDateRendezVous(LocalDateTime dateRendezVous) { this.dateRendezVous = dateRendezVous; }

        public String getTypeRendezVous() { return typeRendezVous; }
        public void setTypeRendezVous(String typeRendezVous) { this.typeRendezVous = typeRendezVous; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getStatut() { return statut; }
        public void setStatut(String statut) { this.statut = statut; }
    }
}