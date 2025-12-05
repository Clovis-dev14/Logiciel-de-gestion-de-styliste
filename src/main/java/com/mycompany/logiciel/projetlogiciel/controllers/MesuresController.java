package com.mycompany.logiciel.projetlogiciel.controllers;

import com.mycompany.logiciel.projetlogiciel.models.Mesure;
import com.mycompany.logiciel.projetlogiciel.services.MesureService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.*;
import java.util.stream.Collectors;
import java.util.function.Function;


/**
 * Contrôleur pour la gestion complète des mesures de tailleur
 * Gère la saisie, l'affichage, la recherche et l'export des mesures
 */
public class MesuresController implements Initializable {
    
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
    @FXML private TextField txtSearchClient;
    @FXML private Label lblCurrentDate;
    
    // Statistiques
    @FXML private Label lblTotalMesures;
    @FXML private Label lblClientsMesures;
    @FXML private Label lblMesuresSemaine;
    @FXML private Label lblMesuresObsoletes;
    
    // Formulaire de saisie
    @FXML private ComboBox<String> cmbClient;
    @FXML private ComboBox<String> cmbTypeVetement;
    @FXML private ComboBox<String> cmbUnite;
    @FXML private ComboBox<String> cmbAjustement;
    
    // Champs de mesures - Torse
    @FXML private TextField txtTourCou;
    @FXML private TextField txtTourPoitrine;
    @FXML private TextField txtTourTaille;
    @FXML private TextField txtTourHanches;
    @FXML private TextField txtLargeurEpaules;
    @FXML private TextField txtCarrure;
    @FXML private TextField txtTourEncolure;
    
    // Champs de mesures - Bras
    @FXML private TextField txtLongueurBras;
    @FXML private TextField txtLongueurManche;
    @FXML private TextField txtTourBiceps;
    @FXML private TextField txtTourPoignet;
    
    // Champs de mesures - Jambes
    @FXML private TextField txtLongueurJambe;
    @FXML private TextField txtEntrejambe;
    @FXML private TextField txtTourCuisse;
    @FXML private TextField txtTourGenou;
    @FXML private TextField txtTourMollet;
    @FXML private TextField txtTourCheville;
    
    // Champs de mesures - Générales
    @FXML private TextField txtHauteurTotale;
    @FXML private TextField txtLongueurDos;
    @FXML private TextField txtHauteurTaille;
    
    @FXML private TextArea txtNotes;
    
    // Boutons du formulaire
    @FXML private Button btnSaveMesure;
    @FXML private Button btnClearForm;
    
    // Tableau des mesures
    @FXML private TableView<Mesure> tableMesures;
    @FXML private TableColumn<Mesure, Integer> colMesureId;
    @FXML private TableColumn<Mesure, String> colMesureClient;
    @FXML private TableColumn<Mesure, String> colMesureType;
    @FXML private TableColumn<Mesure, LocalDate> colMesureDate;
    @FXML private TableColumn<Mesure, Double> colMesurePoitrine;
    @FXML private TableColumn<Mesure, Double> colMesureTaille;
    @FXML private TableColumn<Mesure, Double> colMesureHanches;
    @FXML private TableColumn<Mesure, Double> colMesureBras;
    @FXML private TableColumn<Mesure, Double> colMesureJambe;
    @FXML private TableColumn<Mesure, String> colMesureStatut;
    @FXML private TableColumn<Mesure, Void> colMesureActions;
    
    // Filtres
    @FXML private ComboBox<String> cmbFilterType;
    @FXML private ComboBox<String> cmbFilterClient;
    @FXML private Button btnExportMesures;
    
    // Actions rapides
    @FXML private Button btnTemplateHomme;
    @FXML private Button btnTemplateFemme;
    @FXML private Button btnTemplateEnfant;
    @FXML private Button btnCompareMesures;
    
    // Listes d'alerte
    @FXML private ListView<String> listClientsSansMesures;
    @FXML private ListView<String> listMesuresObsoletes;
    @FXML private Label lblClientsSansMesures;
    @FXML private Label lblMesuresObsoletesCount;
    
    // Données
    private ObservableList<Mesure> mesures = FXCollections.observableArrayList();
    private FilteredList<Mesure> filteredMesures;
    private int nextId = 1;
    private MesureService mesureService = new MesureService();
    
