package com.mycompany.logiciel.projetlogiciel.controllers;

import com.mycompany.logiciel.projetlogiciel.models.Commande;
import com.mycompany.logiciel.projetlogiciel.services.CommandeService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ResourceBundle;

public class NouvelleCommandeController implements Initializable {

    // Header
    @FXML private Label lblCommandeId;
    @FXML private Label lblDateCreation;
    @FXML private Label lblDelai;

    // Formulaire principal
    @FXML private ComboBox<String> cbClient;
    @FXML private Label lblClientInfo;
    @FXML private ComboBox<String> cbTypeVetement;
    @FXML private TextArea txtDescription;
    @FXML private DatePicker dpDateLivraison;
    @FXML private Label lblDateWarning;
    @FXML private TextField txtPrix;
    @FXML private Label lblPrixFormate;
    @FXML private CheckBox cbUrgent;
    @FXML private Label lblUrgentInfo;
    @FXML private TextField txtClientId;
    @FXML private TextArea txtNotes;

    // Boutons
    @FXML private Button btnAnnuler;
    @FXML private Button btnEnregistrer;
    @FXML private Button btnClose;

    @FXML private ScrollPane scrollPane;

    private CommandeService commandeService;
    private int nextCommandeId;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        commandeService = new CommandeService();

        // ✅ SUPPRIMER COMPLÈTEMENT TOUS LES MENUS CONTEXTUELS
        supprimerTousLesMenusContextuels();

