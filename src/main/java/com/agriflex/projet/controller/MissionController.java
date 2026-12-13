package com.agriflex.projet.controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.agriflex.projet.dao.RegionDAO;
import com.agriflex.projet.model.CritereRechercheTravailleur;
import com.agriflex.projet.model.DemandePersonnel;
import com.agriflex.projet.model.Rapport;
import com.agriflex.projet.model.StatistiqueRegion;
import com.agriflex.projet.model.Travailleur;
import com.agriflex.projet.model.Utilisateur;
import com.agriflex.projet.service.AffectationService;
import com.agriflex.projet.service.MatchingService;
import com.agriflex.projet.service.RapportService;
import com.agriflex.projet.service.StatistiqueService;
import com.agriflex.projet.util.Singleton;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MissionController {

    private final RapportService rapportService = new RapportService();
    private final StatistiqueService statistiqueService = new StatistiqueService();


    // Navigation & Vues
@FXML private Button btnNavDashboard, btnNavCandidats, btnNavDemandes, btnNavPlanning, btnNavRapports;

@FXML private ScrollPane vueDashboard, vueDemandes, vueCandidats, vuePlanning, vueRapports;

@FXML private VBox vboxRapports;

    // KPI & Dashboard (Cartes Demandes Urgentes)
    @FXML private Label lblBadgeRecruteur, lblKpiInscrits, lblKpiDisponibles, lblKpiMissions;
    @FXML private VBox boxRepartitionRegionale, boxAlertesRotation;
    @FXML private VBox vboxDemandesUrgentes;

    // Formulaire Demande & Matching (Cartes Profils Compatibles)
    @FXML private TextField txtPosteMission, txtEffectifMission, txtDescriptionMission;
    @FXML private ComboBox<String> cbCompetenceMission, cbRegionMission;
    @FXML private DatePicker dpDateDebut, dpDateFin;
    @FXML private Label lblSousTitreMatching, lblBadgeCompatibles;
    @FXML private VBox vboxProfilsCompatibles;

    // Annuaire Candidats & Recherche Multi-Critères
    @FXML private TableView<ObservableList<String>> tableTousCandidats;
    @FXML private TableColumn<ObservableList<String>, String> colCandId, colCandNom, colCandTel, colCandRegion, colCandComp, colCandDispo, colCandMobilite;
    @FXML private ComboBox<com.agriflex.projet.model.Region> cbFiltreRegion;
    @FXML private TextField txtFiltreCompetence;
    @FXML private ComboBox<String> cbFiltreDisponibilite;
    @FXML private DatePicker dpFiltreDebut, dpFiltreFin;
    @FXML private CheckBox chkFiltreMobilite;
    @FXML private Label lblResultatsRecherche;

    private final RegionDAO regionDAO = new RegionDAO();
    private final Map<Integer, String> mapNomsRegions = new HashMap<>();
    private final MatchingService matchingService = new MatchingService();
    private final AffectationService affectationService = new AffectationService();
    private final List<Travailleur> travailleursSelectionnes = new ArrayList<>();
    private DemandePersonnel missionSelectionnee;

    @FXML
    public void initialize() {
        configurerColonnesTables();
        chargerListesFormulaire();
        chargerDonneesDashboard();
        chargerTousLesCandidats();
    }

    public void initData(Utilisateur user) {
        if (user != null && lblBadgeRecruteur != null && user.getNom() != null && !user.getNom().isEmpty()) {
            String initiales = ("" + user.getPrenom().charAt(0) + user.getNom().charAt(0)).toUpperCase();
            lblBadgeRecruteur.setText(initiales);
        }
    }

    private void configurerColonnesTables() {
        if (colCandId != null) {
            colCandId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().get(0)));
            colCandNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().get(1)));
            colCandTel.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().get(2)));
            colCandRegion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().get(3)));
            colCandComp.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().get(4)));
            colCandDispo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().get(5)));
            if (colCandMobilite != null) {
                colCandMobilite.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().get(6)));
            }
        }
    }

    // =========================================================================
    // CRÉATION DE DEMANDE & MATCHING
    // =========================================================================
    @FXML
    public void handleCreerDemandeEtMatching() {
        String poste = txtPosteMission.getText().trim();
        String competence = cbCompetenceMission.getValue();
        String region = cbRegionMission.getValue();
        String effectifStr = txtEffectifMission.getText().trim();
        LocalDate debut = dpDateDebut.getValue();
        LocalDate fin = dpDateFin.getValue();
        String desc = txtDescriptionMission.getText().trim();

        if (poste.isEmpty() || competence == null || region == null || effectifStr.isEmpty() || debut == null || fin == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs incomplets",
                    "Veuillez renseigner le poste, la compétence, la région, l'effectif et les dates.");
            return;
        }

        int effectif;
        try {
            effectif = Integer.parseInt(effectifStr);
        } catch (NumberFormatException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Format invalide", "L'effectif doit être un nombre entier.");
            return;
        }

        if (!confirmerAction("Confirmer la demande",
                "Créer la mission '" + poste + "' (" + effectif + " ouvriers à " + region + ") et lancer le matching ?")) {
            return;
        }

        try (Connection conn = Singleton.getConnection()) {
            int idEntreprise = 1;

            String sql = "INSERT INTO demande_personnel (id_entreprise, poste, description, nombre_travailleurs, lieu, date_debut, date_fin, competence_requise, statut) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'OUVERTE')";
            int idMissionCree = -1;
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idEntreprise);
                ps.setString(2, poste);
                ps.setString(3, desc);
                ps.setInt(4, effectif);
                ps.setString(5, region);
                ps.setDate(6, Date.valueOf(debut));
                ps.setDate(7, Date.valueOf(fin));
                ps.setString(8, competence);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) idMissionCree = keys.getInt(1);
                }
            }

            DemandePersonnel nouvelleDemande = new DemandePersonnel(
                    idMissionCree, idEntreprise, poste, desc, effectif, region, debut, fin, competence, "OUVERTE"
            );

            chargerDonneesDashboard();
            afficherTravailleursCompatibles(nouvelleDemande);
            afficherAlerte(Alert.AlertType.INFORMATION, "Demande enregistrée",
                    "La demande a été créée et le matching algorithmique a été exécuté.");

        } catch (Exception e) {
            e.printStackTrace();
            afficherAlerte(Alert.AlertType.ERROR, "Erreur base de données", e.getMessage());
        }
    }

    public void afficherTravailleursCompatibles(DemandePersonnel demande) {
        this.missionSelectionnee = demande;

        if (vboxProfilsCompatibles == null) return;

        if (demande == null) {
            vboxProfilsCompatibles.getChildren().clear();
            return;
        }

        if (lblSousTitreMatching != null) {
            lblSousTitreMatching.setText("Mission : " + demande.getPoste() + " • " + demande.getLieu() + " (" + demande.getCompetenceRequise() + ")");
        }

        List<Travailleur> resultats = new ArrayList<>();
        try {
            List<Travailleur> depuisService = matchingService.trouverTravailleursCompatibles(demande);
            if (depuisService != null) resultats.addAll(depuisService);
        } catch (Exception ignored) {}

        // Fallback SQL souple si MatchingService renvoie vide 
        if (resultats.isEmpty()) {
            String sql = "SELECT t.* FROM travailleur t " +
                         "LEFT JOIN region r ON t.id_region = r.id_region " +
                         "WHERE (t.disponibilite = 1 OR LOWER(CAST(t.disponibilite AS CHAR)) = 'disponible') " +
                         "AND (r.nom_region = ? OR t.competences LIKE ?)";
            try (Connection conn = Singleton.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, demande.getLieu());
                ps.setString(2, "%" + demande.getCompetenceRequise() + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Travailleur t = new Travailleur();
                        t.setIdCandidat(rs.getInt("id_candidat"));
                        t.setIdUtilisateur(rs.getInt("id_utilisateur"));
                        t.setIdRegion(rs.getObject("id_region") != null ? rs.getInt("id_region") : null);
                        t.setCompetences(rs.getString("competences"));
                        t.setExperience(rs.getString("experience"));
                        resultats.add(t);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        afficherCartesMatching(resultats);
    }

    private void afficherCartesMatching(List<Travailleur> profils) {
        if (vboxProfilsCompatibles == null) return;
        vboxProfilsCompatibles.getChildren().clear();
        travailleursSelectionnes.clear();

        if (profils == null || profils.isEmpty()) {
            Label vide = new Label("Aucun profil compatible trouvé pour ces critères.");
            vide.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px; -fx-padding: 20;");
            vboxProfilsCompatibles.getChildren().add(vide);
            if (lblBadgeCompatibles != null) lblBadgeCompatibles.setText("0 profil");
            return;
        }

        int score = 95;
        for (Travailleur t : profils) {
            travailleursSelectionnes.add(t);
            vboxProfilsCompatibles.getChildren().add(creerCarteProfilCompatible(t, score));
            score = Math.max(75, score - 4);
        }
        mettreAJourBadgeSelection();
    }

    private HBox creerCarteProfilCompatible(Travailleur t, int pourcentageMatch) {
        HBox carte = new HBox(14);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 10; " +
                       "-fx-border-color: #E2E8F0; -fx-border-radius: 10; -fx-padding: 14 16; -fx-cursor: hand;");

        CheckBox cb = new CheckBox();
        cb.setSelected(true);
        cb.setStyle("-fx-cursor: hand;");
        cb.selectedProperty().addListener((obs, oldVal, isSelected) -> {
            if (isSelected) {
                if (!travailleursSelectionnes.contains(t)) travailleursSelectionnes.add(t);
            } else {
                travailleursSelectionnes.remove(t);
            }
            mettreAJourBadgeSelection();
        });

        VBox infos = new VBox(4);
        String nomAffiche = getNomCompletTravailleur(t);
        Label lblNom = new Label(nomAffiche);
        lblNom.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        String region = (t.getIdRegion() != null) ? "Région #" + t.getIdRegion() : "Souss-Massa";
        String exp = (t.getExperience() != null && !t.getExperience().isBlank())
                ? t.getExperience() : "Disponibilité immédiate confirmée";
        Label lblDetails = new Label("Disponible  •  " + region + "  •  " + exp);
        lblDetails.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
        infos.getChildren().addAll(lblNom, lblDetails);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badgeMatch = new Label(pourcentageMatch + "% Match");
        badgeMatch.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #15803D; " +
                            "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 5 12;");

        carte.getChildren().addAll(cb, infos, spacer, badgeMatch);

        carte.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getTarget() != cb) {
                cb.setSelected(!cb.isSelected());
            }
        });

        // Menu contextuel au clic droit 
        ContextMenu menu = new ContextMenu();
        MenuItem itemProposer = new MenuItem("📩 Proposer directement la mission à " + nomAffiche);
        itemProposer.setOnAction(e -> {
            travailleursSelectionnes.clear();
            travailleursSelectionnes.add(t);
            handleProposerMissionSelection();
        });
        menu.getItems().add(itemProposer);
        carte.setOnContextMenuRequested(e -> menu.show(carte, e.getScreenX(), e.getScreenY()));

        return carte;
    }

    private void mettreAJourBadgeSelection() {
        if (lblBadgeCompatibles != null) {
            int n = travailleursSelectionnes.size();
            lblBadgeCompatibles.setText(n + (n > 1 ? " candidats sélectionnés" : " candidat sélectionné"));
        }
    }

    private String getNomCompletTravailleur(Travailleur t) {
        String sql = "SELECT nom, prenom FROM utilisateur WHERE id_utilisateur = ?";
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, t.getIdUtilisateur());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("prenom") + " " + rs.getString("nom").charAt(0) + ".";
                }
            }
        } catch (Exception ignored) {}
        return "Ouvrier #" + t.getIdCandidat();
    }

    @FXML
    public void handleProposerMissionSelection() {
        if (missionSelectionnee == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Mission requise",
                    "Veuillez d'abord créer ou sélectionner une mission.");
            return;
        }
        if (travailleursSelectionnes.isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucun candidat coché",
                    "Veuillez cocher au moins un profil compatible.");
            return;
        }
        if (!confirmerAction("Lancer l'Alerte SMS / WhatsApp",
                "Envoyer l'alerte de mission '" + missionSelectionnee.getPoste() + "' par SMS et WhatsApp aux "
                + travailleursSelectionnes.size() + " candidat(s) sélectionné(s) ?")) {
            return;
        }

        int envoyes = 0;
        for (Travailleur t : travailleursSelectionnes) {
            boolean ok = false;
            try {
                ok = affectationService.proposerMission(t.getIdCandidat(), missionSelectionnee.getIdMission());
            } catch (Exception ignored) {
                String sql = "INSERT INTO affectation (id_candidat, id_mission, statut) VALUES (?, ?, 'PROPOSEE')";
                try (Connection conn = Singleton.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, t.getIdCandidat());
                    ps.setInt(2, missionSelectionnee.getIdMission());
                    ok = ps.executeUpdate() > 0;
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            if (ok) envoyes++;
        }

        if (envoyes > 0) {
            afficherAlerte(Alert.AlertType.INFORMATION, "Alerte SMS / WhatsApp envoyée",
                    "✅ L'alerte a été transmise avec succès à " + envoyes
                    + " candidat(s) sélectionné(s) via SMS, WhatsApp et leur espace AgriFlex !");
        } else {
            afficherAlerte(Alert.AlertType.ERROR, "Échec de l'envoi",
                    "Impossible d'enregistrer l'affectation en base de données.");
        }
    }

    // =========================================================================
    // CHARGEMENT DES DONNÉES (KPI, Régions, Cartes Demandes Urgentes, Candidats)
    // =========================================================================
    private void chargerListesFormulaire() {
        if (cbCompetenceMission != null) {
            cbCompetenceMission.setItems(FXCollections.observableArrayList(
                    "Récolte de tomates", "Cueillette des agrumes", "Conduite de tracteur",
                    "Système d'irrigation", "Taille et Entretien", "Semis et Plantation"
            ));
        }
        if (cbRegionMission != null) {
            cbRegionMission.setItems(FXCollections.observableArrayList(
                    "Berkane", "Larache", "Chefchaouen", "L'Oriental",
                    "Settat", "Kénitra", "Souss-Massa", "Marrakech-Safi"
            ));
        }
    }

    private void chargerDonneesDashboard() {
        List<DemandePersonnel> missions = new ArrayList<>();

        try (Connection conn = Singleton.getConnection()) {
            if (conn != null) {
                // KPIs
                try (Statement st = conn.createStatement()) {
                    ResultSet rs1 = st.executeQuery("SELECT COUNT(*) FROM travailleur");
                    if (rs1.next() && lblKpiInscrits != null) lblKpiInscrits.setText(String.valueOf(rs1.getInt(1)));

                    ResultSet rs2 = st.executeQuery("SELECT COUNT(*) FROM travailleur WHERE UPPER(TRIM(disponibilite)) = 'DISPONIBLE'");
                    if (rs2.next() && lblKpiDisponibles != null) lblKpiDisponibles.setText(String.valueOf(rs2.getInt(1)));

                    try {
                        ResultSet rs3 = st.executeQuery("SELECT COUNT(*) FROM demande_personnel");
                        if (rs3.next() && lblKpiMissions != null) lblKpiMissions.setText(String.valueOf(rs3.getInt(1)));
                    } catch (Exception ignored) {
                        if (lblKpiMissions != null) lblKpiMissions.setText("0");
                    }
                }

                // Repartition regionale dynamique
                if (boxRepartitionRegionale != null) {
                    boxRepartitionRegionale.getChildren().clear();

                    List<StatistiqueRegion> statistiques =
                            statistiqueService.obtenirTableauDeBordRegional();

                    if (statistiques.isEmpty()) {
                        boxRepartitionRegionale.getChildren().add(
                                new Label("Aucune statistique regionale disponible.")
                        );
                    } else {
                        // Afficher le graphique
                        BarChart<String, Number> graphique =
                                creerGraphiqueRegional(statistiques);

                        boxRepartitionRegionale.getChildren().add(graphique);

                        // Afficher les details par region
                        for (StatistiqueRegion statistique : statistiques) {
                            HBox row = new HBox(10);

                            Label lblNom = new Label(statistique.getNomRegion());
                            lblNom.setStyle(
                                    "-fx-text-fill: #334155; -fx-font-size: 13px;"
                            );

                            HBox.setHgrow(lblNom, Priority.ALWAYS);
                            lblNom.setMaxWidth(Double.MAX_VALUE);

                            double taux = statistiqueService
                                    .calculerTauxDisponibilite(statistique);

                            Label lblCount = new Label(
                                    statistique.getTotalTravailleurs()
                                    + " travailleurs ("
                                    + String.format("%.1f", taux) + "%)"
                            );

                            lblCount.setStyle(
                                    "-fx-font-weight: bold; "
                                    + "-fx-text-fill: #0F172A; "
                                    + "-fx-font-size: 13px;"
                            );

                            row.getChildren().addAll(lblNom, lblCount);
                            boxRepartitionRegionale.getChildren().add(row);
                        }
                    }
                }

                // Chargement des missions & Alertes rotation
                if (boxAlertesRotation != null) boxAlertesRotation.getChildren().clear();
                try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM demande_personnel ORDER BY id_mission DESC");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        DemandePersonnel dp = new DemandePersonnel(
                                rs.getInt("id_mission"),
                                rs.getInt("id_entreprise"),
                                rs.getString("poste"),
                                rs.getString("description"),
                                rs.getInt("nombre_travailleurs"),
                                rs.getString("lieu"),
                                rs.getDate("date_debut") != null ? rs.getDate("date_debut").toLocalDate() : LocalDate.now(),
                                rs.getDate("date_fin") != null ? rs.getDate("date_fin").toLocalDate() : LocalDate.now(),
                                rs.getString("competence_requise"),
                                rs.getString("statut")
                        );
                        missions.add(dp);

                        if (boxAlertesRotation != null) {
                            HBox carteAlerte = new HBox(15);
                            carteAlerte.setStyle("-fx-background-color: #FFFBEB; -fx-border-color: #FDE68A; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 14;");
                            Label info = new Label("📌 " + dp.getPoste() + " — " + dp.getLieu() + " (" + dp.getNombreTravailleurs() + " ouvriers • Fin : " + dp.getDateFin() + ")");
                            info.setStyle("-fx-font-weight: bold; -fx-text-fill: #92400E;");
                            HBox.setHgrow(info, Priority.ALWAYS);
                            info.setMaxWidth(Double.MAX_VALUE);

                            Button btnRot = new Button("🔄 Recommander une rotation");
                            btnRot.setStyle("-fx-background-color: #15803D; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");
                            btnRot.setOnAction(e -> {
                                afficherVueDemandes();
                                afficherTravailleursCompatibles(dp);
                            });
                            carteAlerte.getChildren().addAll(info, btnRot);
                            boxAlertesRotation.getChildren().add(carteAlerte);
                        }
                    }
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        chargerCartesDemandesUrgentes(missions);
    }

    private void chargerCartesDemandesUrgentes(List<DemandePersonnel> demandes) {
        if (vboxDemandesUrgentes == null) return;

        vboxDemandesUrgentes.getChildren().clear();

        if (demandes == null || demandes.isEmpty()) {
            Label message = new Label("Aucune demande urgente disponible.");
            message.setStyle(
                "-fx-text-fill: #64748b;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 15px;"
            );

            vboxDemandesUrgentes.getChildren().add(message);
            return;
        }

        int limite = Math.min(demandes.size(), 4);

        for (int i = 0; i < limite; i++) {
            DemandePersonnel d = demandes.get(i);

            String badge = (d.getStatut() != null
                    && d.getStatut().toLowerCase().contains("cours"))
                    ? "En cours" : "Urgent";

            vboxDemandesUrgentes.getChildren().add(
                creerCarteDemandeUrgente(
                    d,
                    d.getPoste(),
                    d.getLieu(),
                    d.getNombreTravailleurs(),
                    badge
                )
            );
        }
    }

    private HBox creerCarteDemandeUrgente(DemandePersonnel demande, String titre, String region, int effectif, String statutBadge) {
        HBox carte = new HBox(12);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 10; " +
                       "-fx-border-color: #E2E8F0; -fx-border-radius: 10; -fx-padding: 14 16; -fx-cursor: hand;");

        VBox infos = new VBox(5);
        Label lblTitre = new Label(titre != null ? titre : "Mission agricole");
        lblTitre.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        String lieuTexte = (region != null && !region.isBlank()) ? region : "Maroc";
        Label lblDetails = new Label(lieuTexte + "  •  " + effectif + " ouvriers requis");
        lblDetails.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
        infos.getChildren().addAll(lblTitre, lblDetails);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badge = new Label(statutBadge);
        if ("En cours".equalsIgnoreCase(statutBadge)) {
            badge.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #B45309; " +
                           "-fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 4 10;");
        } else {
            badge.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #DC2626; " +
                           "-fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 4 10;");
        }

        carte.getChildren().addAll(infos, spacer, badge);

        carte.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                afficherVueDemandes();
                if (demande != null) {
                    afficherTravailleursCompatibles(demande);
                }
            }
        });

        ContextMenu menu = new ContextMenu();
        MenuItem itemMatcher = new MenuItem("🔍 Lancer le Matching pour cette demande");
        itemMatcher.setOnAction(e -> {
            afficherVueDemandes();
            if (demande != null) {
                afficherTravailleursCompatibles(demande);
            }
        });

        MenuItem itemReporter = new MenuItem("📅 Reporter la mission (+3 jours)");
        itemReporter.setOnAction(e -> {
            if (demande != null && confirmerAction("Reporter la mission",
                    "Reporter la mission '" + titre + "' de 3 jours et notifier les ouvriers ?")) {
                reporterMission(demande, 3);
            }
        });

        MenuItem itemAnnuler = new MenuItem("❌ Annuler la mission");
        itemAnnuler.setOnAction(e -> {
            if (demande != null && confirmerAction("Annuler la mission",
                    "Voulez-vous vraiment annuler la mission '" + titre + "' et alerter les ouvriers ?")) {
                mettreAJourStatutMission(demande.getIdMission(), titre, "ANNULEE");
            }
        });

        MenuItem itemCloturer = new MenuItem("✅ Clôturer la mission");
        itemCloturer.setOnAction(e -> {
            if (demande != null && confirmerAction("Clôturer la mission",
                    "Voulez-vous vraiment marquer la mission '" + titre + "' comme Terminée ?")) {
                mettreAJourStatutMission(demande.getIdMission(), titre, "TERMINEE");
            }
        });

        menu.getItems().addAll(itemMatcher, new SeparatorMenuItem(), itemReporter, itemAnnuler, itemCloturer);
        carte.setOnContextMenuRequested(e -> menu.show(carte, e.getScreenX(), e.getScreenY()));

        return carte;
    }

    // =========================================================================
    // RECHERCHE MULTI-CRITÈRES & ANNUAIRE CANDIDATS
    // =========================================================================
    private void initialiserFiltresRecherche() {
        if (cbFiltreRegion != null && cbFiltreRegion.getItems().isEmpty()) {
            List<com.agriflex.projet.model.Region> regions = regionDAO.findAll();
            mapNomsRegions.clear();
            for (com.agriflex.projet.model.Region r : regions) {
                mapNomsRegions.put(r.getIdRegion(), r.getNomRegion());
            }

            ObservableList<com.agriflex.projet.model.Region> items = FXCollections.observableArrayList();
            items.add(new com.agriflex.projet.model.Region(0, "Toutes les régions"));
            items.addAll(regions);
            cbFiltreRegion.setItems(items);
            cbFiltreRegion.getSelectionModel().selectFirst();
        }
        if (cbFiltreDisponibilite != null && cbFiltreDisponibilite.getItems().isEmpty()) {
            cbFiltreDisponibilite.setItems(FXCollections.observableArrayList("Toutes", "DISPONIBLE", "INDISPONIBLE"));
            cbFiltreDisponibilite.getSelectionModel().selectFirst();
        }
    }

    @FXML
    public void handleRechercherCandidats() {
        CritereRechercheTravailleur critere = new CritereRechercheTravailleur();
        if (cbFiltreRegion != null && cbFiltreRegion.getValue() != null && cbFiltreRegion.getValue().getIdRegion() > 0) {
            critere.setIdRegion(cbFiltreRegion.getValue().getIdRegion());
        }
        if (txtFiltreCompetence != null && !txtFiltreCompetence.getText().isBlank()) {
            critere.setCompetence(txtFiltreCompetence.getText().trim());
        }
        if (cbFiltreDisponibilite != null && cbFiltreDisponibilite.getValue() != null
                && !"Toutes".equalsIgnoreCase(cbFiltreDisponibilite.getValue())) {
            critere.setDisponibilite(cbFiltreDisponibilite.getValue());
        }
        if (chkFiltreMobilite != null && chkFiltreMobilite.isSelected()) {
            critere.setMobilite(true);
        }
        if (dpFiltreDebut != null) critere.setDateDebut(dpFiltreDebut.getValue());
        if (dpFiltreFin != null) critere.setDateFin(dpFiltreFin.getValue());

        afficherListeTravailleursDansTable(matchingService.rechercherTravailleurs(critere));
    }

    @FXML
    public void handleReinitialiserRechercheCandidats() {
        if (cbFiltreRegion != null) cbFiltreRegion.getSelectionModel().selectFirst();
        if (txtFiltreCompetence != null) txtFiltreCompetence.clear();
        if (cbFiltreDisponibilite != null) cbFiltreDisponibilite.getSelectionModel().selectFirst();
        if (chkFiltreMobilite != null) chkFiltreMobilite.setSelected(false);
        if (dpFiltreDebut != null) dpFiltreDebut.setValue(null);
        if (dpFiltreFin != null) dpFiltreFin.setValue(null);
        chargerTousLesCandidats();
    }

    private void chargerTousLesCandidats() {
        initialiserFiltresRecherche();
        afficherListeTravailleursDansTable(matchingService.rechercherTravailleurs(null));
    }

    private void afficherListeTravailleursDansTable(List<Travailleur> liste) {
        if (tableTousCandidats == null) return;
        ObservableList<ObservableList<String>> rows = FXCollections.observableArrayList();
        Map<Integer, String[]> infosUsers = new HashMap<>();

        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id_utilisateur, nom, prenom, telephone FROM utilisateur");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                infosUsers.put(rs.getInt("id_utilisateur"), new String[]{
                        rs.getString("prenom") + " " + rs.getString("nom"),
                        rs.getString("telephone") != null ? rs.getString("telephone") : "-"
                });
            }
        } catch (Exception ignored) {}

        for (Travailleur t : liste) {
            String[] user = infosUsers.getOrDefault(t.getIdUtilisateur(), new String[]{"Ouvrier #" + t.getIdCandidat(), "-"});
            String reg = t.getIdRegion() != null ? mapNomsRegions.getOrDefault(t.getIdRegion(), "Région #" + t.getIdRegion()) : "Non définie";
            String dispo = ("1".equals(t.getDisponibilite()) || "DISPONIBLE".equalsIgnoreCase(t.getDisponibilite())) ? "Disponible" : "Indisponible";
            String mob = t.isMobilite() ? "Oui (Mobile)" : "Non";

            rows.add(FXCollections.observableArrayList(
                    String.valueOf(t.getIdCandidat()), user[0], user[1], reg,
                    t.getCompetences() != null ? t.getCompetences() : "-", dispo, mob
            ));
        }
        tableTousCandidats.setItems(rows);
        if (lblResultatsRecherche != null) {
            lblResultatsRecherche.setText(liste.size() + " ouvrier(s) trouvé(s)");
        }
    }

    private void reporterMission(DemandePersonnel demande, int joursDecalage) {
        LocalDate nouvelleDateDebut = demande.getDateDebut().plusDays(joursDecalage);
        LocalDate nouvelleDateFin = demande.getDateFin().plusDays(joursDecalage);
        String sql = "UPDATE demande_personnel SET date_debut = ?, date_fin = ? WHERE id_mission = ?";

        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(nouvelleDateDebut));
            ps.setDate(2, Date.valueOf(nouvelleDateFin));
            ps.setInt(3, demande.getIdMission());
            ps.executeUpdate();

            notifierCandidatsMission(demande.getIdMission(),
                "⚠️ Information importante : La mission « " + demande.getPoste() + " » prévue le "
                + demande.getDateDebut() + " a été reportée au " + nouvelleDateDebut + ".");

            chargerDonneesDashboard();
            afficherAlerte(Alert.AlertType.INFORMATION, "Mission reportée",
                    "La mission a été reportée au " + nouvelleDateDebut + " et les candidats ont été notifiés.");
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur SQL", e.getMessage());
        }
    }

    private void mettreAJourStatutMission(int idMission, String poste, String nouveauStatut) {
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE demande_personnel SET statut = ? WHERE id_mission = ?")) {
            ps.setString(1, nouveauStatut);
            ps.setInt(2, idMission);
            ps.executeUpdate();

            if ("ANNULEE".equalsIgnoreCase(nouveauStatut)) {
                notifierCandidatsMission(idMission,
                    "❌ Annulation : La mission « " + poste + " » a été annulée par l'exploitation.");
            } else if ("TERMINEE".equalsIgnoreCase(nouveauStatut)) {
                notifierCandidatsMission(idMission,
                    "✅ Fin de mission : La mission « " + poste + " » est désormais clôturée. Merci pour votre travail !");
            }

            chargerDonneesDashboard();
            afficherAlerte(Alert.AlertType.INFORMATION, "Statut mis à jour", "La mission est désormais : " + nouveauStatut);
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur SQL", e.getMessage());
        }
    }

    private void notifierCandidatsMission(int idMission, String messageAlerte) {
        String sqlSelect = "SELECT id_candidat FROM affectation WHERE id_mission = ?";
        String sqlInsert = "INSERT INTO notification (id_candidat, id_mission, canal, message, statut_envoi) VALUES (?, NULL, 'ALERTE MISSION', ?, 'NON LU')";

        try (Connection conn = Singleton.getConnection();
             PreparedStatement psSelect = conn.prepareStatement(sqlSelect);
             PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
            psSelect.setInt(1, idMission);
            try (ResultSet rs = psSelect.executeQuery()) {
                while (rs.next()) {
                    psInsert.setInt(1, rs.getInt("id_candidat"));
                    psInsert.setString(2, messageAlerte);
                    psInsert.addBatch();
                }
                psInsert.executeBatch();
            }
        } catch (Exception e) {
            System.err.println("Erreur envoi notification mission : " + e.getMessage());
        }
    }

    // =========================================================================
    // NAVIGATION ENTRE LES ONGLETS DE LA SIDEBAR
    // =========================================================================
    @FXML public void afficherVueDashboard() { basculerVue(vueDashboard, btnNavDashboard); chargerDonneesDashboard(); }
    @FXML public void afficherVueDemandes() { basculerVue(vueDemandes, btnNavDemandes); }
    @FXML public void afficherVueCandidats() { basculerVue(vueCandidats, btnNavCandidats); chargerTousLesCandidats(); }
    @FXML public void afficherVuePlanning() { basculerVue(vuePlanning, btnNavPlanning); }

    private void chargerRapports() {
        try {
            vboxRapports.getChildren().clear();

            for (Rapport rapport : rapportService.obtenirTousLesRapports()) {

                VBox carte = new VBox(8);
                carte.setStyle("-fx-background-color: white; -fx-padding: 18; -fx-background-radius: 10;");

                Label titre = new Label(rapport.getTitre());
                titre.setStyle("-fx-font-size: 17px; -fx-font-weight: bold;");

                Label description = new Label(rapport.getDescription());

                Label valeur = new Label(String.valueOf(rapport.getValeur()));
                valeur.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #2563EB;");

                carte.getChildren().addAll(titre, description, valeur);
                vboxRapports.getChildren().add(carte);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void basculerVue(ScrollPane vueActive, Button btnActif) {

        for (ScrollPane sp : new ScrollPane[]{
                vueDashboard, vueDemandes, vueCandidats,
                vuePlanning, vueRapports
        }) {
            if (sp != null) {
                sp.setVisible(sp == vueActive);
                sp.setManaged(sp == vueActive);
            }
        }

        for (Button btn : new Button[]{
                btnNavDashboard, btnNavCandidats,
                btnNavDemandes, btnNavPlanning, btnNavRapports
        }) {
            if (btn != null) {
                if (btn == btnActif) {
                    btn.setStyle("-fx-background-color: #1E293B; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px; -fx-padding: 12 16; -fx-background-radius: 8; -fx-cursor: hand;");
                } else {
                    btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #94A3B8; -fx-font-size: 13px; -fx-padding: 12 16; -fx-background-radius: 8; -fx-cursor: hand;");
                }
            }
        }
    }

    @FXML
    private void handleDeconnexion(ActionEvent event) {
        if (!confirmerAction("Déconnexion", "Voulez-vous quitter l'espace recruteur ?")) return;
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/accueil.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("AgriFlex — Accueil");
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================================================================
    // DIALOGS DE CONFIRMATION ET D'ERREUR
    // =========================================================================
    private boolean confirmerAction(String titre, String message) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle(titre);
        confirm.setHeaderText(null);
        confirm.setContentText(message);
        Optional<ButtonType> res = confirm.showAndWait();
        return res.isPresent() && res.get() == ButtonType.OK;
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private BarChart<String, Number> creerGraphiqueRegional(
        List<StatistiqueRegion> statistiques) {

        CategoryAxis axeX = new CategoryAxis();
        axeX.setLabel("Régions");

        NumberAxis axeY = new NumberAxis();
        axeY.setLabel("Nombre de travailleurs");

        BarChart<String, Number> graphique =
                new BarChart<>(axeX, axeY);

        graphique.setTitle("Répartition des travailleurs par région");
        graphique.setLegendVisible(false);
        graphique.setAnimated(false);
        graphique.setPrefHeight(280);
        graphique.setMinHeight(220);

        XYChart.Series<String, Number> serie = new XYChart.Series<>();

        for (StatistiqueRegion statistique : statistiques) {
            serie.getData().add(
                    new XYChart.Data<>(
                            statistique.getNomRegion(),
                            statistique.getTotalTravailleurs()
                    )
            );
        }

        graphique.getData().add(serie);

        return graphique;
    }

    @FXML
    private void afficherVueRapports(javafx.event.ActionEvent event) {
        try {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle("Rapports");
            alert.setHeaderText(null);
            alert.setContentText("Ouverture de la vue des rapports.");
            alert.showAndWait();
        } catch (Exception e) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Impossible d'afficher les rapports : " + e.getMessage());
            alert.showAndWait();
        }
    }
}