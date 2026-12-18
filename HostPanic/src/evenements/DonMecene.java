package evenements;

import modele.Clinique;

/**
 * Événement représentant le don d'un mécène à la clinique.
 * Augmente le budget de la clinique d'un montant fixe.
 * @author Desire Dady
 */
public class DonMecene extends Evenement {

    private final static int Montant_Don = 100;

    /**
     * Crée un événement de don d'un mécène avec sa description par défaut.
     * @author Desire Dady
     */
    public DonMecene() {
        super("un généreux mécene fait un don de 100 euros à la clinique.");
    }

    /**
     * Ajoute le montant du don au budget de la clinique.
     *
     * @param c il s'agit de la clinique qui reçoit le don
     * @author Desire Dady
     */
    @Override
    public void appliquer(Clinique c) {
        c.modifierBudget(Montant_Don);
    }
}