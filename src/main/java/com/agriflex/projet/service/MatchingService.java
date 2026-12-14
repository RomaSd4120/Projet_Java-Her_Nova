package com.agriflex.projet.service;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.agriflex.projet.dao.AffectationDAO;
import com.agriflex.projet.dao.TravailleurDAO;
import com.agriflex.projet.model.CritereRechercheTravailleur;
import com.agriflex.projet.model.DemandePersonnel;
import com.agriflex.projet.model.Travailleur;

public class MatchingService {
    private final TravailleurDAO travailleurDAO = new TravailleurDAO();
    private final AffectationDAO affectationDAO = new AffectationDAO();

    public List<Travailleur> rechercherTravailleurs(CritereRechercheTravailleur critere) {
        List<Travailleur> candidats = (critere == null)
                ? travailleurDAO.findAll()
                : travailleurDAO.rechercherParCriteres(critere);

        if (candidats == null || candidats.isEmpty()) {
            return List.of();
        }

        if (critere != null && (critere.getDateDebut() != null || critere.getDateFin() != null)) {
            LocalDate debut = (critere.getDateDebut() != null) ? critere.getDateDebut() : critere.getDateFin();
            LocalDate fin = (critere.getDateFin() != null) ? critere.getDateFin() : critere.getDateDebut();

            return candidats.stream()
                    .filter(t -> !affectationDAO.aUnConflitDeDates(t.getIdCandidat(), debut, fin))
                    .collect(Collectors.toList());
        }

        return candidats;
    }

    /**
     * Matching d'une mission.
     * - 1 compétence requise : même comportement qu'avant.
     * - Plusieurs compétences (séparées par une virgule) : on garde tous les ouvriers qui en ont
     *   au moins une, classés du plus compatible (toutes les compétences) au moins compatible.
     */
    public List<Travailleur> trouverTravailleursPourMission(DemandePersonnel demande) {
        if (demande == null) {
            return List.of();
        }

        List<String> requises = decouperCompetences(demande.getCompetenceRequise());
        int limite = Math.max(0, demande.getNombreTravailleurs());

        CritereRechercheTravailleur critere = new CritereRechercheTravailleur();
        critere.setDisponibilite("DISPONIBLE");
        critere.setDateDebut(demande.getDateDebut());
        critere.setDateFin(demande.getDateFin());

        if (requises.size() <= 1) {
            critere.setCompetence(demande.getCompetenceRequise());
            return rechercherTravailleurs(critere).stream()
                    .limit(limite)
                    .collect(Collectors.toList());
        }

        // Plusieurs compétences : on ne filtre pas en SQL, on classe en Java
        List<Travailleur> candidats = rechercherTravailleurs(critere);
        return candidats.stream()
                .filter(t -> !competencesCommunes(t, requises).isEmpty())
                .sorted(Comparator.comparingInt((Travailleur t) -> competencesCommunes(t, requises).size()).reversed())
                .limit(limite)
                .collect(Collectors.toList());
    }

    public List<Travailleur> trouverTravailleursCompatibles(DemandePersonnel demande) {
        return trouverTravailleursPourMission(demande);
    }

    // =========================================================================
    // OUTILS : compétences multiples
    // =========================================================================

    /** "Récolte de tomates, Conduite de tracteur" -> ["Récolte de tomates", "Conduite de tracteur"] */
    public static List<String> decouperCompetences(String texte) {
        List<String> liste = new ArrayList<>();
        if (texte == null) return liste;
        for (String part : texte.split(",")) {
            String p = part.trim();
            if (!p.isEmpty()) liste.add(p);
        }
        return liste;
    }

    /** Compétences requises que cet ouvrier possède (comparaison sans accents, emoji, majuscules, & = et). */
    public List<String> competencesCommunes(Travailleur t, List<String> requises) {
        List<String> communes = new ArrayList<>();
        if (t == null || requises == null || requises.isEmpty()) return communes;

        List<String> siennes = new ArrayList<>();
        if (t.getCompetences() != null) {
            for (String s : t.getCompetences().split(",")) {
                String n = normaliser(s);
                if (!n.isEmpty()) siennes.add(n);
            }
        }

        for (String requise : requises) {
            String r = normaliser(requise);
            if (r.isEmpty()) continue;
            for (String s : siennes) {
                if (s.contains(r) || r.contains(s)) {
                    communes.add(requise);
                    break;
                }
            }
        }
        return communes;
    }

    private static String normaliser(String s) {
        if (s == null) return "";
        String x = s.replace("&", " et ");
        x = Normalizer.normalize(x, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
        return x.replaceAll("[^a-z0-9]+", " ").trim();
    }
}