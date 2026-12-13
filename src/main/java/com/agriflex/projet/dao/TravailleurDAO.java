package com.agriflex.projet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import com.agriflex.projet.model.CritereRechercheTravailleur;
import com.agriflex.projet.model.Travailleur;
import com.agriflex.projet.util.GestionnaireErreurBDD;
import com.agriflex.projet.util.Singleton;

public class TravailleurDAO implements DAO<Travailleur> {

    @Override
    public Travailleur findById(int id) {
        String sql = "SELECT * FROM travailleur WHERE id_candidat = ?";

        Connection conn = Singleton.getConnection();
        if (conn == null) return null;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Erreur findById Travailleur : " + e.getMessage());
        }

        return null;
    }

    @Override
    public List<Travailleur> findAll() {
        List<Travailleur> travailleurs = new ArrayList<>();

        String sql = "SELECT * FROM travailleur";

        Connection conn = Singleton.getConnection();
        if (conn == null) return travailleurs;

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                travailleurs.add(mapResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erreur findAll Travailleur : " + e.getMessage());
        }

        enrichirCompetences(travailleurs);
        return travailleurs;
    }

    @Override
    public boolean update(Travailleur travailleur) {
        if (travailleur == null) {
            return false;
        }

        String sql = "UPDATE travailleur SET id_utilisateur = ?, id_region = ?, "
                + "competences = ?, experience = ?, disponibilite = ?, mobilite = ? "
                + "WHERE id_candidat = ?";

        Connection conn = Singleton.getConnection();
        if (conn == null) return false;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, travailleur.getIdUtilisateur());

            if (travailleur.getIdRegion() == null) {
                stmt.setNull(2, Types.INTEGER);
            } else {
                stmt.setInt(2, travailleur.getIdRegion());
            }

            stmt.setString(3, travailleur.getCompetences());
            stmt.setString(4, travailleur.getExperience());
            stmt.setString(5, travailleur.getDisponibilite());
            stmt.setBoolean(6, travailleur.isMobilite());
            stmt.setInt(7, travailleur.getIdCandidat());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur update Travailleur : " + e.getMessage());
        }

        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM travailleur WHERE id_candidat = ?";

        Connection conn = Singleton.getConnection();
        if (conn == null) return false;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur delete Travailleur : " + e.getMessage());
        }

        return false;
    }

    @Override
    public boolean exists(int id) {
        String sql = "SELECT 1 FROM travailleur WHERE id_candidat = ?";

        Connection conn = Singleton.getConnection();
        if (conn == null) return false;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            System.err.println("Erreur exists Travailleur : " + e.getMessage());
        }

        return false;
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM travailleur";

        Connection conn = Singleton.getConnection();
        if (conn == null) return 0;

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }

        } catch (SQLException e) {
            System.err.println("Erreur count Travailleur : " + e.getMessage());
        }

        return 0;
    }

    public List<Travailleur> rechercherParCriteres(CritereRechercheTravailleur critere) {
        if (critere == null) {
            return findAll();
        }

        List<Travailleur> resultats = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT DISTINCT t.* ");

        if (critere.getIdRegion() != null) {
            sql.append(", CASE WHEN t.id_region = ? THEN 2 WHEN t.mobilite = TRUE THEN 1 ELSE 0 END AS score_region ");
            params.add(critere.getIdRegion());
        }

        sql.append("FROM travailleur t ")
           .append("LEFT JOIN competence c ON c.id_travailleur = t.id_candidat ")
           .append("WHERE 1=1 ");

        // Disponibilité (un seul filtre)
        if (critere.getDisponibilite() != null && !critere.getDisponibilite().isBlank()) {
            if ("DISPONIBLE".equalsIgnoreCase(critere.getDisponibilite().trim())) {
                sql.append("AND UPPER(TRIM(t.disponibilite)) IN ('DISPONIBLE', '1', 'TRUE') ");
            } else {
                sql.append("AND UPPER(TRIM(t.disponibilite)) = UPPER(?) ");
                params.add(critere.getDisponibilite().trim());
            }
        }

        // Région / mobilité
        if (critere.getIdRegion() != null) {
            if (Boolean.TRUE.equals(critere.getMobilite())) {
                sql.append("AND (t.id_region = ? OR t.mobilite = TRUE) ");
            } else {
                sql.append("AND t.id_region = ? ");
            }
            params.add(critere.getIdRegion());
        } else if (Boolean.TRUE.equals(critere.getMobilite())) {
            sql.append("AND t.mobilite = TRUE ");
        }

        // Logement
        if (critere.getLogement() != null && !critere.getLogement().isBlank()) {
            sql.append("AND t.logement = ? ");
            params.add(critere.getLogement().trim());
        }

        // Niveau de mobilité (3 niveaux)
        if (critere.getNiveauMobilite() != null && !critere.getNiveauMobilite().isBlank()) {
            sql.append("AND t.niveau_mobilite = ? ");
            params.add(critere.getNiveauMobilite().trim());
        }

        // Type de contrat souhaité
        if (critere.getTypeContrat() != null && !critere.getTypeContrat().isBlank()) {
            sql.append("AND t.type_contrat_souhaite = ? ");
            params.add(critere.getTypeContrat().trim());
        }

        // Compétence : on ignore la casse et on traite "&" comme "et"
        if (critere.getCompetence() != null && !critere.getCompetence().isBlank()) {
            sql.append("AND (")
               .append("LOWER(REPLACE(IFNULL(t.competences, ''), ' & ', ' et ')) LIKE ? ")
               .append("OR LOWER(REPLACE(IFNULL(c.nom_competence, ''), ' & ', ' et ')) LIKE ?) ");
            String motif = "%" + critere.getCompetence().toLowerCase().trim().replace(" & ", " et ") + "%";
            params.add(motif);
            params.add(motif);
        }

        // Conflit de dates avec une autre mission
        if (critere.getDateDebut() != null || critere.getDateFin() != null) {
            java.time.LocalDate debut = (critere.getDateDebut() != null) ? critere.getDateDebut() : critere.getDateFin();
            java.time.LocalDate fin = (critere.getDateFin() != null) ? critere.getDateFin() : critere.getDateDebut();

            sql.append("AND NOT EXISTS ( ")
               .append("SELECT 1 FROM affectation a ")
               .append("JOIN demande_personnel dp ON a.id_mission = dp.id_mission ")
               .append("WHERE a.id_candidat = t.id_candidat ")
               .append("AND UPPER(a.statut) IN ('ACCEPTEE', 'CONFIRMEE', 'EN_COURS') ")
               .append("AND dp.date_debut <= ? AND dp.date_fin >= ? ")
               .append(") ");
            params.add(java.sql.Date.valueOf(fin));
            params.add(java.sql.Date.valueOf(debut));
        }

        if (critere.getIdRegion() != null) {
            sql.append("ORDER BY score_region DESC, t.id_candidat ASC");
        } else {
            sql.append("ORDER BY t.id_candidat ASC");
        }

        Connection conn = Singleton.getConnection();
        if (conn == null) return resultats;

        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultats.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur recherche dynamique travailleurs : " + e.getMessage());
        }

        enrichirCompetences(resultats);
        return resultats;
    }

    /**
     * Remplit Travailleur.competences à partir de la table competence
     * (id_travailleur = id_candidat), noms nettoyés et sans doublons.
     * Si l'ouvrier n'a rien dans la table competence, on garde l'ancienne valeur.
     */
    private void enrichirCompetences(List<Travailleur> liste) {
        if (liste == null || liste.isEmpty()) return;

        Connection conn = Singleton.getConnection();
        if (conn == null) return;

        Map<Integer, LinkedHashSet<String>> parCandidat = new HashMap<>();
        String sql = "SELECT id_travailleur, nom_competence FROM competence WHERE nom_competence IS NOT NULL";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String propre = nettoyerNomCompetence(rs.getString("nom_competence"));
                if (propre != null) {
                    parCandidat.computeIfAbsent(rs.getInt("id_travailleur"), k -> new LinkedHashSet<>()).add(propre);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur chargement compétences : " + e.getMessage());
            return;
        }

        for (Travailleur t : liste) {
            LinkedHashSet<String> noms = parCandidat.get(t.getIdCandidat());
            if (noms != null && !noms.isEmpty()) {
                t.setCompetences(String.join(", ", noms));
            }
        }
    }

    /** Enlève emojis/symboles au début, remplace "&" par "et", normalise les espaces. */
    private String nettoyerNomCompetence(String nom) {
        if (nom == null) return null;
        String s = nom.trim();
        s = s.replaceAll("^[^\\p{L}\\p{N}]+", "");
        s = s.replace("&", " et ");
        s = s.replaceAll("\\s+", " ").trim();
        if (s.isEmpty()) return null;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    private Travailleur mapResultSet(ResultSet rs) throws SQLException {
        Travailleur travailleur = new Travailleur();

        travailleur.setIdCandidat(rs.getInt("id_candidat"));
        travailleur.setIdUtilisateur(rs.getInt("id_utilisateur"));

        int idRegion = rs.getInt("id_region");
        if (rs.wasNull()) {
            travailleur.setIdRegion(null);
        } else {
            travailleur.setIdRegion(idRegion);
        }

        travailleur.setCompetences(rs.getString("competences"));
        travailleur.setExperience(rs.getString("experience"));
        travailleur.setDisponibilite(rs.getString("disponibilite"));
        travailleur.setMobilite(rs.getBoolean("mobilite"));
        travailleur.setNiveauMobilite(rs.getString("niveau_mobilite"));
        travailleur.setLogement(rs.getString("logement"));
        travailleur.setLangues(rs.getString("langues"));
        travailleur.setTypeContratSouhaite(rs.getString("type_contrat_souhaite"));

        return travailleur;
    }

    @Override
    public boolean create(Travailleur travailleur) {
        if (travailleur == null) {
            return false;
        }

        String sql = "INSERT INTO travailleur "
                + "(id_utilisateur, id_region, competences, experience, disponibilite, mobilite) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = Singleton.getConnection();
        if (conn == null) {
            return false;
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, travailleur.getIdUtilisateur());
            if (travailleur.getIdRegion() == null) {
                stmt.setNull(2, Types.INTEGER);
            } else {
                stmt.setInt(2, travailleur.getIdRegion());
            }
            stmt.setString(3, travailleur.getCompetences());
            stmt.setString(4, travailleur.getExperience());
            stmt.setString(5, travailleur.getDisponibilite());
            stmt.setBoolean(6, travailleur.isMobilite());

            if (stmt.executeUpdate() > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        travailleur.setIdCandidat(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw GestionnaireErreurBDD.traduireException("TravailleurDAO.create", e);
        }
    }

    public Travailleur findByUtilisateurId(int idUtilisateur) {
        String sql = "SELECT * FROM travailleur WHERE id_utilisateur = ?";
        Connection conn = Singleton.getConnection();
        if (conn == null) return null;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUtilisateur);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur findByUtilisateurId Travailleur : " + e.getMessage());
        }
        return null;
    }
}