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

    /**
     * Au début d'une partie NORMAL (10 000 €, réputation 50),
     * le score vaut 10000 / 100 + 50 x 10 = 100 + 500 = 600.
     */
    @Test
    public void scoreDeDepartVaut600() {
        assertEquals(600, partie.calculerScore());
    }
}
