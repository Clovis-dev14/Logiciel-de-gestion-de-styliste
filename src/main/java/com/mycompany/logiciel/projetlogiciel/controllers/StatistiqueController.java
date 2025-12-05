package com.mycompany.logiciel.projetlogiciel.controllers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class StatistiqueController implements Initializable {
    
 
    
    // Navigation buttons
    @FXML private Button btnDashboard;
    @FXML private Button btnClients;
    @FXML private Button btnMesures;
    @FXML private Button btnCommandes;
    @FXML private Button btnPaiements;
    @FXML private Button btnStats;
    @FXML private Button btnNotifications;
    @FXML private Button btnLogout;
    @FXML private Button btnRdv;
    
    // Controls
    @FXML private ComboBox<String> cbPeriode;
    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;
    @FXML private Button btnActualiser;
    @FXML private Button btnExporterRapport;
    @FXML private Label lblCurrentDate;
    
    // KPI Labels
    @FXML private Label lblChiffreAffaires;
    @FXML private Label lblEvolutionCA;
    @FXML private Label lblTotalCommandesKPI;
    @FXML private Label lblEvolutionCommandes;
    @FXML private Label lblNouveauxClients;
    @FXML private Label lblEvolutionClients;
    @FXML private Label lblPanierMoyen;
    @FXML private Label lblEvolutionPanier;
    @FXML private Label lblTauxLivraison;
    @FXML private Label lblEvolutionTaux;
    
    // Charts
    @FXML private LineChart<String, Number> chartRevenus;
    @FXML private CategoryAxis xAxisRevenus;
    @FXML private NumberAxis yAxisRevenus;
    @FXML private PieChart chartCommandes;
    @FXML private BarChart<String, Number> chartTopClients;
    @FXML private CategoryAxis xAxisClients;
    @FXML private NumberAxis yAxisClients;
    @FXML private PieChart chartPaiements;
    @FXML private BarChart<String, Number> chartDelais;
    @FXML private CategoryAxis xAxisDelais;
    @FXML private NumberAxis yAxisDelais;
    
    // Tables
    @FXML private TableView<PerformanceMensuelle> tablePerformanceMensuelle;
    @FXML private TableColumn<PerformanceMensuelle, String> colMois;
    @FXML private TableColumn<PerformanceMensuelle, Integer> colCommandesMois;
    @FXML private TableColumn<PerformanceMensuelle, String> colRevenusMois;
    @FXML private TableColumn<PerformanceMensuelle, String> colPanierMoyenMois;
    
    // Délais labels
    @FXML private Label lblDelaiMoyen;
    @FXML private Label lblCommandesRetard;
    @FXML private Label lblCommandesHeure;
    
    // Alertes labels
    @FXML private Label lblAlerteRetard;
    @FXML private Label lblRecommandationFideles;
    @FXML private Label lblOpportunite;
    
    // Résumé labels
    @FXML private Label lblPointFort1;
    @FXML private Label lblPointFort2;
    @FXML private Label lblPointFort3;
    @FXML private Label lblAmelioration1;
    @FXML private Label lblAmelioration2;
    @FXML private Label lblAmelioration3;
    @FXML private Label lblObjectif1;
    @FXML private Label lblObjectif2;
    @FXML private Label lblObjectif3;
    
    // ==================== DATA CLASSES ====================
    
    public static class PerformanceMensuelle {
        private String mois;
        private Integer commandes;
        private String revenus;
        private String panierMoyen;
        
        public PerformanceMensuelle(String mois, Integer commandes, String revenus, String panierMoyen) {
            this.mois = mois;
            this.commandes = commandes;
            this.revenus = revenus;
            this.panierMoyen = panierMoyen;
        }
        
        // Getters
        public String getMois() { return mois; }
        public Integer getCommandes() { return commandes; }
        public String getRevenus() { return revenus; }
        public String getPanierMoyen() { return panierMoyen; }
        
        // Setters
        public void setMois(String mois) { this.mois = mois; }
        public void setCommandes(Integer commandes) { this.commandes = commandes; }
        public void setRevenus(String revenus) { this.revenus = revenus; }
        public void setPanierMoyen(String panierMoyen) { this.panierMoyen = panierMoyen; }
    }
    
    // ==================== INITIALIZATION ====================
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupCurrentDate();
        setupNavigationButtons();
        setupControls();
        setupCharts();
        setupTable();
        loadStatisticsData();
        
        System.out.println("StatistiqueController initialisé avec succès !");
    }
    
    private void setupCurrentDate() {
        if (lblCurrentDate != null) {
            String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH));
            lblCurrentDate.setText(currentDate);
        }
    }
    
    private void setupControls() {
        // Setup période ComboBox
        if (cbPeriode != null) {
            cbPeriode.setItems(FXCollections.observableArrayList(
                "7 derniers jours", "30 derniers jours", "3 derniers mois", 
                "6 derniers mois", "Cette année", "Année dernière", "Personnalisé"
            ));
            cbPeriode.setValue("30 derniers jours");
        }
        
        // Setup date pickers
        if (dateDebut != null) {
            dateDebut.setValue(LocalDate.now().minusMonths(1));
        }
        if (dateFin != null) {
            dateFin.setValue(LocalDate.now());
        }
        
        // Setup buttons
        if (btnActualiser != null) {
            btnActualiser.setOnAction(e -> actualiserDonnees());
        }
        if (btnExporterRapport != null) {
            btnExporterRapport.setOnAction(e -> exporterRapport());
        }
    }
    
    // ==================== NAVIGATION ====================
    
    private void setupNavigationButtons() {
        if (btnDashboard != null) {
            btnDashboard.setOnAction(e -> navigateTo("dashboard.fxml", "Tableau de Bord"));
        }
        if (btnClients != null) {
            btnClients.setOnAction(e -> navigateTo("client.fxml", "Gestion des Clients"));
        }
        if (btnMesures != null) {
            btnMesures.setOnAction(e -> navigateTo("mesure.fxml", "Gestion des Mesures"));
        }
        if (btnCommandes != null) {
            btnCommandes.setOnAction(e -> navigateTo("commande.fxml", "Gestion des Commandes"));
        }
        if (btnPaiements != null) {
            btnPaiements.setOnAction(e -> navigateTo("paiement.fxml", "Gestion des Paiements"));
        }
        if (btnRdv != null) {
            btnRdv.setOnAction(e -> navigateTo("rendezvous.fxml", "Gestion des Rdv"));
        } 
        if (btnLogout != null) {
            btnLogout.setOnAction(e -> logout());
        }
        if (btnNotifications != null) {
            btnNotifications.setOnAction(e -> showNotifications());
        }
    }
    
    private void navigateTo(String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlFile));
            Parent root = loader.load();
            
            Stage stage = (Stage) btnDashboard.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle(title + " - TAILLEUR PRO");
            
            System.out.println("Navigation vers " + fxmlFile + " réussie !");
            
        } catch (IOException e) {
            System.err.println("Erreur lors de la navigation vers " + fxmlFile + ": " + e.getMessage());
            showAlert("Erreur", "Impossible d'ouvrir la page " + title, Alert.AlertType.ERROR);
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

    private void showNotifications() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notifications");
        alert.setHeaderText("Notifications récentes");
        alert.setContentText("• 3 nouvelles commandes\n• 2 paiements reçus\n• 1 commande en retard");
        alert.showAndWait();
    }
    

    
    private void setupCharts() {
        setupRevenusChart();
        setupCommandesChart();
        setupTopClientsChart();
        setupPaiementsChart();
        setupDelaisChart();
    }
    
    private void setupRevenusChart() {
        if (chartRevenus != null && xAxisRevenus != null && yAxisRevenus != null) {
            chartRevenus.setTitle("Évolution du Chiffre d'Affaires (6 derniers mois)");
            chartRevenus.setLegendVisible(false);
            
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Revenus");
            
            // Données fictives réalistes
            series.getData().add(new XYChart.Data<>("Jan 2025", 850000));
            series.getData().add(new XYChart.Data<>("Fév 2025", 920000));
            series.getData().add(new XYChart.Data<>("Mar 2025", 1100000));
            series.getData().add(new XYChart.Data<>("Avr 2025", 1050000));
            series.getData().add(new XYChart.Data<>("Mai 2025", 1250000));
            series.getData().add(new XYChart.Data<>("Juin 2025", 1350000));
            
            chartRevenus.getData().add(series);
        }
    }
    
    private void setupCommandesChart() {
        if (chartCommandes != null) {
            chartCommandes.setTitle("Répartition des Commandes par Statut");
            
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("Terminées (65%)", 65),
                new PieChart.Data("En Cours (25%)", 25),
                new PieChart.Data("En Retard (10%)", 10)
            );
            
            chartCommandes.setData(pieChartData);
            chartCommandes.setLegendVisible(true);
        }
    }
    
    private void setupTopClientsChart() {
        if (chartTopClients != null && xAxisClients != null && yAxisClients != null) {
            chartTopClients.setTitle("Top 10 Clients (Nombre de commandes)");
            chartTopClients.setLegendVisible(false);
            
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Commandes");
            
            // Top clients fictifs
            series.getData().add(new XYChart.Data<>("Diallo M.", 12));
            series.getData().add(new XYChart.Data<>("Touré A.", 10));
            series.getData().add(new XYChart.Data<>("Kone S.", 9));
            series.getData().add(new XYChart.Data<>("Bah F.", 8));
            series.getData().add(new XYChart.Data<>("Camara I.", 7));
            series.getData().add(new XYChart.Data<>("Sylla M.", 6));
            series.getData().add(new XYChart.Data<>("Barry O.", 6));
            series.getData().add(new XYChart.Data<>("Keita L.", 5));
            series.getData().add(new XYChart.Data<>("Sow A.", 5));
            series.getData().add(new XYChart.Data<>("Baldé K.", 4));
            
            chartTopClients.getData().add(series);
        }
    }
    
    private void setupPaiementsChart() {
        if (chartPaiements != null) {
            chartPaiements.setTitle("Méthodes de Paiement Préférées");
            
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("Espèces (45%)", 45),
                new PieChart.Data("Mobile Money (35%)", 35),
                new PieChart.Data("Virement (15%)", 15),
                new PieChart.Data("Carte (5%)", 5)
            );
            
            chartPaiements.setData(pieChartData);
            chartPaiements.setLegendVisible(true);
        }
    }
    
    private void setupDelaisChart() {
        if (chartDelais != null && xAxisDelais != null && yAxisDelais != null) {
            chartDelais.setTitle("Analyse des Délais de Livraison");
            chartDelais.setLegendVisible(false);
            
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Commandes");
            
            series.getData().add(new XYChart.Data<>("En avance", 15));
            series.getData().add(new XYChart.Data<>("À l'heure", 68));
            series.getData().add(new XYChart.Data<>("1-3j retard", 12));
            series.getData().add(new XYChart.Data<>("3-7j retard", 4));
            series.getData().add(new XYChart.Data<>("+7j retard", 1));
            
            chartDelais.getData().add(series);
        }
    }
    
    // ==================== TABLE SETUP ====================
    
    private void setupTable() {
        if (tablePerformanceMensuelle != null) {
            // Setup columns
            colMois.setCellValueFactory(new PropertyValueFactory<>("mois"));
            colCommandesMois.setCellValueFactory(new PropertyValueFactory<>("commandes"));
            colRevenusMois.setCellValueFactory(new PropertyValueFactory<>("revenus"));
            colPanierMoyenMois.setCellValueFactory(new PropertyValueFactory<>("panierMoyen"));
            
            // Load data
            ObservableList<PerformanceMensuelle> data = FXCollections.observableArrayList();
            data.add(new PerformanceMensuelle("Janvier 2025", 42, "850,000 FCFA", "20,238 FCFA"));
            data.add(new PerformanceMensuelle("Février 2025", 46, "920,000 FCFA", "20,000 FCFA"));
            data.add(new PerformanceMensuelle("Mars 2025", 55, "1,100,000 FCFA", "20,000 FCFA"));
            data.add(new PerformanceMensuelle("Avril 2025", 52, "1,050,000 FCFA", "20,192 FCFA"));
            data.add(new PerformanceMensuelle("Mai 2025", 62, "1,250,000 FCFA", "20,161 FCFA"));
            data.add(new PerformanceMensuelle("Juin 2025", 67, "1,350,000 FCFA", "20,149 FCFA"));
            
            tablePerformanceMensuelle.setItems(data);
        }
    }
    
    // ==================== DATA LOADING ====================
    
    private void loadStatisticsData() {
        loadKPIs();
        loadDelaisData();
        loadAlertes();
        loadResume();
    }
    
    private void loadKPIs() {
        // KPI Chiffre d'affaires
        if (lblChiffreAffaires != null) {
            lblChiffreAffaires.setText("1,350,000 FCFA");
        }
        if (lblEvolutionCA != null) {
            lblEvolutionCA.setText("+8% vs mois précédent");
        }
        
        // KPI Commandes
        if (lblTotalCommandesKPI != null) {
            lblTotalCommandesKPI.setText("67");
        }
        if (lblEvolutionCommandes != null) {
            lblEvolutionCommandes.setText("+8.1% vs mois précédent");
        }
        
        // KPI Nouveaux clients
        if (lblNouveauxClients != null) {
            lblNouveauxClients.setText("23");
        }
        if (lblEvolutionClients != null) {
            lblEvolutionClients.setText("+15% vs mois précédent");
        }
        
        // KPI Panier moyen
        if (lblPanierMoyen != null) {
            lblPanierMoyen.setText("20,149 FCFA");
        }
        if (lblEvolutionPanier != null) {
            lblEvolutionPanier.setText("-0.6% vs mois précédent");
            lblEvolutionPanier.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 10px; -fx-font-weight: 600;");
        }
        
        // KPI Taux de livraison
        if (lblTauxLivraison != null) {
            lblTauxLivraison.setText("85%");
        }
        if (lblEvolutionTaux != null) {
            lblEvolutionTaux.setText("+3% vs mois précédent");
        }
    }
    
    private void loadDelaisData() {
        if (lblDelaiMoyen != null) {
            lblDelaiMoyen.setText("7.2 jours");
        }
        if (lblCommandesRetard != null) {
            lblCommandesRetard.setText("15%");
        }
        if (lblCommandesHeure != null) {
            lblCommandesHeure.setText("85%");
        }
    }
    
    private void loadAlertes() {
        if (lblAlerteRetard != null) {
            lblAlerteRetard.setText("10 commandes en retard nécessitent votre attention");
        }
        if (lblRecommandationFideles != null) {
            lblRecommandationFideles.setText("5 clients fidèles n'ont pas commandé ce mois");
        }
        if (lblOpportunite != null) {
            lblOpportunite.setText("Le panier moyen a baissé de 0.6% ce mois");
        }
    }
    
    private void loadResume() {
        // Points forts
        if (lblPointFort1 != null) {
            lblPointFort1.setText("• Croissance du CA de +8% ce mois");
        }
        if (lblPointFort2 != null) {
            lblPointFort2.setText("• +15% de nouveaux clients acquis");
        }
        if (lblPointFort3 != null) {
            lblPointFort3.setText("• 85% des commandes livrées à l'heure");
        }
        
        // Points à améliorer
        if (lblAmelioration1 != null) {
            lblAmelioration1.setText("• Réduire le délai moyen de 7.2 à 6 jours");
        }
        if (lblAmelioration2 != null) {
            lblAmelioration2.setText("• Relancer les clients fidèles inactifs");
        }
        if (lblAmelioration3 != null) {
            lblAmelioration3.setText("• Augmenter le panier moyen");
        }
        
        // Objectifs
        if (lblObjectif1 != null) {
            lblObjectif1.setText("• Atteindre 75 commandes le mois prochain");
        }
        if (lblObjectif2 != null) {
            lblObjectif2.setText("• Augmenter le panier moyen à 21,000 FCFA");
        }
        if (lblObjectif3 != null) {
            lblObjectif3.setText("• Réduire les retards à moins de 10%");
        }
    }
    
    // ==================== ACTIONS ====================
    
    private void actualiserDonnees() {
        System.out.println("Actualisation des données...");
        
        // Simuler le chargement
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Actualisation");
        alert.setHeaderText("Données actualisées");
        alert.setContentText("Les statistiques ont été mises à jour avec succès !");
        alert.showAndWait();
        
        // Recharger les données
        loadStatisticsData();
    }
    
    private void exporterRapport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter le rapport statistique");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("PDF Files", "*.pdf"),
            new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"),
            new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        
        Stage stage = (Stage) btnExporterRapport.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);
        
        if (file != null) {
            // Ici vous ajouterez la logique d'export
            showAlert("Export", "Rapport exporté avec succès vers :\n" + file.getAbsolutePath(), Alert.AlertType.INFORMATION);
        }
    }
    
    // ==================== UTILITIES ====================
    
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}