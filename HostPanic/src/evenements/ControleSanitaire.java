package evenements;

import java.util.Random;

import modele.BudgetInsuffisant;
import modele.Clinique;

/**
 * Représente la classe ControleSanitaire, un événement
 * où le joueur subit une pénalité si l'hôpital n'est pas nettoyé,
 * ou gagne en réputation si le contrôle est réussi.
 *
 * @author Valentin Painceira
 */
public class ControleSanitaire extends Evenement {

    private static final int AMENDE = -300;
    private static final int GAIN_REPUTATION = 10;

    /** true si le contrôle est réussi, false s'il donne une amende. */
    private final boolean reussi;


    /**
     * Crée un contrôle sanitaire dont le résultat est tiré au hasard,
     * avec une chance sur deux d'être réussi.
     * Le résultat du tirage est transmis au second constructeur.
     */
    public ControleSanitaire() {
        this(new Random().nextBoolean());
    }

    /**
     * Termine la création du contrôle sanitaire à partir du résultat reçu :
     * choisit la description affichée au joueur et range le résultat,
     * qui sera appliqué à la clinique par {@link #appliquer(Clinique)}.
     *
     * @author FANGNON Akouavi
     * @param reussi true si le contrôle est réussi (gain de réputation), false s'il donne une amende
     */
    public ControleSanitaire(boolean reussi) {
        super(reussi
                ? "Contrôle sanitaire favorable : +10 de réputation."
                : "Contrôle sanitaire défavorable : amende de 300 € ; vous devez nettoyer l'hopital.");
        this.reussi = reussi;
    }


    /**
     * @param c qui correspond à la clinique
     * - pour V1 au hasard, voir après :
     * - réécrire des caractères ex ("hopital") dans un temps donné
     * - gagner => réputation
     * - perdre => amende
     * - nombre à faire en fonction de la difficulté
     */
    @Override
    public void appliquer(Clinique c) throws BudgetInsuffisant {
        if (this.reussi) {
            c.modifierReputation(GAIN_REPUTATION);
        } else {
            c.modifierBudget(AMENDE);
        }
    }
}
