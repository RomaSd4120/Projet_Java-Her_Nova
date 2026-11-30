package com.agriflex.projet.controller;

import com.agriflex.projet.dao.TravailleurDAO;
import com.agriflex.projet.model.Travailleur;
import com.agriflex.projet.model.Utilisateur;
import com.agriflex.projet.util.Singleton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class InscriptionController {

    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtCine;
    @FXML private TextField txtTelephone;
    @FXML private Label lblErreur;

    private final TravailleurDAO travailleurDAO = new TravailleurDAO();

    @FXML
    private void handleInscription(ActionEvent event) {
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();
        String cine = txtCine.getText().trim().toUpperCase();
        String tel = txtTelephone.getText().trim();

        if (nom.isEmpty() || prenom.isEmpty() || cine.isEmpty() || tel.isEmpty()) {
            afficherErreur("Veuillez remplir tous les champs obligatoires (*).");
            return;
        }

        Connection conn = Singleton.getConnection();
        if (conn == null) {
            afficherErreur("Erreur de connexion à la base de données.");
            return;
        }

        try {
            // 1. Vérifier si le CINE ou téléphone existe déjà
            String checkSql = "SELECT id_utilisateur FROM utilisateur WHERE cin = ? OR telephone = ?";
            try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
                psCheck.setString(1, cine);
                psCheck.setString(2, tel);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        afficherErreur("Un compte existe déjà avec ce CINE ou ce numéro de téléphone.");
                        return;
                    }
                }
            }

            // 2. Insérer le nouvel utilisateur (avec mot_de_passe_hashe et email par défaut)
            int idUtilisateur = -1;
            java.sql.DatabaseMetaData meta = conn.getMetaData();
            java.util.Set<String> cols = new java.util.HashSet<>();
            try (ResultSet rsCols = meta.getColumns(null, null, "utilisateur", null)) {
                while (rsCols.next()) {
                    cols.add(rsCols.getString("COLUMN_NAME").toLowerCase());
                }
            }

            StringBuilder colNames = new StringBuilder("nom, prenom, cin, telephone");
            StringBuilder placeholders = new StringBuilder("?, ?, ?, ?");
            java.util.List<String> values = new java.util.ArrayList<>(java.util.List.of(nom, prenom, cine, tel));

            if (cols.contains("email")) {
                colNames.append(", email");
                placeholders.append(", ?");
                values.add(cine.toLowerCase() + "@agriflex.ma");
            }
            if (cols.contains("mot_de_passe_hashe")) {
                colNames.append(", mot_de_passe_hashe");
                placeholders.append(", ?");
                values.add("1234");
            } else if (cols.contains("mot_de_passe")) {
                colNames.append(", mot_de_passe");
                placeholders.append(", ?");
                values.add("1234");
            } else if (cols.contains("password")) {
                colNames.append(", password");
                placeholders.append(", ?");
                values.add("1234");
            }
            if (cols.contains("role")) {
                colNames.append(", role");
                placeholders.append(", ?");
                values.add("CANDIDAT");
            }

            String insertUser = "INSERT INTO utilisateur (" + colNames + ") VALUES (" + placeholders + ")";
            try (PreparedStatement psUser = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS)) {
                for (int i = 0; i < values.size(); i++) {
                    psUser.setString(i + 1, values.get(i));
                }
                psUser.executeUpdate();
                try (ResultSet keys = psUser.getGeneratedKeys()) {
                    if (keys.next()) {
                        idUtilisateur = keys.getInt(1);
                    }
                }
            }
            // 3. Créer la fiche Travailleur (avec une région initiale valide que le candidat modifiera dans son espace)
            int defaultRegionId = 1;
            try (PreparedStatement psReg = conn.prepareStatement("SELECT id_region FROM region LIMIT 1");
                 ResultSet rsReg = psReg.executeQuery()) {
                if (rsReg.next()) {
                    defaultRegionId = rsReg.getInt(1);
                }
            }

            Travailleur travailleur = new Travailleur(idUtilisateur, defaultRegionId, "", "", "1", true);
            travailleurDAO.create(travailleur);

            // 4. Ouvrir directement l'Espace Candidat connecté
            Utilisateur userObj = new Utilisateur();
            userObj.setIdUtilisateur(idUtilisateur);
            userObj.setNom(nom);
            userObj.setPrenom(prenom);
            userObj.setTelephone(tel);
            userObj.setRole("CANDIDAT");

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/espace_candidat.fxml"));
            Parent root = loader.load();
            CandidatController controller = loader.getController();
            controller.initData(userObj);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("AgriFlex — Espace Candidat");
            stage.setScene(new Scene(root));
            stage.centerOnScreen();

        } catch (Exception e) {
            e.printStackTrace();
            afficherErreur("Erreur lors de l'inscription : " + e.getMessage());
        }
    }

    @FXML
    private void handleAllerLogin(ActionEvent event) {
        naviguer(event, "/login.fxml", "AgriFlex — Connexion");
    }

    @FXML
    private void handleRetourAccueil(ActionEvent event) {
        naviguer(event, "/accueil.fxml", "AgriFlex — Accueil");
    }

    private void naviguer(ActionEvent event, String fxml, String titre) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle(titre);
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void afficherErreur(String msg) {
        lblErreur.setText("⚠ " + msg);
        lblErreur.setVisible(true);
        lblErreur.setManaged(true);
    }
}