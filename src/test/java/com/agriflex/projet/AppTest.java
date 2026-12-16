package com.agriflex.projet;

import java.sql.Connection;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

import com.agriflex.projet.dao.UtilisateurDAO;
import com.agriflex.projet.model.DemandePersonnel;
import com.agriflex.projet.model.Travailleur;
import com.agriflex.projet.model.Utilisateur;
import com.agriflex.projet.service.AuthService;
import com.agriflex.projet.service.MatchingService;
import com.agriflex.projet.util.Singleton;

public class AppTest {

    // 1. Test du Design Pattern Singleton (Connexion BDD)
    @Test
    public void testSingletonConnection() {
        Connection conn1 = Singleton.getConnection();
        Connection conn2 = Singleton.getConnection();

        assertNotNull("La connexion ne doit pas être nulle", conn1);
        assertSame("Singleton doit retourner la même instance de connexion", conn1, conn2);
    }

    // 2. Test de la couche DAO (Authentification CIN + Téléphone)
    @Test
    public void testUtilisateurDaoFindByCinAndPhone() {
        UtilisateurDAO dao = new UtilisateurDAO();

        // Test avec un utilisateur inexistant
        Utilisateur inexistant = dao.findByCinAndPhone("XX000000", "0600000000");
        assertNull("Doit retourner null pour un utilisateur inexistant", inexistant);
    }

    // 3. Test de la couche Service : AuthService (Génération et validation OTP)
    @Test
    public void testAuthServiceOtp() {
        AuthService authService = new AuthService();
        String telephone = "0612345678";

        // Vérification de la génération d'un code OTP à 4 chiffres
        String otp = authService.genererCodeOTP(telephone);
        assertNotNull("Le code OTP ne doit pas être null", otp);
        assertEquals("Le code OTP doit contenir exactement 4 chiffres", 4, otp.length());
        assertTrue("Le code OTP doit être uniquement numérique", otp.matches("\\d{4}"));

        // Vérification de la validation OTP
        assertTrue("La validation doit réussir avec le bon code", authService.validerOTP(telephone, otp));
        assertFalse("La validation doit échouer avec un mauvais code", authService.validerOTP(telephone, "0000"));
    }

    // 4. Test de la couche Service : MatchingService (Filtrage disponibilité + compétence + effectif)
    @Test
    public void testMatchingServiceFiltrage() {
        MatchingService matchingService = new MatchingService();

        DemandePersonnel demande = new DemandePersonnel();
        demande.setCompetenceRequise("Récolte");
        demande.setNombreTravailleurs(2);

        List<Travailleur> resultat = matchingService.trouverTravailleursCompatibles(demande);

        assertNotNull("La liste retournée ne doit pas être nulle", resultat);
        assertTrue("Le nombre de travailleurs ne doit pas dépasser l'effectif demandé", resultat.size() <= 2);

        for (Travailleur t : resultat) {
            String dispo = t.getDisponibilite() != null ? t.getDisponibilite().trim().toUpperCase() : "";
            assertTrue("Tous les travailleurs filtrés doivent être Disponibles (1 ou DISPONIBLE), trouvé : " + dispo,
                    "1".equals(dispo) || "DISPONIBLE".equals(dispo));
        }
    }

