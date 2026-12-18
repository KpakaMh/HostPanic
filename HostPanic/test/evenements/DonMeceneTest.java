package evenements;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import modele.Clinique;
import modele.Medecin;
import modele.Soignant;
class DonMeceneTest {

    @Test
    void testGetDescriptionNonVide() {
        Evenement don = new DonMecene();
        assertFalse(don.getDescription().isBlank());
    }

    // Le test du message de l'exception BudgetInsuffisant a été retiré,
    // car le groupe a supprimé l'exception le 02/12 (remplacée par des if / else).

    @Test
    void refuseLeRecrutementQuandBudgetInsuffisant() {
        Clinique clinique = new Clinique(300);
        Soignant medecin = new Medecin("Doom", "Victor", 200);

        int nombreSoignantsInitial = clinique.getSoignants().size();
        int budgetInitial = clinique.getBudget();

        // Avec 300 €, le recrutement (500 €) n'a pas lieu
        clinique.recruter(medecin);
        assertEquals(nombreSoignantsInitial, clinique.getSoignants().size());
        assertEquals(budgetInitial, clinique.getBudget());
    }
}