    // Listes de référence
    private final List<String> clients = Arrays.asList(
        "Traoré", "Martin", "Pierre", "Sophie", 
        "Ouedraogo", "Catherine ", "Philippe", "Nathalie"
    );
    
    private final List<String> typesVetements = Arrays.asList(
        "Costume Homme", "Veste Homme", "Pantalon Homme", "Chemise Homme",
        "Robe Femme", "Veste Femme", "Jupe Femme", "Blouse Femme",
        "Costume Enfant", "Robe Enfant", "Autres"
    );
    
    private final List<String> unites = Arrays.asList("cm", "mm", "pouces");
    private final List<String> ajustements = Arrays.asList("Ajusté", "Normal", "Ample", "Très Ample");
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeComponents();
        initializeTable();
        initializeData();
        setupEventHandlers();
        updateStatistics();
        updateAlertLists();
    }
    
    private void initializeComponents() {
        // Initialiser la date actuelle
        lblCurrentDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
        
        // Remplir les ComboBoxes
        cmbClient.setItems(FXCollections.observableArrayList(clients));
        cmbTypeVetement.setItems(FXCollections.observableArrayList(typesVetements));
        cmbUnite.setItems(FXCollections.observableArrayList(unites));
        cmbAjustement.setItems(FXCollections.observableArrayList(ajustements));
        
        // Valeurs par défaut
        cmbUnite.setValue("cm");
        cmbAjustement.setValue("Normal");
        
        // Filtres
        cmbFilterType.setItems(FXCollections.observableArrayList("Tous", "Costume Homme", "Robe Femme", "Veste", "Pantalon"));
        cmbFilterClient.setItems(FXCollections.observableArrayList("Tous"));
        cmbFilterClient.getItems().addAll(clients);
        cmbFilterType.setValue("Tous");
        cmbFilterClient.setValue("Tous");
        
        // Créer la liste filtrée
        filteredMesures = new FilteredList<>(mesures, p -> true);
        tableMesures.setItems(filteredMesures);
    }
    
    private void initializeTable() {
        // Configuration des colonnes
        colMesureId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colMesureClient.setCellValueFactory(new PropertyValueFactory<>("client"));
        colMesureType.setCellValueFactory(new PropertyValueFactory<>("typeVetement"));
        colMesureDate.setCellValueFactory(new PropertyValueFactory<>("datePrise"));
        colMesurePoitrine.setCellValueFactory(new PropertyValueFactory<>("tourPoitrine"));
        colMesureTaille.setCellValueFactory(new PropertyValueFactory<>("tourTaille"));
        colMesureHanches.setCellValueFactory(new PropertyValueFactory<>("tourHanches"));
        colMesureBras.setCellValueFactory(new PropertyValueFactory<>("longueurBras"));
        colMesureJambe.setCellValueFactory(new PropertyValueFactory<>("longueurJambe"));
        
        // Colonne statut avec style
        colMesureStatut.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getStatut()));
        
        // Colonne actions avec boutons
        colMesureActions.setCellFactory(col -> {
            return new TableCell<Mesure, Void>() {
                private final Button editBtn = new Button("✏️");
                private final Button deleteBtn = new Button("🗑️");
                
                {
                    editBtn.setOnAction(e -> editMesure(getTableView().getItems().get(getIndex())));
                    deleteBtn.setOnAction(e -> deleteMesure(getTableView().getItems().get(getIndex())));
                    
                    editBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-background-radius: 4;");
                    deleteBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-background-radius: 4;");
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        var hbox = new javafx.scene.layout.HBox(5);
                        hbox.getChildren().addAll(editBtn, deleteBtn);
                        setGraphic(hbox);
                    }
                }
            };
        });
    }
    
    private void initializeData() {
        // Données d'exemple
        ajouterMesureExample("Jean BNG", "Costume Homme", 102, 88, 98, 60, 85);
        ajouterMesureExample("Marie SWG", "Robe Femme", 92, 70, 95, 58, 82);
        ajouterMesureExample("Pierre ODG ", "Veste Homme", 108, 95, 105, 62, 87);
        ajouterMesureExample("Sophie ODG", "Blouse Femme", 88, 65, 90, 56, 80);
        
        updateStatistics();
    }
    
    private void ajouterMesureExample(String client, String type, double poitrine, 
                                    double taille, double hanches, double bras, double jambe) {
        Mesure mesure = new Mesure(nextId++, client, type);
        mesure.setTourPoitrine(poitrine);
        mesure.setTourTaille(taille);
        mesure.setTourHanches(hanches);
        mesure.setLongueurBras(bras);
        mesure.setLongueurJambe(jambe);
        mesure.setDatePrise(LocalDate.now().minusDays((int)(Math.random() * 30)));
        mesures.add(mesure);
    }
    
    private void setupEventHandlers() {
        // Navigation
        btnDashboard.setOnAction(e -> navigateTo("/fxml/dashboard.fxml"));
        btnClients.setOnAction(e -> navigateTo("/fxml/client.fxml"));
        btnCommandes.setOnAction(e -> navigateTo("/fxml/commande.fxml"));
        btnPaiements.setOnAction(e -> navigateTo("/fxml/paiement.fxml"));
        btnStats.setOnAction(e -> navigateTo("/fxml/statistique.fxml"));
        btnRdv.setOnAction(e -> navigateTo("/fxml/rendezvous.fxml"));
        btnLogout.setOnAction(e -> logout());
        
        // Formulaire
        btnSaveMesure.setOnAction(e -> saveMesure());
        btnClearForm.setOnAction(e -> clearForm());
        
        // Templates
        btnTemplateHomme.setOnAction(e -> loadTemplateHomme());
        btnTemplateFemme.setOnAction(e -> loadTemplateFemme());
        btnTemplateEnfant.setOnAction(e -> loadTemplateEnfant());
        
        // Actions
        btnExportMesures.setOnAction(e -> exportMesures());
        btnCompareMesures.setOnAction(e -> compareMesures());
        
        // Filtres
        cmbFilterType.setOnAction(e -> applyFilters());
        cmbFilterClient.setOnAction(e -> applyFilters());
        txtSearchClient.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
    }
    
    @FXML
    private void saveMesure() {
        try {
            if (cmbClient.getValue() == null || cmbTypeVetement.getValue() == null) {
                showAlert("Erreur", "Veuillez sélectionner un client et un type de vêtement.");
                return;
            }
            
            Mesure mesure = new Mesure(nextId++, cmbClient.getValue(), cmbTypeVetement.getValue());
            mesure.setUnite(cmbUnite.getValue());
            mesure.setAjustement(cmbAjustement.getValue());
            mesure.setNotes(txtNotes.getText());
            
            // Sauvegarder toutes les mesures
            mesure.setTourCou(parseDouble(txtTourCou.getText()));
            mesure.setTourPoitrine(parseDouble(txtTourPoitrine.getText()));
            mesure.setTourTaille(parseDouble(txtTourTaille.getText()));
            mesure.setTourHanches(parseDouble(txtTourHanches.getText()));
            mesure.setLargeurEpaules(parseDouble(txtLargeurEpaules.getText()));
            mesure.setCarrure(parseDouble(txtCarrure.getText()));
            mesure.setTourEncolure(parseDouble(txtTourEncolure.getText()));
            
            mesure.setLongueurBras(parseDouble(txtLongueurBras.getText()));
            mesure.setLongueurManche(parseDouble(txtLongueurManche.getText()));
            mesure.setTourBiceps(parseDouble(txtTourBiceps.getText()));
            mesure.setTourPoignet(parseDouble(txtTourPoignet.getText()));
            
            mesure.setLongueurJambe(parseDouble(txtLongueurJambe.getText()));
            mesure.setEntrejambe(parseDouble(txtEntrejambe.getText()));
            mesure.setTourCuisse(parseDouble(txtTourCuisse.getText()));
            mesure.setTourGenou(parseDouble(txtTourGenou.getText()));
            mesure.setTourMollet(parseDouble(txtTourMollet.getText()));
            mesure.setTourCheville(parseDouble(txtTourCheville.getText()));
            
            mesure.setHauteurTotale(parseDouble(txtHauteurTotale.getText()));
            mesure.setLongueurDos(parseDouble(txtLongueurDos.getText()));
            mesure.setHauteurTaille(parseDouble(txtHauteurTaille.getText()));
            
            mesures.add(mesure);
            updateStatistics();
            updateAlertLists();
            clearForm();
            showAlert("Succès", "Mesure enregistrée avec succès !");
            
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de la sauvegarde : " + e.getMessage());
        }
    }
    
    private Double parseDouble(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    @FXML
    private void clearForm() {
        cmbClient.setValue(null);
        cmbTypeVetement.setValue(null);
        cmbUnite.setValue("cm");
        cmbAjustement.setValue("Normal");
        
        clearTextField(txtTourCou, txtTourPoitrine, txtTourTaille, txtTourHanches, 
                      txtLargeurEpaules, txtCarrure, txtTourEncolure, txtLongueurBras,
                      txtLongueurManche, txtTourBiceps, txtTourPoignet, txtLongueurJambe,
                      txtEntrejambe, txtTourCuisse, txtTourGenou, txtTourMollet,
                      txtTourCheville, txtHauteurTotale, txtLongueurDos, txtHauteurTaille);
        
        txtNotes.clear();
    }
    
    private void clearTextField(TextField... fields) {
        for (TextField field : fields) {
            field.clear();
        }
    }
    
// REMPLACEZ ces méthodes dans votre MesuresController.java existant

// 1. AMÉLIORER loadTemplateHomme() - Ajouter plus de mesures
private void loadTemplateHomme() {
    clearForm();
    cmbTypeVetement.setValue("Costume Homme");
    cmbUnite.setValue("cm");
    cmbAjustement.setValue("Normal");
    
    // Templates avec TOUTES les mesures (pas juste celles du service)
    txtTourCou.setText("39");
    txtTourPoitrine.setText("102");
    txtTourTaille.setText("88");
    txtTourHanches.setText("98");
    txtLargeurEpaules.setText("45");
    txtCarrure.setText("42");
    txtTourEncolure.setText("39");
    
    txtLongueurBras.setText("60");
    txtLongueurManche.setText("65");
    txtTourBiceps.setText("32");
    txtTourPoignet.setText("17");
    
    txtLongueurJambe.setText("85");
    txtEntrejambe.setText("82");
    txtTourCuisse.setText("58");
    txtTourGenou.setText("38");
    txtTourMollet.setText("36");
    txtTourCheville.setText("24");
    
    txtHauteurTotale.setText("175");
    txtLongueurDos.setText("45");
    txtHauteurTaille.setText("105");
    
    txtNotes.setText("Template standard homme - Ajuster selon le client");
    showAlert("Template", "Template Homme chargé avec succès !");
}

// 2. AMÉLIORER loadTemplateFemme()
private void loadTemplateFemme() {
    clearForm();
    cmbTypeVetement.setValue("Robe Femme");
    cmbUnite.setValue("cm");
    cmbAjustement.setValue("Normal");
    
    txtTourCou.setText("35");
    txtTourPoitrine.setText("92");
    txtTourTaille.setText("70");
    txtTourHanches.setText("95");
    txtLargeurEpaules.setText("38");
    txtCarrure.setText("36");
    txtTourEncolure.setText("35");
    
    txtLongueurBras.setText("58");
    txtLongueurManche.setText("60");
    txtTourBiceps.setText("28");
    txtTourPoignet.setText("15");
    
    txtLongueurJambe.setText("82");
    txtEntrejambe.setText("78");
    txtTourCuisse.setText("55");
    txtTourGenou.setText("35");
    txtTourMollet.setText("33");
    txtTourCheville.setText("22");
    
    txtHauteurTotale.setText("165");
    txtLongueurDos.setText("40");
    txtHauteurTaille.setText("100");
    
    txtNotes.setText("Template standard femme - Ajuster selon la cliente");
    showAlert("Template", "Template Femme chargé avec succès !");
}

// 3. AMÉLIORER loadTemplateEnfant()
private void loadTemplateEnfant() {
    clearForm();
    cmbTypeVetement.setValue("Costume Enfant");
    cmbUnite.setValue("cm");
    cmbAjustement.setValue("Normal");
    
    txtTourCou.setText("28");
    txtTourPoitrine.setText("68");
    txtTourTaille.setText("60");
    txtTourHanches.setText("70");
    txtLargeurEpaules.setText("28");
    txtCarrure.setText("26");
    txtTourEncolure.setText("28");
    
    txtLongueurBras.setText("45");
    txtLongueurManche.setText("48");
    txtTourBiceps.setText("22");
    txtTourPoignet.setText("13");
    
    txtLongueurJambe.setText("65");
    txtEntrejambe.setText("62");
    txtTourCuisse.setText("42");
    txtTourGenou.setText("28");
    txtTourMollet.setText("26");
    txtTourCheville.setText("18");
    
    txtHauteurTotale.setText("135");
    txtLongueurDos.setText("32");
    txtHauteurTaille.setText("78");
    
    txtNotes.setText("Template enfant (8-12 ans) - Ajuster selon l'âge et la taille");
    showAlert("Template", "Template Enfant chargé avec succès !");
}

// 4. REMPLACER la méthode compareMesures() par une version fonctionnelle
private void compareMesures() {
    List<Mesure> selectedMesures = tableMesures.getSelectionModel().getSelectedItems();
    
    if (selectedMesures.size() < 2) {
        showAlert("Information", 
            "Sélectionnez 2 ou plusieurs mesures dans le tableau pour les comparer.\n" +
            "Maintenez Ctrl et cliquez sur les lignes à comparer.");
        return;
    }
    
    if (selectedMesures.size() > 4) {
        showAlert("Information", "Maximum 4 mesures peuvent être comparées à la fois.");
        return;
    }
    
    // Créer fenêtre de comparaison
    StringBuilder comparison = new StringBuilder();
    comparison.append("🔍 COMPARAISON DES MESURES\n");
    comparison.append("=" .repeat(50)).append("\n\n");
    
    // En-têtes du tableau de comparaison
    comparison.append(String.format("%-20s", "MESURE"));
    for (int i = 0; i < selectedMesures.size(); i++) {
        Mesure mesure = selectedMesures.get(i);
        String header = mesure.getClient() + " (" + mesure.getTypeVetement() + ")";
        comparison.append(String.format("%-25s", header.length() > 24 ? header.substring(0, 21) + "..." : header));
    }
    comparison.append("\n").append("-".repeat(20 + (selectedMesures.size() * 25))).append("\n");
    
    // Lignes de comparaison des mesures principales
    addComparisonRow(comparison, "Tour de Poitrine", selectedMesures, Mesure::getTourPoitrine);
    addComparisonRow(comparison, "Tour de Taille", selectedMesures, Mesure::getTourTaille);
    addComparisonRow(comparison, "Tour de Hanches", selectedMesures, Mesure::getTourHanches);
    addComparisonRow(comparison, "Largeur Épaules", selectedMesures, Mesure::getLargeurEpaules);
    addComparisonRow(comparison, "Longueur Bras", selectedMesures, Mesure::getLongueurBras);
    addComparisonRow(comparison, "Longueur Jambe", selectedMesures, Mesure::getLongueurJambe);
    addComparisonRow(comparison, "Entrejambe", selectedMesures, Mesure::getEntrejambe);
    addComparisonRow(comparison, "Hauteur Totale", selectedMesures, Mesure::getHauteurTotale);
    
    // Analyse automatique
    comparison.append("\n📊 ANALYSE AUTOMATIQUE :\n");
    analyzeComparison(comparison, selectedMesures);
    
    // Afficher dans une alerte personnalisée
    Alert compareAlert = new Alert(Alert.AlertType.INFORMATION);
    compareAlert.setTitle("Comparaison des Mesures");
    compareAlert.setHeaderText("Comparaison de " + selectedMesures.size() + " mesures sélectionnées");
    compareAlert.setContentText(comparison.toString());
    compareAlert.getDialogPane().setPrefSize(900, 700);
    compareAlert.showAndWait();
}

// Méthodes utilitaires pour la comparaison
private void addComparisonRow(StringBuilder sb, String measureName, 
                             List<Mesure> mesures, 
                             java.util.function.Function<Mesure, Double> getter) {
    sb.append(String.format("%-20s", measureName));
    for (Mesure mesure : mesures) {
        Double value = getter.apply(mesure);
        String displayValue = (value != null) ? String.format("%.1f cm", value) : "N/A";
        sb.append(String.format("%-25s", displayValue));
    }
    sb.append("\n");
}

private void analyzeComparison(StringBuilder sb, List<Mesure> mesures) {
    // Vérifier les mesures du même client
    Map<String, Long> clientCount = mesures.stream()
        .collect(Collectors.groupingBy(Mesure::getClient, Collectors.counting()));
    
    clientCount.entrySet().stream()
        .filter(entry -> entry.getValue() > 1)
        .forEach(entry -> {
            sb.append("🔄 ").append(entry.getKey())
              .append(" : ").append(entry.getValue())
              .append(" mesures - Évolution temporelle détectée\n");
        });
    
    // Analyser les écarts importants (exemple avec poitrine)
    List<Double> poitrines = mesures.stream()
        .map(Mesure::getTourPoitrine)
        .filter(Objects::nonNull)
        .collect(Collectors.toList());
    
    if (poitrines.size() > 1) {
        double min = Collections.min(poitrines);
        double max = Collections.max(poitrines);
        double ecart = max - min;
        
        if (ecart > 10) {
            sb.append("⚠️  Écart important sur tour de poitrine : ")
              .append(String.format("%.1f cm (%.1f → %.1f)\n", ecart, min, max));
        }
    }
    
    // Recommandations
    sb.append("\n💡 RECOMMANDATIONS :\n");
    if (mesures.stream().anyMatch(m -> m.getDatePrise().isBefore(LocalDate.now().minusMonths(6)))) {
        sb.append("• Certaines mesures datent de plus de 6 mois - Envisager une mise à jour\n");
    }
    
    long differentTypes = mesures.stream().map(Mesure::getTypeVetement).distinct().count();
    if (differentTypes > 1) {
        sb.append("• Différents types de vêtements comparés - Tenir compte des spécificités\n");
    }
}
    private void editMesure(Mesure mesure) {
        // Charger les données dans le formulaire
        cmbClient.setValue(mesure.getClient());
        cmbTypeVetement.setValue(mesure.getTypeVetement());
        cmbUnite.setValue(mesure.getUnite());
        cmbAjustement.setValue(mesure.getAjustement());
        txtNotes.setText(mesure.getNotes());
        
        // Charger toutes les mesures
        setTextFieldValue(txtTourCou, mesure.getTourCou());
        setTextFieldValue(txtTourPoitrine, mesure.getTourPoitrine());
        setTextFieldValue(txtTourTaille, mesure.getTourTaille());
        setTextFieldValue(txtTourHanches, mesure.getTourHanches());
        setTextFieldValue(txtLargeurEpaules, mesure.getLargeurEpaules());
        setTextFieldValue(txtCarrure, mesure.getCarrure());
        setTextFieldValue(txtTourEncolure, mesure.getTourEncolure());
        
        setTextFieldValue(txtLongueurBras, mesure.getLongueurBras());
        setTextFieldValue(txtLongueurManche, mesure.getLongueurManche());
        setTextFieldValue(txtTourBiceps, mesure.getTourBiceps());
        setTextFieldValue(txtTourPoignet, mesure.getTourPoignet());
        
        setTextFieldValue(txtLongueurJambe, mesure.getLongueurJambe());
        setTextFieldValue(txtEntrejambe, mesure.getEntrejambe());
        setTextFieldValue(txtTourCuisse, mesure.getTourCuisse());
        setTextFieldValue(txtTourGenou, mesure.getTourGenou());
        setTextFieldValue(txtTourMollet, mesure.getTourMollet());
        setTextFieldValue(txtTourCheville, mesure.getTourCheville());
        
        setTextFieldValue(txtHauteurTotale, mesure.getHauteurTotale());
        setTextFieldValue(txtLongueurDos, mesure.getLongueurDos());
        setTextFieldValue(txtHauteurTaille, mesure.getHauteurTaille());
        
        // Supprimer l'ancienne mesure pour la remplacer
        mesures.remove(mesure);
    }
    
    private void setTextFieldValue(TextField field, Double value) {
        field.setText(value != null ? String.valueOf(value) : "");
    }
    
    private void deleteMesure(Mesure mesure) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la mesure");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer cette mesure ?");
        
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            mesures.remove(mesure);
            updateStatistics();
            updateAlertLists();
            showAlert("Succès", "Mesure supprimée avec succès !");
        }
    }
    
    private void applyFilters() {
        filteredMesures.setPredicate(mesure -> {
            // Filtre par type
            if (cmbFilterType.getValue() != null && !cmbFilterType.getValue().equals("Tous")) {
                if (!mesure.getTypeVetement().toLowerCase().contains(cmbFilterType.getValue().toLowerCase())) {
                    return false;
                }
            }
            
            // Filtre par client
            if (cmbFilterClient.getValue() != null && !cmbFilterClient.getValue().equals("Tous")) {
                if (!mesure.getClient().equals(cmbFilterClient.getValue())) {
                    return false;
                }
            }
            
            // Filtre par recherche textuelle
            if (txtSearchClient.getText() != null && !txtSearchClient.getText().isEmpty()) {
                String searchText = txtSearchClient.getText().toLowerCase();
                if (!mesure.getClient().toLowerCase().contains(searchText)) {
                    return false;
                }
            }
            
            return true;
        });
    }
    
    private void updateStatistics() {
        int totalMesures = mesures.size();
        long clientsMesures = mesures.stream()
                .map(Mesure::getClient)
                .distinct()
                .count();
        
        long mesuresSemaine = mesures.stream()
                .filter(m -> m.getDatePrise().isAfter(LocalDate.now().minusWeeks(1)))
                .count();
        
        long mesuresObsoletes = mesures.stream()
                .filter(Mesure::estObsolete)
                .count();
        
        lblTotalMesures.setText(String.valueOf(totalMesures));
        lblClientsMesures.setText(String.valueOf(clientsMesures));
        lblMesuresSemaine.setText(String.valueOf(mesuresSemaine));
        lblMesuresObsoletes.setText(String.valueOf(mesuresObsoletes));
    }
    
    private void updateAlertLists() {
        // Clients sans mesures
        List<String> clientsAvecMesures = mesures.stream()
                .map(Mesure::getClient)
                .distinct()
                .collect(Collectors.toList());
        
        List<String> clientsSansMesures = clients.stream()
                .filter(client -> !clientsAvecMesures.contains(client))
                .collect(Collectors.toList());
        
        listClientsSansMesures.setItems(FXCollections.observableArrayList(clientsSansMesures));
        lblClientsSansMesures.setText(String.valueOf(clientsSansMesures.size()));
        
        // Mesures obsolètes
        List<String> mesuresObsoletes = mesures.stream()
                .filter(Mesure::estObsolete)
                .map(m -> m.getClient() + " - " + m.getTypeVetement() + " (" + m.getDatePrise() + ")")
                .collect(Collectors.toList());
        
        listMesuresObsoletes.setItems(FXCollections.observableArrayList(mesuresObsoletes));
        lblMesuresObsoletesCount.setText(String.valueOf(mesuresObsoletes.size()));
    }
    

    
    
    
    @FXML
