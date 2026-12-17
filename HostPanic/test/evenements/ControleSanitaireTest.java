package evenements;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;
import java.util.Scanner;
import modele.Clinique;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires pour la classe ControleSanitaire.
 *
 * @author Valentin Painceira
 */
public class ControleSanitaireTest {

    @Test
    public void testTirerMotAleatoireNonVide() {
        ControleSanitaire cs = new ControleSanitaire();
        String mot = cs.tirerMotAleatoire();
        assertNotNull(mot);
        assertFalse(mot.isEmpty());
    }

    @Test
    public void testDeroulementControleSanitaire() {
        Clinique clinique = new Clinique(1000);
        int repInitiale = clinique.getReputation();

        // On prédit les 2 premiers mots tirés avec Random(0)
        ControleSanitaire predicteur = new ControleSanitaire(new Random(0), new Scanner(""));
        String mot1 = predicteur.tirerMotAleatoire();
        String mot2 = predicteur.tirerMotAleatoire();

        // Scénario : 1er mot juste (+1), 2e mot juste en majuscules (+1), 3e mot faux (-2)
        // Bilan attendu : +1 + 1 - 2 = 0
        Scanner fauxScanner = new Scanner(mot1 + "\n" + mot2.toUpperCase() + "\nmauvais_mot\n");
        ControleSanitaire cs = new ControleSanitaire(new Random(0), fauxScanner);

        cs.appliquer(clinique);

        assertEquals(repInitiale, clinique.getReputation());
    }
}
