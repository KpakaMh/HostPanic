package modele;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente la clinique : son budget, sa réputation, ses patients, ses soignants
 * et son stock de médicaments. Cette classe calcule mais n'affiche rien et ne lit
 * rien au clavier : le dialogue avec le joueur est fait par Partie.
 * <p>
 * Contributions :
 * <ul>
 *   <li>V1, Johanna Ballo : conception de la classe, constantes, attributs, constructeur,
 *       getters, modifierBudget, modifierReputation, accueillir, ajouterSoignant,
 *       affecter, payerSalaires et règles d'aggravation et de décès.</li>
 *   <li>V1 (21/11), Mouhamadou Kpaka Adesanya : bilan du jour (guéris et décédés).</li>
 *   <li>V2, Mouhamadou Kpaka Adesanya : capacité d'accueil, exception BudgetInsuffisant,
 *       filtre des patients disponibles, commencerJournee.</li>
 *   <li>V2, DJELGOU Hamidou : stock de médicaments, achat, soin qui consomme un médicament,
 *       finirJournee, fixerCapacite.</li>
 *   <li>V2, Dady Desire : recrutement.</li>
 * </ul>
 *
 * @author Johanna Ballo
 * @author DJELGOU Hamidou
 * @author Mouhamadou Kpaka Adesanya
 * @author Dady Desire
 * @version V2
 */
public class Clinique {


    private static final int REPUTATION_DEPART = 50;
    private static final int REPUTATION_MAX = 100;
    private static final int POINTS_GUERISON = 2;
    public static final int POINTS_DECES = 10;
    private static final int AMENDE_DECES = 500;
    /**
     * Capacité normale de la clinique : avec 1 médecin et 1 infirmier au départ,
     * elle accueille 3 patients.
     */
    public static final int CAPACITE_NORMALE = 3;
    /**
     * Coût d'un recrutement, en euros (section 3 du cahier).
     *
     * @author Mouhamadou Kpaka Adesanya
     */
    public static final int COUT_RECRUTEMENT = 500;

    private int budget;
    private int reputation;
    private final ArrayList<Medicament> medicaments;
    private final ArrayList<Patient> patients;
    private final ArrayList<Soignant> soignants;
    private final ArrayList<Soignant> soignantsOccupes;
    private final ArrayList<Patient> patientsSoignes;
    private final ArrayList<Patient> guerisDuJour;
    private final ArrayList<Patient> decedesDuJour;
    private int capacite;

    /**
     * Initialise une nouvelle clinique avec le budget de départ choisi selon la difficulté.
     * La réputation vaut 50, la clinique n'a ni patient ni soignant, son stock de
     * médicaments est vide et sa capacité est CAPACITE_NORMALE.
     *
     * @param budgetInitial le budget de départ, en euros (ex : 10 000 en mode normal)
     * @author Johanna Ballo
     */
    public Clinique(int budgetInitial) {
        this.budget = budgetInitial;
        this.reputation = REPUTATION_DEPART;
        this.medicaments = new ArrayList<>();
        this.patients = new ArrayList<>();
        this.soignants = new ArrayList<>();
        this.soignantsOccupes = new ArrayList<>();
        this.patientsSoignes = new ArrayList<>();
        this.guerisDuJour = new ArrayList<>();
        this.decedesDuJour = new ArrayList<>();
        this.capacite = CAPACITE_NORMALE;
    }

    // Les getters

    /**
     * Retourne le budget de la clinique.
     *
     * @return le budget, en euros
     * @author Johanna Ballo
     */
    public int getBudget() {
        return this.budget;
    }

    /**
     * Retourne la réputation de la clinique.
     *
     * @return la réputation, de 0 à 100
     * @author Johanna Ballo
     */
    public int getReputation() {
        return this.reputation;
    }

    /**
     * Retourne une copie de la liste des patients, pour que l'extérieur
     * ne puisse pas modifier la vraie liste.
     *
     * @return les patients présents dans la clinique
     * @author Johanna Ballo
     */
    public ArrayList<Patient> getPatients() {
        return new ArrayList<>(this.patients);
    }

