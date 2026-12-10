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
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField txtCin;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtCodeOtp;

    private final AuthService authService = new AuthService();
    private String telephoneActif;
    private Utilisateur utilisateurEnCours;

    // 1. Appelée au clic sur "Recevoir le code OTP"
    @FXML
    public void handleConnexion() {
        String cin = txtCin != null ? txtCin.getText().trim() : "";
        String telephone = txtTelephone != null ? txtTelephone.getText().trim() : "";

        if (cin.isEmpty() || telephone.isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs requis",
                    "Veuillez saisir votre numéro de CINE et votre numéro de téléphone.");
            return;
        }

        try {
            Utilisateur user = authService.authentifierParCinEtTelephone(cin, telephone);
            if (user != null) {
                this.utilisateurEnCours = user;
                this.telephoneActif = telephone;

                String codeOtp = authService.genererCodeOTP(telephone);
                if (codeOtp == null) {
                    afficherAlerte(Alert.AlertType.ERROR, "Erreur OTP",
                            "Impossible de générer et enregistrer le code OTP.");
                    return;
                }

                afficherAlerte(Alert.AlertType.INFORMATION, "Code SMS envoyé",
                        "Votre code de vérification AgriFlex est : " + codeOtp);
            } else {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur d'authentification",
                        "Aucun compte trouvé avec ce CINE et ce numéro de téléphone.");
            }
        } catch (DatabaseException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur base de données", e.getMessage());
        }
    }

    // 2. Appelée au clic sur "Valider et Accéder à mon espace"
    @FXML
    public void handleValidationOtp() {
        String codeSaisi = txtCodeOtp != null ? txtCodeOtp.getText().trim() : "";
        String telephone = (this.telephoneActif != null && !this.telephoneActif.isBlank())
                ? this.telephoneActif
                : (txtTelephone != null ? txtTelephone.getText().trim() : "");

        if (telephone.isEmpty() || codeSaisi.isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Champ requis",
                    "Veuillez saisir le code OTP reçu.");
            return;
        }

        try {
            boolean valide = authService.validerOTP(telephone, codeSaisi);
            if (!valide) {
                afficherAlerte(Alert.AlertType.ERROR, "Code invalide",
                        "Le code OTP saisi est incorrect, expiré ou déjà utilisé.");
                return;
            }

            String nomAffichage = (utilisateurEnCours != null && utilisateurEnCours.getNom() != null)
                    ? (utilisateurEnCours.getPrenom() != null ? utilisateurEnCours.getPrenom() + " " : "")
                            + utilisateurEnCours.getNom()
                    : telephone;
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès",
                    "Bienvenue " + nomAffichage + " !");

            String role = (utilisateurEnCours != null && utilisateurEnCours.getRole() != null)
                    ? utilisateurEnCours.getRole().trim().toUpperCase()
                    : "";

            Stage stage = (Stage) txtCodeOtp.getScene().getWindow();

            if (role.contains("RECRUTEUR") || role.contains("ENTREPRISE") || role.contains("ADMIN")) {
                URL resource = getClass().getResource("/espace_recruteur.fxml");
                if (resource == null) {
                    afficherAlerte(Alert.AlertType.ERROR, "Fichier introuvable",
                            "FXML introuvable : /espace_recruteur.fxml");
                    return;
                }
                FXMLLoader loader = new FXMLLoader(resource);
                Parent root = loader.load();
                MissionController controller = loader.getController();
                if (controller != null && utilisateurEnCours != null) {
                    controller.initData(utilisateurEnCours);
                }
                stage.setScene(new Scene(root));
                stage.setTitle("AgriFlex — Espace Recruteur");
            } else if (role.contains("CANDIDAT")) {
                URL resource = getClass().getResource("/espace_candidat.fxml");
                if (resource == null) {
                    afficherAlerte(Alert.AlertType.ERROR, "Fichier introuvable",
                            "FXML introuvable : /espace_candidat.fxml");
                    return;
                }
                FXMLLoader loader = new FXMLLoader(resource);
                Parent root = loader.load();
                CandidatController controller = loader.getController();
                if (controller != null && utilisateurEnCours != null) {
                    controller.initData(utilisateurEnCours);
                }
                stage.setScene(new Scene(root));
                stage.setTitle("AgriFlex — Espace Candidat");
            } else {
                afficherAlerte(Alert.AlertType.ERROR, "Rôle non reconnu",
                        "Rôle utilisateur inconnu : " + role);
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
                afficherAlerte(Alert.AlertType.ERROR, "Fichier introuvable",
                        "FXML introuvable : /accueil.fxml");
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