package modele;

/**
 * Énumération Difficulte.
 * Le joueur choisit la difficulté au début de la partie.
 * Chaque difficulté fixe le budget de départ de la clinique et le temps
 * accordé au joueur pour choisir le patient de chaque soignant
 * et le nombre de médicaments proposés.
 * Plus la difficulté est élevée, plus le budget et le temps sont réduits.
 *
 * @author DJELGOU Hamidou
 * @author Fangnon Akouavi
 * @version V2
 */
public enum Difficulte {
    FACILE(5000, 20, 3),
    NORMAL(3000, 15, 4),
    DIFFICILE(1500, 10, 5);

    /** Le budget de départ de la clinique, en euros, pour cette difficulté. */
    private final int budgetInitial;

    /** Temps maximum, en secondes, pour choisir le patient d'un soignant (Fangnon Akouavi). */
    private final int tempsReponse;

    /** Nombre de médicaments proposés au joueur à chaque soin (Fangnon Akouavi). */
    private final int nbPropositions;

    /**
     * Crée une difficulté avec son budget de départ, son temps de réponse
     * et le nombre de médicaments proposés.
     *
     * @param budgetInitial le budget de départ de la clinique, en euros
     * @param tempsReponse le temps maximum, en secondes, pour choisir un patient
     * @param nbPropositions le nombre de médicaments proposés à chaque soin
     * @author DJELGOU Hamidou
     * @author Fangnon Akouavi
     */
    Difficulte(int budgetInitial, int tempsReponse, int nbPropositions) {
        this.budgetInitial = budgetInitial;
        this.tempsReponse = tempsReponse;
        this.nbPropositions = nbPropositions;
    }

    /**
     * Donne le budget de départ de la clinique pour cette difficulté.
     *
     * @return le budget de départ, en euros
     * @author DJELGOU Hamidou
     */
    public int getBudgetInitial() {
        return this.budgetInitial;
    }

    /**
     * Donne le temps accordé au joueur pour choisir le patient d'un soignant.
     * Au-delà, le soignant ne soigne personne ce jour-là.
     *
     * @return le temps maximum, en secondes
     * @author Fangnon Akouavi
     */
    public int getTempsReponse() {
        return this.tempsReponse;
    }

    /**
     * Donne le nombre de médicaments proposés au joueur à chaque soin,
     * dont un seul soigne la maladie du patient.
     *
     * @return le nombre de médicaments proposés
     * @author Fangnon Akouavi
     */
    public int getNbPropositions() {
        return this.nbPropositions;
    }
}