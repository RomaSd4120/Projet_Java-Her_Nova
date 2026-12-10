package com.agriflex.projet.service;

import com.agriflex.projet.dao.RegionDAO;
import com.agriflex.projet.model.StatistiqueRegion;

import java.util.List;

public class StatistiqueService {

    private final RegionDAO regionDAO = new RegionDAO();

    // Recuperer les statistiques depuis la base de donnees
    public List<StatistiqueRegion> obtenirTableauDeBordRegional() {
        List<StatistiqueRegion> statistiques = regionDAO.getStatistiquesParRegion();
        return statistiques != null ? statistiques : List.of();
    }

    // Calculer le taux de disponibilite d'une region
    public double calculerTauxDisponibilite(StatistiqueRegion statistique) {

        if (statistique == null || statistique.getTotalTravailleurs() <= 0) {
            return 0.0;
        }

        return (double) statistique.getTravailleursDisponibles()
                / statistique.getTotalTravailleurs() * 100;
    }

    // Calculer le nombre total de travailleurs
    public int calculerTotalTravailleurs(List<StatistiqueRegion> statistiques) {

        int total = 0;

        if (statistiques == null) {
            return total;
        }

        for (StatistiqueRegion statistique : statistiques) {
            if (statistique != null) {
                total += statistique.getTotalTravailleurs();
            }
        }

        return total;
    }

    // Calculer le nombre total de travailleurs disponibles
    public int calculerTotalTravailleursDisponibles(List<StatistiqueRegion> statistiques) {

        int total = 0;

        if (statistiques == null) {
            return total;
        }

        for (StatistiqueRegion statistique : statistiques) {
            if (statistique != null) {
                total += statistique.getTravailleursDisponibles();
            }
        }

        return total;
    }

    // Calculer le nombre total de missions ouvertes
    public int calculerTotalMissionsOuvertes(List<StatistiqueRegion> statistiques) {

        int total = 0;

        if (statistiques == null) {
            return total;
        }

        for (StatistiqueRegion statistique : statistiques) {
            if (statistique != null) {
                total += statistique.getMissionsOuvertes();
            }
        }

        return total;
    }
}
