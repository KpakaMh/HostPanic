package modele;

/**
 * Énumération Difficulte.
 * Le joueur choisit la difficulté au début de la partie.
 * Chaque difficulté fixe le budget de départ de la clinique et le temps
 * accordé au joueur pour choisir le patient de chaque soignant.
 * Plus la difficulté est élevée, plus le budget et le temps sont réduits.
 *
 * @author DJELGOU Hamidou
 * @author Fangnon Akouavi
 * @version V2
 */
public enum Difficulte {
    FACILE(5000, 20),
    NORMAL(3000, 15),
    DIFFICILE(1500, 10);

    /** Le budget de départ de la clinique, en euros, pour cette difficulté. */
    private final int budgetInitial;

    /** Temps maximum, en secondes, pour choisir le patient d'un soignant (Fangnon Akouavi). */
    private final int tempsReponse;

    /**
     * Crée une difficulté avec son budget de départ.
     *
     * @param budgetInitial le budget de départ de la clinique, en euros
     * @param tempsReponse le temps maximum, en secondes, pour choisir un patient (Fangnon Akouavi)
     * @author DJELGOU Hamidou
     * @author Fangnon Akouavi
     */
    Difficulte(int budgetInitial, int tempsReponse) {
        this.budgetInitial = budgetInitial;
        this.tempsReponse = tempsReponse;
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
}