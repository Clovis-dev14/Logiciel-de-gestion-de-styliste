package com.mycompany.logiciel.projetlogiciel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        try {
            System.out.println("[DEBUG] Chargement FXML Login.fxml");

            // Charger uniquement Login.fxml au démarrage
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/Login.fxml"));

            // Créer la scène
            Scene scene = new Scene(root);

            // Configuration de la fenêtre
            stage.setTitle("Tailleur Pro - Connexion");
            stage.setScene(scene);
            stage.setResizable(true);
            stage.setMinWidth(800);
            stage.setMinHeight(600);
            stage.centerOnScreen();
            
            // Afficher la fenêtre
            stage.show();

            System.out.println("[SUCCESS] Application lancée avec succès !");
        } catch (Exception e) {
            System.err.println("[ERREUR] Échec de chargement du FXML:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        System.out.println("🚀 Démarrage de Tailleur Pro...");
        launch();
    }
}
