package modele;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

/**
 * Tests de l'énumération Medicament.
 * On vérifie le prix des médicaments, et que chaque maladie a bien un médicament
 * pour être soignée.
 *
 * @author DJELGOU Hamidou
 * @version V2
 */
public class MedicamentTest {

    /** Chaque médicament coûte 50 € (règle de la feuille de route). */
    @Test
    public void chaqueMedicamentCoute50() {
        for (Medicament m : Medicament.values()) {
            assertEquals(50, m.getPrix());
        }
    }

    /** Chaque maladie a un médicament, sinon le patient ne pourrait jamais être soigné. */
    @Test
    public void chaqueMaladieAUnMedicament() {
        for (Maladie maladie : Maladie.values()) {
            assertNotNull(maladie.getMedicament());
        }
    }

    /** La grippe se soigne avec l'antigrippal. */
    @Test
    public void grippeSeSoigneAvecAntigrippal() {
        assertEquals(Medicament.ANTIGRIPPAL, Maladie.GRIPPE.getMedicament());
    }
}
