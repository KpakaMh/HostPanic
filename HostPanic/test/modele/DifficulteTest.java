package modele;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

/**
 * Tests de l'énumération Difficulte.
 * On vérifie que chaque difficulté donne le bon budget de départ
 * (valeurs de la feuille de route, page 3).
 *
 * @author DJELGOU Hamidou
 * @version V2
 */
public class DifficulteTest {

    /** En mode facile, la clinique démarre avec 15 000 €. */
    @Test
    public void facileDonne15000() {
        assertEquals(15000, Difficulte.FACILE.getBudgetInitial());
    }

    /** En mode normal, la clinique démarre avec 10 000 €. */
    @Test
    public void normalDonne10000() {
        assertEquals(10000, Difficulte.NORMAL.getBudgetInitial());
    }

    /** En mode difficile, la clinique démarre avec 6 000 €. */
    @Test
    public void difficileDonne6000() {
        assertEquals(6000, Difficulte.DIFFICILE.getBudgetInitial());
    }

    /** Il y a exactement 3 difficultés, dans l'ordre facile, normal, difficile (l'ordre du menu). */
    @Test
    public void troisDifficultesDansLOrdre() {
        Difficulte[] toutes = Difficulte.values();
        assertEquals(3, toutes.length);
        assertEquals(Difficulte.FACILE, toutes[0]);
        assertEquals(Difficulte.NORMAL, toutes[1]);
        assertEquals(Difficulte.DIFFICILE, toutes[2]);
    }

    /** Plus la difficulté est grande, plus le budget de départ est petit. */
    @Test
    public void plusDifficileMoinsDArgent() {
        assertTrue(Difficulte.FACILE.getBudgetInitial() > Difficulte.NORMAL.getBudgetInitial());
        assertTrue(Difficulte.NORMAL.getBudgetInitial() > Difficulte.DIFFICILE.getBudgetInitial());
    }
}
