package jeu;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import evenements.Evenement;
import java.io.ByteArrayInputStream;

/**
 * Tests de la classe Partie.
 * <p>
 * Le constructeur de Partie demande la difficulté au clavier.
 * Dans un test, personne ne tape au clavier, alors on remplace le clavier
 * par un texte préparé à l'avance avec System.setIn.
 * Ici le texte est "2", ce qui choisit la difficulté NORMAL.
 *
 * @author DJELGOU Hamidou
 * @version V2
 */
public class PartieTest {

    private Partie partie;

    /** Avant chaque test, une nouvelle partie en difficulté NORMAL. */
    @BeforeEach
    public void preparer() {
        System.setIn(new ByteArrayInputStream("2\n".getBytes()));//
        partie = new Partie();
    }

    /** Une partie qui vient de commencer n'est pas terminée. */
    @Test
    public void nouvellePartieNEstPasTerminee() {
        assertFalse(partie.estTerminee());
    }

    /** tirerEvenement renvoie toujours un événement, jamais null (on essaie 100 fois). */
    @Test
    public void tirerEvenementNeRenvoieJamaisNull() {
        for (int i = 0; i < 100; i++) {
            Evenement e = partie.tirerEvenement();
            assertNotNull(e);
        }
    }

    /** Chaque événement tiré a un texte à afficher au joueur. */
    @Test
    public void evenementTireAUneDescription() {
        for (int i = 0; i < 100; i++) {
            assertNotNull(partie.tirerEvenement().getDescription());
        }
    }

    /** Pour l'instant, le score vaut 0 (la formule sera choisie en V3). */
    @Test
    public void scoreVautZeroPourLInstant() {
        assertEquals(0, partie.calculerScore());
    }
}
