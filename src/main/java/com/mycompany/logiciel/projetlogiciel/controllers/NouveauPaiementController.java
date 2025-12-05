package com.mycompany.logiciel.projetlogiciel.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.stage.Stage;

public class NouveauPaiementController implements Initializable {

    // Header elements
    @FXML private Label lblPaiementId;
    @FXML private Button btnClose;
    
    // Info rapide
    @FXML private Label lblDatePaiement;
    @FXML private Label lblMontantInfo;
    @FXML private Label lblStatutInfo;
    
    // Formulaire principal
    @FXML private ComboBox<String> cbCommande;
    @FXML private Label lblCommandeInfo;
    @FXML private TextField txtClient;
    @FXML private TextField txtMontant;
    @FXML private Label lblMontantFormate;
    @FXML private ComboBox<String> cbMethode;
    @FXML private DatePicker dpDatePaiement;
    @FXML private TextField txtReference;
    @FXML private ComboBox<String> cbStatut;
    @FXML private TextField txtResteAPayer;
    @FXML private TextArea txtNotes;
    
    // Résumé
    @FXML private Label lblResumeCommande;
    @FXML private Label lblResumeClient;
    @FXML private Label lblResumeMontant;
    @FXML private Label lblResumeMethode;
    
    // Boutons
    @FXML private Button btnAnnuler;
    @FXML private Button btnEnregistrer;
    
