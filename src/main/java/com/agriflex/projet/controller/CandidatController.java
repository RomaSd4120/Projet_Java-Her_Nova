package com.agriflex.projet.controller;

import com.agriflex.projet.dao.*;
import com.agriflex.projet.model.*;
import com.agriflex.projet.service.AudioService;
import com.agriflex.projet.util.Singleton;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public class CandidatController {

    @FXML private Label lblNomCandidat;
    @FXML private Label lblSousTitreHeader;

    @FXML private Button btnNavInfos;
    @FXML private Button btnNavMissions;
    @FXML private Button btnNavProfil;
    @FXML private Button btnNavContrats;
    @FXML private VBox paneInfos;
    @FXML private VBox paneMissions;
    @FXML private VBox paneProfil;
    @FXML private VBox paneContratsConges;
    @FXML private Button btnNavNotifications;
    @FXML private VBox paneNotifications;
    @FXML private TableView<String[]> tableNotifications;
    @FXML private TableColumn<String[], String> colNotifDate;
    @FXML private TableColumn<String[], String> colNotifCanal;
    @FXML private TableColumn<String[], String> colNotifMessage;
    @FXML private TableColumn<String[], String> colNotifStatut;

    // Éléments de la carte Identité et du formulaire dépliable (Mon Profil)
    @FXML private Label lblAvatarInitiales;
    @FXML private Label lblProfilNomComplet;
    @FXML private Label lblProfilRegion;
    @FXML private Label lblProfilTel;
    @FXML private Label lblProfilCin;
    @FXML private Button btnToggleModifierProfil;
    @FXML private VBox boxEditionProfil;
    @FXML private FlowPane paneMesCompetencesProfil;
    @FXML private FlowPane flowCartesNotifications;

    @FXML private TextField txtProfilNom;
    @FXML private TextField txtProfilPrenom;
    @FXML private TextField txtProfilCine;
    @FXML private TextField txtProfilTelephone;
    @FXML private PasswordField txtNouveauMotDePasse;
    @FXML private PasswordField txtConfirmerMotDePasse;

    // Informations complémentaires (Logement, Mobilité, Langues)
    @FXML private ComboBox<String> cbLogement;
    @FXML private ComboBox<String> cbMobilite;
    @FXML private TextField txtLangues;

    // Onglet Contrats & Congés
    @FXML private ComboBox<String> cbTypeContrat;
    @FXML private DatePicker dpCongeDebut;
    @FXML private DatePicker dpCongeFin;
    @FXML private TextField txtMotifConge;
    @FXML private TableView<String[]> tableConges;
    @FXML private TableColumn<String[], String> colCongeDebut;
    @FXML private TableColumn<String[], String> colCongeFin;
    @FXML private TableColumn<String[], String> colCongeMotif;
    @FXML private TableColumn<String[], String> colCongeStatut;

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

    // Éléments FXML ajoutés pour le design WhatsApp
    @FXML private Button btnSupprimerAudio;
    @FXML private Button btnEnvoyerAudio;
    @FXML private Label lblBadgeVocalEnvoye;
    @FXML private HBox boxTimerAudio;
    @FXML private Circle dotEnregistrement;
    @FXML private Label lblTimerAudio;
    @FXML private HBox boxWaveform;
    @FXML private FlowPane flowCapsulesCompetences;
    @FXML private FlowPane flowCartesConges;

    private final TravailleurDAO travailleurDAO = new TravailleurDAO();
    private final DisponibiliteDAO disponibiliteDAO = new DisponibiliteDAO();
    private final RegionDAO regionDAO = new RegionDAO();
    private final CompetenceDAO competenceDAO = new CompetenceDAO();
    private final AffectationDAO affectationDAO = new AffectationDAO();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    private Utilisateur utilisateurActuel;
    private Travailleur travailleurActuel;
    private Disponibilite disponibiliteActuelle;
    private final Map<Integer, String[]> infosMissionsCache = new HashMap<>();

    private final AudioService audioService = new AudioService();
    private String cheminFichierAudio;
    private final List<Competence> competencesActuelles = new ArrayList<>();

    private Timeline waveformTimeline;
    private Timeline timerTimeline;
    private int secondesAudio = 0;
    private final Random randAudio = new Random();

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

        // Initialisation des listes Logement, Mobilité et Type de contrat
        if (cbLogement != null) {
            cbLogement.setItems(FXCollections.observableArrayList(
                    "Logement souhaité sur place",
                    "Autonome (Non requis)",
                    "Logement familial souhaité",
                    "Indifférent (Sur place ou autonome)"
            ));
        }
        if (cbMobilite != null) {
            cbMobilite.setItems(FXCollections.observableArrayList(
                    "Région actuelle uniquement",
                    "Déplacements régionaux",
                    "Mobile sur tout le Maroc"
            ));
        }
        if (cbTypeContrat != null) {
            cbTypeContrat.setItems(FXCollections.observableArrayList(
                    "Saisonnier",
                    "CDD (Contrat à durée déterminée)",
                    "CDI (Contrat à durée indéterminée)",
                    "Journalier / À la tâche"
            ));
        }
        if (tableConges != null) {
            colCongeDebut.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));
            colCongeFin.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[1]));
            colCongeMotif.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[2]));
            colCongeStatut.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[3]));
        }
        if (tableNotifications != null) {
            colNotifDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));
            colNotifCanal.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[1]));
            colNotifMessage.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[2]));
            colNotifStatut.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[3]));
        }

        initialiserOndesSonores();
        configurerMenusContextuels();
        configurerPageNotificationsPleineHauteur();
        configurerCartesOffres();
        placerDisponibiliteEnHaut();
        handleAfficherMissions();
    }

    // ==================== MENUS CONTEXTUELS (Tâche Membre 5) ====================

    private void configurerMenusContextuels() {
        if (tableAffectations != null) {
            ContextMenu menuOffres = new ContextMenu();

            MenuItem itemAccepter = new MenuItem("✅ Accepter cette offre de mission");
            itemAccepter.setOnAction(e -> handleAccepterMission());

            MenuItem itemRefuser = new MenuItem("❌ Refuser cette offre de mission");
            itemRefuser.setOnAction(e -> handleRefuserMission());

            menuOffres.getItems().addAll(itemAccepter, new SeparatorMenuItem(), itemRefuser);
            tableAffectations.setContextMenu(menuOffres);
        }
    }

    // ==================== NAVIGATION SIDEBAR ====================

    @FXML
    public void handleAfficherInfos() {
        setVisibleManaged(paneInfos, true);
        setVisibleManaged(paneMissions, false);
        setVisibleManaged(paneProfil, false);
        setVisibleManaged(paneContratsConges, false);
        setVisibleManaged(paneNotifications, false);

        btnNavInfos.getStyleClass().setAll("nav-btn-active");
        btnNavMissions.getStyleClass().setAll("nav-btn");
        btnNavProfil.getStyleClass().setAll("nav-btn");
        if (btnNavContrats != null) btnNavContrats.getStyleClass().setAll("nav-btn");
        if (btnNavNotifications != null) btnNavNotifications.getStyleClass().setAll("nav-btn");

        if (lblSousTitreHeader != null) {
            lblSousTitreHeader.setText("Consultez et gérez votre profil d'ouvrier agricole polyvalent");
        }
    }

    @FXML
    public void handleAfficherMissions() {
        setVisibleManaged(paneMissions, true);
        setVisibleManaged(paneProfil, false);
        setVisibleManaged(paneInfos, false);
        setVisibleManaged(paneContratsConges, false);
        setVisibleManaged(paneNotifications, false);

        btnNavMissions.getStyleClass().setAll("nav-btn-active");
        btnNavProfil.getStyleClass().setAll("nav-btn");
        if (btnNavInfos != null) btnNavInfos.getStyleClass().setAll("nav-btn");
        if (btnNavContrats != null) btnNavContrats.getStyleClass().setAll("nav-btn");

        if (lblSousTitreHeader != null) {
            lblSousTitreHeader.setText("Consultez vos propositions de missions et gérez votre disponibilité");
        }
        if (btnNavNotifications != null) btnNavNotifications.getStyleClass().setAll("nav-btn");
        chargerAffectations();
    }

    @FXML
    public void handleAfficherProfil() {
        setVisibleManaged(paneProfil, true);
        setVisibleManaged(paneMissions, false);
        setVisibleManaged(paneInfos, false);
        setVisibleManaged(paneContratsConges, false);
        setVisibleManaged(paneNotifications, false);

        btnNavProfil.getStyleClass().setAll("nav-btn-active");
        btnNavMissions.getStyleClass().setAll("nav-btn");
        if (btnNavInfos != null) btnNavInfos.getStyleClass().setAll("nav-btn");
        if (btnNavNotifications != null) btnNavNotifications.getStyleClass().setAll("nav-btn");
        if (btnNavContrats != null) btnNavContrats.getStyleClass().setAll("nav-btn");

        if (lblSousTitreHeader != null) {
            lblSousTitreHeader.setText("Gérez votre présentation vocale et vos compétences agricoles");
        }
    }

    @FXML
    public void handleAfficherContrats() {
        setVisibleManaged(paneContratsConges, true);
        setVisibleManaged(paneInfos, false);
        setVisibleManaged(paneMissions, false);
        setVisibleManaged(paneProfil, false);
        setVisibleManaged(paneNotifications, false);

        if (btnNavContrats != null) btnNavContrats.getStyleClass().setAll("nav-btn-active");
        if (btnNavNotifications != null) btnNavNotifications.getStyleClass().setAll("nav-btn");
        if (btnNavInfos != null) btnNavInfos.getStyleClass().setAll("nav-btn");
        btnNavMissions.getStyleClass().setAll("nav-btn");
        btnNavProfil.getStyleClass().setAll("nav-btn");

        if (lblSousTitreHeader != null) {
            lblSousTitreHeader.setText("Définissez votre type de contrat souhaité et gérez vos demandes de congé");
        }
        chargerDemandesConges();
    }

    @FXML
    public void handleToggleModifierProfil() {
        if (boxEditionProfil == null) return;
        boolean etat = !boxEditionProfil.isVisible();
        setVisibleManaged(boxEditionProfil, etat);
        if (btnToggleModifierProfil != null) {
            btnToggleModifierProfil.setText(etat ? " Fermer l'édition" : " Modifier le profil");
        }
    }

    // ==================== CHARGEMENT DONNÉES CANDIDAT ====================

    public void initData(Utilisateur user) {
        Utilisateur complet = utilisateurDAO.findById(user.getIdUtilisateur());
        this.utilisateurActuel = (complet != null) ? complet : user;

        if (txtProfilNom != null) txtProfilNom.setText(utilisateurActuel.getNom());
        if (txtProfilPrenom != null) txtProfilPrenom.setText(utilisateurActuel.getPrenom());
        if (txtProfilCine != null) txtProfilCine.setText(utilisateurActuel.getCin());
        if (txtProfilTelephone != null) txtProfilTelephone.setText(utilisateurActuel.getTelephone());

        if (lblNomCandidat != null) {
            lblNomCandidat.setText("Bonjour, " + utilisateurActuel.getPrenom() + " " + utilisateurActuel.getNom());
        }

        this.travailleurActuel = travailleurDAO.findByUtilisateurId(utilisateurActuel.getIdUtilisateur());
        if (this.travailleurActuel == null) {
            Travailleur nouveau = new Travailleur(utilisateurActuel.getIdUtilisateur(), null, "", "", "1", true);
            travailleurDAO.create(nouveau);
            this.travailleurActuel = travailleurDAO.findByUtilisateurId(utilisateurActuel.getIdUtilisateur());
        }

        if (travailleurActuel != null && travailleurActuel.getIdRegion() != null) {
            Region r = regionDAO.findById(travailleurActuel.getIdRegion());
            if (r != null) {
                cbRegion.setValue(r);
            }
        }

        if (cbMobilite != null && travailleurActuel != null) {
            cbMobilite.setValue(travailleurActuel.isMobilite() ? "Déplacements régionaux" : "Région actuelle uniquement");
        }

        rafraichirCarteIdentiteProfil();
        chargerInfosComplementairesEnBase();

        int idCand = (travailleurActuel != null) ? travailleurActuel.getIdCandidat() : 1;
        this.cheminFichierAudio = "audio_profils/candidat_" + idCand + ".wav";
        if (new File(cheminFichierAudio).exists()) {
            afficherModeAudioEnregistre("Note vocale disponible ✅");
        }

        chargerDisponibilite();
        chargerCompetences();
        chargerAffectations();
        verifierRappelsMissionsSemaine();
    }

    private void rafraichirCarteIdentiteProfil() {
        if (utilisateurActuel == null) return;
        String prenom = utilisateurActuel.getPrenom() != null ? utilisateurActuel.getPrenom().trim() : "";
        String nom = utilisateurActuel.getNom() != null ? utilisateurActuel.getNom().trim() : "";

        if (lblProfilNomComplet != null) {
            lblProfilNomComplet.setText((prenom + " " + nom).trim());
        }
        if (lblAvatarInitiales != null) {
            String i1 = !prenom.isEmpty() ? prenom.substring(0, 1).toUpperCase() : "";
            String i2 = !nom.isEmpty() ? nom.substring(0, 1).toUpperCase() : "";
            lblAvatarInitiales.setText((i1 + i2).isEmpty() ? "OA" : (i1 + i2));
        }
        if (lblProfilTel != null) {
            lblProfilTel.setText("📞 " + (utilisateurActuel.getTelephone() != null ? utilisateurActuel.getTelephone() : "--"));
        }
        if (lblProfilCin != null) {
            lblProfilCin.setText(" CINE : " + (utilisateurActuel.getCin() != null ? utilisateurActuel.getCin() : "--"));
        }
        if (lblProfilRegion != null) {
            Region r = (cbRegion != null) ? cbRegion.getValue() : null;
            lblProfilRegion.setText("⌖" + (r != null ? r.getNomRegion() : "Région non définie"));
        }
    }

    // MODIFIÉ : lit aussi niveau_mobilite (3 niveaux)
    private void chargerInfosComplementairesEnBase() {
        if (travailleurActuel == null) return;
        String sql = "SELECT logement, langues, type_contrat_souhaite, niveau_mobilite FROM travailleur WHERE id_candidat = ?";
        Connection conn = Singleton.getConnection();
        if (conn == null) return;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, travailleurActuel.getIdCandidat());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String logement = rs.getString("logement");
                    String langues = rs.getString("langues");
                    String typeContrat = rs.getString("type_contrat_souhaite");
                    String niveauMobilite = rs.getString("niveau_mobilite");

                    if (cbLogement != null && logement != null && !logement.isBlank()) {
                        cbLogement.setValue(logement);
                    }
                    if (txtLangues != null && langues != null) {
                        txtLangues.setText(langues);
                    }
                    if (cbTypeContrat != null && typeContrat != null && !typeContrat.isBlank()) {
                        cbTypeContrat.setValue(typeContrat);
                    }
                    if (cbMobilite != null && niveauMobilite != null && !niveauMobilite.isBlank()) {
                        cbMobilite.setValue(niveauMobilite);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    // MODIFIÉ : enregistre aussi niveau_mobilite (3 niveaux)
    @FXML
    public void handleSaveInfosComplementaires() {
        if (travailleurActuel == null) return;
        String logement = (cbLogement != null && cbLogement.getValue() != null)
                ? cbLogement.getValue() : "Autonome (Non requis)";
        String mobiliteStr = (cbMobilite != null && cbMobilite.getValue() != null)
                ? cbMobilite.getValue() : "Région actuelle uniquement";
        String langues = (txtLangues != null && !txtLangues.getText().trim().isEmpty())
                ? txtLangues.getText().trim() : "Darija";

        boolean estMobile = !mobiliteStr.startsWith("Région actuelle");
        travailleurActuel.setMobilite(estMobile);
        travailleurDAO.update(travailleurActuel);

        String sql = "UPDATE travailleur SET logement = ?, langues = ?, niveau_mobilite = ? WHERE id_candidat = ?";
        Connection conn = Singleton.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, logement);
                ps.setString(2, langues);
                ps.setString(3, mobiliteStr);
                ps.setInt(4, travailleurActuel.getIdCandidat());
                ps.executeUpdate();
                afficherAlerte(Alert.AlertType.INFORMATION, "Profil mis à jour",
                        "Vos informations complémentaires ont été enregistrées avec succès !");
            } catch (Exception e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur base de données",
                        "Assurez-vous d'avoir exécuté le script SQL d'ajout des colonnes : " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleSaveTypeContrat() {
        if (travailleurActuel == null) return;
        String typeContrat = (cbTypeContrat != null) ? cbTypeContrat.getValue() : null;
        if (typeContrat == null || typeContrat.isBlank()) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection requise",
                    "Veuillez choisir un type de contrat dans la liste.");
            return;
        }
        String sql = "UPDATE travailleur SET type_contrat_souhaite = ? WHERE id_candidat = ?";
        Connection conn = Singleton.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, typeContrat);
                ps.setInt(2, travailleurActuel.getIdCandidat());
                ps.executeUpdate();
                afficherAlerte(Alert.AlertType.INFORMATION, "Contrat enregistré",
                        "Votre préférence de contrat (" + typeContrat + ") a bien été enregistrée.");
            } catch (Exception e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", e.getMessage());
            }
        }
    }

    @FXML
    public void handleEnvoyerDemandeConge() {
        if (travailleurActuel == null) return;
        LocalDate debut = (dpCongeDebut != null) ? dpCongeDebut.getValue() : null;
        LocalDate fin = (dpCongeFin != null) ? dpCongeFin.getValue() : null;
        String motif = (txtMotifConge != null) ? txtMotifConge.getText().trim() : "";

        if (debut == null || fin == null || motif.isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs obligatoires",
                    "Veuillez renseigner la date de début, la date de fin et le motif du congé.");
            return;
        }
        if (fin.isBefore(debut)) {
            afficherAlerte(Alert.AlertType.WARNING, "Dates invalides",
                    "La date de fin ne peut pas être antérieure à la date de début.");
            return;
        }

        String sql = "INSERT INTO demande_conge (id_candidat, date_debut, date_fin, motif, statut) VALUES (?, ?, ?, ?, 'EN ATTENTE')";
        Connection conn = Singleton.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, travailleurActuel.getIdCandidat());
                ps.setDate(2, Date.valueOf(debut));
                ps.setDate(3, Date.valueOf(fin));
                ps.setString(4, motif);
                ps.executeUpdate();

                dpCongeDebut.setValue(null);
                dpCongeFin.setValue(null);
                txtMotifConge.clear();
                chargerDemandesConges();

                afficherAlerte(Alert.AlertType.INFORMATION, "Demande envoyée",
                        "Votre demande de congé a été enregistrée et transmise.");
            } catch (Exception e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur",
                        "Impossible d'enregistrer la demande de congé : " + e.getMessage());
            }
        }
    }

    /**
     * Répartit les cartes à parts égales sur toute la largeur de la page :
     * 2 colonnes, ou 3 colonnes si la fenêtre est large. S'adapte quand on redimensionne.
     */
    private void ajouterCarteEquilibree(FlowPane flow, VBox carte) {
        carte.prefWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(() -> {
            double largeur = flow.getWidth() - flow.getInsets().getLeft() - flow.getInsets().getRight();
            if (largeur <= 0) return 410.0;
            int colonnes = largeur >= 1350 ? 3 : 2;
            return Math.max(260.0, (largeur - flow.getHgap() * (colonnes - 1)) / colonnes - 1);
        }, flow.widthProperty()));
        flow.getChildren().add(carte);
    }

    private void chargerDemandesConges() {
    if (travailleurActuel == null || flowCartesConges == null) return;
    flowCartesConges.getChildren().clear();

    String sql = "SELECT id_conge, date_debut, date_fin, motif, statut FROM demande_conge WHERE id_candidat = ? ORDER BY id_conge DESC";
    Connection conn = Singleton.getConnection();
    if (conn == null) return;

    boolean auMoinsUne = false;
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, travailleurActuel.getIdCandidat());
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                auMoinsUne = true;
                int idConge = rs.getInt("id_conge");
                String dateDebut = String.valueOf(rs.getDate("date_debut"));
                String dateFin = String.valueOf(rs.getDate("date_fin"));
                String motif = rs.getString("motif") != null ? rs.getString("motif") : "Congé personnel";
                String statut = rs.getString("statut") != null ? rs.getString("statut").toUpperCase() : "EN ATTENTE";

                ajouterCarteEquilibree(flowCartesConges, creerCarteDemandeConge(idConge, dateDebut, dateFin, motif, statut));
            }
        }
    } catch (Exception e) {
        System.err.println("Erreur chargement congés : " + e.getMessage());
    }

    if (!auMoinsUne) {
        Label vide = new Label("Aucune demande de congé enregistrée pour le moment.");
        vide.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px; -fx-padding: 10 0;");
        flowCartesConges.getChildren().add(vide);
    }
}

