package com.agriflex.projet.controller;

import com.agriflex.projet.dao.*;
import com.agriflex.projet.model.*;
import com.agriflex.projet.service.AudioService;
import com.agriflex.projet.util.Singleton;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CandidatController {

    @FXML private Label lblNomCandidat;
    @FXML private Label lblSousTitreHeader;

    @FXML private Button btnNavMissions;
    @FXML private Button btnNavProfil;
    @FXML private VBox paneMissions;
    @FXML private VBox paneProfil;

    @FXML private ComboBox<Region> cbRegion;
    @FXML private TextField txtCompetenceLibre;
    @FXML private ListView<String> listCompetences;

    @FXML private TableView<Affectation> tableAffectations;
    @FXML private TableColumn<Affectation, Integer> colIdAffectation;
    @FXML private TableColumn<Affectation, String> colTitreMission;
    @FXML private TableColumn<Affectation, String> colLieuMission;
    @FXML private TableColumn<Affectation, String> colDateHoraire;
    @FXML private TableColumn<Affectation, String> colStatutOffre;

    @FXML private Button btnEnregistrerAudio;
    @FXML private Button btnArreterAudio;
    @FXML private Button btnEcouterAudio;
    @FXML private Label lblStatutAudio;

    private final TravailleurDAO travailleurDAO = new TravailleurDAO();
    private final DisponibiliteDAO disponibiliteDAO = new DisponibiliteDAO();
    private final RegionDAO regionDAO = new RegionDAO();
    private final CompetenceDAO competenceDAO = new CompetenceDAO();
    private final AffectationDAO affectationDAO = new AffectationDAO();

    private Travailleur travailleurActuel;
    private Disponibilite disponibiliteActuelle;
    private final Map<Integer, String[]> infosMissionsCache = new HashMap<>();

    private final AudioService audioService = new AudioService();
    private String cheminFichierAudio;
    private final List<Competence> competencesActuelles = new ArrayList<>();

    @FXML
    public void initialize() {
        colIdAffectation.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getIdAffectation()));

        colTitreMission.setCellValueFactory(data -> {
            String[] info = getInfosMission(data.getValue().getIdMission());
            return new SimpleStringProperty(info[0]);
        });

        colLieuMission.setCellValueFactory(data -> {
            String[] info = getInfosMission(data.getValue().getIdMission());
            return new SimpleStringProperty(info[1]);
        });

        colDateHoraire.setCellValueFactory(data -> {
            String[] info = getInfosMission(data.getValue().getIdMission());
            String dateHoraire = info[2];
            if (dateHoraire == null || dateHoraire.isBlank()) {
                dateHoraire = data.getValue().getDateProposition() != null
                        ? "Proposée le " + data.getValue().getDateProposition()
                        : "À définir";
            }
            return new SimpleStringProperty(dateHoraire);
        });

        colStatutOffre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatut()));
        cbRegion.setItems(FXCollections.observableArrayList(regionDAO.findAll()));

        configurerMenusContextuels();
        handleAfficherMissions();
    }

    // ==================== MENUS CONTEXTUELS (Tâche Membre 5) ====================

    private void configurerMenusContextuels() {
        // 1. Menu contextuel (clic droit) sur le tableau des offres de mission
        if (tableAffectations != null) {
            ContextMenu menuOffres = new ContextMenu();

            MenuItem itemAccepter = new MenuItem("✅ Accepter cette offre de mission");
            itemAccepter.setOnAction(e -> handleAccepterMission());

            MenuItem itemRefuser = new MenuItem("❌ Refuser cette offre de mission");
            itemRefuser.setOnAction(e -> handleRefuserMission());

            menuOffres.getItems().addAll(itemAccepter, new SeparatorMenuItem(), itemRefuser);
            tableAffectations.setContextMenu(menuOffres);
        }

        // 2. Menu contextuel (clic droit) sur la liste des compétences
        if (listCompetences != null) {
            ContextMenu menuComp = new ContextMenu();

            MenuItem itemSupprimer = new MenuItem("🗑️ Supprimer cette compétence");
            itemSupprimer.setOnAction(e -> handleSupprimerCompetence());

            menuComp.getItems().add(itemSupprimer);
            listCompetences.setContextMenu(menuComp);
        }
    }

    // ==================== NAVIGATION SIDEBAR ====================

    @FXML
    private void handleAfficherMissions() {
        paneMissions.setVisible(true);
        paneMissions.setManaged(true);
        paneProfil.setVisible(false);
        paneProfil.setManaged(false);

        btnNavMissions.getStyleClass().setAll("nav-btn-active");
        btnNavProfil.getStyleClass().setAll("nav-btn");
        if (lblSousTitreHeader != null) {
            lblSousTitreHeader.setText("Consultez vos propositions de missions et gérez votre disponibilité");
        }
    }

    @FXML
    private void handleAfficherProfil() {
        paneProfil.setVisible(true);
        paneProfil.setManaged(true);
        paneMissions.setVisible(false);
        paneMissions.setManaged(false);

        btnNavProfil.getStyleClass().setAll("nav-btn-active");
        btnNavMissions.getStyleClass().setAll("nav-btn");
        if (lblSousTitreHeader != null) {
            lblSousTitreHeader.setText("Gérez votre présentation vocale et vos compétences agricoles");
        }
    }

    // ==================== CHARGEMENT DONNÉES CANDIDAT ====================

    public void initData(Utilisateur user) {
        if (lblNomCandidat != null) {
            lblNomCandidat.setText("Bonjour, " + user.getPrenom() + " " + user.getNom());
        }

        this.travailleurActuel = travailleurDAO.findByUtilisateurId(user.getIdUtilisateur());
        if (this.travailleurActuel == null) {
            Travailleur nouveau = new Travailleur(user.getIdUtilisateur(), null, "", "", "1", true);
            travailleurDAO.create(nouveau);
            this.travailleurActuel = travailleurDAO.findByUtilisateurId(user.getIdUtilisateur());
        }

        if (travailleurActuel != null && travailleurActuel.getIdRegion() != null) {
            Region r = regionDAO.findById(travailleurActuel.getIdRegion());
            if (r != null) {
                cbRegion.setValue(r);
            }
        }

        int idCand = (travailleurActuel != null) ? travailleurActuel.getIdCandidat() : 1;
        this.cheminFichierAudio = "audio_profils/candidat_" + idCand + ".wav";
        if (lblStatutAudio != null && new File(cheminFichierAudio).exists()) {
            lblStatutAudio.setText("Note vocale disponible ✅");
            lblStatutAudio.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
        }

        chargerDisponibilite();
        chargerCompetences();
        chargerAffectations();
    }

    private String[] getInfosMission(int idMission) {
        if (infosMissionsCache.containsKey(idMission)) {
            return infosMissionsCache.get(idMission);
        }
        String[] result = new String[]{"Mission #" + idMission, "Non précisée", ""};
        String sql = "SELECT * FROM demande_personnel WHERE id_mission = ?";
        Connection conn = Singleton.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idMission);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String titre = rs.getString("poste");
                        String lieu = rs.getString("lieu");
                        String dateDebut = rs.getString("date_debut");
                        String dateFin = rs.getString("date_fin");
                        result[0] = (titre != null && !titre.isBlank()) ? titre : "Mission #" + idMission;
                        result[1] = (lieu != null && !lieu.isBlank()) ? lieu : "Maroc";
                        if (dateDebut != null) {
                            result[2] = "Du " + dateDebut + (dateFin != null ? " au " + dateFin : "") + " (08h00 - 16h00)";
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        infosMissionsCache.put(idMission, result);
        return result;
    }

    private void chargerDisponibilite() {
        if (travailleurActuel == null) return;
        int idCandidat = travailleurActuel.getIdCandidat();
        List<Disponibilite> disps = disponibiliteDAO.findByTravailleurId(idCandidat);

        if (!disps.isEmpty()) {
            disponibiliteActuelle = disps.get(0);
        } else {
            Disponibilite nouvelle = new Disponibilite(
                    idCandidat, LocalDate.now(), LocalDate.now().plusMonths(3), "Disponible"
            );
            disponibiliteDAO.create(nouvelle);
            List<Disponibilite> recharge = disponibiliteDAO.findByTravailleurId(idCandidat);
            if (!recharge.isEmpty()) {
                disponibiliteActuelle = recharge.get(0);
            }
        }
    }

    @FXML
    private void handleSetDisponible() {
        if (disponibiliteActuelle != null) {
            disponibiliteActuelle.setStatut("Disponible");
            if (disponibiliteDAO.update(disponibiliteActuelle) && travailleurActuel != null) {
                travailleurActuel.setDisponibilite("1");
                travailleurDAO.update(travailleurActuel);
                afficherAlerte(Alert.AlertType.INFORMATION, "Statut mis à jour",
                        "Vous êtes désormais marqué comme Disponible pour recevoir des offres.");
            }
        }
    }

    @FXML
    private void handleSetIndisponible() {
        if (disponibiliteActuelle != null) {
            disponibiliteActuelle.setStatut("Indisponible");
            if (disponibiliteDAO.update(disponibiliteActuelle) && travailleurActuel != null) {
                travailleurActuel.setDisponibilite("0");
                travailleurDAO.update(travailleurActuel);
                afficherAlerte(Alert.AlertType.INFORMATION, "Statut mis à jour",
                        "Vous êtes désormais marqué comme Indisponible.");
            }
        }
    }

    @FXML
    private void handleSaveRegion() {
        Region selected = cbRegion.getValue();
        if (selected == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection requise", "Veuillez choisir une région dans la liste.");
            return;
        }
        if (travailleurActuel != null) {
            travailleurActuel.setIdRegion(selected.getIdRegion());
            if (travailleurDAO.update(travailleurActuel)) {
                afficherAlerte(Alert.AlertType.INFORMATION, "Région mise à jour",
                        "Votre région actuelle est enregistrée : " + selected.getNomRegion());
            } else {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible d'enregistrer la région.");
            }
        }
    }

    // ==================== COMPÉTENCES PAR ICÔNES ====================

    @FXML private void handleAddTomates() { ajouterCompetence("🍅 Récolte de tomates", "Serres & plein champ"); }
    @FXML private void handleAddAgrumes() { ajouterCompetence("🍊 Cueillette des agrumes", "Oranges, clémentines..."); }
    @FXML private void handleAddTracteur() { ajouterCompetence("🚜 Conduite de tracteur", "Labour & transport"); }
    @FXML private void handleAddIrrigation() { ajouterCompetence("💧 Système d'irrigation", "Goutte-à-goutte"); }
    @FXML private void handleAddTaille() { ajouterCompetence("✂ Taille & Entretien", "Arbres fruitiers & vignes"); }
    @FXML private void handleAddPlantation() { ajouterCompetence("🌱 Semis & Plantation", "Maraîchage & pépinière"); }

    @FXML
    private void handleAddCompetenceLibre() {
        String nom = txtCompetenceLibre.getText().trim();
        if (nom.isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Champ vide", "Veuillez saisir le nom d'une compétence avant de l'ajouter.");
            return;
        }
        ajouterCompetence("🌾 " + nom, "Saisie manuelle");
        txtCompetenceLibre.clear();
    }

    private void ajouterCompetence(String nom, String desc) {
        if (travailleurActuel == null) return;
        Competence c = new Competence(nom, desc, travailleurActuel.getIdCandidat());
        if (competenceDAO.create(c)) {
            chargerCompetences();
        }
    }

    private void chargerCompetences() {
        if (travailleurActuel == null) return;
        competencesActuelles.clear();
        competencesActuelles.addAll(competenceDAO.getByTravailleur(travailleurActuel.getIdCandidat()));

        ObservableList<String> items = FXCollections.observableArrayList();
        for (Competence c : competencesActuelles) {
            items.add("✔  " + c.getNomCompetence());
        }
        listCompetences.setItems(items);
    }

    @FXML
    private void handleSupprimerCompetence() {
        int index = listCompetences.getSelectionModel().getSelectedIndex();
        if (index < 0 || index >= competencesActuelles.size()) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection requise",
                    "Veuillez sélectionner une compétence dans la liste pour la supprimer.");
            return;
        }
        Competence cible = competencesActuelles.get(index);
        if (!confirmerAction("Supprimer la compétence",
                "Voulez-vous vraiment retirer '" + cible.getNomCompetence() + "' de votre profil ?")) {
            return;
        }

        if (competenceDAO.delete(cible.getIdCompetence())) {
            chargerCompetences();
            afficherAlerte(Alert.AlertType.INFORMATION, "Compétence supprimée", "La compétence a été retirée de votre profil.");
        } else {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de supprimer cette compétence.");
        }
    }

    // ==================== PROFIL AUDIO / NOTE VOCALE ====================

    @FXML
    private void handleEnregistrerAudio() {
        try {
            if (cheminFichierAudio == null) {
                int idCand = (travailleurActuel != null) ? travailleurActuel.getIdCandidat() : 1;
                cheminFichierAudio = "audio_profils/candidat_" + idCand + ".wav";
            }
            audioService.demarrerEnregistrement(cheminFichierAudio);
            btnEnregistrerAudio.setDisable(true);
            btnArreterAudio.setDisable(false);
            lblStatutAudio.setText("🔴 Enregistrement en cours... Parlez dans le micro");
            lblStatutAudio.setStyle("-fx-text-fill: #d32f2f; -fx-font-weight: bold;");
        } catch (Exception e) {
            lblStatutAudio.setText("Erreur micro : " + e.getMessage());
            afficherAlerte(Alert.AlertType.ERROR, "Erreur microphone", e.getMessage());
        }
    }

    @FXML
    private void handleArreterAudio() {
        audioService.arreterEnregistrement();
        btnEnregistrerAudio.setDisable(false);
        btnArreterAudio.setDisable(true);
        lblStatutAudio.setText("Note vocale enregistrée avec succès ✅");
        lblStatutAudio.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
        sauvegarderCheminAudioEnBase(cheminFichierAudio);
    }

    @FXML
    private void handleEcouterAudio() {
        try {
            audioService.lireAudio(cheminFichierAudio);
            lblStatutAudio.setText("▶ Lecture de votre note vocale...");
            lblStatutAudio.setStyle("-fx-text-fill: #1565c0; -fx-font-weight: bold;");
        } catch (Exception e) {
            lblStatutAudio.setText("Aucune note vocale trouvée (enregistrez d'abord).");
            afficherAlerte(Alert.AlertType.WARNING, "Audio introuvable", "Veuillez d'abord enregistrer votre note vocale.");
        }
    }

    private void sauvegarderCheminAudioEnBase(String chemin) {
        if (travailleurActuel == null) return;
        String sql = "UPDATE travailleur SET chemin_audio = ? WHERE id_candidat = ?";
        Connection conn = Singleton.getConnection();
        if (conn == null) return;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, chemin);
            ps.setInt(2, travailleurActuel.getIdCandidat());
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Erreur sauvegarde chemin_audio : " + e.getMessage());
        }
    }

    // ==================== OFFRES DE MISSION ====================

    private void chargerAffectations() {
        if (travailleurActuel == null) return;
        tableAffectations.setItems(FXCollections.observableArrayList(
                affectationDAO.getByCandidat(travailleurActuel.getIdCandidat())
        ));
    }

    @FXML
    private void handleAccepterMission() {
        Affectation selected = tableAffectations.getSelectionModel().getSelectedItem();
        if (selected == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection requise",
                    "Veuillez sélectionner une offre de mission dans le tableau.");
            return;
        }
        if (!confirmerAction("Accepter la mission",
                "Confirmez-vous votre accord pour participer à cette mission ?")) {
            return;
        }
        if (affectationDAO.updateStatut(selected.getIdAffectation(), "Acceptée")) {
            chargerAffectations();
            afficherAlerte(Alert.AlertType.INFORMATION, "Mission acceptée",
                    "Votre acceptation a bien été transmise à l'exploitation agricole !");
        } else {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de mettre à jour le statut de la mission.");
        }
    }

    @FXML
    private void handleRefuserMission() {
        Affectation selected = tableAffectations.getSelectionModel().getSelectedItem();
        if (selected == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection requise",
                    "Veuillez sélectionner une offre de mission dans le tableau.");
            return;
        }
        if (!confirmerAction("Refuser la mission",
                "Êtes-vous sûr de vouloir refuser cette proposition de mission ?")) {
            return;
        }
        if (affectationDAO.updateStatut(selected.getIdAffectation(), "Refusée")) {
            chargerAffectations();
            afficherAlerte(Alert.AlertType.INFORMATION, "Mission refusée", "L'offre a été marquée comme refusée.");
        } else {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de mettre à jour le statut de la mission.");
        }
    }

    @FXML
    private void handleDeconnexion() {
        if (!confirmerAction("Déconnexion", "Voulez-vous vraiment vous déconnecter de votre espace candidat ?")) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            javafx.scene.Parent root = loader.load();
            javafx.stage.Stage stage = (javafx.stage.Stage) btnNavMissions.getScene().getWindow();
            stage.setTitle("AgriFlex — Connexion");
            stage.setScene(new javafx.scene.Scene(root));
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== DIALOGS CONFIRMATION & ALERTE ====================

    private boolean confirmerAction(String titre, String msg) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}