package com.agriflex.projet.controller;

import java.io.IOException;
import java.net.URL;

import com.agriflex.projet.model.Utilisateur;
import com.agriflex.projet.service.AuthService;
import com.agriflex.projet.util.DatabaseException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField txtCin;
    @FXML private TextField txtTelephone;
    @FXML private PasswordField txtMotDePasse;

    private final AuthService authService = new AuthService();

    @FXML
    public void handleConnexion(ActionEvent event) {
        String cin = txtCin != null ? txtCin.getText().trim().toUpperCase() : "";
        String telephone = txtTelephone != null ? txtTelephone.getText().trim() : "";
        String motDePasse = txtMotDePasse != null ? txtMotDePasse.getText() : "";

        if (cin.isEmpty() || telephone.isEmpty() || motDePasse.isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs requis",
                    "Veuillez saisir votre numéro de CINE, votre téléphone et votre mot de passe.");
            return;
        }

        try {
            Utilisateur user = authService.authentifierComplet(cin, telephone, motDePasse);
            if (user == null) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur d'authentification",
                        "CINE, numéro de téléphone ou mot de passe incorrect.");
                return;
            }

            String nomAffichage = (user.getPrenom() != null ? user.getPrenom() + " " : "") + user.getNom();
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès",
                    "Bienvenue " + nomAffichage.trim() + " !");

            String role = (user.getRole() != null) ? user.getRole().trim().toUpperCase() : "";
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            if (role.contains("RECRUTEUR") || role.contains("ENTREPRISE") || role.contains("ADMIN")) {
                URL resource = getClass().getResource("/espace_recruteur.fxml");
                if (resource == null) {
                    afficherAlerte(Alert.AlertType.ERROR, "Fichier introuvable", "FXML introuvable : /espace_recruteur.fxml");
                    return;
                }
                FXMLLoader loader = new FXMLLoader(resource);
                Parent root = loader.load();
                MissionController controller = loader.getController();
                if (controller != null) {
                    controller.initData(user);
                }
                stage.setScene(new Scene(root));
                stage.setTitle("AgriFlex — Espace Recruteur");
            } else if (role.contains("CANDIDAT")) {
                URL resource = getClass().getResource("/espace_candidat.fxml");
                if (resource == null) {
                    afficherAlerte(Alert.AlertType.ERROR, "Fichier introuvable", "FXML introuvable : /espace_candidat.fxml");
                    return;
                }
                FXMLLoader loader = new FXMLLoader(resource);
                Parent root = loader.load();
                CandidatController controller = loader.getController();
                if (controller != null) {
                    controller.initData(user);
                }
                stage.setScene(new Scene(root));
                stage.setTitle("AgriFlex — Espace Candidat");
            } else {
                afficherAlerte(Alert.AlertType.ERROR, "Rôle non reconnu", "Rôle utilisateur inconnu : " + role);
                return;
            }

            stage.centerOnScreen();
            stage.show();

        } catch (DatabaseException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur base de données", e.getMessage());
        } catch (IOException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur d'ouverture",
                    "Impossible d'ouvrir l'espace demandé : " + e.getMessage());
        }
    }

    @FXML
    private void handleRetourAccueil(ActionEvent event) {
        try {
            URL resource = getClass().getResource("/accueil.fxml");
            if (resource == null) {
                afficherAlerte(Alert.AlertType.ERROR, "Fichier introuvable", "FXML introuvable : /accueil.fxml");
                return;
            }
            Parent root = FXMLLoader.load(resource);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("AgriFlex — Accueil");
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (IOException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur de navigation",
                    "Impossible de retourner à l'écran d'accueil : " + e.getMessage());
        }
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}