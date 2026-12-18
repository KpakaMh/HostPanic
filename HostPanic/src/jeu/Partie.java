package jeu;

import modele.*;
import evenements.ControleSanitaire;
import evenements.DonMecene;
import evenements.EpidemieGrippe;
import evenements.Evenement;
import evenements.ReportageTV;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

/**
 * Représente une partie de HostPanic!!.
 * <p>
 * Une partie dure 10 jours. Chaque jour, elle enchaîne les étapes
 * de la journée (arrivées, décisions du joueur, soins, salaires, bilan)
 * et vérifie si la partie est terminée.
 * <p>
 * La partie possède la clinique dirigée par le joueur (composition).
 * La clinique est créée avec la partie et n'existe pas sans elle.
 * <p>
 * Partage du travail (règle 4.4 de la feuille de route).
 * Partie dialogue avec le joueur (elle affiche et lit au clavier),
 * tandis que Clinique et les classes du package modele font les calculs
 * sans rien afficher.
 *
 * @author DJELGOU Hamidou
 * @version V2
 */
public class Partie {

    /** Le numéro du jour en cours. Il commence à 1 et augmente de 1 à la fin de chaque journée. */
    private int jour;

    /** La clinique dirigée par le joueur, avec son budget, sa réputation, ses patients et ses soignants. */
    private Clinique clinique;

    /**
     * Le clavier, pour lire les choix du joueur.
     * <p>
     * Il est créé une seule fois pour toute la partie. Si on recréait un Scanner
     * chaque jour, le nouveau ne trouverait plus rien à lire et le jeu planterait.
     * (Attribut technique, absent de l'UML.)
     */
    private Scanner clavier;

    /** 
     * La difficulté choisie par le joueur au début de la partie. Elle fixe le budget de départ,
     * le temps de réponse et le nombre de médicaments proposés.
     */
    private Difficulte difficulte;

    /** Le montant de la subvention versée par l'État au jour 7, en euros (V2). */
    private static final int SUBVENTION = 500;

    /** Le nombre de places en plus dans la clinique pour chaque soignant recruté (V2). */
    private static final int PLACES_PAR_RECRUTEMENT = 2;

    /** Devient true quand la clinique ne peut plus payer une dépense obligatoire (salaires, amende). (Fangnon Akouavi) */
    private boolean faillite = false;

    /** Le tirage au hasard, pour choisir l'événement du jour (attribut technique, absent de l'UML). */
    private static final Random HASARD = new Random();

    /**
     * Crée une nouvelle partie, prête à jouer le jour 1.
     * <p>
     * Le joueur choisit d'abord la difficulté (facile, normal ou difficile).
     * La clinique démarre avec le budget de cette difficulté
     * (5 000 €, 3 000 € ou 1 500 €) et une équipe de départ de deux soignants,
     * Dr Amadou Sow, médecin, payé 200 € par jour,
     * et Léa Martin, infirmière, payée 100 € par jour.
     * Si le joueur tape un numéro qui n'existe pas, la difficulté Normal est choisie.
     *
     * @author DJELGOU Hamidou
     */
    public Partie() {

        jour = 1;
        clavier = new Scanner(System.in); 

        // Le joueur choisit la difficulté (V2)
        System.out.println("Choisissez la difficulté");
        int numero = 1;
        for (Difficulte d : Difficulte.values()) {
            System.out.println(numero + ". " + d + " (budget de départ " + d.getBudgetInitial() + " €)");
            numero++;
        }

        int choix = lireEntier();

        if (choix >= 1 && choix <= Difficulte.values().length) {
            difficulte = Difficulte.values()[choix - 1];   // la difficulté n°1 est à la place 0
        } else {
            System.out.println("Ce numéro n'existe pas, la difficulté NORMAL est choisie.");
            difficulte = Difficulte.NORMAL;
        }
        System.out.println("Difficulté " + difficulte + ", vous démarrez avec " + difficulte.getBudgetInitial() + " €.");
        clinique = new Clinique(difficulte.getBudgetInitial());
        clinique.ajouterSoignant(new Medecin("Sow", "Amadou", 200));
        clinique.ajouterSoignant(new Infirmier("Martin", "Léa", 100));
    }

