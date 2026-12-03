package com.agriflex.projet.controller;

import java.io.IOException;

import com.agriflex.projet.model.Utilisateur;
import com.agriflex.projet.service.AuthService;
import com.agriflex.projet.util.DatabaseException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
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

        try {
            boolean valide = authService.validerOTP(telephone, codeSaisi);
            if (valide) {
                String nomAffichage = (utilisateurEnCours != null && utilisateurEnCours.getNom() != null)
                        ? utilisateurEnCours.getPrenom() + " " + utilisateurEnCours.getNom()
                        : telephone;
                afficherAlerte(Alert.AlertType.INFORMATION, "Succès",
                        "Bienvenue " + nomAffichage + " !");

                String role = (utilisateurEnCours != null && utilisateurEnCours.getRole() != null)
                        ? utilisateurEnCours.getRole().toUpperCase()
                        : "CANDIDAT";

                Stage stage = (Stage) txtCodeOtp.getScene().getWindow();

                if (role.contains("RECRUTEUR") || role.contains("ENTREPRISE") || role.contains("ADMIN")) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/espace_recruteur.fxml"));
                    Parent root = loader.load();
                    MissionController controller = loader.getController();
                    controller.initData(utilisateurEnCours);
                    stage.setScene(new Scene(root));
                    stage.setTitle("AgriFlex — Espace Recruteur");
                } else {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/espace_candidat.fxml"));
                    Parent root = loader.load();
                    CandidatController controller = loader.getController();
                    if (utilisateurEnCours != null) {
                        controller.initData(utilisateurEnCours);
                    }
                    stage.setScene(new Scene(root));
                    stage.setTitle("AgriFlex — Espace Candidat");
                }
                stage.centerOnScreen();
                stage.show();
            } else {
                afficherAlerte(Alert.AlertType.ERROR, "Code invalide",
                        "Le code OTP saisi est incorrect, expiré ou déjà utilisé.");
            }
        } catch (DatabaseException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur base de données", e.getMessage());
        } catch (IOException e) {
            e.printStackTrace();
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir l'Espace Candidat.");
        }
    }
    @FXML
     private void handleRetourAccueil(javafx.event.ActionEvent event) {
        try {
            javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/accueil.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setTitle("AgriFlex — Accueil");
            stage.setScene(new javafx.scene.Scene(root));
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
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