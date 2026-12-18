package modele;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Tests de l'énumération Maladie : durée de soin, prime et médicament de chaque maladie,
 * choix du bon médicament (seSoignePar) et propositions faites au joueur (proposerMedicaments).
 *
 * @author Fangnon Akouavi
 */

public class MaladieTest {

    @Test
    public void grippe1Jour200EurosAntigrippal() {
        assertEquals(1, Maladie.GRIPPE.getDureeSoin());
        assertEquals(200, Maladie.GRIPPE.getPrime());
        assertEquals(Medicament.ANTIGRIPPAL, Maladie.GRIPPE.getMedicament());
    }

    @Test
    public void fracture2Jours400EurosPlatre() {
        assertEquals(2, Maladie.FRACTURE.getDureeSoin());
        assertEquals(400, Maladie.FRACTURE.getPrime());
        assertEquals(Medicament.PLATRE, Maladie.FRACTURE.getMedicament());
    }

    @Test
    public void infarctus3Jours650EurosAnticoagulant() {
        assertEquals(3, Maladie.INFARCTUS.getDureeSoin());
        assertEquals(650, Maladie.INFARCTUS.getPrime());
        assertEquals(Medicament.ANTICOAGULANT, Maladie.INFARCTUS.getMedicament());
    }

    @Test
    public void fractureSeSoigneParPlatre() {
        assertTrue(Maladie.FRACTURE.seSoignePar(Medicament.PLATRE));
    }

    @Test
    public void fractureNeSeSoignePasParAntibiotique() {
        assertFalse(Maladie.FRACTURE.seSoignePar(Medicament.ANTIBIOTIQUE));
    }

    @Test
    public void antibiotiqueSoignePneumonieEtMeningite() {
        assertTrue(Maladie.PNEUMONIE.seSoignePar(Medicament.ANTIBIOTIQUE));
        assertTrue(Maladie.MENINGITE.seSoignePar(Medicament.ANTIBIOTIQUE));
    }

    @Test
    public void proposerMedicamentsDonneLeBonNombre() {
        assertEquals(3, Maladie.GRIPPE.proposerMedicaments(3).size());
        assertEquals(5, Maladie.GRIPPE.proposerMedicaments(5).size());
        assertEquals(3, Maladie.GRIPPE.proposerMedicaments(3).size());
    }

    @Test
    public void proposerMedicamentsContientToujoursLeBon() {
        for (int i = 0; i < 100; i++) {
            assertTrue(Maladie.GRIPPE.proposerMedicaments(3).contains(Medicament.ANTIGRIPPAL));
        }
    }
}