    /**
     * Joue une journée complète, étape par étape, puis passe au jour suivant.
     * <p>
     * Étape 1, arrivées. De 1 à 3 nouveaux patients entrent dans la clinique.
     * Si la clinique est pleine, le joueur peut recruter un médecin ou un infirmier (500 €).
     * Chaque recrutement ajoute 2 places, et le patient refusé peut alors entrer.
     * Étape 2, décisions. Pour chaque soignant, le joueur choisit au clavier le patient
     * à soigner (0 = personne). 
     * Le joueur choisit ensuite le médicament parmi quelques propositions (3, 4 ou 5
     * selon la difficulté), avec deux tentatives. Chaque mauvais médicament est perdu.
     * Après deux erreurs, le bon médicament est révélé et le patient n'est pas soigné.
     * S'il n'y en a plus en stock, le joueur peut l'acheter à ce moment-là.
     * Puis la clinique accepte ou refuse l'affectation.
     * Le joueur a un temps limité pour choisir, selon la difficulté : une réponse
     * trop lente compte comme « aucun patient ». Le choix du médicament est aussi
     * chronométré : une réponse trop lente abandonne le soin, sans consommer de médicament.
     * Étapes 3 et 4. Aggravations, guérisons et décès, calculés par la clinique.
     * Étape 5, salaires. La clinique paie chaque soignant.
     * Étape 6. Tous les 7 jours, l'État verse une subvention de 500 €.
     * Puis un événement est tiré au hasard (méthode tirerEvenement), son texte est affiché
     * et il agit sur la clinique (V2).
     * <p>
     * Un achat ou un recrutement n'a lieu que si le budget suffit.
     * Les salaires et les amendes sont toujours payés. Si la clinique ne peut pas payer
     * une dépense obligatoire, elle fait faillite et la partie est perdue.
     * <p>
     * Étape 7, bilan. Affichage du budget, de la réputation et du nombre de patients.
     * <p>
     * Si la partie se termine ce jour-là, la méthode annonce la victoire ou la défaite.
     *
     * <p>
     * Correction : Fangnon Akouavi (coût du recrutement, chronomètre, choix du médicament).
     *
     * @author DJELGOU Hamidou
     * @author FANGNON Akouavi
     */
    public void jouerJournee() {
        System.out.println();
        System.out.println("========== Jour " + jour + " ==========");

        // ----- Étape 1, arrivées des patients -----
        // Patient.arriveeDuMatin() crée les nouveaux patients du jour (méthode de Fangnon),
        // la clinique les accueille et on annonce leur arrivée au joueur.

        System.out.println("Arrivées du matin");
        boolean recrutementPropose = false;   // on ne propose le recrutement qu'une fois par jour
        for (Patient p : Patient.arriveeDuMatin()) {
            boolean accueilli = clinique.accueillir(p);   //false si la clinique est pleine

            // La clinique est pleine, on propose de recruter un soignant (V2)
            if (!accueilli && !recrutementPropose) {
                recrutementPropose = true;
                System.out.println();
                System.out.println("La clinique est pleine, " + p.getPrenom() + " " + p.getNom() + " ne peut pas entrer.");
                System.out.println("Voulez-vous recruter un soignant ? Il coûte " + Clinique.COUT_RECRUTEMENT+ " €"
                        + " et ajoute " + PLACES_PAR_RECRUTEMENT + " places. Budget " + clinique.getBudget() + " €");
                System.out.println("1. Un médecin (salaire 200 € par jour, soigne toutes les gravités)");
                System.out.println("2. Un infirmier (salaire 100 € par jour, soigne les gravités 1 à 3)");
                System.out.println("0. Ne pas recruter");
                int choixRecrutement = lireEntier();

                if (choixRecrutement != 1 && choixRecrutement != 2) {
                    System.out.println("Pas de recrutement aujourd'hui.");
                } else if (clinique.getBudget() < Clinique.COUT_RECRUTEMENT) {
                    System.out.println("Budget insuffisant pour recruter.");
                } else {
                    System.out.println("Prénom du nouveau soignant ?");
                    String prenom = clavier.next();
                    System.out.println("Nom du nouveau soignant ?");
                    String nom = clavier.next();

                    Soignant nouveau;
                    if (choixRecrutement == 1) {
                        nouveau = new Medecin(nom, prenom, 200);
                    } else {
                        nouveau = new Infirmier(nom, prenom, 100);
                    }
                    clinique.recruter(nouveau);
                    clinique.augmenterCapacite(PLACES_PAR_RECRUTEMENT);
                    System.out.println(nouveau.getTitre() + " " + prenom + " " + nom + " rejoint l'équipe.");

                    // Avec les nouvelles places, le patient refusé peut maintenant entrer
                    accueilli = clinique.accueillir(p);
                    if (!accueilli) {
                        System.out.println("Même avec les nouvelles places, la clinique est encore pleine (il y a beaucoup de patients après l'épidémie).");
                    }
                }
            }

            if (accueilli) {
                System.out.println(p.getPrenom() + " " + p.getNom() + " arrive (" + p.getMaladie()
                        + ", gravité " + p.getGravite() + ")");
            } else {
                System.out.println(p.getPrenom() + " " + p.getNom() + " est refusé, la clinique est pleine.");
            }
        }

        // ----- Étape 2, le joueur choisit un patient pour chaque soignant -----
        // Patients qui ont déjà reçu un traitement aujourd'hui, bon ou mauvais (Fangnon Akouavi)
        List<Patient> dejaTraites = new ArrayList<>();

        for (Soignant s : clinique.getSoignants()) {
            String nomSoignant = s.getTitre() + " " + s.getPrenom() + " " + s.getNom();

            // Recalculée à chaque soignant : un patient déjà traité n'est plus proposé
            List<Patient> disponibles = clinique.getPatientsDisponibles();
            disponibles.removeAll(dejaTraites);
            if (disponibles.isEmpty()) {
                System.out.println(nomSoignant + " n'a aucun patient à soigner aujourd'hui.");
                continue;
            }

            System.out.println();
            System.out.println("Budget " + clinique.getBudget() + " €.");
            System.out.println("Quel patient " + nomSoignant + " va-t-il soigner aujourd'hui ? Tapez son numéro (0 = aucun patient). "
                    + "Vous avez " + difficulte.getTempsReponse() + " secondes.");

            // Le médicament n'est plus affiché : le joueur doit faire le diagnostic (Fangnon Akouavi)
            int numero = 1;
            for (Patient p : disponibles) {
                System.out.println(numero + ". " + p.getPrenom() + " " + p.getNom()
                        + " (" + p.getMaladie() + ", gravité " + p.getGravite() + ")");
                numero++;
            }

            // Chronomètre (Fangnon Akouavi) : une réponse trop lente compte comme 0
            long debut = System.currentTimeMillis();
            int choix = lireEntier();
            long secondes = (System.currentTimeMillis() - debut) / 1000;
            if (secondes > difficulte.getTempsReponse()) {
                System.out.println("Trop lent (" + secondes + " s) ! ");
                choix = 0;
            }

            if (choix <= 0) {
                System.out.println(nomSoignant + " ne soigne personne aujourd'hui.");
            } else if (choix > disponibles.size()) {
                System.out.println("Ce numéro n'existe pas.");
            } else {
                Patient p = disponibles.get(choix - 1);   // même liste que celle affichée

                if (!s.peutSoigner(p)) {
                    System.out.println(nomSoignant + " ne peut pas soigner " + p.getPrenom() + " " + p.getNom()
                            + ", la gravité " + p.getGravite() + " est trop élevée pour ce soignant.");
                } else {
                    // Le joueur a deux tentatives pour trouver le bon médicament (Fangnon Akouavi)
                    List<Medicament> propositions =
                            p.getMaladie().proposerMedicaments(difficulte.getNbPropositions());
                    boolean termine = false;

                    for (int essai = 1; essai <= 2 && !termine; essai++) {
                        Medicament med = choisirMedicament(p, propositions);

                        // Réponse trop lente : le soin est abandonné (Fangnon Akouavi)
                        if (med == null) {
                            System.out.println(nomSoignant + " n'a pas reçu d'instructions à temps. "
                                    + p.getPrenom() + " " + p.getNom() + " n'est pas soigné aujourd'hui.");
                            termine = true;
                            continue;
                        }

                        // S'il n'y en a plus en stock, on propose de l'acheter
                        if (clinique.compterMedicaments(med) == 0) {
                            System.out.println("Il n'y a plus de " + med + " en stock (" + med.getPrix()
                                    + " € pièce). Combien en acheter ? (0 = aucun)");
                            int quantite = lireEntier();
                            if (clinique.getBudget() >= quantite * med.getPrix()) {
                                clinique.acheterMedicaments(med, quantite);
                            } else {
                                System.out.println("Budget insuffisant pour cet achat, il vous reste " + clinique.getBudget() + " €.");
                            }
                        }

                        if (clinique.compterMedicaments(med) == 0) {
                            System.out.println("Soin impossible, il n'y a pas de " + med + " en stock.");
                            termine = true;
                        } else if (p.getMaladie().seSoignePar(med)) {
                            // Bon médicament : soin normal
                            if (clinique.affecter(s, p)) {
                                System.out.println(nomSoignant + " soigne " + p.getPrenom() + " " + p.getNom() + ".");
                            }
                            termine = true;
                        } else {
                            // Mauvais médicament : il est perdu
                            clinique.utiliserMedicament(med);
                            if (essai == 1) {
                                System.out.println(med + " ne soigne pas " + p.getMaladie() + ". Deuxième chance :");
                            } else {
                                System.out.println("Erreur de traitement : il fallait " + p.getMaladie().getMedicament() + ".");
                                System.out.println(p.getPrenom() + " " + p.getNom()
                                        + " n'est pas soigné aujourd'hui et risque de s'aggraver.");
                            }
                        }
                    }
                    dejaTraites.add(p);
                }
            }
        }

        // ----- Étapes 3 à 6 : dépenses obligatoires de fin de journée -----
        // Les salaires et les amendes sont toujours payés, même si le budget passe sous 0.
        // Un budget sous 0 après ces dépenses veut dire que la clinique fait faillite,
        // on l'enregistre et la partie s'arrêtera après le bilan.

        // Étapes 3 et 4 : guérisons, aggravations, décès
        clinique.finirJournee();

        // Étape 5 : salaires
        clinique.payerSalaires();

        // Étape 6 : subvention (jour 7) et événement du jour
        if (jour % 7 == 0) {
            clinique.modifierBudget(SUBVENTION);
            System.out.println();
            System.out.println("L'État verse une subvention de " + SUBVENTION + " €.");
        }
        Evenement evenement = tirerEvenement();
        System.out.println();
        System.out.println("Événement du jour. " + evenement.getDescription());
        evenement.appliquer(clinique);

        if (clinique.getBudget() < 0) {
            faillite = true;
            System.out.println();
            System.out.println("La clinique ne peut plus payer ses dépenses, elle fait faillite.");
        }

        // ----- Étape 7, bilan -----
        System.out.println();
        System.out.println("--- Bilan du jour " + jour + " ---");
        for (Patient p : clinique.getGuerisDuJour()) {
            System.out.println(p.getPrenom() + " " + p.getNom() + " est guéri (+" + p.getMaladie().getPrime() + " €, +2 de réputation).");
        }
        for (Patient p : clinique.getDecedesDuJour()) {
            System.out.println(p.getPrenom() + " " + p.getNom() + " est décédé (amende de 500 €, -10 de réputation).");
        }
        System.out.println("Budget : " + clinique.getBudget() + " €");
        System.out.println("Réputation : " + clinique.getReputation() + " / 100");
        System.out.println("Patients à la clinique : " + clinique.getPatients().size());

        jour++;

        // Si la partie vient de se terminer, on annonce le résultat
        if (estTerminee()) {
            System.out.println();
            if (jour > 10 && !faillite && clinique.getReputation() > 0) {
                System.out.println("VICTOIRE ! Votre clinique a tenu 10 jours.");
            } else {
                System.out.println("DÉFAITE... Votre clinique a fermé.");
            }
            System.out.println("Votre score : " + calculerScore() + " points.");
        }
    }

