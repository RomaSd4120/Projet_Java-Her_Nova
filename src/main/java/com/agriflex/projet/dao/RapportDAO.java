package com.agriflex.projet.dao;

import com.agriflex.projet.model.Rapport;
import com.agriflex.projet.util.Singleton;
import com.agriflex.projet.util.GestionnaireErreurBDD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RapportDAO {

    private final Connection connection =
            Singleton.getConnectionOuLeverException("RapportDAO");

    // Nombre total des utilisateurs
    public long getTotalUtilisateurs() {
        return compter("SELECT COUNT(*) FROM utilisateur");
    }

    // Nombre total des travailleurs
    public long getTotalTravailleurs() {
        return compter("SELECT COUNT(*) FROM travailleur");
    }

    // Nombre total des entreprises
    public long getTotalEntreprises() {
        return compter("SELECT COUNT(*) FROM entreprise_agricole");
    }

    // Nombre des missions ouvertes
    public long getMissionsOuvertes() {
        return compter(
            "SELECT COUNT(*) FROM demande_personnel WHERE UPPER(statut) = 'OUVERTE'"
        );
    }

    // Nombre total des affectations
    public long getTotalAffectations() {
        return compter("SELECT COUNT(*) FROM affectation");
    }

    // Méthode générale pour compter les données
    private long compter(String sql) {

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }

            return 0;

        } catch (SQLException e) {
            throw GestionnaireErreurBDD.traduireException(
                "RapportDAO.compter", e
            );
        }
    }

    // Génération de tous les rapports
    public List<Rapport> genererRapports() {

        List<Rapport> rapports = new ArrayList<>();

        rapports.add(new Rapport(
            "Total utilisateurs",
            "Nombre total des utilisateurs inscrits",
            getTotalUtilisateurs(),
            "Utilisateurs"
        ));

        rapports.add(new Rapport(
            "Total travailleurs",
            "Nombre total des travailleurs",
            getTotalTravailleurs(),
            "Travailleurs"
        ));

        rapports.add(new Rapport(
            "Total entreprises",
            "Nombre total des entreprises agricoles",
            getTotalEntreprises(),
            "Entreprises"
        ));

        rapports.add(new Rapport(
            "Missions ouvertes",
            "Nombre total des missions ouvertes",
            getMissionsOuvertes(),
            "Missions"
        ));

        rapports.add(new Rapport(
            "Total affectations",
            "Nombre total des affectations",
            getTotalAffectations(),
            "Affectations"
        ));

        return rapports;
    }
}