    /**
     * Retourne une copie de la liste des soignants.
     *
     * @return les soignants de la clinique
     * @author Johanna Ballo
     */
    public ArrayList<Soignant> getSoignants() {
        return new ArrayList<>(this.soignants);
    }

    /**
     * Compte combien il reste d'un médicament dans le stock.
     * La boucle passe sur chaque médicament du stock et ajoute 1 au compteur
     * à chaque fois qu'elle trouve le médicament demandé.
     *
     * @param m le médicament à compter
     * @return le nombre de médicaments de ce type dans le stock
     * @author DJELGOU Hamidou
     */
    public int compterMedicaments(Medicament m) {
        int nombre = 0;
        for (Medicament x : this.medicaments) {
            if (x == m) {
                nombre++;
            }
        }
        return nombre;
    }

    /**
     * Retourne une copie des patients guéris lors de la dernière fin de journée.
     *
     * @return les patients guéris
     * @author Mouhamadou Kpaka Adesanya
     */
    public ArrayList<Patient> getGuerisDuJour() {
        return new ArrayList<>(this.guerisDuJour);
    }

    /**
     * Retourne une copie des patients décédés lors de la dernière fin de journée.
     *
     * @return les patients décédés
     * @author Mouhamadou Kpaka Adesanya
     */
    public ArrayList<Patient> getDecedesDuJour() {
        return new ArrayList<>(this.decedesDuJour);
    }

    // Budget et réputation

    /**
     * Ajoute ou retire de l'argent au budget. Une dépense qui rendrait le budget
     * négatif est refusée : le budget ne change pas et l'exception est lancée.
     * <p>
     * Version de base (V1) : Johanna Ballo. Exception BudgetInsuffisant (V2) : Mouhamadou Kpaka Adesanya.
     *
     * @param montant le montant à ajouter (négatif pour retirer)
     * @throws BudgetInsuffisant si le budget deviendrait négatif
     * @author Johanna Ballo
     * @author Mouhamadou Kpaka Adesanya
     */
    public void modifierBudget(int montant) throws BudgetInsuffisant {
        if (this.budget + montant < 0) {
            throw new BudgetInsuffisant(
                    "Budget insuffisant : votre budget est de " + this.budget + " €.");
        }
        this.budget += montant;
    }

    /**
     * Modifie la réputation, qui reste toujours entre 0 et 100.
     *
     * @param points les points à ajouter (négatif pour retirer)
     * @author Johanna Ballo
     */
    public void modifierReputation(int points) {
        int nouvelle = this.reputation + points;
        this.reputation = Math.max(0, Math.min(REPUTATION_MAX, nouvelle));
    }

    // Patients et soignants

    /**
     * Accueille un patient si la clinique a encore de la place.
     * <p>
     * V1 (accueil du patient, test null) : Johanna Ballo.
     * V2 (capacité, résultat boolean) : Mouhamadou Kpaka Adesanya.
     * Correction V2 : Johanna Ballo (un patient null est refusé).
     *
     * @param p le patient à accueillir
     * @return true si le patient est accueilli, false si la clinique est pleine ou si p est null
     * @author Johanna Ballo
     * @author Mouhamadou Kpaka Adesanya
     */
    public boolean accueillir(Patient p) {
        if (p == null || this.patients.size() >= this.capacite) {
            return false;
        }
        this.patients.add(p);
        return true;
    }

    /**
     * Ajoute un soignant à l'équipe, sans coût (équipe de départ).
     *
     * @param s le soignant à ajouter
     * @author Johanna Ballo
     */
    public void ajouterSoignant(Soignant s) {
        if (s != null) {
            this.soignants.add(s);
        }
    }

    /**
     * Ajoute un soignant à l'équipe de la clinique et déduit le coût du recrutement.
     * Le recrutement passe par modifierBudget, donc il est refusé si le budget ne suffit pas.
     * <p>
     * Version de base (V2) : Dady Desire. Déduction via modifierBudget (V2) : Mouhamadou Kpaka Adesanya.
     *
     * @param s le soignant à recruter
     * @throws BudgetInsuffisant si le budget ne couvre pas le coût du recrutement
     * @author Dady Desire
     * @author Mouhamadou Kpaka Adesanya
     */
    public void recruter(Soignant s) throws BudgetInsuffisant {
        if (s != null) {
            this.modifierBudget(-COUT_RECRUTEMENT);
            this.soignants.add(s);
        }
    }

