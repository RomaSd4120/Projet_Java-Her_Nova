package com.agriflex.projet.service;

import com.agriflex.projet.model.StatistiqueRegion;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;


public class StatistiqueServiceTest {

    private final StatistiqueService service = new StatistiqueService();

    @Test
    public void testCalculerTauxDisponibilite() {
        StatistiqueRegion region =
                new StatistiqueRegion(1, "Souss-Massa", 20, 15, 3);

        double resultat = service.calculerTauxDisponibilite(region);

        assertEquals(75.0, resultat, 0.01);
    }

    @Test
    public void testCalculerTauxDisponibiliteSansTravailleurs() {
        StatistiqueRegion region =
                new StatistiqueRegion(1, "Souss-Massa", 0, 0, 0);

        assertEquals(0.0, service.calculerTauxDisponibilite(region), 0.01);
    }

    @Test
    public void testCalculerTauxDisponibiliteAvecRegionNull() {
        assertEquals(0.0, service.calculerTauxDisponibilite(null), 0.01);
    }

    @Test
    public void testCalculerTotalTravailleurs() {
        List<StatistiqueRegion> statistiques = Arrays.asList(
                new StatistiqueRegion(1, "Region A", 20, 15, 3),
                new StatistiqueRegion(2, "Region B", 10, 5, 2)
        );

        assertEquals(30, service.calculerTotalTravailleurs(statistiques));
    }

    @Test
    public void testCalculerTotalTravailleursDisponibles() {
        List<StatistiqueRegion> statistiques = Arrays.asList(
                new StatistiqueRegion(1, "Region A", 20, 15, 3),
                new StatistiqueRegion(2, "Region B", 10, 5, 2)
        );

        assertEquals(20,
                service.calculerTotalTravailleursDisponibles(statistiques));
    }

    @Test
    public void testCalculerTotalMissionsOuvertes() {
        List<StatistiqueRegion> statistiques = Arrays.asList(
                new StatistiqueRegion(1, "Region A", 20, 15, 3),
                new StatistiqueRegion(2, "Region B", 10, 5, 2)
        );

        assertEquals(5,
                service.calculerTotalMissionsOuvertes(statistiques));
    }

    @Test
    public void testCalculsAvecListeVide() {
        List<StatistiqueRegion> statistiques = List.of();

        assertEquals(0, service.calculerTotalTravailleurs(statistiques));
        assertEquals(0, service.calculerTotalTravailleursDisponibles(statistiques));
        assertEquals(0, service.calculerTotalMissionsOuvertes(statistiques));
    }

    @Test
    public void testCalculsAvecListeNull() {
        assertEquals(0, service.calculerTotalTravailleurs(null));
        assertEquals(0, service.calculerTotalTravailleursDisponibles(null));
        assertEquals(0, service.calculerTotalMissionsOuvertes(null));
    }
        @Test
    public void testCalculsAvecElementsNullDansListe() {
        List<StatistiqueRegion> statistiques = Arrays.asList(
                new StatistiqueRegion(1, "Region A", 20, 15, 3),
                null,
                new StatistiqueRegion(2, "Region B", 10, 5, 2)
        );

        assertEquals(30, service.calculerTotalTravailleurs(statistiques));
        assertEquals(20,
                service.calculerTotalTravailleursDisponibles(statistiques));
        assertEquals(5,
                service.calculerTotalMissionsOuvertes(statistiques));
    }
}