    // 5. Test de la connexion d'un utilisateur existant en base (Alami Ahmed)
    @Test
    public void testUtilisateurExistant() {
        com.agriflex.projet.dao.UtilisateurDAO userDao = new com.agriflex.projet.dao.UtilisateurDAO();
        AuthService authService = new AuthService();

        String cinTest = "AB123456";
        String telTest = "0600000000";

        // S'assurer que l'utilisateur de test existe avant la vérification
        Utilisateur existant = userDao.findByCinAndPhone(cinTest, telTest);
        boolean creePourTest = false;

        if (existant == null) {
            Utilisateur nouveau = new Utilisateur();
            nouveau.setNom("Alami");
            nouveau.setPrenom("Ahmed");
            nouveau.setCin(cinTest);
            nouveau.setTelephone(telTest);
            nouveau.setMotDePasseHashe("hash_test_alami");
            nouveau.setRole("CANDIDAT");
            creePourTest = userDao.create(nouveau);
            assertTrue("L'utilisateur de test doit pouvoir être inséré", creePourTest);
        }

        try {
            Utilisateur user = authService.authentifierParCinEtTelephone(cinTest, telTest);
            assertNotNull("L'utilisateur AB123456 doit exister dans MySQL", user);
            assertEquals("Alami", user.getNom());
        } finally {
            if (creePourTest) {
                Utilisateur aSupprimer = userDao.findByCinAndPhone(cinTest, telTest);
                if (aSupprimer != null && aSupprimer.getIdUtilisateur() > 0) {
                    userDao.delete(aSupprimer.getIdUtilisateur());
                }
            }
        }
    }

    // 6. Test de la couche DAO : CompetenceDAO (Ajout, lecture et suppression)
    @Test
    public void testCompetenceDao() {
        com.agriflex.projet.dao.UtilisateurDAO userDao = new com.agriflex.projet.dao.UtilisateurDAO();
        com.agriflex.projet.dao.TravailleurDAO travailleurDao = new com.agriflex.projet.dao.TravailleurDAO();
        com.agriflex.projet.dao.CompetenceDAO compDao = new com.agriflex.projet.dao.CompetenceDAO();

        String suffixe = String.valueOf(System.currentTimeMillis());

        // 1. Préparer un utilisateur + profil travailleur valide (contrainte FK id_travailleur -> travailleur.id_candidat)
        com.agriflex.projet.model.Utilisateur userTest = new com.agriflex.projet.model.Utilisateur();
        userTest.setNom("TestCompetence");
        userTest.setPrenom("Agri");
        userTest.setCin("TC" + suffixe.substring(suffixe.length() - 6));
        userTest.setTelephone("06" + suffixe.substring(suffixe.length() - 8));
        userTest.setMotDePasseHashe("hash_test_competence");
        userTest.setRole("CANDIDAT");
        assertTrue("L'utilisateur de test doit être créé", userDao.create(userTest));

        com.agriflex.projet.model.Travailleur travailleurTest = new com.agriflex.projet.model.Travailleur();
        travailleurTest.setIdUtilisateur(userTest.getIdUtilisateur());
        travailleurTest.setDisponibilite("1");
        travailleurTest.setMobilite(true);
        assertTrue("Le profil travailleur de test doit être créé", travailleurDao.create(travailleurTest));

        int idTravailleur = travailleurTest.getIdCandidat();
        int idCompCree = -1;

        try {
            // 2. Ajout de la compétence
            com.agriflex.projet.model.Competence comp = new com.agriflex.projet.model.Competence();
            comp.setNomCompetence("Test JUnit Irrigation");
            comp.setDescription("Irrigation goutte-à-goutte");
            comp.setIdTravailleur(idTravailleur);

            assertTrue("La compétence doit être ajoutée en base", compDao.create(comp));
            idCompCree = comp.getIdCompetence();

            // 3. Lecture des compétences du travailleur
            List<com.agriflex.projet.model.Competence> liste = compDao.getByTravailleur(idTravailleur);
            assertFalse("La liste des compétences ne doit pas être vide", liste.isEmpty());
            assertTrue(
                "La compétence créée doit être présente dans la liste",
                liste.stream().anyMatch(c -> "Test JUnit Irrigation".equals(c.getNomCompetence()))
            );
        } finally {
            // 4. Nettoyage des données de test (la suppression de l'utilisateur/travailleur cascade si configurée)
            if (idCompCree > 0) {
                compDao.delete(idCompCree);
            }
            if (idTravailleur > 0) {
                travailleurDao.delete(idTravailleur);
            }
            if (userTest.getIdUtilisateur() > 0) {
                userDao.delete(userTest.getIdUtilisateur());
            }
        }
    }
}