    /**
     * Tire au hasard l'événement du jour, parmi les 4 événements du jeu.
     * <p>
     * HASARD.nextInt(4) donne un nombre au hasard entre 0 et 3.
     * Chaque nombre correspond à un événement.
     * 0 donne le don d'un mécène (bonus),
     * 1 donne le reportage TV (bonus),
     * 2 donne l'épidémie de grippe (malus),
     * 3 donne le contrôle sanitaire (bonus ou malus).
     * <p>
     * Le type de retour est Evenement, la classe mère.
     * Chaque événement créé (DonMecene, ReportageTV...) est rangé dans une variable
     * de type Evenement, c'est possible grâce à l'héritage (upcasting).
     * La méthode ne renvoie jamais null.
     *
     * @return l'événement tiré au hasard
     * @author DJELGOU Hamidou
     */
    public Evenement tirerEvenement() {
        Evenement evenement;
        int numero = HASARD.nextInt(4);

        if (numero == 0) {
            evenement = new DonMecene();
        } else if (numero == 1) {
            evenement = new ReportageTV();
        } else if (numero == 2) {
            evenement = new EpidemieGrippe();
        } else {
            evenement = new ControleSanitaire();
        }
        return evenement;
    }

    /**
     * Indique si la partie est finie.
     * <p>
     * La partie s'arrête dès que les 10 jours sont passés, que la clinique a fait faillite
     * ou que la réputation de la clinique est tombée à 0.
     * Cette méthode dit seulement si c'est fini, pas si le joueur a gagné.
     * Elle est utilisée par Main pour savoir quand arrêter de jouer des journées.
     *
     * @return true si la partie est terminée, false si elle continue
     * @author DJELGOU Hamidou
     */
    public boolean estTerminee() {
        return jour > 10 || faillite || clinique.getReputation() <= 0;
    }

