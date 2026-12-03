package com.agriflex.projet.controller;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class AccueilController {

    @FXML
    private void handleAllerLogin(ActionEvent event) {
        naviguer(event, "/login.fxml", "AgriFlex — Connexion");
    }

    @FXML
    private void handleAllerInscription(ActionEvent event) {
        naviguer(event, "/inscription.fxml", "AgriFlex — Création de compte");
    }

    @FXML
    private void handleEnSavoirPlus(ActionEvent event) {
        naviguer(event, "/en_savoir_plus.fxml", "AgriFlex — En savoir plus");
    }

    @FXML
    private void handleRetourAccueil(Event event) {
        naviguer(event, "/accueil.fxml", "AgriFlex — Accueil");
    }

    private void naviguer(Event event, String fxmlPath, String titre) {
    try {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setTitle(titre);
        stage.setScene(new Scene(root));
        stage.centerOnScreen();
    } catch (IOException e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur de navigation");
        alert.setHeaderText(null);
        alert.setContentText("Impossible de charger la vue : " + fxmlPath);
        alert.showAndWait();
    }
}
}