    // Données simulées (sans BD)
    private ObservableList<Commande> commandesDisponibles = FXCollections.observableArrayList();
    private Commande commandeSelectionnee;
    private int prochainId = 1;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initializeData();
        initializeForm();
        initializeEvents();
        genererNouveauId();
        setDefaultDate();
    }

    private void initializeData() {
        // Simulation des commandes disponibles (normalement depuis BD)
        commandesDisponibles.addAll(
            new Commande("CMD001", "Jean", 25000, "Costume complet", "En cours"),
            new Commande("CMD002", "Marie", 15000, "Robe de soirée", "Terminée"),
            new Commande("CMD003", "Pierre", 30000, "Boubou traditionnel", "En cours"),
            new Commande("CMD004", "Sophie", 20000, "Chemise sur mesure", "Terminée"),
            new Commande("CMD005", "Ahmed", 35000, "Costume mariage", "En cours")
        );
        
        // Remplir la ComboBox des commandes
        ObservableList<String> commandesItems = FXCollections.observableArrayList();
        for (Commande cmd : commandesDisponibles) {
            commandesItems.add(cmd.getNumero() + " - " + cmd.getClient() + " (" + cmd.getMontantFormate() + ")");
        }
        cbCommande.setItems(commandesItems);
    }

    private void initializeForm() {
        // Statut par défaut
        cbStatut.setValue("Payé");
        lblStatutInfo.setText("Payé");
        
        // Date par défaut (aujourd'hui)
        dpDatePaiement.setValue(LocalDate.now());
        
        // Désactiver les champs auto-remplis
        txtClient.setDisable(true);
        txtReference.setDisable(true);
        txtResteAPayer.setDisable(true);
    }

    private void initializeEvents() {
        // Sélection de commande
        cbCommande.setOnAction(e -> onCommandeSelected());
        
        // Changement de montant
        txtMontant.textProperty().addListener((obs, oldVal, newVal) -> {
            onMontantChanged(newVal);
            updateResume();
        });
        
        // Changement de méthode
        cbMethode.setOnAction(e -> updateResume());
        
        // Changement de statut
        cbStatut.setOnAction(e -> {
            lblStatutInfo.setText(cbStatut.getValue());
            updateResume();
        });
        
        // Changement de date
        dpDatePaiement.setOnAction(e -> updateDateInfo());
        
        // Boutons
        btnClose.setOnAction(e -> fermerFenetre());
        btnAnnuler.setOnAction(e -> annulerPaiement());
        btnEnregistrer.setOnAction(e -> enregistrerPaiement());
        
        // Validation en temps réel
        txtMontant.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                txtMontant.setText(newVal.replaceAll("[^\\d]", ""));
            }
        });
    }

    private void genererNouveauId() {
        lblPaiementId.setText("PAY-" + String.format("%03d", prochainId++));
        txtReference.setText("REF-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" + String.format("%03d", prochainId));
    }

    private void setDefaultDate() {
        LocalDate today = LocalDate.now();
        lblDatePaiement.setText(today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    }

    private void onCommandeSelected() {
        String selection = cbCommande.getValue();
        if (selection != null && !selection.isEmpty()) {
            // Extraire le numéro de commande
            String numeroCmd = selection.split(" - ")[0];
            
            // Trouver la commande correspondante
            commandeSelectionnee = commandesDisponibles.stream()
                .filter(cmd -> cmd.getNumero().equals(numeroCmd))
                .findFirst()
                .orElse(null);
                
            if (commandeSelectionnee != null) {
                // Remplir automatiquement les champs
                txtClient.setText(commandeSelectionnee.getClient());
                txtMontant.setText(String.valueOf(commandeSelectionnee.getMontant()));
                
                // Info sur la commande
                lblCommandeInfo.setText("Statut: " + commandeSelectionnee.getStatut() + " | " + commandeSelectionnee.getDescription());
                
                // Calculer le reste à payer (simulation - ici on suppose que c'est le montant total)
                txtResteAPayer.setText(commandeSelectionnee.getMontantFormate());
                
                updateResume();
            }
        }
    }

    private void onMontantChanged(String nouveauMontant) {
        if (nouveauMontant != null && !nouveauMontant.isEmpty()) {
            try {
                double montant = Double.parseDouble(nouveauMontant);
                
                // Formater le montant
                NumberFormat formatter = NumberFormat.getNumberInstance(Locale.FRANCE);
                lblMontantFormate.setText(formatter.format(montant) + " FCFA");
                lblMontantInfo.setText(formatter.format(montant) + " FCFA");
                
                // Calculer le reste à payer
                if (commandeSelectionnee != null) {
                    double reste = commandeSelectionnee.getMontant() - montant;
                    if (reste <= 0) {
                        txtResteAPayer.setText("Soldé");
                        txtResteAPayer.setStyle("-fx-background-color: #dcfce7; -fx-background-radius: 10; -fx-border-color: #16a34a; -fx-text-fill: #166534;");
                    } else {
                        txtResteAPayer.setText(formatter.format(reste) + " FCFA");
                        txtResteAPayer.setStyle("-fx-background-color: #fef3c7; -fx-background-radius: 10; -fx-border-color: #f59e0b; -fx-text-fill: #92400e;");
                    }
                }
            } catch (NumberFormatException e) {
                lblMontantFormate.setText("");
                lblMontantInfo.setText("0 FCFA");
            }
        } else {
            lblMontantFormate.setText("");
            lblMontantInfo.setText("0 FCFA");
        }
    }

    private void updateDateInfo() {
        if (dpDatePaiement.getValue() != null) {
            lblDatePaiement.setText(dpDatePaiement.getValue().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
    }

    private void updateResume() {
        // Mettre à jour le résumé
        lblResumeCommande.setText(commandeSelectionnee != null ? commandeSelectionnee.getNumero() : "-");
        lblResumeClient.setText(txtClient.getText().isEmpty() ? "-" : txtClient.getText());
        lblResumeMontant.setText(lblMontantFormate.getText().isEmpty() ? "0 FCFA" : lblMontantFormate.getText());
        lblResumeMethode.setText(cbMethode.getValue() != null ? cbMethode.getValue() : "-");
    }

private void fermerFenetre() {
    Stage stage = (Stage) btnClose.getScene().getWindow();
    stage.close();
}


    
    private void annulerPaiement() {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Confirmation");
    alert.setHeaderText("Annuler le paiement");
    alert.setContentText("Êtes-vous sûr de vouloir annuler ? Toutes les données saisies seront perdues.");

    alert.showAndWait().ifPresent(response -> {
        if (response == ButtonType.OK) {
            Stage stage = (Stage) btnAnnuler.getScene().getWindow();
            stage.close();
        }
    });
}
    private void enregistrerPaiement() {
        if (validerFormulaire()) {
            // Simulation de l'enregistrement
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText("Paiement enregistré");
            alert.setContentText("Le paiement " + lblPaiementId.getText() + " a été enregistré avec succès !");
            
            alert.showAndWait();
            
            System.out.println("=== NOUVEAU PAIEMENT ENREGISTRÉ ===");
            System.out.println("ID: " + lblPaiementId.getText());
            System.out.println("Commande: " + (commandeSelectionnee != null ? commandeSelectionnee.getNumero() : "Aucune"));
            System.out.println("Client: " + txtClient.getText());
            System.out.println("Montant: " + txtMontant.getText() + " FCFA");
            System.out.println("Méthode: " + cbMethode.getValue());
            System.out.println("Date: " + dpDatePaiement.getValue());
            System.out.println("Statut: " + cbStatut.getValue());
            System.out.println("Référence: " + txtReference.getText());
            System.out.println("Notes: " + txtNotes.getText());
            System.out.println("===================================");
            
            // Réinitialiser pour un nouveau paiement
            reinitialiserFormulaire();
        }
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();
        
        if (cbCommande.getValue() == null || cbCommande.getValue().isEmpty()) {
            erreurs.append("- Veuillez sélectionner une commande\n");
        }
        
        if (txtMontant.getText().isEmpty()) {
            erreurs.append("- Veuillez saisir un montant\n");
        } else {
            try {
                double montant = Double.parseDouble(txtMontant.getText());
                if (montant <= 0) {
                    erreurs.append("- Le montant doit être supérieur à 0\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("- Le montant doit être un nombre valide\n");
            }
        }
        
        if (cbMethode.getValue() == null || cbMethode.getValue().isEmpty()) {
            erreurs.append("- Veuillez choisir une méthode de paiement\n");
        }
        
        if (dpDatePaiement.getValue() == null) {
            erreurs.append("- Veuillez sélectionner une date de paiement\n");
        }
        
        if (cbStatut.getValue() == null || cbStatut.getValue().isEmpty()) {
            erreurs.append("- Veuillez choisir un statut\n");
        }
        
        if (erreurs.length() > 0) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur de validation");
            alert.setHeaderText("Formulaire incomplet");
            alert.setContentText("Veuillez corriger les erreurs suivantes :\n\n" + erreurs.toString());
            alert.showAndWait();
            return false;
        }
        
        return true;
    }

    private void reinitialiserFormulaire() {
        // Réinitialiser tous les champs
        cbCommande.setValue(null);
        txtClient.clear();
        txtMontant.clear();
        cbMethode.setValue(null);
        dpDatePaiement.setValue(LocalDate.now());
        cbStatut.setValue("Payé");
        txtNotes.clear();
        
        // Réinitialiser les labels
        lblCommandeInfo.setText("");
        lblMontantFormate.setText("");
        lblMontantInfo.setText("0 FCFA");
        lblStatutInfo.setText("Payé");
        txtResteAPayer.setText("");
        
        // Réinitialiser le résumé
        lblResumeCommande.setText("-");
        lblResumeClient.setText("-");
        lblResumeMontant.setText("0 FCFA");
        lblResumeMethode.setText("-");
        
        // Générer un nouvel ID
        genererNouveauId();
        setDefaultDate();
        
        commandeSelectionnee = null;
    }

    // Classe interne pour simuler les données de commande (sans BD)
    public static class Commande {
        private String numero;
        private String client;
        private double montant;
        private String description;
        private String statut;

        public Commande(String numero, String client, double montant, String description, String statut) {
            this.numero = numero;
            this.client = client;
            this.montant = montant;
            this.description = description;
            this.statut = statut;
        }

        // Getters
        public String getNumero() { return numero; }
        public String getClient() { return client; }
        public double getMontant() { return montant; }
        public String getDescription() { return description; }
        public String getStatut() { return statut; }
        
        public String getMontantFormate() {
            NumberFormat formatter = NumberFormat.getNumberInstance(Locale.FRANCE);
            return formatter.format(montant) + " FCFA";
        }

        // Setters
        public void setNumero(String numero) { this.numero = numero; }
        public void setClient(String client) { this.client = client; }
        public void setMontant(double montant) { this.montant = montant; }
        public void setDescription(String description) { this.description = description; }
        public void setStatut(String statut) { this.statut = statut; }
    }
}