private VBox creerCarteDemandeConge(int idConge, String dateDebut, String dateFin, String motif, String statut) {
    // Couleurs selon le statut (exactement comme le design Alertes)
    String bgCarte, borderCarte, bgBadge, textBadge;
    if (statut.contains("ACCEPT")) {
        bgCarte = "#F0FDF4"; borderCarte = "#BBF7D0";
        bgBadge = "#DCFCE7"; textBadge = "#15803D";
    } else if (statut.contains("REFUS")) {
        bgCarte = "#FEF2F2"; borderCarte = "#FECACA";
        bgBadge = "#FEE2E2"; textBadge = "#DC2626";
    } else {
        bgCarte = "#FFFBEB"; borderCarte = "#FDE68A";
        bgBadge = "#FEF3C7"; textBadge = "#B45309";
    }

    VBox carte = new VBox(10);
    carte.setPrefWidth(410);
    carte.setStyle(
        "-fx-background-color: " + bgCarte + "; " +
        "-fx-border-color: " + borderCarte + "; " +
        "-fx-border-width: 1.2; " +
        "-fx-border-radius: 12; " +
        "-fx-background-radius: 12; " +
        "-fx-padding: 16 18;"
    );

    // Ligne 1 : Badge Statut + Motif en gras
    HBox header = new HBox(10);
    header.setAlignment(Pos.CENTER_LEFT);

    Label badgeStatut = new Label(statut);
    badgeStatut.setStyle(
        "-fx-background-color: " + bgBadge + "; " +
        "-fx-text-fill: " + textBadge + "; " +
        "-fx-font-size: 11px; " +
        "-fx-font-weight: bold; " +
        "-fx-background-radius: 6; " +
        "-fx-padding: 4 10;"
    );

    Label lblMotif = new Label(motif);
    lblMotif.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
    header.getChildren().addAll(badgeStatut, lblMotif);

    // Ligne 2 : Dates Début -> Fin
    Label lblDates = new Label("📅 Du " + dateDebut + "  •  Au " + dateFin);
    lblDates.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");

    // Ligne 3 : Bouton Annuler si EN ATTENTE
    HBox footer = new HBox(10);
    footer.setAlignment(Pos.CENTER_RIGHT);

    if (statut.contains("ATTENTE")) {
        Button btnAnnuler = new Button("✕ Annuler la demande");
        btnAnnuler.setStyle(
            "-fx-background-color: #FFFFFF; " +
            "-fx-border-color: #CBD5E1; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-text-fill: #334155; " +
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 6 12; " +
            "-fx-cursor: hand;"
        );
        btnAnnuler.setOnAction(e -> annulerDemandeConge(idConge));
        footer.getChildren().add(btnAnnuler);
    }

    carte.getChildren().addAll(header, lblDates, footer);
    return carte;
}