    /**
     * Affecte un soignant à un patient pour la journée.
     * L'affectation réussit si le soignant et le patient font partie de la clinique,
     * ne sont pas déjà pris aujourd'hui, si le soignant peut soigner ce patient et,
     * depuis la V2, s'il reste dans le stock le médicament de la maladie du patient.
     * Le patient reçoit alors un soin, qui consomme un médicament.
     * <p>
     * Version de base (V1) : Johanna Ballo. Médicaments (V2) : DJELGOU Hamidou.
     *
     * @param s le soignant
     * @param p le patient
     * @return true si l'affectation a eu lieu, false sinon
     * @author Johanna Ballo
     * @author DJELGOU Hamidou
     */
    public boolean affecter(Soignant s, Patient p) {
        boolean possible = this.soignants.contains(s)                 // le soignant fait partie de l'équipe
                && this.patients.contains(p)                          // le patient est dans la clinique
                && !this.soignantsOccupes.contains(s)                 // le soignant n'est pas déjà occupé
                && !this.patientsSoignes.contains(p)                  // le patient n'est pas déjà soigné
                && s.peutSoigner(p)                                   // le soignant a les compétences requises
                && this.medicaments.contains(p.getMaladie().getMedicament()); // le médicament est en stock (V2)
        if (possible) {
            p.recevoirSoin();
            this.medicaments.remove(p.getMaladie().getMedicament());  // le soin consomme un médicament (V2)
            this.soignantsOccupes.add(s);
            this.patientsSoignes.add(p);
        }
        return possible;
    }

    /**
     * Retourne les patients qui peuvent encore recevoir une affectation aujourd'hui,
     * c'est-à-dire ceux qui n'ont pas encore été soignés pendant la journée.
     * Un patient affecté disparaît de cette liste dès son soin.
     *
     * @return la liste des patients non encore soignés aujourd'hui
     * @author Mouhamadou Kpaka Adesanya
     */
    public List<Patient> getPatientsDisponibles() {
        List<Patient> disponibles = new ArrayList<>();
        for (Patient p : this.patients) {
            if (!this.patientsSoignes.contains(p)) {
                disponibles.add(p);
            }
        }
        return disponibles;
    }

    /**
     * Prépare une nouvelle journée : les soignants et les patients redeviennent disponibles.
     * À appeler au début de chaque journée, avant la première affectation.
     *
     * @author Mouhamadou Kpaka Adesanya
     */
    public void commencerJournee() {
        this.soignantsOccupes.clear();
        this.patientsSoignes.clear();
    }

    // Argent : médicaments et salaires

    /**
     * Achète une quantité d'un médicament et paie son prix.
     * La clinique paie d'abord la quantité multipliée par le prix, puis chaque
     * médicament acheté est ajouté une fois dans le stock.
     *
     * @param m le médicament à acheter
     * @param quantite le nombre de médicaments à acheter
     * @throws BudgetInsuffisant si le budget ne suffit pas
     * @author DJELGOU Hamidou
     */
    public void acheterMedicaments(Medicament m, int quantite) throws BudgetInsuffisant {
        if (quantite > 0) {
            this.modifierBudget(-quantite * m.getPrix());
            for (int i = 0; i < quantite; i++) {
                this.medicaments.add(m);
            }
        }
    }

    /**
     * Retire un médicament du stock, sans soigner de patient.
     * Sert quand le joueur donne un médicament qui ne correspond pas
     * à la maladie du patient : le médicament est perdu.
     *
     * @param m le médicament à retirer
     * @return true si un médicament a été retiré, false s'il n'y en avait pas en stock
     * @author Fangnon Akouavi
     */
    public boolean utiliserMedicament(Medicament m) {
        return this.medicaments.remove(m);
    }

