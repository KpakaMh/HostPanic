package modele;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;



class BudgetInsuffisantTest {

    @Test
    void conserveLeMessageDeLerreur() {
        String messageAttendu = "Budget insuffisant : votre budget est de 200 €.";
        BudgetInsuffisant exception = new BudgetInsuffisant(messageAttendu);

        assertEquals(messageAttendu, exception.getMessage());
    }

    @Test
    void refuseLeRecrutementQuandBudgetInsuffisant() {
        Clinique clinique = new Clinique(300);
        Soignant soignant = new Medecin("Dupont", "Jean", 200);
        
        int nombreSoignantsInitial = clinique.getSoignants().size();
        int budgetInitial = clinique.getBudget();

        assertThrows(BudgetInsuffisant.class, () -> clinique.recruter(soignant));
        assertEquals(nombreSoignantsInitial, clinique.getSoignants().size());
        assertEquals(budgetInitial, clinique.getBudget());
}
}
