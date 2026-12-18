package evenements;

import java.util.Random;
import java.util.Scanner;
import modele.Clinique;

/**
 * Représente la classe ControleSanitaire, un événement
 * où le joueur doit recopier un maximum de mots dans un temps limité.
 * Chaque mot réussi rapporte +1 de réputation et chaque mot raté retire 2 de réputation.
 *
 * @author Valentin Painceira
 */
public class ControleSanitaire extends Evenement {

    private static final int GAIN_REPUTATION_MOT = 1;
    private static final int PERTE_REPUTATION_MOT = -2;
    private static final long TEMPS_LIMITE_MS = 30000L; // 30 secondes

    private static final String[] MOTS = {
        "hopital",
        "hygiene",
        "sterile",
        "clinique",
        "desinfectant",
        "lavage",
        "gants",
        "masque",
        "balai",
        "javel",
        "savon",
        "eponge",
        "serpillere",
        "blouse",
        "alcool",
        "propre",
        "nettoyage",
        "bacterie",
        "virus",
        "microbe",
        "poubelle",
        "dechet",
        "seringue",
        "pansement",
        "charlotte",
        "gel"
    };

    private final Random random;
    private final Scanner scanner;

    /**
     * Crée un événement de contrôle sanitaire avec sa description par défaut.
     * @author Valentin Painceira
     */
    public ControleSanitaire() {
        this(new Random(), new Scanner(System.in));
    }

    /**
     * Constructeur permettant d utiliser Random et un Scanner.
     *
     * @param random générateur aléatoire
     * @param scanner source de lecture des saisies
     * @author Valentin Painceira
     */
    public ControleSanitaire(Random random, Scanner scanner) {
        super("Contrôle sanitaire : tapez un maximum de mots en "
                + (TEMPS_LIMITE_MS / 1000) + " secondes (+1 réputation par mot réussi, -2 par mot raté) ");
        this.random = random;
        this.scanner = scanner;
    }

    /**
     * Tire un mot au hasard dans la liste des mots du contrôle sanitaire.
     *
     * @return le mot choisi aléatoirement
     * @author Valentin Painceira
     */
    public String tirerMotAleatoire() {
        return MOTS[this.random.nextInt(MOTS.length)];
    }

    /**
     * Lance le mini-jeu de contrôle sanitaire sur la clinique.
     *
     * @param c la clinique concernée par le contrôle
     * @author Valentin Painceira
     */
    @Override
    public void appliquer(Clinique c) {
        int bilan = 0;

        System.out.println("Début du contrôle ! Vous avez " + (TEMPS_LIMITE_MS / 1000) + " secondes :");

        long fin = System.currentTimeMillis() + TEMPS_LIMITE_MS;

        while (System.currentTimeMillis() < fin) {
            String motAttendu = tirerMotAleatoire();
            long resteSec = (fin - System.currentTimeMillis()) / 1000;
            System.out.print("[" + resteSec + "s restantes] Tapez \"" + motAttendu + "\" : ");

            if (!this.scanner.hasNextLine()) {
                break;
            }

            String saisie = this.scanner.nextLine().trim();

            if (System.currentTimeMillis() > fin) {
                System.out.println("Temps écoulé ! Ce dernier mot ne compte pas.");
                break;
            }

            if (motAttendu.equalsIgnoreCase(saisie)) {
                bilan += GAIN_REPUTATION_MOT;
                c.modifierReputation(GAIN_REPUTATION_MOT);
                System.out.println("Correct ! (+1 réputation)");
            } else {
                bilan += PERTE_REPUTATION_MOT;
                c.modifierReputation(PERTE_REPUTATION_MOT);
                System.out.println("Raté ! Il fallait taper : " + motAttendu + " (-2 réputation)");
            }
        }

        System.out.println("Fin du contrôle ! Bilan réputation : " + bilan
                + " (réputation actuelle : " + c.getReputation() + " / 100)");
    }
}
