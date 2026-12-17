package evenements;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import modele.Clinique;
import modele.BudgetInsuffisant;
import modele.Medecin;
import modele.Soignant;
class DonMeceneTest {

    @Test
    void testGetDescriptionNonVide() {
        Evenement don = new DonMecene();
        assertFalse(don.getDescription().isBlank());
    }

    @Test
    void conserveLeMessageDeLerreur() {
        String messageAttendu = "Budget insuffisant : votre budget est de 200 €.";
        BudgetInsuffisant exception = new BudgetInsuffisant(messageAttendu);

        assertEquals(messageAttendu, exception.getMessage());
    }

    @Test
    void refuseLeRecrutementQuandBudgetInsuffisant() throws BudgetInsuffisant{
        Clinique clinique = new Clinique(300);
        Soignant medecin = new Medecin("Dupont", "Jean", 200);

        int nombreSoignantsInitial = clinique.getSoignants().size();
        int budgetInitial = clinique.getBudget();

       

        assertThrows(BudgetInsuffisant.class, () -> clinique.recruter(medecin));
        assertEquals(nombreSoignantsInitial, clinique.getSoignants().size());
        assertEquals(budgetInitial, clinique.getBudget());
    }
}