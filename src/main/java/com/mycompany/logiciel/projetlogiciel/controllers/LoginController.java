package com.mycompany.logiciel.projetlogiciel.controllers;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;

/**
 * Controller pour la page de connexion
 * Gère l'authentification et la navigation vers le dashboard
 */
public class LoginController implements Initializable {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField; // Champ pour mot de passe visible
    @FXML private CheckBox showPasswordCheckBox;  // Case "Afficher mot de passe"
    @FXML private CheckBox rememberMeBox;

    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    // Service d'authentification (peut être remplacé par une vraie DB)
    private AuthenticationService authService;
    
    // Préférences pour "Se souvenir de moi"
    private Preferences prefs;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        authService = new AuthenticationService();
        prefs = Preferences.userNodeForPackage(LoginController.class);
        
        // Charger identifiants sauvegardés
        loadSavedCredentials();
        
        // Synchroniser passwordField et passwordVisibleField
        passwordVisibleField.managedProperty().bind(showPasswordCheckBox.selectedProperty());
        passwordVisibleField.visibleProperty().bind(showPasswordCheckBox.selectedProperty());
        
        passwordField.managedProperty().bind(showPasswordCheckBox.selectedProperty().not());
        passwordField.visibleProperty().bind(showPasswordCheckBox.selectedProperty().not());
        
        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        
        // Animations boutons
        setupButtonAnimations();
        
        // Validation champs
        setupFieldValidation();
        
        // Touche Entrée = connexion
        passwordField.setOnAction(this::handleLogin);
    }
    
    /**
     * Gère la tentative de connexion
     */
    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        // Réinitialiser l'erreur
        hideError();
        
        if (username.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }
        
        loginButton.setDisable(true);
        loginButton.setText("Connexion...");
        
        if (authService.authenticate(username, password)) {
            if (rememberMeBox.isSelected()) {
                saveCredentials(username);
            } else {
                clearSavedCredentials();
            }
            navigateToDashboard();
        } else {
            showError("Nom d'utilisateur ou mot de passe incorrect");
            resetLoginButton();
            shakeWindow();
        }
    }

    /**
     * Navigation vers le dashboard après connexion réussie
     */
    private void navigateToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Dashboard - Gestion Tailleur");
            stage.setMaximized(true);
            
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), root);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
            
        } catch (IOException e) {
            showError("Erreur lors du chargement du dashboard");
            resetLoginButton();
        }
    }

    private void loadSavedCredentials() {
        String savedUsername = prefs.get("username", "");
        if (!savedUsername.isEmpty()) {
            usernameField.setText(savedUsername);
            rememberMeBox.setSelected(true);
            passwordField.requestFocus();
        }
    }

    private void saveCredentials(String username) {
        prefs.put("username", username);
    }

    private void clearSavedCredentials() {
        prefs.remove("username");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabel);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }

    private void hideError() {
        errorLabel.setVisible(false);
    }

    private void resetLoginButton() {
        loginButton.setDisable(false);
        loginButton.setText("Se connecter");
    }

    private void shakeWindow() {
        ScaleTransition shake = new ScaleTransition(Duration.millis(100), loginButton.getParent());
        shake.setFromX(1.0);
        shake.setToX(0.98);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);
        shake.play();
    }

    private void setupButtonAnimations() {
        loginButton.setOnMouseEntered(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), loginButton);
            scale.setToX(1.05);
            scale.setToY(1.05);
            scale.play();
        });
        loginButton.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), loginButton);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
    }

    private void setupFieldValidation() {
        usernameField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (errorLabel.isVisible()) hideError();
        });
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (errorLabel.isVisible()) hideError();
        });
    }

    private void showInformationDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

/**
 * Service d'authentification simple
 */
class AuthenticationService {
    public boolean authenticate(String username, String password) {
        return (username.equals("admin") && password.equals("1234"));
               
    }
}