    /**
     * Paie le salaire journalier de chaque soignant de l'équipe, qu'il ait
     * soigné un patient ou non.
     * <p>
     * Version de base (V1) : Johanna Ballo. Déclaration throws (V2) : Mouhamadou Kpaka Adesanya.
     *
     * @throws BudgetInsuffisant si le budget ne suffit pas à payer les salaires
     * @author Johanna Ballo
     * @author Mouhamadou Kpaka Adesanya
     */
    public void payerSalaires() throws BudgetInsuffisant {
        int total = 0;
        for (Soignant s : this.soignants) {
            if (s != null) {
                total += s.getSalaire();
            }
        }
        this.modifierBudget(-total);
    }

    // Fin de journée

    /**
     * Termine la journée de la clinique (étapes 3 et 4 de la journée).
     * Appelée par Partie une fois que le joueur a affecté ses soignants, avant le
     * paiement des salaires. Elle fait seulement les calculs, sans rien afficher.
     * <p>
     * Étape 3, les aggravations : un patient absent de patientsSoignes n'a reçu aucun
     * soin aujourd'hui, sa gravité augmente de 1 (aggraver de Patient).
     * <p>
     * Étape 4, les guérisons et les décès. Un patient guéri rapporte la prime de sa
     * maladie et 2 points de réputation. Un patient décédé (gravité 5) coûte 500 €
     * d'amende et 10 points de réputation. Dans les deux cas il quitte la clinique
     * et il est rangé dans guerisDuJour ou decedesDuJour pour que Partie l'affiche.
     * <p>
     * Fin de journée : soignantsOccupes et patientsSoignes sont vidées, pour que chaque
     * soignant puisse être affecté de nouveau le lendemain.
     * <p>
     * Les règles d'aggravation et de décès reprennent la méthode aggraverPatientsNonSoignes
     * écrite par Johanna Ballo (V1).
     *
     * @throws BudgetInsuffisant si une prime ou une amende fait passer le budget sous 0
     * @author DJELGOU Hamidou
     * @author Mouhamadou Kpaka Adesanya
     * @author Johanna Ballo (règles d'aggravation et de décès)
     */
    public void finirJournee() throws BudgetInsuffisant {
        this.guerisDuJour.clear();
        this.decedesDuJour.clear();

        for (Patient p : new ArrayList<>(this.patients)) {
            if (!this.patientsSoignes.contains(p)) {
                p.aggraver();
            }
            if (p.estGueri()) {
                this.patients.remove(p);
                this.guerisDuJour.add(p);
                this.modifierBudget(p.getMaladie().getPrime());
                this.modifierReputation(POINTS_GUERISON);
            } else if (p.estDecede()) {
                this.patients.remove(p);
                this.decedesDuJour.add(p);
                this.modifierBudget(-AMENDE_DECES);
                this.modifierReputation(-POINTS_DECES);
            }
        }

        this.soignantsOccupes.clear();
        this.patientsSoignes.clear();
    }

    // Capacité d'accueil

    /**
     * Augmente la capacité d'accueil de la clinique.
     * <p>
     * V2 : Mouhamadou Kpaka Adesanya. Correction V2 : Johanna Ballo (un nombre
     * négatif ou nul est ignoré).
     *
     * @param places le nombre de places supplémentaires, positif
     * @author Mouhamadou Kpaka Adesanya
     * @author Johanna Ballo
     */
    public void augmenterCapacite(int places) {
        if (places > 0) {
            this.capacite += places;
        }
    }

    /**
     * Fixe la capacité d'accueil à une valeur précise. Elle sert pendant une épidémie,
     * où la capacité passe à 5 patients, puis pour revenir à CAPACITE_NORMALE.
     *
     * @param places le nouveau nombre maximum de patients
     * @author DJELGOU Hamidou
     * @author Mouhamadou Kpaka Adesanya
     */
    public void fixerCapacite(int places) {
        if (places >= 0) {
            this.capacite = places;
        }
    }

    /**
     * Renvoie la capacité d'accueil actuelle de la clinique.
     *
     * @return le nombre maximum de patients accueillis en même temps
     * @author Mouhamadou Kpaka Adesanya
     */
    public int getCapacite() {
        return this.capacite;
    }
}