package evenements;

import java.util.Random;
import modele.Clinique;
import modele.Maladie;
import modele.Patient;

/**
 * Épidémie de grippe : jusqu'à cinq patients grippés arrivent d'un coup à la clinique.
 * <p>
 * Le nombre de patients est limité à la capacité totale de la clinique :
 * l'épidémie ne peut pas faire entrer plus de patients que l'hôpital n'en accueille.
 * Chaque patient a une gravité tirée au hasard entre 1 et 4. La grippe dure
 * 1 jour : chaque patient guérit donc au premier soin.
 *
 * @author Mouhamadou Kpaka Adesanya
 * @version V2
 */
public class EpidemieGrippe extends Evenement {

    /** Nombre de patients grippés qui arrivent d'un coup, si la capacité le permet. Valeur fixe. */
    private static final int NB_PATIENTS = 5;

    /** Noms possibles des patients de l'épidémie. */
    private static final String[] NOMS = {"Martin", "Bernard", "Dubois", "Diallo", "Moreau"};

    /** Prénoms possibles des patients de l'épidémie. */
    private static final String[] PRENOMS = {"Awa", "Paul", "Lina", "Hugo", "Emma"};

    /** Générateur de hasard pour les noms et les gravités. */
    private static final Random HASARD = new Random();

    /**
     * Crée l'événement « épidémie de grippe ».
     *
     * @author Mouhamadou Kpaka Adesanya
     */
    public EpidemieGrippe() {
        super("Une épidémie de grippe frappe la ville : des patients arrivent.");
    }

    /**
     * Fait arriver min(5, capacité) patients grippés dans la clinique.
     *
     * @param c la clinique qui accueille les patients
     * @author Mouhamadou Kpaka Adesanya
     */
    @Override
    public void appliquer(Clinique c) {
        int nombre = Math.min(NB_PATIENTS, c.getCapacite());
        for (int i = 0; i < nombre; i++) {
            String nom = NOMS[HASARD.nextInt(NOMS.length)];
            String prenom = PRENOMS[HASARD.nextInt(PRENOMS.length)];
            int gravite = 1 + HASARD.nextInt(Patient.GRAVITE_MAX_ARRIVEE);
            c.accueillir(new Patient(nom, prenom, Maladie.GRIPPE, gravite));
        }
    }
}