        initializeForm();
        setupEventHandlers();
        setupAnimations();
        loadClients();
    }

    // ✅ MÉTHODE POUR SUPPRIMER TOUS LES MENUS CONTEXTUELS
    private void supprimerTousLesMenusContextuels() {
        Platform.runLater(() -> {
            // ScrollPane principal
            if (scrollPane != null) {
                scrollPane.setContextMenu(null);
                scrollPane.setOnContextMenuRequested(e -> e.consume());
            }

            // Tous les champs de texte
            if (txtDescription != null) {
                txtDescription.setContextMenu(null);
                txtDescription.setOnContextMenuRequested(e -> e.consume());
            }
            
            if (txtNotes != null) {
                txtNotes.setContextMenu(null);
                txtNotes.setOnContextMenuRequested(e -> e.consume());
            }
            
            if (txtPrix != null) {
                txtPrix.setContextMenu(null);
                txtPrix.setOnContextMenuRequested(e -> e.consume());
            }
            
            if (txtClientId != null) {
                txtClientId.setContextMenu(null);
                txtClientId.setOnContextMenuRequested(e -> e.consume());
            }

            // ComboBox
            if (cbClient != null) {
                cbClient.setContextMenu(null);
                cbClient.setOnContextMenuRequested(e -> e.consume());
            }
            
            if (cbTypeVetement != null) {
                cbTypeVetement.setContextMenu(null);
                cbTypeVetement.setOnContextMenuRequested(e -> e.consume());
            }

            // DatePicker
            if (dpDateLivraison != null) {
                dpDateLivraison.setContextMenu(null);
                dpDateLivraison.setOnContextMenuRequested(e -> e.consume());
            }
        });
    }

    private void initializeForm() {
        // Générer le prochain ID
        nextCommandeId = commandeService.getNextAvailableId();
        lblCommandeId.setText("CMD-" + String.format("%03d", nextCommandeId));
        
        // Date de création
        lblDateCreation.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        
        // Date de livraison minimale (demain)
        dpDateLivraison.setValue(LocalDate.now().plusDays(1));
        
        // Client ID auto
        txtClientId.setText("CLI-" + String.format("%03d", nextCommandeId));
        
        // Info urgence
        lblUrgentInfo.setText("⚡ Priorité élevée, traitement accéléré");
    }

    private void setupEventHandlers() {
        // Navigation
        btnAnnuler.setOnAction(e -> handleAnnuler());
        btnEnregistrer.setOnAction(e -> handleEnregistrer());
        btnClose.setOnAction(e -> handleClose());

        // Calcul délai en temps réel
        dpDateLivraison.setOnAction(e -> calculerDelai());
        dpDateLivraison.valueProperty().addListener((obs, oldVal, newVal) -> calculerDelai());

        // Formatage prix en temps réel
        txtPrix.textProperty().addListener((obs, oldVal, newVal) -> formaterPrix());

        // Info client
        cbClient.setOnAction(e -> afficherInfoClient());

        // Urgence
        cbUrgent.setOnAction(e -> handleUrgentChange());

        // ✅ AJOUT : Support du raccourci Échap pour fermer
        if (scrollPane != null && scrollPane.getScene() != null) {
            scrollPane.getScene().setOnKeyPressed(e -> {
                if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                    handleClose();
                }
            });
        }
    }

    private void setupAnimations() {
        // Animation du titre toutes les 3 secondes
        Timeline timeline = new Timeline(
            new KeyFrame(Duration.seconds(3), e -> {
                if (lblCommandeId.getStyle().contains("1.0")) {
                    lblCommandeId.setStyle(lblCommandeId.getStyle().replace("1.0", "0.8"));
                } else {
                    lblCommandeId.setStyle(lblCommandeId.getStyle().replace("0.8", "1.0"));
                }
            })
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void loadClients() {
        // Simuler des clients existants
        cbClient.setItems(FXCollections.observableArrayList(
            "👤 Jean Baptiste Koné",
            "👩 Marie Ouattara",
            "👨 Pierre Diabaté",
            "👩 Sophie Traoré",
            "👤 Amadou Bamba",
            "👩 Fatou Keita",
            "🆕 + Nouveau client"
        ));
    }

    private void calculerDelai() {
        LocalDate dateLivraison = dpDateLivraison.getValue();
        if (dateLivraison != null) {
            LocalDate aujourd = LocalDate.now();
            long jours = ChronoUnit.DAYS.between(aujourd, dateLivraison);
            
            if (jours < 0) {
                lblDelai.setText("⚠️ RETARD");
                lblDelai.setStyle(lblDelai.getStyle() + "-fx-text-fill: #dc2626;");
                lblDateWarning.setText("⚠️ Cette date est déjà passée !");
            } else if (jours == 0) {
                lblDelai.setText("🔥 AUJOURD'HUI");
                lblDelai.setStyle(lblDelai.getStyle() + "-fx-text-fill: #ea580c;");
                lblDateWarning.setText("🔥 Livraison aujourd'hui même !");
            } else if (jours <= 3) {
                lblDelai.setText("⚡ " + jours + " jour" + (jours > 1 ? "s" : ""));
                lblDelai.setStyle(lblDelai.getStyle() + "-fx-text-fill: #f59e0b;");
                lblDateWarning.setText("⚡ Délai très court, commande urgente recommandée");
            } else if (jours <= 7) {
                lblDelai.setText("📅 " + jours + " jours");
                lblDelai.setStyle(lblDelai.getStyle() + "-fx-text-fill: #2563eb;");
                lblDateWarning.setText("📅 Délai standard pour ce type de commande");
            } else {
                lblDelai.setText("✅ " + jours + " jours");
                lblDelai.setStyle(lblDelai.getStyle() + "-fx-text-fill: #059669;");
                lblDateWarning.setText("✅ Délai confortable pour un travail de qualité");
            }
        }
    }

    private void formaterPrix() {
        String prixText = txtPrix.getText().replaceAll("[^0-9.]", "");
        try {
            if (!prixText.isEmpty()) {
                double prix = Double.parseDouble(prixText);
                lblPrixFormate.setText(String.format("💰 %.0f FCFA", prix));
                
                // Indication selon le montant
                if (prix < 5000) {
                    lblPrixFormate.setText(lblPrixFormate.getText() + " (Petite réparation)");
                } else if (prix < 15000) {
                    lblPrixFormate.setText(lblPrixFormate.getText() + " (Confection simple)");
                } else if (prix < 50000) {
                    lblPrixFormate.setText(lblPrixFormate.getText() + " (Confection standard)");
                } else {
                    lblPrixFormate.setText(lblPrixFormate.getText() + " (Confection premium)");
                }
            } else {
                lblPrixFormate.setText("");
            }
        } catch (NumberFormatException e) {
            lblPrixFormate.setText("❌ Prix invalide");
        }
    }

    private void afficherInfoClient() {
        String client = cbClient.getValue();
        if (client != null && !client.isEmpty()) {
            if (client.equals("🆕 + Nouveau client")) {
                lblClientInfo.setText("➕ Un nouveau profil client sera créé");
                txtClientId.setText("CLI-NEW-" + String.format("%03d", nextCommandeId));
            } else {
                lblClientInfo.setText("✅ Client existant - Historique disponible");
                txtClientId.setText("CLI-" + String.format("%03d", cbClient.getSelectionModel().getSelectedIndex()));
            }
        }
    }

    private void handleUrgentChange() {
        if (cbUrgent.isSelected()) {
            lblUrgentInfo.setText("🚨 URGENT - Priorité maximale, +20% de majoration");
            lblUrgentInfo.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: 700;");
            
            // Recalculer le prix avec majoration
            formaterPrix();
        } else {
            lblUrgentInfo.setText("⚡ Priorité élevée, traitement accéléré");
            lblUrgentInfo.setStyle("-fx-text-fill: #6b7280; -fx-font-weight: 400;");
        }
    }

    @FXML
    private void handleClose() {
        // Fermeture rapide sans confirmation
        Stage stage = (Stage) btnClose.getScene().getWindow();
        stage.close();
    }

 

    @FXML
    private void handleAnnuler() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmer l'annulation");
        confirm.setHeaderText("🤔 Quitter sans enregistrer ?");
        confirm.setContentText("Toutes les données saisies seront perdues.");
        
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Stage stage = (Stage) btnAnnuler.getScene().getWindow();
            stage.close();
        }
    }

    @FXML
    private void handleEnregistrer() {
        if (validerFormulaire()) {
            creerCommande();
            
            // Animation de succès
            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("🎉 Succès !");
            success.setHeaderText("Commande créée avec succès !");
            success.setContentText("Commande N° " + lblCommandeId.getText() + " enregistrée.\n" +
                                 "Client: " + cbClient.getValue() + "\n" +
                                 "Montant: " + lblPrixFormate.getText());
            success.showAndWait();

            // Fermer la fenêtre
            Stage stage = (Stage) btnEnregistrer.getScene().getWindow();
            stage.close();
        }
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();
        
        // Validation client
        if (cbClient.getValue() == null || cbClient.getValue().isEmpty()) {
            erreurs.append("👤 Veuillez sélectionner un client\n");
        }
        
        // Validation description
        if (txtDescription.getText() == null || txtDescription.getText().trim().isEmpty()) {
            erreurs.append("📝 La description est obligatoire\n");
        } else if (txtDescription.getText().trim().length() < 10) {
            erreurs.append("📝 Description trop courte (minimum 10 caractères)\n");
        }
        
        // Validation date
        if (dpDateLivraison.getValue() == null) {
            erreurs.append("📅 Veuillez sélectionner une date de livraison\n");
        } else if (dpDateLivraison.getValue().isBefore(LocalDate.now())) {
            erreurs.append("📅 La date de livraison ne peut pas être dans le passé\n");
        }
        
        // Validation prix
        if (txtPrix.getText() == null || txtPrix.getText().trim().isEmpty()) {
            erreurs.append("💰 Le prix est obligatoire\n");
        } else {
            try {
                double prix = Double.parseDouble(txtPrix.getText().trim());
                if (prix <= 0) {
                    erreurs.append("💰 Le prix doit être supérieur à 0\n");
                } else if (prix > 1000000) {
                    erreurs.append("💰 Prix trop élevé (maximum 1,000,000 FCFA)\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("💰 Prix invalide (nombres uniquement)\n");
            }
        }
        
        if (erreurs.length() > 0) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("❌ Erreurs de validation");
            alert.setHeaderText("Veuillez corriger les erreurs suivantes :");
            alert.setContentText(erreurs.toString());
            alert.showAndWait();
            return false;
        }
        
        return true;
    }

    private void creerCommande() {
        // Créer la nouvelle commande
        Commande nouvelleCommande = new Commande();
        
        // Remplir les données
        nouvelleCommande.setId(nextCommandeId);
        nouvelleCommande.setClientNom(cbClient.getValue().replaceAll("[👤👩👨🆕]", "").trim());
        nouvelleCommande.setDescription(txtDescription.getText().trim());
        nouvelleCommande.setDateCommande(LocalDate.now());
        nouvelleCommande.setDateLivraison(dpDateLivraison.getValue());
        nouvelleCommande.setStatut(Commande.StatutCommande.EN_ATTENTE.getDisplayName());
        nouvelleCommande.setPrix(Double.parseDouble(txtPrix.getText().trim()));
        nouvelleCommande.setNotes(txtNotes.getText());
        nouvelleCommande.setClientId(txtClientId.getText());
        nouvelleCommande.setIsUrgent(cbUrgent.isSelected());
        
        // Enregistrer via le service
        commandeService.addCommande(nouvelleCommande);
        
        // Log pour debug
        System.out.println("🎉 NOUVELLE COMMANDE CRÉÉE :");
        System.out.println("ID: " + nouvelleCommande.getId());
        System.out.println("Client: " + nouvelleCommande.getClientNom());
        System.out.println("Description: " + nouvelleCommande.getDescription());
        System.out.println("Prix: " + nouvelleCommande.getPrix() + " FCFA");
        System.out.println("Date livraison: " + nouvelleCommande.getDateLivraison());
        System.out.println("Urgent: " + nouvelleCommande.getIsUrgent());
        System.out.println("==========================");
    }
}