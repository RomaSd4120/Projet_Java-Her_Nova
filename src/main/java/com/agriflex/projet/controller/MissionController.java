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
import com.agriflex.projet.model.Travailleur;
import com.agriflex.projet.model.Utilisateur;
import com.agriflex.projet.service.AffectationService;
import com.agriflex.projet.service.MatchingService;
import com.agriflex.projet.util.Singleton;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MissionController {


    // Navigation & Vues
    @FXML private Button btnNavDashboard, btnNavCandidats, btnNavDemandes, btnNavPlanning;
    @FXML private Button btnNavSuivi;

    @FXML private ScrollPane vueDashboard, vueDemandes, vueCandidats, vuePlanning;

    // Page "Congés & Réponses" du recruteur
    @FXML private ScrollPane vueSuivi;
    @FXML private VBox vboxConges, vboxReponsesMissions;
    @FXML private Label lblNbConges, lblNbReponses;

    // Page Planning (calendrier)
    @FXML private Label lblMoisPlanning, lblTitreCalendrier;
    @FXML private ComboBox<Integer> cbPlanningAnnee;
    @FXML private ComboBox<String> cbPlanningRegion, cbPlanningCulture;
    @FXML private HBox boxSemaines;
    @FXML private VBox carteCalendrier, boxCalendrierPlanning;


    // KPI & Dashboard (Cartes Demandes Urgentes)
    @FXML private Label lblBadgeRecruteur, lblKpiInscrits, lblKpiDisponibles, lblKpiMissions;
    @FXML private Label lblKpiReaffectation, lblKpiReaffectationDetail;
    @FXML private VBox boxRepartitionRegionale, boxAlertesRotation;
    @FXML private VBox vboxDemandesUrgentes;

    // Formulaire Demande & Matching (Cartes Profils Compatibles)
    @FXML private TextField txtPosteMission, txtEffectifMission, txtDescriptionMission;
    @FXML private ComboBox<String> cbCompetenceMission, cbRegionMission;
    // Zone des compétences choisies (plusieurs possibles) pour la mission
    @FXML private FlowPane flowCompetencesMission;
    private final List<String> competencesMissionChoisies = new ArrayList<>();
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

    // Nouveaux filtres : Logement, Mobilité (3 niveaux), Type de contrat
    @FXML private ComboBox<String> cbFiltreLogement, cbFiltreNiveauMobilite, cbFiltreContrat;
    // Nouvelles colonnes du tableau
    @FXML private TableColumn<ObservableList<String>, String> colCandLogement, colCandLangues, colCandContrat;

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
        chargerSuiviRecruteur();
        configurerPlanning();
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
            if (colCandLogement != null) {
                colCandLogement.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().get(7)));
            }
            if (colCandLangues != null) {
                colCandLangues.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().get(8)));
            }
            if (colCandContrat != null) {
                colCandContrat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().get(9)));
            }
        }
    }

    // =========================================================================
    // CRÉATION DE DEMANDE & MATCHING
    // =========================================================================
    @FXML
    public void handleCreerDemandeEtMatching() {
        String poste = txtPosteMission.getText().trim();

        // Compétences choisies (chips) + éventuel texte tapé non encore validé
        List<String> competencesChoisies = new ArrayList<>(competencesMissionChoisies);
        String saisie = (cbCompetenceMission.isEditable() && cbCompetenceMission.getEditor() != null)
                ? cbCompetenceMission.getEditor().getText().trim()
                : (cbCompetenceMission.getValue() != null ? cbCompetenceMission.getValue() : "");
        if (!saisie.isEmpty() && !contientCompetence(competencesChoisies, saisie)) {
            competencesChoisies.add(saisie);
        }
        String competence = String.join(", ", competencesChoisies);

        String region = cbRegionMission.getValue();
        String effectifStr = txtEffectifMission.getText().trim();
        LocalDate debut = dpDateDebut.getValue();
        LocalDate fin = dpDateFin.getValue();
        String desc = txtDescriptionMission.getText().trim();

        if (poste.isEmpty() || competence == null || competence.isEmpty() || region == null
                || effectifStr.isEmpty() || debut == null || fin == null) {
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

        // Enregistre les compétences nouvelles (avant d'ouvrir la connexion principale)
        for (String c : competencesChoisies) {
            enregistrerCompetenceSiNouvelle(c);
        }
        chargerCompetencesDepuisDB();
        if (cbCompetenceMission.getEditor() != null) {
            cbCompetenceMission.getEditor().clear();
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

        if (mapNomsRegions.isEmpty()) {
            for (com.agriflex.projet.model.Region r : regionDAO.findAll()) {
                mapNomsRegions.put(r.getIdRegion(), r.getNomRegion());
            }
        }

        List<String> requises = MatchingService.decouperCompetences(demande.getCompetenceRequise());
        java.util.Set<Integer> exclusPourCetteMission = getCandidatsDejaTraitesPourMission(demande.getIdMission());
        java.util.Set<Integer> occupesMemePeriode = getCandidatsOccupesMemePeriode(demande);

        List<Travailleur> resultats = new ArrayList<>();
        // On parcourt TOUS les ouvriers de la base (anciens + nouveaux inscrits)
        for (Travailleur t : matchingService.rechercherTravailleurs(null)) {
            if (exclusPourCetteMission.contains(t.getIdCandidat())) continue;
            if (occupesMemePeriode.contains(t.getIdCandidat())) continue;

            String d = t.getDisponibilite() != null ? t.getDisponibilite().trim() : "";
            boolean dispo = "1".equals(d) || "DISPONIBLE".equalsIgnoreCase(d) || "TRUE".equalsIgnoreCase(d);
            if (!dispo) continue;

            boolean memeRegion = t.getIdRegion() != null && demande.getLieu() != null
                    && demande.getLieu().equalsIgnoreCase(mapNomsRegions.get(t.getIdRegion()));
            boolean competent = !matchingService.competencesCommunes(t, requises).isEmpty();

            if (competent || memeRegion) {
                resultats.add(t);
            }
        }

        afficherCartesMatching(resultats, requises);
    }

    /** Retourne les id_candidat ayant déjà refusé, accepté ou reçu une proposition pour cette mission précise. */
    private java.util.Set<Integer> getCandidatsDejaTraitesPourMission(int idMission) {
        java.util.Set<Integer> ids = new java.util.HashSet<>();
        if (idMission <= 0) return ids;
        String sql = "SELECT DISTINCT id_candidat FROM affectation WHERE id_mission = ?";
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMission);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id_candidat"));
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur filtrage affectations mission : " + e.getMessage());
        }
        return ids;
    }

    /** Retourne les ouvriers qui ont déjà une mission ACCEPTÉE qui chevauche exactement les dates de cette mission. */
    private java.util.Set<Integer> getCandidatsOccupesMemePeriode(DemandePersonnel demande) {
        java.util.Set<Integer> ids = new java.util.HashSet<>();
        if (demande.getDateDebut() == null || demande.getDateFin() == null) return ids;
        String sql = "SELECT DISTINCT a.id_candidat FROM affectation a " +
                     "JOIN demande_personnel dp ON dp.id_mission = a.id_mission " +
                     "WHERE LOWER(TRIM(a.statut)) IN ('acceptée', 'acceptee', 'confirmée', 'confirmee', 'en_cours', 'en cours') " +
                     "AND COALESCE(UPPER(TRIM(dp.statut)), '') NOT IN ('ANNULEE', 'TERMINEE') " +
                     "AND dp.id_mission <> ? " +
                     "AND dp.date_debut <= ? AND dp.date_fin >= ?";
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, demande.getIdMission());
            ps.setDate(2, Date.valueOf(demande.getDateFin()));
            ps.setDate(3, Date.valueOf(demande.getDateDebut()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id_candidat"));
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur vérification chevauchement dates : " + e.getMessage());
        }
        return ids;
    }

    private void afficherCartesMatching(List<Travailleur> profils, List<String> requises) {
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

        // Classement : ceux qui ont le plus de compétences requises en premier
        List<Travailleur> tries = new ArrayList<>(profils);
        tries.sort((a, b) -> Integer.compare(
                matchingService.competencesCommunes(b, requises).size(),
                matchingService.competencesCommunes(a, requises).size()));

        for (Travailleur t : tries) {
            List<String> communes = matchingService.competencesCommunes(t, requises);
            int total = Math.max(1, requises.size());
            int pourcentage = (int) Math.round(100.0 * communes.size() / total);

            travailleursSelectionnes.add(t);
            vboxProfilsCompatibles.getChildren().add(creerCarteProfilCompatible(t, pourcentage, communes, requises));
        }
        mettreAJourBadgeSelection();
    }

    private HBox creerCarteProfilCompatible(Travailleur t, int pourcentageMatch, List<String> communes, List<String> requises) {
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

        String region = (t.getIdRegion() != null)
                ? mapNomsRegions.getOrDefault(t.getIdRegion(), "Région #" + t.getIdRegion())
                : "Souss-Massa";
        Label lblDetails = new Label("Disponible  •  " + region + "  •  " + communes.size() + "/" + Math.max(1, requises.size()) + " compétence(s)");
        lblDetails.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
        infos.getChildren().addAll(lblNom, lblDetails);

        if (!requises.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            if (!communes.isEmpty()) sb.append("✔ ").append(String.join(", ", communes));
            List<String> manquantes = new ArrayList<>(requises);
            manquantes.removeAll(communes);
            if (!manquantes.isEmpty()) {
                if (sb.length() > 0) sb.append("     ");
                sb.append("✖ ").append(String.join(", ", manquantes));
            }
            Label lblComp = new Label(sb.toString());
            lblComp.setWrapText(true);
            lblComp.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
            infos.getChildren().add(lblComp);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badgeMatch = new Label(pourcentageMatch + "% Match");
        boolean complet = pourcentageMatch >= 100;
        badgeMatch.setStyle("-fx-background-color: " + (complet ? "#DCFCE7" : "#FEF3C7") + "; " +
                            "-fx-text-fill: " + (complet ? "#15803D" : "#B45309") + "; " +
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
            afficherTravailleursCompatibles(missionSelectionnee);
            afficherAlerte(Alert.AlertType.INFORMATION, "Alerte SMS / WhatsApp envoyée",
                    "✅ L'alerte a été transmise avec succès à " + envoyes
                    + " candidat(s) sélectionné(s) via SMS, WhatsApp et leur espace AgriFlex !");
        } else {
            afficherAlerte(Alert.AlertType.ERROR, "Échec de l'envoi",
                    "Impossible d'enregistrer l'affectation en base de données.");
        }
    }

    // =========================================================================
    // CHARGEMENT DES DONNÉES (KPI, Régions, Compétences, Cartes Demandes Urgentes, Candidats)
    // =========================================================================
    private void chargerListesFormulaire() {
        if (cbCompetenceMission != null) {
            chargerCompetencesDepuisDB();
            cbCompetenceMission.setEditable(true); // le recruteur peut taper une nouvelle compétence

            // Choisir une compétence dans la liste (ou taper + Entrée) l'ajoute à la mission, on peut en choisir plusieurs
            if (flowCompetencesMission != null) {
                cbCompetenceMission.valueProperty().addListener((obs, ancien, nouveau) -> {
                    if (nouveau != null && !nouveau.isBlank()) {
                        ajouterCompetenceMission(nouveau.trim());
                        javafx.application.Platform.runLater(() -> {
                            cbCompetenceMission.setValue(null);
                            if (cbCompetenceMission.getEditor() != null) cbCompetenceMission.getEditor().clear();
                        });
                    }
                });
            }
        }
        if (cbRegionMission != null) {
            cbRegionMission.setItems(recupererToutesLesRegions());
        }
    }

    /** Retourne les 12 régions du Maroc + toutes les régions présentes en base (sans doublons). */
    private ObservableList<String> recupererToutesLesRegions() {
        String[] regionsMaroc = {
                "Tanger-Tétouan-Al Hoceïma",
                "L'Oriental",
                "Fès-Meknès",
                "Rabat-Salé-Kénitra",
                "Béni Mellal-Khénifra",
                "Casablanca-Settat",
                "Marrakech-Safi",
                "Drâa-Tafilalet",
                "Souss-Massa",
                "Guelmim-Oued Noun",
                "Laâyoune-Sakia El Hamra",
                "Dakhla-Oued Ed-Dahab"
        };
        java.util.Set<String> deja = new java.util.HashSet<>();
        ObservableList<String> regions = FXCollections.observableArrayList();
        for (String r : regionsMaroc) {
            if (deja.add(cleCompetence(r))) regions.add(r);
        }
        try {
            for (com.agriflex.projet.model.Region r : regionDAO.findAll()) {
                String nom = r.getNomRegion();
                if (nom != null && !nom.isBlank() && deja.add(cleCompetence(nom))) {
                    regions.add(nom.trim());
                }
            }
        } catch (Exception ignored) {}
        return regions;
    }

    // =========================================================================
    // COMPÉTENCES MULTIPLES D'UNE MISSION (chips)
    // =========================================================================
    private boolean contientCompetence(List<String> liste, String nom) {
        String cible = nom.trim().toLowerCase();
        for (String c : liste) {
            if (c.trim().toLowerCase().equals(cible)) return true;
        }
        return false;
    }

    private void ajouterCompetenceMission(String nom) {
        if (!contientCompetence(competencesMissionChoisies, nom)) {
            competencesMissionChoisies.add(nom);
        }
        rafraichirChipsCompetencesMission();
    }

    private void rafraichirChipsCompetencesMission() {
        if (flowCompetencesMission == null) return;
        flowCompetencesMission.getChildren().clear();

        for (String c : new ArrayList<>(competencesMissionChoisies)) {
            HBox chip = new HBox(8);
            chip.setAlignment(Pos.CENTER_LEFT);
            chip.setStyle("-fx-background-color: #ECFDF5; -fx-border-color: #A7F3D0; " +
                          "-fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 5 12;");

            Label lbl = new Label("✔  " + c);
            lbl.setStyle("-fx-text-fill: #065F46; -fx-font-weight: bold; -fx-font-size: 12px;");

            Button btnX = new Button("✕");
            btnX.setStyle("-fx-background-color: #D1FAE5; -fx-text-fill: #047857; -fx-font-size: 10px; " +
                          "-fx-font-weight: bold; -fx-background-radius: 50; -fx-min-width: 20; -fx-min-height: 20; " +
                          "-fx-max-width: 20; -fx-max-height: 20; -fx-padding: 0; -fx-cursor: hand;");
            btnX.setOnAction(e -> {
                competencesMissionChoisies.remove(c);
                rafraichirChipsCompetencesMission();
            });

            chip.getChildren().addAll(lbl, btnX);
            flowCompetencesMission.getChildren().add(chip);
        }
    }

    /** Retourne toutes les tâches / compétences (catalogue + celles saisies par les ouvriers + celles des missions). */
    private ObservableList<String> recupererToutesLesCompetences() {
        ObservableList<String> liste = FXCollections.observableArrayList();
        java.util.Set<String> vus = new java.util.HashSet<>();

        String[] requetes = {
                "SELECT nom_competence FROM catalogue_competence WHERE nom_competence IS NOT NULL",
                "SELECT DISTINCT nom_competence FROM competence WHERE nom_competence IS NOT NULL"
        };
        try (Connection conn = Singleton.getConnection()) {
            if (conn != null) {
                for (String sql : requetes) {
                    try (PreparedStatement ps = conn.prepareStatement(sql);
                         ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String propre = nettoyerNomCompetence(rs.getString(1));
                            if (propre != null && vus.add(cleCompetence(propre))) {
                                liste.add(propre);
                            }
                        }
                    } catch (Exception ignored) {}
                }
                // Ajout également des tâches issues des missions existantes (séparées par virgule)
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT DISTINCT competence_requise FROM demande_personnel WHERE competence_requise IS NOT NULL");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        for (String comp : MatchingService.decouperCompetences(rs.getString(1))) {
                            String propre = nettoyerNomCompetence(comp);
                            if (propre != null && vus.add(cleCompetence(propre))) {
                                liste.add(propre);
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            System.err.println("Erreur chargement compétences : " + e.getMessage());
        }
        liste.sort(String::compareToIgnoreCase);
        return liste;
    }

    /** Charge toutes les compétences depuis la base de données. */
    private void chargerCompetencesDepuisDB() {
        if (cbCompetenceMission == null) return;
        cbCompetenceMission.setItems(recupererToutesLesCompetences());
    }

    /** Enlève les emojis/symboles au début, remplace "&" par "et", normalise les espaces. */
    private String nettoyerNomCompetence(String nom) {
        if (nom == null) return null;
        String s = nom.trim();
        s = s.replaceAll("^[^\\p{L}\\p{N}]+", "");   // emoji / symboles au début
        s = s.replace("&", " et ");
        s = s.replaceAll("\\s+", " ").trim();
        if (s.isEmpty()) return null;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    /** Clé de comparaison : sans accents, sans casse, sans ponctuation. */
    private String cleCompetence(String nom) {
        String s = java.text.Normalizer.normalize(nom, java.text.Normalizer.Form.NFD);
        s = s.replaceAll("\\p{M}", "").toLowerCase();
        return s.replaceAll("[^a-z0-9]", "");
    }

    /** Ajoute la compétence en base si elle n'existe pas encore. */
    private void enregistrerCompetenceSiNouvelle(String nom) {
        if (nom == null || nom.isBlank()) return;
        String sql = "INSERT IGNORE INTO catalogue_competence (nom_competence) VALUES (?)";
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom.trim());
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Erreur ajout compétence : " + e.getMessage());
        }
    }

    private void chargerDonneesDashboard() {
        terminerMissionsExpirees(); // missions dont la date de fin est passée => TERMINEE
        List<DemandePersonnel> missions = new ArrayList<>();

        try (Connection conn = Singleton.getConnection()) {
            if (conn != null) {
                // KPIs
                try (Statement st = conn.createStatement()) {
                    ResultSet rs1 = st.executeQuery("SELECT COUNT(*) FROM travailleur");
                    if (rs1.next() && lblKpiInscrits != null) lblKpiInscrits.setText(String.valueOf(rs1.getInt(1)));

                    ResultSet rs2 = st.executeQuery("SELECT COUNT(*) FROM travailleur t " +
                            "WHERE UPPER(TRIM(t.disponibilite)) IN ('DISPONIBLE', '1', 'TRUE') " +
                            "AND NOT EXISTS (" +
                            "  SELECT 1 FROM affectation a " +
                            "  JOIN demande_personnel dp ON dp.id_mission = a.id_mission " +
                            "  WHERE a.id_candidat = t.id_candidat " +
                            "  AND LOWER(TRIM(a.statut)) IN ('acceptée', 'acceptee', 'confirmée', 'confirmee', 'en_cours', 'en cours') " +
                            "  AND dp.date_fin >= CURDATE() " +
                            "  AND COALESCE(UPPER(TRIM(dp.statut)), '') NOT IN ('ANNULEE', 'TERMINEE')" +
                            ")");
                    if (rs2.next() && lblKpiDisponibles != null) lblKpiDisponibles.setText(String.valueOf(rs2.getInt(1)));

                    try {
                        ResultSet rs3 = st.executeQuery("SELECT COUNT(*) FROM demande_personnel");
                        if (rs3.next() && lblKpiMissions != null) lblKpiMissions.setText(String.valueOf(rs3.getInt(1)));
                    } catch (Exception ignored) {
                        if (lblKpiMissions != null) lblKpiMissions.setText("0");
                    }
                }

                // Répartition régionale adaptée aux tables region et travailleur
                chargerRepartitionRegionale();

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

                        String statutDp = dp.getStatut() != null ? dp.getStatut().toUpperCase() : "";
                        boolean finProche = dp.getDateFin() != null
                                && !dp.getDateFin().isBefore(LocalDate.now())
                                && !dp.getDateFin().isAfter(LocalDate.now().plusDays(JOURS_URGENCE))
                                && !statutDp.contains("TERMIN") && !statutDp.contains("ANNUL");

                        if (boxAlertesRotation != null && finProche) {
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

        if (boxAlertesRotation != null && boxAlertesRotation.getChildren().isEmpty()) {
            Label aucune = new Label("Aucune mission ne se termine dans les " + JOURS_URGENCE + " prochains jours.");
            aucune.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");
            boxAlertesRotation.getChildren().add(aucune);
        }

        chargerTauxReaffectation();
        chargerDemandesUrgentesDashboard();
    }

    /**
     * Affiche le nombre de travailleurs par région.
     * Requête compatible avec le schéma : region <-> travailleur.
     */
    private void chargerRepartitionRegionale() {
        if (boxRepartitionRegionale == null) return;
        boxRepartitionRegionale.getChildren().clear();

        String sql = "SELECT r.nom_region AS region, COUNT(t.id_candidat) AS total " +
                     "FROM region r " +
                     "LEFT JOIN travailleur t ON t.id_region = r.id_region " +
                     "GROUP BY r.id_region, r.nom_region " +
                     "HAVING COUNT(t.id_candidat) > 0 " +
                     "ORDER BY total DESC LIMIT 4";

        try (Connection conn = Singleton.getConnection()) {
            if (conn == null) return;
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                boolean auMoinsUne = false;
                while (rs.next()) {
                    auMoinsUne = true;
                    String region = rs.getString("region");
                    int total = rs.getInt("total");

                    HBox ligne = new HBox();
                    ligne.setAlignment(Pos.CENTER_LEFT);
                    ligne.setStyle("-fx-padding: 6 0;");

                    Label lblRegion = new Label(region);
                    lblRegion.setStyle("-fx-font-size: 13.5px; -fx-text-fill: #334155;");
                    lblRegion.setMaxWidth(Double.MAX_VALUE);
                    HBox.setHgrow(lblRegion, Priority.ALWAYS);

                    Label lblCount = new Label(String.valueOf(total));
                    lblCount.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

                    ligne.getChildren().addAll(lblRegion, lblCount);
                    boxRepartitionRegionale.getChildren().add(ligne);
                }

                if (!auMoinsUne) {
                    Label vide = new Label("Aucune statistique régionale disponible.");
                    vide.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");
                    boxRepartitionRegionale.getChildren().add(vide);
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur répartition régionale : " + e.getMessage());
        }
    }

    /**
     * Taux de réaffectation = ouvriers ayant accepté au moins 2 missions différentes
     *                         / ouvriers ayant accepté au moins 1 mission.
     */
    private void chargerTauxReaffectation() {
        if (lblKpiReaffectation == null) return;

        String sql = "SELECT COUNT(*) AS total, " +
                     "COALESCE(SUM(CASE WHEN nb >= 2 THEN 1 ELSE 0 END), 0) AS reaffectes " +
                     "FROM (SELECT id_candidat, COUNT(DISTINCT id_mission) AS nb " +
                     "      FROM affectation " +
                     "      WHERE LOWER(TRIM(statut)) IN ('acceptée', 'acceptee', 'confirmée', 'confirmee', 'en_cours', 'en cours') " +
                     "      GROUP BY id_candidat) t";

        int total = 0;
        int reaffectes = 0;
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                total = rs.getInt("total");
                reaffectes = rs.getInt("reaffectes");
            }
        } catch (Exception e) {
            System.err.println("Erreur taux de réaffectation : " + e.getMessage());
        }

        int taux = (total == 0) ? 0 : (int) Math.round(100.0 * reaffectes / total);
        lblKpiReaffectation.setText(taux + "%");
        if (lblKpiReaffectationDetail != null) {
            lblKpiReaffectationDetail.setText(total == 0
                    ? "• Aucune affectation acceptée"
                    : "↗ " + reaffectes + " sur " + total + " ouvriers réaffectés");
        }
    }

    /** Une mission qui commence dans ce nombre de jours (ou moins) est marquée "Urgent". */
    private static final int JOURS_URGENCE = 7;

    /** Passe automatiquement en TERMINEE toute mission dont la date de fin est dépassée. */
    private void terminerMissionsExpirees() {
        String sql = "UPDATE demande_personnel SET statut = 'TERMINEE' " +
                     "WHERE date_fin < CURDATE() " +
                     "AND COALESCE(UPPER(TRIM(statut)), '') NOT IN ('TERMINEE', 'ANNULEE')";
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Erreur clôture automatique des missions : " + e.getMessage());
        }
    }

    /**
     * Charge les missions du dashboard : les urgentes (début dans moins de JOURS_URGENCE jours)
     * d'abord, puis les autres missions actives, puis les missions terminées / annulées.
     */
    private void chargerDemandesUrgentesDashboard() {
        if (vboxDemandesUrgentes == null) return;
        vboxDemandesUrgentes.getChildren().clear();

        String sql = "SELECT id_mission, id_entreprise, poste, description, " +
                     "nombre_travailleurs, lieu, date_debut, date_fin, " +
                     "competence_requise, statut " +
                     "FROM demande_personnel " +
                     "ORDER BY CASE " +
                     "  WHEN COALESCE(UPPER(TRIM(statut)), '') IN ('TERMINEE', 'ANNULEE') THEN 2 " +
                     "  WHEN date_debut BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL " + JOURS_URGENCE + " DAY) THEN 0 " +
                     "  ELSE 1 END, date_debut ASC, id_mission DESC " +
                     "LIMIT 8";

        Connection conn = Singleton.getConnection();
        if (conn == null) return;

        boolean auMoinsUne = false;
        try (Connection connection = conn;
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                auMoinsUne = true;
                LocalDate debut = rs.getDate("date_debut") != null
                        ? rs.getDate("date_debut").toLocalDate() : LocalDate.now();
                LocalDate fin = rs.getDate("date_fin") != null
                        ? rs.getDate("date_fin").toLocalDate() : LocalDate.now();

                DemandePersonnel demande = new DemandePersonnel(
                        rs.getInt("id_mission"),
                        rs.getInt("id_entreprise"),
                        rs.getString("poste"),
                        rs.getString("description"),
                        rs.getInt("nombre_travailleurs"),
                        rs.getString("lieu"),
                        debut,
                        fin,
                        rs.getString("competence_requise"),
                        rs.getString("statut")
                );

                vboxDemandesUrgentes.getChildren().add(creerCarteDemandeUrgenteDashboard(demande));
            }
        } catch (Exception e) {
            System.err.println("Erreur demandes urgentes dashboard : " + e.getMessage());
        }

        if (!auMoinsUne) {
            Label vide = new Label("Aucune mission enregistrée pour le moment.");
            vide.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");
            vboxDemandesUrgentes.getChildren().add(vide);
        }
    }

    /** Carte d'une mission : badge (Urgent / En cours / Terminée / Annulée), suppression et actions. */
    private VBox creerCarteDemandeUrgenteDashboard(DemandePersonnel demande) {
        String statut = demande.getStatut() != null ? demande.getStatut().trim().toUpperCase() : "OUVERTE";
        boolean terminee = statut.contains("TERMIN");
        boolean annulee = statut.contains("ANNUL");
        boolean fermee = terminee || annulee;

        LocalDate aujourdhui = LocalDate.now();
        LocalDate debut = demande.getDateDebut();
        long joursAvantDebut = (debut != null)
                ? java.time.temporal.ChronoUnit.DAYS.between(aujourdhui, debut) : 999;
        boolean urgent = !fermee && (statut.contains("URGENT")
                || (joursAvantDebut >= 0 && joursAvantDebut <= JOURS_URGENCE));

        String badgeText, badgeBg, badgeFg, fondCarte, bordureCarte;
        if (terminee) {
            badgeText = "Terminée"; badgeBg = "#E2E8F0"; badgeFg = "#475569";
            fondCarte = "#F1F5F9"; bordureCarte = "#E2E8F0";
        } else if (annulee) {
            badgeText = "Annulée"; badgeBg = "#E2E8F0"; badgeFg = "#64748B";
            fondCarte = "#F1F5F9"; bordureCarte = "#E2E8F0";
        } else if (urgent) {
            badgeText = "Urgent"; badgeBg = "#FEE2E2"; badgeFg = "#DC2626";
            fondCarte = "#FEF2F2"; bordureCarte = "#FECACA";
        } else {
            badgeText = "En cours"; badgeBg = "#FEF3C7"; badgeFg = "#D97706";
            fondCarte = "#F8FAFC"; bordureCarte = "#E2E8F0";
        }

        VBox carte = new VBox(6);
        carte.setStyle(
                "-fx-background-color: " + fondCarte + "; " +
                "-fx-border-color: " + bordureCarte + "; " +
                "-fx-border-radius: 10; " +
                "-fx-background-radius: 10; " +
                "-fx-padding: 14 16; " +
                "-fx-cursor: " + (fermee ? "default" : "hand") + ";"
        );

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);

        Label lblPoste = new Label(demande.getPoste() != null ? demande.getPoste() : "Mission agricole");
        lblPoste.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + (fermee ? "#64748B" : "#0F172A") + ";");
        lblPoste.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblPoste, Priority.ALWAYS);

        Label badge = new Label(badgeText);
        badge.setStyle(
                "-fx-background-color: " + badgeBg + "; " +
                "-fx-text-fill: " + badgeFg + "; " +
                "-fx-font-size: 11px; -fx-font-weight: bold; " +
                "-fx-background-radius: 6; -fx-padding: 3 10;"
        );

        Button btnSupprimer = new Button("🗑");
        btnSupprimer.setTooltip(new javafx.scene.control.Tooltip("Supprimer cette mission"));
        btnSupprimer.setStyle(
                "-fx-background-color: #FEE2E2; -fx-text-fill: #DC2626; -fx-font-size: 12px; " +
                "-fx-background-radius: 6; -fx-padding: 3 8; -fx-cursor: hand;"
        );
        btnSupprimer.setOnAction(e -> supprimerMission(demande));
        btnSupprimer.setOnMouseClicked(e -> e.consume()); // ne déclenche pas le clic sur la carte

        top.getChildren().addAll(lblPoste, badge, btnSupprimer);

        String lieu = demande.getLieu() != null && !demande.getLieu().isBlank()
                ? demande.getLieu() : "Maroc";
        Label lblDetails = new Label(lieu + " • " + demande.getNombreTravailleurs() + " ouvriers requis"
                + " • Du " + demande.getDateDebut() + " au " + demande.getDateFin());
        lblDetails.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #64748B;");

        carte.getChildren().addAll(top, lblDetails);

        if (urgent && joursAvantDebut >= 0 && joursAvantDebut <= JOURS_URGENCE) {
            String quand = (joursAvantDebut == 0) ? "aujourd'hui"
                         : (joursAvantDebut == 1) ? "demain"
                         : "dans " + joursAvantDebut + " jours";
            Label lblUrgence = new Label("⏰ Commence " + quand);
            lblUrgence.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #DC2626;");
            carte.getChildren().add(lblUrgence);
        }

        if (!fermee) {
            carte.setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.PRIMARY) {
                    afficherVueDemandes();
                    afficherTravailleursCompatibles(demande);
                }
            });
        }

        ContextMenu menu = new ContextMenu();
        MenuItem itemSupprimer = new MenuItem("🗑 Supprimer la mission");
        itemSupprimer.setOnAction(e -> supprimerMission(demande));

        if (!fermee) {
            MenuItem itemMatcher = new MenuItem("🔍 Lancer le Matching pour cette demande");
            itemMatcher.setOnAction(e -> {
                afficherVueDemandes();
                afficherTravailleursCompatibles(demande);
            });
            MenuItem itemReporter = new MenuItem("📅 Reporter la mission (+3 jours)");
            itemReporter.setOnAction(e -> {
                if (confirmerAction("Reporter la mission",
                        "Reporter la mission '" + demande.getPoste() + "' de 3 jours et notifier les ouvriers ?")) {
                    reporterMission(demande, 3);
                }
            });
            MenuItem itemAnnuler = new MenuItem("❌ Annuler la mission");
            itemAnnuler.setOnAction(e -> {
                if (confirmerAction("Annuler la mission",
                        "Voulez-vous vraiment annuler la mission '" + demande.getPoste() + "' et alerter les ouvriers ?")) {
                    mettreAJourStatutMission(demande.getIdMission(), demande.getPoste(), "ANNULEE");
                }
            });
            MenuItem itemCloturer = new MenuItem("✅ Clôturer la mission");
            itemCloturer.setOnAction(e -> {
                if (confirmerAction("Clôturer la mission",
                        "Voulez-vous vraiment marquer la mission '" + demande.getPoste() + "' comme Terminée ?")) {
                    mettreAJourStatutMission(demande.getIdMission(), demande.getPoste(), "TERMINEE");
                }
            });
            menu.getItems().addAll(itemMatcher, new SeparatorMenuItem(), itemReporter, itemAnnuler, itemCloturer,
                    new SeparatorMenuItem(), itemSupprimer);
        } else {
            menu.getItems().add(itemSupprimer);
        }
        carte.setOnContextMenuRequested(e -> menu.show(carte, e.getScreenX(), e.getScreenY()));

        return carte;
    }

    /** Supprime définitivement une mission (et ses affectations / rappels). Alerte les ouvriers si elle était active. */
    private void supprimerMission(DemandePersonnel demande) {
        String statut = demande.getStatut() != null ? demande.getStatut().trim().toUpperCase() : "";
        boolean fermee = statut.contains("TERMIN") || statut.contains("ANNUL");
        String poste = demande.getPoste() != null ? demande.getPoste() : "Mission";

        String message = fermee
                ? "Supprimer définitivement la mission '" + poste + "' ?"
                : "La mission '" + poste + "' est encore active. La supprimer définitivement et alerter les ouvriers concernés ?";
        if (!confirmerAction("Supprimer la mission", message)) return;

        int id = demande.getIdMission();

        if (!fermee) {
            notifierCandidatsMission(id,
                    "❌ Annulation : La mission « " + poste + " » a été annulée par l'exploitation.");
        }

        try (Connection conn = Singleton.getConnection()) {
            supprimerLignesLiees(conn, "DELETE FROM notification WHERE id_mission = ?", id);
            supprimerLignesLiees(conn, "DELETE FROM affectation WHERE id_mission = ?", id);
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM demande_personnel WHERE id_mission = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            if (missionSelectionnee != null && missionSelectionnee.getIdMission() == id) {
                afficherTravailleursCompatibles(null);
            }
            chargerDonneesDashboard();
            afficherAlerte(Alert.AlertType.INFORMATION, "Mission supprimée",
                    "La mission '" + poste + "' a été supprimée.");
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur SQL",
                    "Impossible de supprimer la mission : " + e.getMessage());
        }
    }

    private void supprimerLignesLiees(Connection conn, String sql, int idMission) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMission);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Suppression liée ignorée : " + e.getMessage());
        }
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
        if (cbFiltreLogement != null && cbFiltreLogement.getItems().isEmpty()) {
            cbFiltreLogement.setItems(FXCollections.observableArrayList(
                    "Tous",
                    "Logement souhaité sur place",
                    "Autonome (Non requis)",
                    "Logement familial souhaité",
                    "Indifférent (Sur place ou autonome)"));
            cbFiltreLogement.getSelectionModel().selectFirst();
        }
        if (cbFiltreNiveauMobilite != null && cbFiltreNiveauMobilite.getItems().isEmpty()) {
            cbFiltreNiveauMobilite.setItems(FXCollections.observableArrayList(
                    "Tous",
                    "Région actuelle uniquement",
                    "Déplacements régionaux",
                    "Mobile sur tout le Maroc"));
            cbFiltreNiveauMobilite.getSelectionModel().selectFirst();
        }
        if (cbFiltreContrat != null && cbFiltreContrat.getItems().isEmpty()) {
            cbFiltreContrat.setItems(FXCollections.observableArrayList(
                    "Tous",
                    "Saisonnier",
                    "CDD (Contrat à durée déterminée)",
                    "CDI (Contrat à durée indéterminée)",
                    "Journalier / À la tâche"));
            cbFiltreContrat.getSelectionModel().selectFirst();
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
        critere.setLogement(valeurFiltre(cbFiltreLogement));
        critere.setNiveauMobilite(valeurFiltre(cbFiltreNiveauMobilite));
        critere.setTypeContrat(valeurFiltre(cbFiltreContrat));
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
        if (cbFiltreLogement != null) cbFiltreLogement.getSelectionModel().selectFirst();
        if (cbFiltreNiveauMobilite != null) cbFiltreNiveauMobilite.getSelectionModel().selectFirst();
        if (cbFiltreContrat != null) cbFiltreContrat.getSelectionModel().selectFirst();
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

        // Compétences enregistrées par chaque ouvrier dans la table competence (id_travailleur = id_candidat)
        Map<Integer, String> compsParCandidat = new HashMap<>();
        Map<Integer, java.util.LinkedHashSet<String>> tmp = new HashMap<>();
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id_travailleur, nom_competence FROM competence WHERE nom_competence IS NOT NULL");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String propre = nettoyerNomCompetence(rs.getString("nom_competence"));
                if (propre != null) {
                    tmp.computeIfAbsent(rs.getInt("id_travailleur"), k -> new java.util.LinkedHashSet<>()).add(propre);
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur chargement compétences ouvriers : " + e.getMessage());
        }
        for (Map.Entry<Integer, java.util.LinkedHashSet<String>> en : tmp.entrySet()) {
            compsParCandidat.put(en.getKey(), String.join(", ", en.getValue()));
        }

        for (Travailleur t : liste) {
            String[] user = infosUsers.getOrDefault(t.getIdUtilisateur(), new String[]{"Ouvrier #" + t.getIdCandidat(), "-"});
            String reg = t.getIdRegion() != null ? mapNomsRegions.getOrDefault(t.getIdRegion(), "Région #" + t.getIdRegion()) : "Non définie";
            String dispo = ("1".equals(t.getDisponibilite()) || "DISPONIBLE".equalsIgnoreCase(t.getDisponibilite())) ? "Disponible" : "Indisponible";
            String mob = (t.getNiveauMobilite() != null && !t.getNiveauMobilite().isBlank())
                    ? t.getNiveauMobilite()
                    : (t.isMobilite() ? "Déplacements régionaux" : "Région actuelle uniquement");

            rows.add(FXCollections.observableArrayList(
                    String.valueOf(t.getIdCandidat()), user[0], user[1], reg,
                    compsParCandidat.getOrDefault(t.getIdCandidat(),
                            (t.getCompetences() != null && !t.getCompetences().isBlank()) ? t.getCompetences() : "-"),
                    dispo, mob,
                    vide(t.getLogement()), vide(t.getLangues()), vide(t.getTypeContratSouhaite())
            ));
        }
        tableTousCandidats.setItems(rows);
        if (lblResultatsRecherche != null) {
            lblResultatsRecherche.setText(liste.size() + " ouvrier(s) trouvé(s)");
        }
    }

    /** Valeur choisie dans un filtre, ou null si "Tous" / rien. */
    private String valeurFiltre(ComboBox<String> cb) {
        if (cb == null || cb.getValue() == null) return null;
        String v = cb.getValue().trim();
        return (v.isEmpty() || "Tous".equalsIgnoreCase(v)) ? null : v;
    }

    private String vide(String s) {
        return (s == null || s.isBlank()) ? "-" : s;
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
    @FXML public void afficherVuePlanning() {
        basculerVue(vuePlanning, btnNavPlanning);
        chargerDonneesDashboard();                 // clôture automatique + alertes de fin de mission
        basculerSurMoisCourantSiNouveauMois();     // nouveau mois => le planning passe au mois courant
        initialiserFiltresPlanning();
        dessinerPlanning();
    }
    @FXML public void afficherVueSuivi() { basculerVue(vueSuivi, btnNavSuivi); chargerSuiviRecruteur(); }

    // =========================================================================
    // PAGE "CONGÉS & RÉPONSES" : demandes de congé + acceptations / refus de missions
    // =========================================================================
    private void chargerSuiviRecruteur() {
        chargerDemandesCongeRecruteur();
        chargerReponsesMissionsRecruteur();
    }

    private void chargerDemandesCongeRecruteur() {
        if (vboxConges == null) return;
        vboxConges.getChildren().clear();

        String sql = "SELECT c.id_conge, c.id_candidat, c.date_debut, c.date_fin, c.motif, c.statut, " +
                     "u.prenom, u.nom, u.telephone " +
                     "FROM demande_conge c " +
                     "JOIN travailleur t ON t.id_candidat = c.id_candidat " +
                     "JOIN utilisateur u ON u.id_utilisateur = t.id_utilisateur " +
                     "ORDER BY CASE WHEN UPPER(TRIM(c.statut)) LIKE '%ATTENTE%' THEN 0 ELSE 1 END, c.id_conge DESC " +
                     "LIMIT 50";

        int enAttente = 0;
        boolean auMoinsUne = false;
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                auMoinsUne = true;
                String statut = rs.getString("statut") != null ? rs.getString("statut").trim().toUpperCase() : "EN ATTENTE";
                if (statut.contains("ATTENTE")) enAttente++;

                vboxConges.getChildren().add(creerCarteCongeRecruteur(
                        rs.getInt("id_conge"),
                        rs.getInt("id_candidat"),
                        rs.getString("prenom") + " " + rs.getString("nom"),
                        rs.getString("telephone"),
                        String.valueOf(rs.getDate("date_debut")),
                        String.valueOf(rs.getDate("date_fin")),
                        rs.getString("motif") != null ? rs.getString("motif") : "Congé",
                        statut));
            }
        } catch (Exception e) {
            System.err.println("Erreur chargement congés recruteur : " + e.getMessage());
        }

        if (!auMoinsUne) {
            Label vide = new Label("Aucune demande de congé pour le moment.");
            vide.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");
            vboxConges.getChildren().add(vide);
        }
        if (lblNbConges != null) {
            lblNbConges.setText(enAttente + " en attente");
        }
        if (btnNavSuivi != null) {
            btnNavSuivi.setText(enAttente > 0 ? "🔔  Congés & Réponses (" + enAttente + ")" : "🔔  Congés & Réponses");
        }
    }

    private VBox creerCarteCongeRecruteur(int idConge, int idCandidat, String nom, String tel,
                                          String debut, String fin, String motif, String statut) {
        String bgCarte, borderCarte, bgBadge, textBadge, labelStatut;
        if (statut.contains("ACCEPT")) {
            bgCarte = "#F0FDF4"; borderCarte = "#BBF7D0"; bgBadge = "#DCFCE7"; textBadge = "#15803D"; labelStatut = "ACCEPTÉE";
        } else if (statut.contains("REFUS")) {
            bgCarte = "#FEF2F2"; borderCarte = "#FECACA"; bgBadge = "#FEE2E2"; textBadge = "#DC2626"; labelStatut = "REFUSÉE";
        } else {
            bgCarte = "#FFFBEB"; borderCarte = "#FDE68A"; bgBadge = "#FEF3C7"; textBadge = "#B45309"; labelStatut = "EN ATTENTE";
        }

        VBox carte = new VBox(8);
        carte.setStyle("-fx-background-color: " + bgCarte + "; -fx-border-color: " + borderCarte + "; " +
                       "-fx-border-width: 1.2; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14 16;");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label lblNom = new Label(nom);
        lblNom.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        lblNom.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblNom, Priority.ALWAYS);
        Label badge = new Label(labelStatut);
        badge.setStyle("-fx-background-color: " + bgBadge + "; -fx-text-fill: " + textBadge + "; " +
                       "-fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 3 10;");
        header.getChildren().addAll(lblNom, badge);

        Label lblMotif = new Label("Motif : " + motif);
        lblMotif.setWrapText(true);
        lblMotif.setStyle("-fx-font-size: 13px; -fx-text-fill: #1E293B;");

        Label lblDates = new Label("📅 Du " + debut + "  •  Au " + fin + (tel != null ? "   •   📞 " + tel : ""));
        lblDates.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

        carte.getChildren().addAll(header, lblMotif, lblDates);

        if (statut.contains("ATTENTE")) {
            HBox actions = new HBox(10);
            actions.setAlignment(Pos.CENTER_RIGHT);

            Button btnRefuser = new Button("✕ Refuser");
            btnRefuser.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #FECACA; -fx-border-radius: 8; " +
                                "-fx-background-radius: 8; -fx-text-fill: #DC2626; -fx-font-size: 12px; " +
                                "-fx-font-weight: bold; -fx-padding: 6 14; -fx-cursor: hand;");
            btnRefuser.setOnAction(e -> repondreDemandeConge(idConge, idCandidat, nom, debut, fin, false));

            Button btnAccepter = new Button("✓ Accepter");
            btnAccepter.setStyle("-fx-background-color: #15803D; -fx-text-fill: white; -fx-background-radius: 8; " +
                                 "-fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 6 14; -fx-cursor: hand;");
            btnAccepter.setOnAction(e -> repondreDemandeConge(idConge, idCandidat, nom, debut, fin, true));

            actions.getChildren().addAll(btnRefuser, btnAccepter);
            carte.getChildren().add(actions);
        }
        return carte;
    }

    private void repondreDemandeConge(int idConge, int idCandidat, String nom, String debut, String fin, boolean accepter) {
        String verbe = accepter ? "accepter" : "refuser";
        if (!confirmerAction("Demande de congé",
                "Voulez-vous " + verbe + " la demande de congé de " + nom + " (du " + debut + " au " + fin + ") ?")) {
            return;
        }

        String nouveauStatut = accepter ? "ACCEPTEE" : "REFUSEE";
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE demande_conge SET statut = ? WHERE id_conge = ?")) {
            ps.setString(1, nouveauStatut);
            ps.setInt(2, idConge);
            ps.executeUpdate();
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur SQL", e.getMessage());
            return;
        }

        String message = accepter
                ? "✅ Votre demande de congé du " + debut + " au " + fin + " a été acceptée."
                : "❌ Votre demande de congé du " + debut + " au " + fin + " a été refusée.";
        notifierCandidat(idCandidat, "REPONSE CONGE", message);

        chargerSuiviRecruteur();
    }

    private void chargerReponsesMissionsRecruteur() {
        if (vboxReponsesMissions == null) return;
        vboxReponsesMissions.getChildren().clear();

        String sql = "SELECT a.id_affectation, a.statut, dp.poste, dp.lieu, dp.date_debut, dp.date_fin, " +
                     "u.prenom, u.nom " +
                     "FROM affectation a " +
                     "JOIN demande_personnel dp ON dp.id_mission = a.id_mission " +
                     "JOIN travailleur t ON t.id_candidat = a.id_candidat " +
                     "JOIN utilisateur u ON u.id_utilisateur = t.id_utilisateur " +
                     "WHERE LOWER(TRIM(a.statut)) IN ('acceptée', 'acceptee', 'refusée', 'refusee', 'confirmée', 'confirmee') " +
                     "ORDER BY a.id_affectation DESC LIMIT 50";

        int nbAcceptees = 0, nbRefusees = 0;
        boolean auMoinsUne = false;
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                auMoinsUne = true;
                String statut = rs.getString("statut") != null ? rs.getString("statut").trim().toLowerCase() : "";
                boolean refusee = statut.startsWith("refus");
                if (refusee) nbRefusees++; else nbAcceptees++;

                String nom = rs.getString("prenom") + " " + rs.getString("nom");
                String poste = rs.getString("poste") != null ? rs.getString("poste") : "Mission";
                String lieu = rs.getString("lieu") != null ? rs.getString("lieu") : "Maroc";
                String periode = "Du " + rs.getDate("date_debut") + " au " + rs.getDate("date_fin");

                vboxReponsesMissions.getChildren().add(
                        creerCarteReponseMission(nom, poste, lieu, periode, refusee));
            }
        } catch (Exception e) {
            System.err.println("Erreur chargement réponses missions : " + e.getMessage());
        }

        if (!auMoinsUne) {
            Label vide = new Label("Aucune réponse d'ouvrier pour le moment.");
            vide.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");
            vboxReponsesMissions.getChildren().add(vide);
        }
        if (lblNbReponses != null) {
            lblNbReponses.setText(nbAcceptees + " acceptée(s) • " + nbRefusees + " refus");
        }
    }

    private VBox creerCarteReponseMission(String nom, String poste, String lieu, String periode, boolean refusee) {
        String bgCarte = refusee ? "#FEF2F2" : "#F0FDF4";
        String borderCarte = refusee ? "#FECACA" : "#BBF7D0";
        String bgBadge = refusee ? "#FEE2E2" : "#DCFCE7";
        String textBadge = refusee ? "#DC2626" : "#15803D";

        VBox carte = new VBox(6);
        carte.setStyle("-fx-background-color: " + bgCarte + "; -fx-border-color: " + borderCarte + "; " +
                       "-fx-border-width: 1.2; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14 16;");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label lblNom = new Label(nom);
        lblNom.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        lblNom.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblNom, Priority.ALWAYS);
        Label badge = new Label(refusee ? "A REFUSÉ" : "A ACCEPTÉ");
        badge.setStyle("-fx-background-color: " + bgBadge + "; -fx-text-fill: " + textBadge + "; " +
                       "-fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 3 10;");
        header.getChildren().addAll(lblNom, badge);

        Label lblMission = new Label("📋 " + poste + " • " + lieu);
        lblMission.setWrapText(true);
        lblMission.setStyle("-fx-font-size: 13px; -fx-text-fill: #1E293B;");
        Label lblPeriode = new Label("📅 " + periode);
        lblPeriode.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

        carte.getChildren().addAll(header, lblMission, lblPeriode);
        return carte;
    }

    /** Envoie une notification à un ouvrier (visible dans son onglet Notifications). */
    private void notifierCandidat(int idCandidat, String canal, String message) {
        String sql = "INSERT INTO notification (id_candidat, id_mission, canal, message, statut_envoi) VALUES (?, NULL, ?, ?, 'NON LU')";
        for (String c : new String[]{canal, "ALERTE MISSION"}) {
            try (Connection conn = Singleton.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idCandidat);
                ps.setString(2, c);
                ps.setString(3, message);
                ps.executeUpdate();
                return;
            } catch (Exception e) {
                System.err.println("Erreur envoi notification (" + c + ") : " + e.getMessage());
            }
        }
    }

    // =========================================================================
    // PLANNING SAISONNIER : calendrier (Gantt) des missions, mois par mois
    // =========================================================================
    private java.time.YearMonth moisPlanning = java.time.YearMonth.now();
    private java.time.YearMonth dernierMoisCourant = java.time.YearMonth.now();
    private int semainePlanning = 0; // 0 = mois entier, 1..4 = semaine
    private boolean planningEnChargement = false;
    private final List<String[]> lignesPlanningAffichees = new ArrayList<>();
    private static final String TOUTES_REGIONS = "Toutes les régions";
    private static final String TOUTES_CULTURES = "Toutes les cultures";
    private static final String COULEUR_EN_COURS = "#10B981";
    private static final String COULEUR_A_VENIR = "#3B82F6";
    private static final String COULEUR_URGENT = "#F59E0B";
    private static final String COULEUR_TERMINEE = "#64748B";

    private void configurerPlanning() {
        construireBoutonsSemaines();
        if (cbPlanningAnnee != null) {
            int anneeCourante = LocalDate.now().getYear();
            ObservableList<Integer> annees = FXCollections.observableArrayList();
            for (int a = anneeCourante - 2; a <= anneeCourante + 8; a++) {
                annees.add(a);
            }
            cbPlanningAnnee.setItems(annees);
            cbPlanningAnnee.setValue(moisPlanning.getYear());
            cbPlanningAnnee.valueProperty().addListener((o, a, nouvelleAnnee) -> {
                if (!planningEnChargement && nouvelleAnnee != null && nouvelleAnnee != moisPlanning.getYear()) {
                    moisPlanning = java.time.YearMonth.of(nouvelleAnnee, moisPlanning.getMonthValue());
                    semainePlanning = 0;
                    construireBoutonsSemaines();
                    dessinerPlanning();
                }
            });
        }
        if (cbPlanningRegion != null) {
            cbPlanningRegion.valueProperty().addListener((o, a, b) -> { if (!planningEnChargement) dessinerPlanning(); });
        }
        if (cbPlanningCulture != null) {
            cbPlanningCulture.valueProperty().addListener((o, a, b) -> { if (!planningEnChargement) dessinerPlanning(); });
        }
        initialiserFiltresPlanning();
        dessinerPlanning();

        // Toutes les 5 minutes : si un nouveau mois a commencé, le planning passe tout seul au mois courant
        javafx.animation.Timeline verification = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.minutes(5), e -> {
                    if (basculerSurMoisCourantSiNouveauMois() && vuePlanning != null && vuePlanning.isVisible()) {
                        dessinerPlanning();
                    }
                }));
        verification.setCycleCount(javafx.animation.Timeline.INDEFINITE);
        verification.play();
    }

    /** Si un nouveau mois a commencé depuis la dernière vérification, le planning se place sur le mois courant. */
    private boolean basculerSurMoisCourantSiNouveauMois() {
        java.time.YearMonth maintenant = java.time.YearMonth.now();
        if (!maintenant.equals(dernierMoisCourant)) {
            dernierMoisCourant = maintenant;
            moisPlanning = maintenant;
            semainePlanning = 0;
            construireBoutonsSemaines();
            return true;
        }
        return false;
    }

    @FXML public void planningMoisPrecedent() {
        moisPlanning = moisPlanning.minusMonths(1);
        semainePlanning = 0;
        construireBoutonsSemaines();
        dessinerPlanning();
    }

    @FXML public void planningMoisSuivant() {
        moisPlanning = moisPlanning.plusMonths(1);
        semainePlanning = 0;
        construireBoutonsSemaines();
        dessinerPlanning();
    }

    @FXML public void planningMoisCourant() {
        moisPlanning = java.time.YearMonth.now();
        semainePlanning = 0;
        construireBoutonsSemaines();
        dessinerPlanning();
    }

    private String styleBoutonSemaine(boolean actif) {
        return actif
                ? "-fx-background-color: #DBEAFE; -fx-text-fill: #2563EB; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 6; -fx-padding: 4 10; -fx-cursor: hand;"
                : "-fx-background-color: #F1F5F9; -fx-text-fill: #475569; -fx-font-size: 12px; -fx-background-radius: 6; -fx-padding: 4 10; -fx-cursor: hand;";
    }

    private void construireBoutonsSemaines() {
        if (boxSemaines == null) return;
        boxSemaines.getChildren().clear();
        String[] libelles = {"Mois", "1", "2", "3", "4"};
        for (int i = 0; i < libelles.length; i++) {
            final int numero = i;
            Button b = new Button(libelles[i]);
            b.setStyle(styleBoutonSemaine(i == semainePlanning));
            b.setOnAction(e -> {
                semainePlanning = numero;
                construireBoutonsSemaines();
                dessinerPlanning();
            });
            boxSemaines.getChildren().add(b);
        }
    }

    /** Remplit les listes Région (toutes les régions) et Culture (toutes les tâches y compris celles saisies par les ouvriers). */
    private void initialiserFiltresPlanning() {
        if (cbPlanningRegion == null || cbPlanningCulture == null) return;

        String regionChoisie = cbPlanningRegion.getValue();
        String cultureChoisie = cbPlanningCulture.getValue();

        java.util.TreeSet<String> regions = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        regions.addAll(recupererToutesLesRegions());

        java.util.TreeSet<String> cultures = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        cultures.addAll(recupererToutesLesCompetences());

        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT DISTINCT lieu, competence_requise FROM demande_personnel");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String lieu = rs.getString("lieu");
                if (lieu != null && !lieu.isBlank()) regions.add(lieu.trim());
                for (String comp : MatchingService.decouperCompetences(rs.getString("competence_requise"))) {
                    String propre = nettoyerNomCompetence(comp);
                    if (propre != null) cultures.add(propre);
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur filtres planning : " + e.getMessage());
        }

        planningEnChargement = true;
        ObservableList<String> itemsRegions = FXCollections.observableArrayList(TOUTES_REGIONS);
        itemsRegions.addAll(regions);
        cbPlanningRegion.setItems(itemsRegions);
        cbPlanningRegion.setValue(regionChoisie != null && itemsRegions.contains(regionChoisie) ? regionChoisie : TOUTES_REGIONS);

        ObservableList<String> itemsCultures = FXCollections.observableArrayList(TOUTES_CULTURES);
        itemsCultures.addAll(cultures);
        cbPlanningCulture.setItems(itemsCultures);
        cbPlanningCulture.setValue(cultureChoisie != null && itemsCultures.contains(cultureChoisie) ? cultureChoisie : TOUTES_CULTURES);
        planningEnChargement = false;
    }

    private GridPane creerGrilleJours(int nbColonnes) {
        GridPane grille = new GridPane();
        for (int i = 0; i < nbColonnes; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / nbColonnes);
            cc.setHgrow(Priority.ALWAYS);
            grille.getColumnConstraints().add(cc);
        }
        return grille;
    }

    /** terminee / urgent / avenir / encours */
    private String categoriePlanning(LocalDate debut, LocalDate fin, String statut, LocalDate aujourdhui) {
        String st = statut != null ? statut.toUpperCase() : "";
        if (st.contains("TERMIN") || fin.isBefore(aujourdhui)) return "terminee";
        if (debut.isAfter(aujourdhui)) {
            long jours = java.time.temporal.ChronoUnit.DAYS.between(aujourdhui, debut);
            return jours <= JOURS_URGENCE ? "urgent" : "avenir";
        }
        return "encours";
    }

    private String couleurPlanning(String categorie) {
        switch (categorie) {
            case "terminee": return COULEUR_TERMINEE;
            case "urgent": return COULEUR_URGENT;
            case "avenir": return COULEUR_A_VENIR;
            default: return COULEUR_EN_COURS;
        }
    }

    private String libellePlanning(String categorie) {
        switch (categorie) {
            case "terminee": return "Terminée";
            case "urgent": return "Démarre bientôt";
            case "avenir": return "À venir";
            default: return "En cours";
        }
    }

    private void dessinerPlanning() {
        if (boxCalendrierPlanning == null) return;
        boxCalendrierPlanning.getChildren().clear();
        lignesPlanningAffichees.clear();

        String nomMoisSeul = moisPlanning.getMonth().getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.FRENCH);
        nomMoisSeul = nomMoisSeul.substring(0, 1).toUpperCase() + nomMoisSeul.substring(1);
        String nomMoisComplet = nomMoisSeul + " " + moisPlanning.getYear();
        if (lblMoisPlanning != null) lblMoisPlanning.setText(nomMoisSeul);
        if (cbPlanningAnnee != null) {
            planningEnChargement = true;
            if (!cbPlanningAnnee.getItems().contains(moisPlanning.getYear())) {
                cbPlanningAnnee.getItems().add(moisPlanning.getYear());
                FXCollections.sort(cbPlanningAnnee.getItems());
            }
            cbPlanningAnnee.setValue(moisPlanning.getYear());
            planningEnChargement = false;
        }
        if (lblTitreCalendrier != null) lblTitreCalendrier.setText("Vue Calendrier — " + nomMoisComplet);

        int joursMois = moisPlanning.lengthOfMonth();
        int premier = 1;
        int dernier = joursMois;
        if (semainePlanning >= 1 && semainePlanning <= 4) {
            premier = (semainePlanning - 1) * 7 + 1;
            dernier = (semainePlanning == 4) ? joursMois : semainePlanning * 7;
        }
        final int pj = premier;
        final int nbCols = dernier - premier + 1;
        final LocalDate debutPlage = moisPlanning.atDay(premier);
        final LocalDate finPlage = moisPlanning.atDay(dernier);
        final LocalDate aujourdhui = LocalDate.now();

        // ----- En-tête : numéros des jours
        HBox entete = new HBox();
        entete.setAlignment(Pos.CENTER_LEFT);
        entete.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0; -fx-border-width: 1 0 1 0; -fx-padding: 12 0;");
        Label colGauche = new Label("RÉGION / MISSION");
        colGauche.setMinWidth(210);
        colGauche.setPrefWidth(210);
        colGauche.setMaxWidth(210);
        colGauche.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #94A3B8; -fx-padding: 0 0 0 18;");

        GridPane grilleJours = creerGrilleJours(nbCols);
        int pas = nbCols > 15 ? 2 : 1;
        for (int i = 0; i < nbCols; i++) {
            boolean estAujourdhui = moisPlanning.atDay(pj + i).equals(aujourdhui);
            if (i % pas == 0 || estAujourdhui) {
                Label jour = new Label(String.valueOf(pj + i));
                jour.setStyle(estAujourdhui
                        ? "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: white; -fx-background-color: #2563EB; -fx-background-radius: 10; -fx-padding: 1 6;"
                        : "-fx-font-size: 11px; -fx-text-fill: #64748B;");
                GridPane.setHalignment(jour, HPos.CENTER);
                grilleJours.add(jour, i, 0);
            }
        }
        HBox.setHgrow(grilleJours, Priority.ALWAYS);
        entete.getChildren().addAll(colGauche, grilleJours);
        boxCalendrierPlanning.getChildren().add(entete);

        // ----- Missions du mois (celles qui chevauchent la période affichée)
        StringBuilder sql = new StringBuilder(
                "SELECT id_mission, id_entreprise, poste, description, nombre_travailleurs, lieu, " +
                "date_debut, date_fin, competence_requise, statut " +
                "FROM demande_personnel " +
                "WHERE date_debut <= ? AND date_fin >= ? " +
                "AND COALESCE(UPPER(TRIM(statut)), '') <> 'ANNULEE' ");
        List<Object> params = new ArrayList<>();
        params.add(Date.valueOf(finPlage));
        params.add(Date.valueOf(debutPlage));

        String region = (cbPlanningRegion != null) ? cbPlanningRegion.getValue() : null;
        if (region != null && !TOUTES_REGIONS.equals(region)) {
            sql.append("AND lieu = ? ");
            params.add(region);
        }
        String culture = (cbPlanningCulture != null) ? cbPlanningCulture.getValue() : null;
        if (culture != null && !TOUTES_CULTURES.equals(culture)) {
            sql.append("AND LOWER(competence_requise) LIKE ? ");
            params.add("%" + culture.toLowerCase() + "%");
        }
        sql.append("ORDER BY lieu, date_debut, id_mission");

        int nbLignes = 0;
        try (Connection conn = Singleton.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate debut = rs.getDate("date_debut") != null ? rs.getDate("date_debut").toLocalDate() : LocalDate.now();
                    LocalDate fin = rs.getDate("date_fin") != null ? rs.getDate("date_fin").toLocalDate() : LocalDate.now();
                    DemandePersonnel d = new DemandePersonnel(
                            rs.getInt("id_mission"), rs.getInt("id_entreprise"),
                            rs.getString("poste"), rs.getString("description"),
                            rs.getInt("nombre_travailleurs"), rs.getString("lieu"),
                            debut, fin, rs.getString("competence_requise"), rs.getString("statut"));

                    HBox ligne = creerLignePlanning(d, pj, nbCols, debutPlage, finPlage, aujourdhui);
                    if (ligne != null) {
                        boxCalendrierPlanning.getChildren().add(ligne);
                        nbLignes++;
                        lignesPlanningAffichees.add(new String[]{
                                d.getLieu() != null ? d.getLieu() : "", d.getPoste() != null ? d.getPoste() : "",
                                d.getCompetenceRequise() != null ? d.getCompetenceRequise() : "",
                                String.valueOf(d.getNombreTravailleurs()), String.valueOf(debut), String.valueOf(fin),
                                libellePlanning(categoriePlanning(debut, fin, d.getStatut(), aujourdhui))});
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur chargement planning : " + e.getMessage());
        }

        if (nbLignes == 0) {
            Label vide = new Label("Aucune mission planifiée sur cette période.");
            vide.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px; -fx-padding: 40 18;");
            boxCalendrierPlanning.getChildren().add(vide);
        }

        if (carteCalendrier != null) {
            carteCalendrier.getChildren().removeIf(n -> "legendePlanningFixe".equals(n.getId()));
            HBox legende = creerLegendePlanning();
            legende.setId("legendePlanningFixe");
            carteCalendrier.getChildren().add(legende);
        } else {
            Region espaceSouple = new Region();
            VBox.setVgrow(espaceSouple, Priority.ALWAYS);
            boxCalendrierPlanning.getChildren().addAll(espaceSouple, creerLegendePlanning());
        }
    }

    private HBox creerLignePlanning(DemandePersonnel d, int pj, int nbCols,
                                    LocalDate debutPlage, LocalDate finPlage, LocalDate aujourdhui) {
        // La barre est découpée sur la période affichée : une mission commencée le mois dernier reste visible ce mois-ci
        LocalDate debutBarre = d.getDateDebut().isBefore(debutPlage) ? debutPlage : d.getDateDebut();
        LocalDate finBarre = d.getDateFin().isAfter(finPlage) ? finPlage : d.getDateFin();
        if (finBarre.isBefore(debutBarre)) return null;

        int colonne = debutBarre.getDayOfMonth() - pj;
        int duree = finBarre.getDayOfMonth() - debutBarre.getDayOfMonth() + 1;

        String categorie = categoriePlanning(d.getDateDebut(), d.getDateFin(), d.getStatut(), aujourdhui);
        String couleur = couleurPlanning(categorie);

        HBox ligne = new HBox();
        ligne.setAlignment(Pos.CENTER_LEFT);
        ligne.setMinHeight(72);
        ligne.setStyle("-fx-background-color: white; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");

        VBox gauche = new VBox(4);
        gauche.setAlignment(Pos.CENTER_LEFT);
        gauche.setMinWidth(210);
        gauche.setPrefWidth(210);
        gauche.setMaxWidth(210);
        gauche.setStyle("-fx-padding: 0 8 0 18;");
        Label lblLieu = new Label(d.getLieu() != null && !d.getLieu().isBlank() ? d.getLieu() : "Maroc");
        lblLieu.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label lblPoste = new Label(d.getPoste() != null ? d.getPoste() : "Mission");
        lblPoste.setMaxWidth(190);
        lblPoste.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #64748B;");
        gauche.getChildren().addAll(lblLieu, lblPoste);

        GridPane grille = creerGrilleJours(nbCols);
        grille.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(grille, Priority.ALWAYS);

        // Colonne d'aujourd'hui en bleu très clair
        if (!aujourdhui.isBefore(debutPlage) && !aujourdhui.isAfter(finPlage)) {
            Region bandeau = new Region();
            bandeau.setStyle("-fx-background-color: rgba(37, 99, 235, 0.07);");
            grille.add(bandeau, aujourdhui.getDayOfMonth() - pj, 0);
        }

        String competences = (d.getCompetenceRequise() != null && !d.getCompetenceRequise().isBlank())
                ? d.getCompetenceRequise() : (d.getPoste() != null ? d.getPoste() : "Mission");
        String texte = (d.getDateDebut().isBefore(debutPlage) ? "◀ " : "")
                + competences + " — " + d.getNombreTravailleurs() + " ouvriers"
                + (d.getDateFin().isAfter(finPlage) ? " ▶" : "");
        Label barre = new Label(texte);
        barre.setMaxWidth(Double.MAX_VALUE);
        barre.setMinWidth(0);
        barre.setStyle("-fx-background-color: " + couleur + "; -fx-text-fill: white; -fx-font-size: 11.5px; " +
                       "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 10 12;");
        GridPane.setMargin(barre, new Insets(0, 1, 0, 1));
        GridPane.setFillWidth(barre, true);
        barre.setTooltip(new Tooltip(
                (d.getPoste() != null ? d.getPoste() : "Mission") + "\n" +
                "Région : " + d.getLieu() + "\n" +
                "Du " + d.getDateDebut() + " au " + d.getDateFin() + "\n" +
                "Ouvriers requis : " + d.getNombreTravailleurs() + "\n" +
                "Statut : " + libellePlanning(categorie)));
        if (!"terminee".equals(categorie)) {
            barre.setCursor(javafx.scene.Cursor.HAND);
            barre.setOnMouseClicked(e -> {
                afficherVueDemandes();
                afficherTravailleursCompatibles(d);
            });
        }
        grille.add(barre, colonne, 0, duree, 1);

        ligne.getChildren().addAll(gauche, grille);
        return ligne;
    }

    private HBox creerLegendePlanning() {
        HBox legende = new HBox(24);
        legende.setAlignment(Pos.CENTER_LEFT);
        legende.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0; -fx-background-radius: 0 0 12 12; -fx-padding: 14 20;");
        Label titre = new Label("Légende :");
        titre.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #64748B;");
        legende.getChildren().add(titre);

        String[][] elements = {
                {"#10B981", "Récolte active"},
                {"#3B82F6", "Mission en cours"},
                {"#F59E0B", "Rotation sortante"},
                {"#8B5CF6", "Préparation"},
                {"#64748B", "Maraîchage"}
        };
        for (String[] el : elements) {
            HBox item = new HBox(8);
            item.setAlignment(Pos.CENTER_LEFT);
            Region carre = new Region();
            carre.setMinSize(14, 14);
            carre.setPrefSize(14, 14);
            carre.setMaxSize(14, 14);
            carre.setStyle("-fx-background-color: " + el[0] + "; -fx-background-radius: 4;");
            Label txt = new Label(el[1]);
            txt.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #334155;");
            item.getChildren().addAll(carre, txt);
            legende.getChildren().add(item);
        }
        return legende;
    }

    /** Exporte en CSV (ouvrable avec Excel) les missions affichées dans le planning. */
    @FXML
    public void exporterPlanning(ActionEvent event) {
        if (lignesPlanningAffichees.isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Export impossible", "Aucune mission à exporter pour cette période.");
            return;
        }
        javafx.stage.FileChooser choix = new javafx.stage.FileChooser();
        choix.setTitle("Exporter le planning");
        choix.setInitialFileName("planning_" + moisPlanning + ".csv");
        choix.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Fichier CSV (Excel)", "*.csv"));
        javafx.stage.Window fenetre = ((Node) event.getSource()).getScene().getWindow();
        java.io.File fichier = choix.showSaveDialog(fenetre);
        if (fichier == null) return;

        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("Région;Poste;Compétences;Effectif;Début;Fin;Statut\n");
        for (String[] l : lignesPlanningAffichees) {
            for (int i = 0; i < l.length; i++) {
                if (i > 0) sb.append(';');
                sb.append('"').append(l[i].replace("\"", "\"\"")).append('"');
            }
            sb.append('\n');
        }
        try {
            java.nio.file.Files.writeString(fichier.toPath(), sb.toString(), java.nio.charset.StandardCharsets.UTF_8);
            afficherAlerte(Alert.AlertType.INFORMATION, "Planning exporté", "Fichier enregistré : " + fichier.getName());
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur d'export", e.getMessage());
        }
    }

    private void basculerVue(ScrollPane vueActive, Button btnActif) {

        for (ScrollPane sp : new ScrollPane[]{
                vueDashboard, vueDemandes, vueCandidats,
                vuePlanning, vueSuivi
        }) {
            if (sp != null) {
                sp.setVisible(sp == vueActive);
                sp.setManaged(sp == vueActive);
            }
        }

        for (Button btn : new Button[]{
                btnNavDashboard, btnNavCandidats,
                btnNavDemandes, btnNavPlanning, btnNavSuivi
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
}