private void annulerDemandeConge(int idConge) {
    if (!confirmerAction("Annuler la demande", "Voulez-vous vraiment annuler cette demande de congé ?")) return;
    Connection conn = Singleton.getConnection();
    if (conn == null) return;
    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM demande_conge WHERE id_conge = ?")) {
        ps.setInt(1, idConge);
        ps.executeUpdate();
        chargerDemandesConges();
    } catch (Exception e) {
        afficherAlerte(Alert.AlertType.ERROR, "Erreur", e.getMessage());
    }
}

    @FXML
    public void handleSaveInfosProfil() {
        if (utilisateurActuel == null) return;

        String nom = txtProfilNom.getText().trim();
        String prenom = txtProfilPrenom.getText().trim();
        String cin = txtProfilCine.getText().trim().toUpperCase();
        String tel = txtProfilTelephone.getText().trim();
        String nouveauMdp = txtNouveauMotDePasse.getText();
        String confirmMdp = txtConfirmerMotDePasse.getText();

        if (nom.isEmpty() || prenom.isEmpty() || cin.isEmpty() || tel.isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs obligatoires",
                    "Veuillez remplir le nom, le prénom, le CINE et le téléphone.");
            return;
        }
        if (!cin.matches("[A-Z]{1,2}\\d{4,6}")) {
            afficherAlerte(Alert.AlertType.WARNING, "CINE invalide",
                    "Le numéro CINE doit contenir 1 ou 2 lettres suivies de 4 à 6 chiffres (ex: BB230943).");
            return;
        }

        if (!tel.matches("0[567]\\d{8}")) {
            afficherAlerte(Alert.AlertType.WARNING, "Téléphone invalide",
                    "Le numéro de téléphone doit contenir 10 chiffres et commencer par 05, 06 ou 07.");
            return;
        }

        boolean changerMdp = !nouveauMdp.isEmpty() || !confirmMdp.isEmpty();
        if (changerMdp) {
            if (nouveauMdp.length() < 4) {
                afficherAlerte(Alert.AlertType.WARNING, "Mot de passe court",
                        "Le nouveau mot de passe doit contenir au moins 4 caractères.");
                return;
            }
            if (!nouveauMdp.equals(confirmMdp)) {
                afficherAlerte(Alert.AlertType.WARNING, "Erreur confirmation",
                        "Les deux mots de passe ne correspondent pas.");
                return;
            }
        }

        try {
            utilisateurActuel.setNom(nom);
            utilisateurActuel.setPrenom(prenom);
            utilisateurActuel.setCin(cin);
            utilisateurActuel.setTelephone(tel);
            if (changerMdp) {
                utilisateurActuel.setMotDePasseHashe(nouveauMdp);
            }
            if (utilisateurActuel.getRole() == null || utilisateurActuel.getRole().isBlank()) {
                utilisateurActuel.setRole("CANDIDAT");
            }

            if (utilisateurDAO.update(utilisateurActuel)) {
                if (changerMdp) {
                    txtNouveauMotDePasse.clear();
                    txtConfirmerMotDePasse.clear();
                }
                if (lblNomCandidat != null) {
                    lblNomCandidat.setText("Bonjour, " + prenom + " " + nom);
                }
                rafraichirCarteIdentiteProfil();
                if (boxEditionProfil != null && boxEditionProfil.isVisible()) {
                    handleToggleModifierProfil();
                }
                afficherAlerte(Alert.AlertType.INFORMATION, "Profil mis à jour",
                        "Vos informations personnelles ont été enregistrées avec succès !");
            } else {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de mettre à jour votre profil.");
            }
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur",
                    "Impossible de mettre à jour le profil (CINE ou téléphone déjà utilisé) : " + e.getMessage());
        }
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
                rafraichirCarteIdentiteProfil();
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
    @FXML private void handleAddPepiniere() { ajouterCompetence("🌿 Travaux en pépinière", "Production et soin des plants"); }
    @FXML private void handleAddMaraichage() { ajouterCompetence("🫑 Culture maraîchère", "Récolte légumes et plein champ"); }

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

        afficherCapsulesCompetences();
        afficherCartesCompetencesDansProfil();
    }

    private void afficherCapsulesCompetences() {
        if (flowCapsulesCompetences == null) return;
        flowCapsulesCompetences.getChildren().clear();

        if (competencesActuelles.isEmpty()) {
            Label vide = new Label("Aucune compétence ajoutée pour le moment.");
            vide.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");
            flowCapsulesCompetences.getChildren().add(vide);
            return;
        }

        for (Competence c : competencesActuelles) {
            HBox capsule = new HBox(8);
            capsule.setAlignment(Pos.CENTER_LEFT);
            capsule.setStyle(
                "-fx-background-color: #ECFDF5; " +
                "-fx-border-color: #A7F3D0; " +
                "-fx-border-radius: 20; " +
                "-fx-background-radius: 20; " +
                "-fx-padding: 7 14;"
            );

            Label lblTexte = new Label("✔  " + c.getNomCompetence());
            lblTexte.setStyle("-fx-text-fill: #065F46; -fx-font-weight: bold; -fx-font-size: 13px;");

            Button btnSuppr = new Button("✕");
            btnSuppr.setStyle(
                "-fx-background-color: #D1FAE5; " +
                "-fx-text-fill: #047857; " +
                "-fx-font-size: 11px; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 50; " +
                "-fx-min-width: 22; -fx-min-height: 22; " +
                "-fx-max-width: 22; -fx-max-height: 22; " +
                "-fx-padding: 0; -fx-cursor: hand;"
            );
            btnSuppr.setOnAction(e -> supprimerCapsuleCompetence(c));

            capsule.getChildren().addAll(lblTexte, btnSuppr);
            flowCapsulesCompetences.getChildren().add(capsule);
        }
    }

    private void supprimerCapsuleCompetence(Competence cible) {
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

    private void afficherCartesCompetencesDansProfil() {
        if (paneMesCompetencesProfil == null) return;
        paneMesCompetencesProfil.getChildren().clear();

        if (competencesActuelles.isEmpty()) {
            Label vide = new Label("Aucune compétence sélectionnée pour le moment. Cliquez sur '+ Gérer mes compétences' pour en ajouter.");
            vide.setStyle("-fx-text-fill: #6B7280; -fx-font-style: italic; -fx-padding: 8 0;");
            paneMesCompetencesProfil.getChildren().add(vide);
            return;
        }

        for (Competence comp : competencesActuelles) {
            String nomBrut = comp.getNomCompetence() != null ? comp.getNomCompetence() : "";
            // Retirer l'emoji initial pour un affichage épuré dans Mon Profil
            String titrePropre = nomBrut.replaceFirst("^[^\\p{L}\\p{N}]+", "").trim();
            if (titrePropre.isEmpty()) titrePropre = nomBrut;

            VBox carte = new VBox(8);
            carte.setPrefWidth(195);
            carte.setPadding(new Insets(10));
            carte.setAlignment(Pos.CENTER_LEFT);
            carte.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E5E7EB; -fx-border-radius: 10; -fx-background-radius: 10;");

            String cheminImg = resoudreImageCompetence(titrePropre);
            InputStream stream = getClass().getResourceAsStream(cheminImg);
            if (stream != null) {
                ImageView iv = new ImageView(new Image(stream));
                iv.setFitWidth(175);
                iv.setFitHeight(98);
                iv.setPreserveRatio(false);
                Rectangle clip = new Rectangle(175, 98);
                clip.setArcWidth(12);
                clip.setArcHeight(12);
                iv.setClip(clip);
                carte.getChildren().add(iv);
            }

            Label lblTitre = new Label(titrePropre);
            lblTitre.setWrapText(true);
            lblTitre.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #111827;");
            carte.getChildren().add(lblTitre);

            paneMesCompetencesProfil.getChildren().add(carte);
        }
    }

    private String resoudreImageCompetence(String titre) {
        String t = titre.toLowerCase();
        if (t.contains("tomate")) return "/images/tomates.jpg";
        if (t.contains("agrume")) return "/images/agrumes.jpg";
        if (t.contains("tracteur")) return "/images/tracteur.jpg";
        if (t.contains("irrigation")) return "/images/irrigation.jpg";
        if (t.contains("taille")) return "/images/taille.jpg";
        if (t.contains("plantation") || t.contains("semis")) return "/images/plantation.jpg";
        if (t.contains("pépinière") || t.contains("pepiniere")) return "/images/pepiniere.jpg";
        if (t.contains("maraîch") || t.contains("maraich")) return "/images/maraichage.jpg";
        return "/images/hero.jpg";
    }

    // ==================== PROFIL AUDIO / NOTE VOCALE (STYLE WHATSAPP) ====================

    private void initialiserOndesSonores() {
        if (boxWaveform == null) return;
        boxWaveform.getChildren().clear();
        for (int i = 0; i < 32; i++) {
            Rectangle barre = new Rectangle(3, 6);
            barre.setArcWidth(3);
            barre.setArcHeight(3);
            barre.setFill(Color.web("#0B4F32"));
            boxWaveform.getChildren().add(barre);
        }
    }

    @FXML
    private void handleEnregistrerAudio() {
        try {
            if (cheminFichierAudio == null) {
                int idCand = (travailleurActuel != null) ? travailleurActuel.getIdCandidat() : 1;
                cheminFichierAudio = "audio_profils/candidat_" + idCand + ".wav";
            }
            audioService.demarrerEnregistrement(cheminFichierAudio);

            secondesAudio = 0;
            if (lblTimerAudio != null) lblTimerAudio.setText("0:00");
            setVisibleManaged(lblStatutAudio, false);
            setVisibleManaged(btnEcouterAudio, false);
            setVisibleManaged(btnEnvoyerAudio, false);
            setVisibleManaged(lblBadgeVocalEnvoye, false);
            setVisibleManaged(btnEnregistrerAudio, false);

            setVisibleManaged(btnSupprimerAudio, true);
            setVisibleManaged(boxTimerAudio, true);
            setVisibleManaged(boxWaveform, true);
            setVisibleManaged(btnArreterAudio, true);
            btnArreterAudio.setDisable(false);

            if (dotEnregistrement != null) {
                dotEnregistrement.setFill(Color.web("#DC2626"));
            }
            demarrerAnimationsAudio();
        } catch (Exception e) {
            if (lblStatutAudio != null) {
                lblStatutAudio.setText("Erreur micro : " + e.getMessage());
            }
            afficherAlerte(Alert.AlertType.ERROR, "Erreur microphone", e.getMessage());
        }
    }

    @FXML
    private void handleArreterAudio() {
        audioService.arreterEnregistrement();
        arreterAnimationsAudio();
        sauvegarderCheminAudioEnBase(cheminFichierAudio);
        afficherModeAudioEnregistre("Note vocale prête à être envoyée");
        if (lblBadgeVocalEnvoye != null) {
            lblBadgeVocalEnvoye.setText("● Prêt à envoyer");
            lblBadgeVocalEnvoye.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #B45309; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 20; -fx-padding: 4 12;");
            setVisibleManaged(lblBadgeVocalEnvoye, true);
        }
    }

    @FXML
    private void handleEnvoyerAudio() {
        if (cheminFichierAudio == null || !new File(cheminFichierAudio).exists()) {
            afficherAlerte(Alert.AlertType.WARNING, "Audio introuvable",
                    "Veuillez d'abord enregistrer votre message vocal.");
            return;
        }
        sauvegarderCheminAudioEnBase(cheminFichierAudio);
        if (lblBadgeVocalEnvoye != null) {
            lblBadgeVocalEnvoye.setText("✓ Envoyé aux recruteurs");
            lblBadgeVocalEnvoye.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #15803D; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 20; -fx-padding: 4 12;");
            setVisibleManaged(lblBadgeVocalEnvoye, true);
        }
        afficherAlerte(Alert.AlertType.INFORMATION, "Profil vocal envoyé",
                "Votre message vocal a bien été enregistré et transmis aux recruteurs !");
    }

    @FXML
    private void handleEcouterAudio() {
        try {
            audioService.lireAudio(cheminFichierAudio);
            if (lblStatutAudio != null) {
                lblStatutAudio.setText("▶ Lecture de votre note vocale...");
                lblStatutAudio.setStyle("-fx-text-fill: #1565c0; -fx-font-weight: bold;");
            }
            if (boxWaveform != null) {
                for (Node n : boxWaveform.getChildren()) {
                    if (n instanceof Rectangle r) {
                        r.setFill(Color.web("#0B4F32"));
                    }
                }
            }
        } catch (Exception e) {
            if (lblStatutAudio != null) {
                lblStatutAudio.setText("Aucune note vocale trouvée (enregistrez d'abord).");
            }
            afficherAlerte(Alert.AlertType.WARNING, "Audio introuvable", "Veuillez d'abord enregistrer votre note vocale.");
        }
    }

    @FXML
    private void handleSupprimerAudio() {
        if (!confirmerAction("Supprimer la note vocale", "Voulez-vous vraiment supprimer votre message vocal ?")) {
            return;
        }
        try {
            audioService.arreterEnregistrement();
        } catch (Exception ignored) {
        }
        arreterAnimationsAudio();
        secondesAudio = 0;

        if (cheminFichierAudio != null) {
            File fichier = new File(cheminFichierAudio);
            if (fichier.exists()) {
                fichier.delete();
            }
        }
        sauvegarderCheminAudioEnBase(null);

        setVisibleManaged(btnSupprimerAudio, false);
        setVisibleManaged(boxTimerAudio, false);
        setVisibleManaged(boxWaveform, false);
        setVisibleManaged(btnEcouterAudio, false);
        setVisibleManaged(btnEnvoyerAudio, false);
        setVisibleManaged(lblBadgeVocalEnvoye, false);
        setVisibleManaged(btnArreterAudio, false);

        if (lblStatutAudio != null) {
            lblStatutAudio.setText("Aucune note vocale enregistrée");
            lblStatutAudio.setStyle("-fx-text-fill: #6B7280; -fx-font-style: italic;");
            setVisibleManaged(lblStatutAudio, true);
        }
        if (btnEnregistrerAudio != null) {
            btnEnregistrerAudio.setText("🎙 Enregistrer ma voix");
            btnEnregistrerAudio.setDisable(false);
            setVisibleManaged(btnEnregistrerAudio, true);
        }
    }

    private void afficherModeAudioEnregistre(String messageStatut) {
        if (dotEnregistrement != null) {
            dotEnregistrement.setVisible(true);
            dotEnregistrement.setFill(Color.web("#16A34A"));
        }
        if (lblTimerAudio != null && cheminFichierAudio != null) {
            File f = new File(cheminFichierAudio);
            if (f.exists() && secondesAudio == 0) {
                try (javax.sound.sampled.AudioInputStream ais = javax.sound.sampled.AudioSystem.getAudioInputStream(f)) {
                    long frames = ais.getFrameLength();
                    float frameRate = ais.getFormat().getFrameRate();
                    if (frameRate > 0 && frames > 0) {
                        int sec = Math.max(1, Math.round(frames / frameRate));
                        lblTimerAudio.setText(String.format("%d:%02d", sec / 60, sec % 60));
                    }
                } catch (Exception ignored) {}
            }
        }
        if (boxWaveform != null) {
            for (Node n : boxWaveform.getChildren()) {
                if (n instanceof Rectangle r) {
                    r.setHeight(8 + randAudio.nextInt(14));
                    r.setFill(Color.web("#94A3B8"));
                }
            }
        }
        setVisibleManaged(lblStatutAudio, false);
        setVisibleManaged(btnArreterAudio, false);
        setVisibleManaged(boxTimerAudio, true);
        setVisibleManaged(boxWaveform, true);
        setVisibleManaged(btnEcouterAudio, true);
        setVisibleManaged(btnEnvoyerAudio, true);
        setVisibleManaged(btnSupprimerAudio, true);

        if (lblBadgeVocalEnvoye != null) {
            lblBadgeVocalEnvoye.setText("✓ Envoyé aux recruteurs");
            lblBadgeVocalEnvoye.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #15803D; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 20; -fx-padding: 4 12;");
            setVisibleManaged(lblBadgeVocalEnvoye, true);
        }

        if (btnEnregistrerAudio != null) {
            btnEnregistrerAudio.setText("🎙 Refaire");
            btnEnregistrerAudio.setDisable(false);
            setVisibleManaged(btnEnregistrerAudio, true);
        }
    }

    private void demarrerAnimationsAudio() {
        waveformTimeline = new Timeline(new KeyFrame(Duration.millis(180), e -> {
            if (boxWaveform != null) {
                for (Node n : boxWaveform.getChildren()) {
                    if (n instanceof Rectangle r) {
                        r.setHeight(5 + randAudio.nextInt(22));
                        r.setFill(Color.web("#0B4F32"));
                    }
                }
            }
        }));
        waveformTimeline.setCycleCount(Timeline.INDEFINITE);
        waveformTimeline.play();

        timerTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            secondesAudio++;
            if (lblTimerAudio != null) {
                lblTimerAudio.setText(String.format("%d:%02d", secondesAudio / 60, secondesAudio % 60));
            }
            if (dotEnregistrement != null) {
                dotEnregistrement.setVisible(!dotEnregistrement.isVisible());
            }
        }));
        timerTimeline.setCycleCount(Timeline.INDEFINITE);
        timerTimeline.play();
    }

    private void arreterAnimationsAudio() {
        if (waveformTimeline != null) waveformTimeline.stop();
        if (timerTimeline != null) timerTimeline.stop();
    }

    private void setVisibleManaged(Node node, boolean visible) {
        if (node != null) {
            node.setVisible(visible);
            node.setManaged(visible);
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
        List<Affectation> offres = affectationDAO.getByCandidat(travailleurActuel.getIdCandidat());
        tableAffectations.setItems(FXCollections.observableArrayList(offres));
        afficherCartesOffres(offres);
    }

    // ==================== OFFRES DE MISSION : AFFICHAGE EN CARTES ====================

    private VBox boxCartesOffres;
    private final Map<Integer, Map<String, String>> detailsMissionsCache = new HashMap<>();
    private static final java.time.format.DateTimeFormatter FORMAT_DATE_OFFRE =
            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Remplace le tableau des offres par une liste de cartes (le tableau reste en mémoire, caché). */
    private void configurerCartesOffres() {
        if (tableAffectations == null) return;
        Node parent = tableAffectations.getParent();
        if (!(parent instanceof VBox carte)) return;

        int index = carte.getChildren().indexOf(tableAffectations);
        boxCartesOffres = new VBox(14);
        carte.getChildren().add(index, boxCartesOffres);

        setVisibleManaged(tableAffectations, false);

        // Les boutons Accepter / Refuser sont maintenant sur chaque carte : on cache les boutons globaux
        int apres = carte.getChildren().indexOf(tableAffectations) + 1;
        if (apres < carte.getChildren().size() && carte.getChildren().get(apres) instanceof HBox boutons) {
            setVisibleManaged(boutons, false);
        }

        // Texte d'aide dans l'en-tête
        if (!carte.getChildren().isEmpty() && carte.getChildren().get(0) instanceof HBox entete) {
            for (Node n : entete.getChildren()) {
                if (n instanceof Label lbl && lbl.getText() != null && lbl.getText().startsWith("Sélectionnez")) {
                    lbl.setText("Acceptez ou refusez chaque offre");
                }
            }
        }
    }

    /** La carte « Disponibilité et Région Actuelle » passe avant les offres de mission. */
    private void placerDisponibiliteEnHaut() {
        if (cbRegion == null || cbRegion.getParent() == null) return;
        Node dispo = cbRegion.getParent().getParent();
        if (dispo != null && dispo.getParent() instanceof VBox pane && pane.getChildren().contains(dispo)) {
            pane.getChildren().remove(dispo);
            pane.getChildren().add(0, dispo);
        }
    }

    private void afficherCartesOffres(List<Affectation> offres) {
        if (boxCartesOffres == null) return;
        detailsMissionsCache.clear();
        boxCartesOffres.getChildren().clear();

        if (offres == null || offres.isEmpty()) {
            Label vide = new Label("Aucune offre de mission reçue pour le moment.");
            vide.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px; -fx-padding: 14 0;");
            boxCartesOffres.getChildren().add(vide);
            return;
        }
        for (Affectation a : offres) {
            boxCartesOffres.getChildren().add(creerCarteOffre(a));
        }
    }

    private Map<String, String> getDetailsMission(int idMission) {
        if (detailsMissionsCache.containsKey(idMission)) return detailsMissionsCache.get(idMission);
        Map<String, String> d = new HashMap<>();
        Connection conn = Singleton.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM demande_personnel WHERE id_mission = ?")) {
                ps.setInt(1, idMission);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        d.put("poste", rs.getString("poste"));
                        d.put("description", rs.getString("description"));
                        d.put("lieu", rs.getString("lieu"));
                        d.put("competence", rs.getString("competence_requise"));
                        d.put("effectif", String.valueOf(rs.getInt("nombre_travailleurs")));
                        d.put("statut", rs.getString("statut"));
                        d.put("debut", rs.getDate("date_debut") != null
                                ? rs.getDate("date_debut").toLocalDate().format(FORMAT_DATE_OFFRE) : "");
                        d.put("fin", rs.getDate("date_fin") != null
                                ? rs.getDate("date_fin").toLocalDate().format(FORMAT_DATE_OFFRE) : "");
                    }
                }
            } catch (Exception ignored) {
            }
        }
        detailsMissionsCache.put(idMission, d);
        return d;
    }

    private String valeurOu(String valeur, String parDefaut) {
        return (valeur == null || valeur.isBlank()) ? parDefaut : valeur.trim();
    }

    private Label creerPuce(String texte, String fond, String couleurTexte) {
        Label puce = new Label(texte);
        puce.setStyle("-fx-background-color: " + fond + "; -fx-text-fill: " + couleurTexte + "; " +
                      "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 5 11;");
        return puce;
    }

    private HBox creerCarteOffre(Affectation a) {
        Map<String, String> m = getDetailsMission(a.getIdMission());
        String poste = valeurOu(m.get("poste"), "Mission #" + a.getIdMission());
        String description = valeurOu(m.get("description"), "Aucune description fournie pour cette mission.");
        String lieu = valeurOu(m.get("lieu"), "Maroc");
        String debut = m.get("debut");
        String fin = m.get("fin");
        String competences = m.get("competence");
        String effectif = m.get("effectif");
        String statutMission = m.get("statut") != null ? m.get("statut").toUpperCase() : "";

        String s = a.getStatut() != null ? a.getStatut().trim().toLowerCase() : "";
        boolean acceptee = s.startsWith("accept") || s.startsWith("confirm");
        boolean refusee = s.startsWith("refus");
        boolean annulee = statutMission.contains("ANNUL");
        boolean terminee = statutMission.contains("TERMIN");
        boolean fermee = annulee || terminee;

        String accent, badgeTexte, badgeFond, badgeCouleur;
        if (fermee) {
            accent = "#94A3B8"; badgeFond = "#F1F5F9"; badgeCouleur = "#64748B";
            badgeTexte = annulee ? "Mission annulée" : "Mission terminée";
        } else if (acceptee) {
            accent = "#10B981"; badgeFond = "#DCFCE7"; badgeCouleur = "#15803D"; badgeTexte = "✓ Acceptée";
        } else if (refusee) {
            accent = "#EF4444"; badgeFond = "#FEE2E2"; badgeCouleur = "#DC2626"; badgeTexte = "✕ Refusée";
        } else {
            accent = "#F59E0B"; badgeFond = "#FEF3C7"; badgeCouleur = "#B45309"; badgeTexte = "● En attente de votre réponse";
        }

        HBox carte = new HBox(18);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 12; -fx-border-radius: 12; " +
                       "-fx-border-color: #E5E7EB #E5E7EB #E5E7EB " + accent + "; -fx-border-width: 1 1 1 4; " +
                       "-fx-padding: 16 18; -fx-effect: dropshadow(gaussian, rgba(15,23,42,0.07), 10, 0, 0, 2);");

        // ---- Partie gauche : titre, description, puces, infos
        VBox infos = new VBox(8);
        HBox.setHgrow(infos, Priority.ALWAYS);

        Label lblTitre = new Label(poste);
        lblTitre.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label lblDescription = new Label(description);
        lblDescription.setWrapText(true);
        lblDescription.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");

        FlowPane puces = new FlowPane(8, 8);
        if (debut != null && !debut.isBlank()) {
            puces.getChildren().add(creerPuce("📅 Du " + debut + " au " + fin, "#FEF3C7", "#B45309"));
        }
        puces.getChildren().add(creerPuce(" " + lieu, "#DBEAFE", "#1D4ED8"));
        if (competences != null && !competences.isBlank()) {
            for (String c : competences.split(",")) {
                if (!c.isBlank()) puces.getChildren().add(creerPuce("🌱 " + c.trim(), "#DCFCE7", "#15803D"));
            }
        }
        if (effectif != null && !effectif.equals("0")) {
            puces.getChildren().add(creerPuce("👥 " + effectif + " ouvrier(s) recherché(s)", "#EDE9FE", "#6D28D9"));
        }

        String proposition = a.getDateProposition() != null
                ? "Proposée le " + a.getDateProposition() : "Offre n° " + a.getIdAffectation();
        Label lblMeta = new Label("🕒 " + proposition + "   •   Offre n° " + a.getIdAffectation());
        lblMeta.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");

        infos.getChildren().addAll(lblTitre, lblDescription, puces, lblMeta);

        // ---- Partie droite : statut + boutons
        VBox actions = new VBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setMinWidth(190);

        boolean enAttente = !fermee && !acceptee && !refusee;

        // Badge seulement si la mission est fermée ou si l'ouvrier n'a pas encore répondu
        if (fermee || enAttente) {
            Label badge = new Label(badgeTexte);
            badge.setStyle("-fx-background-color: " + badgeFond + "; -fx-text-fill: " + badgeCouleur + "; " +
                           "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 6 14;");
            actions.getChildren().add(badge);
        }

        if (!fermee) {
            String base = "-fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 8; -fx-padding: 9 18; -fx-cursor: hand; ";
            String vertPlein = "-fx-background-color: #15803D; -fx-text-fill: white; " + base;
            String vertContour = "-fx-background-color: #FFFFFF; -fx-text-fill: #15803D; -fx-border-color: #86EFAC; -fx-border-radius: 8; " + base;
            String rougePlein = "-fx-background-color: #DC2626; -fx-text-fill: white; " + base;
            String rougeContour = "-fx-background-color: #FFFFFF; -fx-text-fill: #DC2626; -fx-border-color: #FECACA; -fx-border-radius: 8; " + base;

            Button btnAccepter = new Button(acceptee ? "✓ Acceptée" : "✓ Accepter");
            btnAccepter.setMaxWidth(Double.MAX_VALUE);
            btnAccepter.setStyle(refusee ? vertContour : vertPlein);
            if (acceptee) btnAccepter.setTooltip(new Tooltip("Cliquez pour annuler votre réponse"));
            btnAccepter.setOnAction(e -> {
                if (acceptee) annulerReponseOffre(a, poste);
                else repondreOffre(a, poste, true);
            });

            Button btnRefuser = new Button(refusee ? "✕ Refusée" : "✕ Refuser");
            btnRefuser.setMaxWidth(Double.MAX_VALUE);
            btnRefuser.setStyle(refusee ? rougePlein : rougeContour);
            if (refusee) btnRefuser.setTooltip(new Tooltip("Cliquez pour annuler votre réponse"));
            btnRefuser.setOnAction(e -> {
                if (refusee) annulerReponseOffre(a, poste);
                else repondreOffre(a, poste, false);
            });

            actions.getChildren().addAll(btnAccepter, btnRefuser);
        }

        carte.getChildren().addAll(infos, actions);
        return carte;
    }

    /** Re-clic sur le choix actuel : l'offre revient « En attente » (Proposée). */
    private void annulerReponseOffre(Affectation a, String poste) {
        if (!confirmerAction("Annuler ma réponse",
                "Voulez-vous annuler votre réponse pour la mission « " + poste + " » ? L'offre reviendra en attente.")) {
            return;
        }
        if (affectationDAO.updateStatut(a.getIdAffectation(), "Proposée")) {
            chargerAffectations();
        } else {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de mettre à jour le statut de la mission.");
        }
    }

    private void repondreOffre(Affectation a, String poste, boolean accepter) {
        String titre = accepter ? "Accepter la mission" : "Refuser la mission";
        String message = accepter
                ? "Confirmez-vous votre accord pour la mission « " + poste + " » ?"
                : "Êtes-vous sûr de vouloir refuser la mission « " + poste + " » ?";
        if (!confirmerAction(titre, message)) return;

        if (affectationDAO.updateStatut(a.getIdAffectation(), accepter ? "Acceptée" : "Refusée")) {
            chargerAffectations();
            afficherAlerte(Alert.AlertType.INFORMATION,
                    accepter ? "Mission acceptée" : "Mission refusée",
                    accepter ? "Votre acceptation a bien été transmise à l'exploitation agricole !"
                             : "L'offre a été marquée comme refusée.");
        } else {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de mettre à jour le statut de la mission.");
        }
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

    // ==================== NOTIFICATIONS & ALERTES ====================

    @FXML
    public void handleAfficherNotifications() {
        setVisibleManaged(paneNotifications, true);
        adapterHauteurNotifications();
        setVisibleManaged(paneInfos, false);
        setVisibleManaged(paneMissions, false);
        setVisibleManaged(paneProfil, false);
        setVisibleManaged(paneContratsConges, false);

        if (btnNavNotifications != null) btnNavNotifications.getStyleClass().setAll("nav-btn-active");
        if (btnNavInfos != null) btnNavInfos.getStyleClass().setAll("nav-btn");
        if (btnNavContrats != null) btnNavContrats.getStyleClass().setAll("nav-btn");
        if (btnNavMissions != null) btnNavMissions.getStyleClass().setAll("nav-btn");
        if (btnNavProfil != null) btnNavProfil.getStyleClass().setAll("nav-btn");

        if (lblSousTitreHeader != null) {
            lblSousTitreHeader.setText("Consultez vos notifications, confirmations de congés et alertes");
        }
        chargerNotifications();
    }

    // ==================== PAGE NOTIFICATIONS : pleine hauteur + défilement ====================

    private boolean hauteurNotificationsLiee = false;

    /** Met la liste des notifications dans un ScrollPane interne : elle défile quand elle est pleine. */
    private void configurerPageNotificationsPleineHauteur() {
        if (flowCartesNotifications == null) return;
        Node parent = flowCartesNotifications.getParent();
        if (parent instanceof VBox carte) {
            int index = carte.getChildren().indexOf(flowCartesNotifications);
            carte.getChildren().remove(flowCartesNotifications);

            ScrollPane defilement = new ScrollPane(flowCartesNotifications);
            defilement.setFitToWidth(true);
            defilement.setPrefViewportHeight(260);
            defilement.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
            VBox.setVgrow(defilement, Priority.ALWAYS);

            carte.getChildren().add(index, defilement);
            VBox.setVgrow(carte, Priority.ALWAYS);
        }
    }

    /** La page Notifications occupe toute la hauteur visible (la carte s'étire jusqu'en bas). */
    private void adapterHauteurNotifications() {
        if (hauteurNotificationsLiee || paneNotifications == null) return;
        Node n = paneNotifications.getParent();
        while (n != null && !(n instanceof ScrollPane)) {
            n = n.getParent();
        }
        if (n instanceof ScrollPane exterieur) {
            paneNotifications.minHeightProperty().bind(exterieur.heightProperty().subtract(60));
            hauteurNotificationsLiee = true;
        }
    }

    @FXML
    public void handleActualiserNotifications() {
        chargerNotifications();
    }

    private void chargerNotifications() {
        if (travailleurActuel == null || flowCartesNotifications == null) return;
        flowCartesNotifications.getChildren().clear();

        String sql = "SELECT id_notification, date_envoi, canal, message, statut_envoi FROM notification " +
                     "WHERE id_candidat = ? AND (id_mission IS NULL OR canal = 'RAPPEL AUTO') " +
                     "ORDER BY date_envoi DESC, id_notification DESC";
        Connection conn = Singleton.getConnection();
        boolean auMoinsUne = false;

        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, travailleurActuel.getIdCandidat());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        auMoinsUne = true;
                        int idNotif = rs.getInt("id_notification");
                        String dateStr = rs.getTimestamp("date_envoi") != null
                                ? rs.getTimestamp("date_envoi").toString().substring(0, 16) : "--";
                        String canal = rs.getString("canal") != null ? rs.getString("canal") : "Notification";
                        String message = rs.getString("message") != null ? rs.getString("message") : "";
                        String statut = rs.getString("statut_envoi") != null ? rs.getString("statut_envoi").toUpperCase() : "NON LU";

                        ajouterCarteEquilibree(flowCartesNotifications, creerCarteNotification(idNotif, canal, message, statut, dateStr));
                    }
                }
            } catch (Exception e) {
                System.err.println("Erreur chargement notifications : " + e.getMessage());
            }
        }

        if (!auMoinsUne) {
            Label vide = new Label("Aucune notification reçue pour le moment.");
            vide.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px; -fx-padding: 10 0;");
            flowCartesNotifications.getChildren().add(vide);
        }
    }

    private VBox creerCarteNotification(int idNotif, String canal, String message, String statut, String dateEnvoi) {
        boolean estLue = statut.contains("LU") && !statut.contains("NON");

        String bgCarte     = estLue ? "#F0FDF4" : "#FFFBEB";
        String borderCarte = estLue ? "#BBF7D0" : "#FDE68A";
        String bgBadge     = estLue ? "#DCFCE7" : "#FEF3C7";
        String textBadge   = estLue ? "#15803D" : "#B45309";
        String labelStatut = estLue ? "✓ LUE"   : "● NON LUE";

        VBox carte = new VBox(10);
        carte.setPrefWidth(420);
        carte.setStyle(
            "-fx-background-color: " + bgCarte + "; " +
            "-fx-border-color: " + borderCarte + "; " +
            "-fx-border-width: 1.2; " +
            "-fx-border-radius: 12; " +
            "-fx-background-radius: 12; " +
            "-fx-padding: 16 18;"
        );

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label badgeStatut = new Label(labelStatut);
        badgeStatut.setStyle(
            "-fx-background-color: " + bgBadge + "; " +
            "-fx-text-fill: " + textBadge + "; " +
            "-fx-font-size: 11px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 4 10;"
        );

        Label lblCanal = new Label(canal);
        lblCanal.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        header.getChildren().addAll(badgeStatut, lblCanal);

        Label lblMessage = new Label(message);
        lblMessage.setWrapText(true);
        lblMessage.setStyle("-fx-font-size: 13.5px; -fx-text-fill: #1E293B;");

        HBox footer = new HBox(10);
        footer.setAlignment(Pos.CENTER_LEFT);

        Label lblDate = new Label("🕒 " + dateEnvoi);
        lblDate.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
        lblDate.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblDate, Priority.ALWAYS);
        footer.getChildren().add(lblDate);

        if (!estLue) {
            Button btnMarquerLue = new Button("✓ Marquer comme lue");
            btnMarquerLue.setStyle(
                "-fx-background-color: #FFFFFF; " +
                "-fx-border-color: #CBD5E1; " +
                "-fx-border-radius: 8; " +
                "-fx-background-radius: 8; " +
                "-fx-text-fill: #15803D; " +
                "-fx-font-size: 12px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 6 12; " +
                "-fx-cursor: hand;"
            );
            btnMarquerLue.setOnAction(e -> marquerNotificationLue(idNotif));
            footer.getChildren().add(btnMarquerLue);
        }

        carte.getChildren().addAll(header, lblMessage, footer);
        return carte;
    }

    private void marquerNotificationLue(int idNotif) {
        Connection conn = Singleton.getConnection();
        if (conn == null) return;
        try (PreparedStatement ps = conn.prepareStatement("UPDATE notification SET statut_envoi = 'LUE' WHERE id_notification = ?")) {
            ps.setInt(1, idNotif);
            ps.executeUpdate();
            chargerNotifications();
        } catch (Exception e) {
            System.err.println("Erreur mise à jour notification : " + e.getMessage());
        }
    }

    private void verifierRappelsMissionsSemaine() {
        if (travailleurActuel == null) return;
        Connection conn = Singleton.getConnection();
        if (conn == null) return;

        String sqlMissions =
                "SELECT d.id_mission, d.poste, d.lieu, d.date_debut, DATEDIFF(d.date_debut, CURDATE()) AS jours_restants " +
                "FROM affectation a " +
                "JOIN demande_personnel d ON a.id_mission = d.id_mission " +
                "WHERE a.id_candidat = ? " +
                "  AND LOWER(TRIM(a.statut)) IN ('acceptée', 'acceptee') " +
                "  AND d.date_debut BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY)";

        try (PreparedStatement ps = conn.prepareStatement(sqlMissions)) {
            ps.setInt(1, travailleurActuel.getIdCandidat());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idMission = rs.getInt("id_mission");
                    String poste = rs.getString("poste");
                    String lieu = rs.getString("lieu") != null ? rs.getString("lieu") : "Maroc";
                    String dateDebut = String.valueOf(rs.getDate("date_debut"));
                    int jours = rs.getInt("jours_restants");

                    String delai = (jours == 0) ? "aujourd'hui"
                                 : (jours == 1) ? "demain"
                                 : "dans " + jours + " jours";

                    String msgRappel = "⏰ Rappel mission : « " + poste + " » à " + lieu +
                                       " commence " + delai + " (le " + dateDebut + ").";

                    String checkSql = "SELECT COUNT(*) FROM notification WHERE id_candidat = ? AND id_mission = ? AND message LIKE '⏰ Rappel%'";
                    try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
                        psCheck.setInt(1, travailleurActuel.getIdCandidat());
                        psCheck.setInt(2, idMission);
                        try (ResultSet rsCheck = psCheck.executeQuery()) {
                            if (rsCheck.next() && rsCheck.getInt(1) == 0) {
                                String insertSql = "INSERT INTO notification (id_candidat, id_mission, canal, message, statut_envoi) VALUES (?, ?, 'RAPPEL AUTO', ?, 'NON LU')";
                                try (PreparedStatement psIns = conn.prepareStatement(insertSql)) {
                                    psIns.setInt(1, travailleurActuel.getIdCandidat());
                                    psIns.setInt(2, idMission);
                                    psIns.setString(3, msgRappel);
                                    psIns.executeUpdate();
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur vérification rappels missions : " + e.getMessage());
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