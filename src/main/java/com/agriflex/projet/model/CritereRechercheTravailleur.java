package com.agriflex.projet.model;

import java.time.LocalDate;

public class CritereRechercheTravailleur {
    private Integer idRegion;
    private String competence;
    private String disponibilite;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Boolean mobilite;

    // Nouveaux critères : Logement, Mobilité (3 niveaux), Type de contrat
    private String logement;
    private String niveauMobilite;
    private String typeContrat;

    public CritereRechercheTravailleur() {}

    public Integer getIdRegion() { return idRegion; }
    public void setIdRegion(Integer idRegion) { this.idRegion = idRegion; }

    public String getCompetence() { return competence; }
    public void setCompetence(String competence) { this.competence = competence; }

    public String getDisponibilite() { return disponibilite; }
    public void setDisponibilite(String disponibilite) { this.disponibilite = disponibilite; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public Boolean getMobilite() { return mobilite; }
    public void setMobilite(Boolean mobilite) { this.mobilite = mobilite; }

    public String getLogement() { return logement; }
    public void setLogement(String logement) { this.logement = logement; }

    public String getNiveauMobilite() { return niveauMobilite; }
    public void setNiveauMobilite(String niveauMobilite) { this.niveauMobilite = niveauMobilite; }

    public String getTypeContrat() { return typeContrat; }
    public void setTypeContrat(String typeContrat) { this.typeContrat = typeContrat; }
}