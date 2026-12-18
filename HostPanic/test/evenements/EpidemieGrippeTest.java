package evenements;

import static org.junit.jupiter.api.Assertions.*;

import modele.Clinique;
import org.junit.jupiter.api.Test;

/**
 * Tests de {@link EpidemieGrippe} : description et arrivée des patients.
 *
 * @author Mouhamadou Kpaka Adesanya
 * @version V2
 */
class EpidemieGrippeTest {

    /**
     * Vérifie que la description n'est pas vide.
     *
     * @author Mouhamadou Kpaka Adesanya
     */
    @Test
    void descriptionNonVide() {
        assertFalse(new EpidemieGrippe().getDescription().isBlank());
    }

    /**
     * Vérifie que l'épidémie ajoute trois patients à la clinique.
     * <p>
     * L'épidémie envoie au plus 5 patients, mais la clinique n'a que 3 places au départ.
     *
     * @author Mouhamadou Kpaka Adesanya
     */
    @Test
    void ajouteTroisPatients() {
        Clinique c = new Clinique(10000);
        int avant = c.getPatients().size();

        new EpidemieGrippe().appliquer(c);

        assertEquals(avant + 3, c.getPatients().size());
    }
}