    /**
     * Calcule le score du joueur à la fin de la partie (V3).
     * <p>
     * Le score récompense l'argent gardé et la réputation de la clinique.
     * Chaque tranche de 100 € du budget rapporte 1 point,
     * et chaque point de réputation rapporte 10 points.
     * Par exemple, avec 8 000 € et une réputation de 60, le score vaut 80 + 600 = 680.
     *
     * @return le score de la partie
     * @author DJELGOU Hamidou
     */
    public int calculerScore() {
        int score = clinique.getBudget() / 100 + clinique.getReputation() * 10;
        return score;
    }

    /**
     * Demande au joueur quel médicament donner au patient, parmi les propositions.
     * Les propositions sont créées une seule fois par soin, pour que le joueur
     * retrouve la même liste à sa deuxième tentative.
     * Si le numéro tapé n'existe pas, on redemande.
     *
     * @param p le patient à soigner
     * @param propositions les médicaments proposés au joueur
     * @return le médicament choisi par le joueur, ou null s'il a répondu trop lentement
     * @author Fangnon Akouavi
     */
    private Medicament choisirMedicament(Patient p, List<Medicament> propositions) {
        System.out.println("Quel médicament donner à " + p.getPrenom() + " " + p.getNom() + " ? "
                + "Vous avez " + difficulte.getTempsReponse() + " secondes.");
        for (int i = 0; i < propositions.size(); i++) {
            Medicament m = propositions.get(i);
            System.out.println((i + 1) + ". " + m + " (en stock " + clinique.compterMedicaments(m)
                    + ", " + m.getPrix() + " € pièce)");
        }

        // Chronomètre (Fangnon Akouavi)
        long debut = System.currentTimeMillis();
        int choix = lireEntier();
        while (choix < 1 || choix > propositions.size()) {
            System.out.println("Ce numéro n'existe pas, tapez un nombre entre 1 et " + propositions.size() + ".");
            choix = lireEntier();
        }
        long secondes = (System.currentTimeMillis() - debut) / 1000;

        if (secondes > difficulte.getTempsReponse()) {
            System.out.println("Trop lent (" + secondes + " s) !");
            return null;   // aucun médicament choisi
        }
        return propositions.get(choix - 1);   // le médicament n°1 est à la place 0
    }

    /**
     * Lit un nombre entier tapé par le joueur.
     * <p>
     * Si le joueur tape autre chose qu'un nombre (une lettre, un signe comme *),
     * le jeu ne plante pas. Il affiche un message et redemande, jusqu'à ce que
     * le joueur tape un nombre.
     * <p>
     * clavier.hasNextInt() regarde si ce qui a été tapé est un nombre, sans le lire.
     * Si ce n'est pas un nombre, clavier.next() lit ce texte pour le jeter,
     * sinon le Scanner retrouverait le même texte au tour suivant.
     * (Méthode technique, absente de l'UML.)
     *
     * @return le nombre tapé par le joueur
     * @author DJELGOU Hamidou
     */
    private int lireEntier() {
        int nombre = 0;
        boolean valide = false;
        while (!valide) {
            if (clavier.hasNextInt()) {
                nombre = clavier.nextInt();
                valide = true;
            } else {
                System.out.println("Ce n'est pas un nombre. Tapez un nombre, s'il vous plaît.");
                clavier.next();
            }
        }
        return nombre;
    }
}
