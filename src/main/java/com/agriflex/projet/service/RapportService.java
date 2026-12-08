package com.agriflex.projet.service;

import com.agriflex.projet.dao.RapportDAO;
import com.agriflex.projet.model.Rapport;

import java.util.List;

public class RapportService {

    private final RapportDAO rapportDAO = new RapportDAO();

    public List<Rapport> obtenirTousLesRapports() {
        return rapportDAO.genererRapports();
    }

    public long obtenirTotalUtilisateurs() {
        return rapportDAO.getTotalUtilisateurs();
    }

    public long obtenirTotalTravailleurs() {
        return rapportDAO.getTotalTravailleurs();
    }

    public long obtenirTotalEntreprises() {
        return rapportDAO.getTotalEntreprises();
    }

    public long obtenirMissionsOuvertes() {
        return rapportDAO.getMissionsOuvertes();
    }

    public long obtenirTotalAffectations() {
        return rapportDAO.getTotalAffectations();
    }
}