private void exportMesures() {
    try {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter les mesures (CSV)");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv")
        );

        File file = fileChooser.showSaveDialog(btnExportMesures.getScene().getWindow());
        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                
               
                writer.write("ID;CLIENT;TYPE;DATE;POITRINE;TAILLE;HANCHES;EPAULES;BRAS;JAMBE;STATUT;NOTES\n");

         
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                for (Mesure mesure : filteredMesures) {
                    String date = (mesure.getDatePrise() != null) ? mesure.getDatePrise().format(dateFormatter) : "";
                    String notes = mesure.getNotes() != null ? mesure.getNotes().replace("\"", "\"\"") : "";

                    writer.write(String.format(
                        "%d;%s;%s;%s;%.1f;%.1f;%.1f;%.1f;%.1f;%.1f;%s;\"%s\"\n",
                        mesure.getId(),
                        mesure.getClient(),
                        mesure.getTypeVetement(),
                        date,
                        mesure.getTourPoitrine() != null ? mesure.getTourPoitrine() : 0.0,
                        mesure.getTourTaille() != null ? mesure.getTourTaille() : 0.0,
                        mesure.getTourHanches() != null ? mesure.getTourHanches() : 0.0,
                        mesure.getLargeurEpaules() != null ? mesure.getLargeurEpaules() : 0.0,
                        mesure.getLongueurBras() != null ? mesure.getLongueurBras() : 0.0,
                        mesure.getLongueurJambe() != null ? mesure.getLongueurJambe() : 0.0,
                        mesure.getStatut(),
                        notes
                    ));
                }
            }
            showAlert("Succès", "Export CSV créé avec succès : " + file.getAbsolutePath());
        }
    } catch (IOException e) {
        showAlert("Erreur", "Erreur lors de l'export CSV : " + e.getMessage());
    }
}

    
   
    
    private void navigateTo(String fxmlPath) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) btnDashboard.getScene().getWindow();
            stage.setScene(new Scene(view));
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible de charger la page : " + e.getMessage());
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
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}