package modele;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import static modele.Maladie.GRIPPE;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Tests de la méthode {@link Clinique#accueillir(Patient)} et de la capacité d'accueil.
 * <p>
 * Ces tests ne supposent pas de valeur précise pour la capacité de départ :
 * ils remplissent la clinique jusqu'au refus, puis vérifient le comportement
 * autour de la limite.
 *
 * @author J
 * @version V2
 */
class CliniqueTest {

    /** Borne de sécurité pour éviter une boucle infinie si la clinique n'a pas de limite. */
    private static final int BORNE_SECURITE = 1000;

    /**
     * Essaie d'accueillir des patients jusqu'à ce que la clinique refuse.
     *
     * @param c la clinique à remplir
     * @return le nombre de patients effectivement accueillis
     * @author
     */
    private int remplir(Clinique c) {
        int accueillis = 0;
        while (accueillis < BORNE_SECURITE && c.accueillir(new Patient("Ptient","petit", GRIPPE, 2))) {
            accueillis++;
        }
        return accueillis;
    }

    /**
     * Vérifie qu'un patient est accueilli quand la clinique a de la place.
     *
     * @author
     */
    @Test
    void accueilleUnPatientQuandLaCliniqueAUnePlace() {
        Clinique c = new Clinique(5000);
        int avant = c.getPatients().size();

        boolean accueilli = c.accueillir(new Patient("Patient", "Petit", GRIPPE, 3));

        assertTrue(accueilli);
        assertEquals(avant + 1, c.getPatients().size());
    }

    /**
     * Vérifie qu'un patient est refusé quand la clinique est pleine,
     * et qu'il n'est pas ajouté à la liste.
     *
     * @author Mouhamadou Kpaka
     */
    @Test
    void refuseUnPatientQuandLaCliniqueEstPleine() {
        Clinique c = new Clinique(5000);
        int accueillis = remplir(c);
        assertTrue(accueillis < BORNE_SECURITE, "La clinique doit finir par refuser");

        boolean accueilli = c.accueillir(new Patient("p", "P", GRIPPE, 4));

        assertFalse(accueilli);
        assertEquals(accueillis, c.getPatients().size());
    }

    /**
     * Vérifie qu'augmenter la capacité libère de nouvelles places,
     * et que la clinique refuse à nouveau une fois ces places occupées.
     *
     * @author
     */
    @Test
    void augmenterLaCapaciteRendDesPlacesDisponibles() {
        Clinique c = new Clinique(5000);
        int accueillis = remplir(c);

        c.augmenterCapacite(2);
//
        assertTrue(c.accueillir(new Patient("Patient", "Petit", GRIPPE, 4)));
        assertTrue(c.accueillir(new Patient("Patient", "Patient", GRIPPE, 2)));
        assertFalse(c.accueillir(new Patient("Patient", "Patient",GRIPPE, 3)));
        assertEquals(accueillis + 2, c.getPatients().size());
    }



        
    // Outils ajoutés 

    /**
     * Crée un médecin à 200 € par jour. À adapter au constructeur de Medecin.
     *
     * @return un médecin
     * @author Johanna Ballo
     */
    private Medecin unMedecin() {
        return new Medecin("Sow", "Dr", 200);
    }

    /**
     * Crée une infirmière à 100 € par jour.
     *
     * @return une infirmière
     * @author Johanna Ballo
     */
    private Infirmier uneInfirmiere() {
        return new Infirmier("Lea", "Infirmiere", 100);
    }


    // Tests ajoutés pour le compte rendu 1 compte rendu 1 (règles de la V1)

    /**
     * Vérifie l'état de départ : 5 000 € de budget et 50 de réputation.
     *
     * @author Johanna Ballo
     */
    @Test
    void departBudgetEtReputation() {
        Clinique c = new Clinique(5000);

        assertEquals(5000, c.getBudget());
        assertEquals(50, c.getReputation());
    }

    /**
     * Vérifie que les salaires de Dr Sow (200 €) et de Léa (100 €) font passer
     * le budget de 5 000 € à 4 700 €.
     *
     * @author Johanna Ballo
     */
    @Test
    void payerSalairesRetire300Euros() throws Exception {
        Clinique c = new Clinique(5000);
        c.ajouterSoignant(unMedecin());
        c.ajouterSoignant(uneInfirmiere());

        c.payerSalaires();

        assertEquals(4700, c.getBudget());
    }

    /**
     * Vérifie que la réputation reste toujours entre 0 et 100.
     *
     * @author Johanna Ballo
     */
    @Test
    void reputationResteEntre0Et100() {
        Clinique c = new Clinique(5000);

        c.modifierReputation(80);
        assertEquals(100, c.getReputation());

        c.modifierReputation(-200);
        assertEquals(0, c.getReputation());
    }

    /**
     * Vérifie qu'une infirmière ne peut pas soigner un patient de gravité 4,
     * même quand le médicament est en stock.
     *
     * @author Johanna Ballo
     */
    @Test
    void infirmiereRefuseUnPatientDeGravite4() throws Exception {
        Clinique c = new Clinique(5000);
        Infirmier lea = uneInfirmiere();
        Patient lina = new Patient("Lina", "L", GRIPPE, 4);
        c.ajouterSoignant(lea);
        c.accueillir(lina);
        c.acheterMedicaments(GRIPPE.getMedicament(), 1);

        assertFalse(c.affecter(lea, lina));
    }

    /**
     * Vérifie qu'un soignant déjà affecté aujourd'hui ne peut pas l'être une
     * deuxième fois dans la même journée.
     *
     * @author Johanna Ballo
     */
    @Test
    void unSoignantNeSoigneQuUnPatientParJour() throws Exception {
        Clinique c = new Clinique(5000);
        Medecin sow = unMedecin();
        Patient awa = new Patient("Awa", "A", GRIPPE, 2);
        Patient paul = new Patient("Paul", "P", GRIPPE, 2);
        c.ajouterSoignant(sow);
        c.accueillir(awa);
        c.accueillir(paul);
        c.acheterMedicaments(GRIPPE.getMedicament(), 2);

        assertTrue(c.affecter(sow, awa));
        assertFalse(c.affecter(sow, paul));
    }

    /**
     * Vérifie qu'un soignant affecté un jour peut l'être de nouveau le lendemain,
     * car finirJournee vide les listes du jour.
     *
     * @author Johanna Ballo
     */
    @Test
    void unSoignantRedevientLibreLeLendemain() throws Exception {
        Clinique c = new Clinique(5000);
        Medecin sow = unMedecin();
        Patient awa = new Patient("Awa", "A", GRIPPE, 2);
        Patient paul = new Patient("Paul", "P", GRIPPE, 2);
        c.ajouterSoignant(sow);
        c.accueillir(awa);
        c.accueillir(paul);
        c.acheterMedicaments(GRIPPE.getMedicament(), 2);
        c.affecter(sow, awa);

        c.finirJournee();

        assertTrue(c.affecter(sow, paul));
    }

    // Tests ajoutés pour le compte rendu 2 (règles de la V2)

    /**
     * Vérifie que la clinique accueille exactement CAPACITE_NORMALE patients
     * et refuse le suivant (le 4e avec une capacité de 3).
     *
     * @author Johanna Ballo
     */
    @Test
    void refuseLePatientSuivantQuandLaCapaciteNormaleEstAtteinte() {
        Clinique c = new Clinique(5000);

        assertEquals(Clinique.CAPACITE_NORMALE, remplir(c));
        assertFalse(c.accueillir(new Patient("Trop", "Test", GRIPPE, 2)));
        assertEquals(Clinique.CAPACITE_NORMALE, c.getPatients().size());
    }

    /**
     * Vérifie qu'un patient null est refusé et n'est pas ajouté.
     *
     * @author Johanna Ballo
     */
    @Test
    void refuseUnPatientNull() {
        Clinique c = new Clinique(5000);

        assertFalse(c.accueillir(null));
        assertEquals(0, c.getPatients().size());
    }

    /**
     * Vérifie que fixerCapacite change la limite d'accueil (épidémie : 5 patients)
     * et qu'une valeur négative est ignorée.
     *
     * @author Johanna Ballo
     */
    @Test
    void fixerCapaciteChangeLaLimiteEtIgnoreLesValeursNegatives() {
        Clinique epidemie = new Clinique(5000);
        epidemie.fixerCapacite(5);
        assertEquals(5, remplir(epidemie));

        Clinique normale = new Clinique(5000);
        normale.fixerCapacite(-1);
        assertEquals(Clinique.CAPACITE_NORMALE, remplir(normale));
    }

    /**
     * Vérifie qu'une dépense plus grande que le budget fait passer le budget sous 0
     * (la clinique a alors fait faillite).
     *
     * @author Johanna Ballo
     * @author DJELGOU Hamidou (exception retirée, V2)
     */
    @Test
    void depenseTropGrandeFaitPasserLeBudgetSousZero() {
        Clinique c = new Clinique(5000);

        c.modifierBudget(-10000);
        assertEquals(-5000, c.getBudget());
    }

    /**
     * Vérifie que l'achat de 3 médicaments coûte 3 fois le prix de l'un
     * et ajoute 3 médicaments au stock.
     *
     * @author Johanna Ballo
     */
    @Test
    void acheterMedicamentsPaieLeBonPrixEtRempliLeStock() throws Exception {
        Clinique c = new Clinique(5000);
        Medicament m = GRIPPE.getMedicament();

        c.acheterMedicaments(m, 3);

        assertEquals(3, c.compterMedicaments(m));
        assertEquals(5000 - 3 * m.getPrix(), c.getBudget());
    }

    /**
     * Vérifie qu'un achat sans assez d'argent est refusé
     * et ne change ni le stock ni le budget.
     *
     * @author Johanna Ballo
     */
    @Test
    void acheterSansAssezDArgentEstRefuse() {
        Medicament m = GRIPPE.getMedicament();
        Clinique c = new Clinique(m.getPrix() - 1);

        c.acheterMedicaments(m, 1);
        assertEquals(0, c.compterMedicaments(m));
        assertEquals(m.getPrix() - 1, c.getBudget());
    }

    /**
     * Vérifie qu'on ne peut pas soigner un patient sans son médicament en stock.
     *
     * @author Johanna Ballo
     */
    @Test
    void affecterSansMedicamentEnStockEstRefuse() {
        Clinique c = new Clinique(5000);
        Medecin sow = unMedecin();
        Patient awa = new Patient("Awa", "A", GRIPPE, 2);
        c.ajouterSoignant(sow);
        c.accueillir(awa);

        assertFalse(c.affecter(sow, awa));
    }

    /**
     * Vérifie qu'un soin consomme exactement un médicament.
     *
     * @author Johanna Ballo
     */
    @Test
    void unSoinConsommeUnMedicament() throws Exception {
        Clinique c = new Clinique(5000);
        Medecin sow = unMedecin();
        Patient awa = new Patient("Awa", "A", GRIPPE, 2);
        Medicament m = GRIPPE.getMedicament();
        c.ajouterSoignant(sow);
        c.accueillir(awa);
        c.acheterMedicaments(m, 2);

        assertTrue(c.affecter(sow, awa));
        assertEquals(1, c.compterMedicaments(m));
    }

    /**
     * Vérifie qu'un patient non soigné voit sa gravité augmenter de 1
     * et reste dans la clinique.
     *
     * @author Johanna Ballo
     */
    @Test
    void finirJourneeAggraveUnPatientNonSoigne() throws Exception {
        Clinique c = new Clinique(5000);
        Patient paul = new Patient("Paul", "P", GRIPPE, 2);
        c.accueillir(paul);

        c.finirJournee();

        assertEquals(3, paul.getGravite());
        assertEquals(1, c.getPatients().size());
    }

    /**
     * Vérifie qu'un patient guéri quitte la clinique, rapporte la prime de sa
     * maladie, fait gagner 2 points de réputation et apparaît dans le bilan du jour.
     * Le test est ignoré si la grippe ne dure pas 1 jour.
     *
     * @author Johanna Ballo
     */
    @Test
    void finirJourneeEncaisseLaPrimeDUnPatientGueri() throws Exception {
        assumeTrue(GRIPPE.getDureeSoin() == 1, "Ce test suppose que la grippe dure 1 jour");
        Clinique c = new Clinique(5000);
        Medecin sow = unMedecin();
        Patient awa = new Patient("Awa", "A", GRIPPE, 2);
        c.ajouterSoignant(sow);
        c.accueillir(awa);
        c.acheterMedicaments(GRIPPE.getMedicament(), 1);
        int budgetAvant = c.getBudget();
        int reputationAvant = c.getReputation();
        c.affecter(sow, awa);

        c.finirJournee();

        assertEquals(0, c.getPatients().size());
        assertEquals(1, c.getGuerisDuJour().size());
        assertEquals(budgetAvant + GRIPPE.getPrime(), c.getBudget());
        assertEquals(reputationAvant + 2, c.getReputation());
    }

    /**
     * Vérifie qu'un patient de gravité 4 non soigné décède (gravité 5), quitte la
     * clinique, coûte 500 € d'amende et 10 points de réputation, et apparaît
     * dans le bilan du jour.
     *
     * @author Johanna Ballo
     */
    @Test
    void finirJourneeFaitDecederUnPatientNonSoigneDeGravite4() throws Exception {
        Clinique c = new Clinique(5000);
        Patient paul = new Patient("Paul", "P", GRIPPE, 4);
        c.accueillir(paul);
        int budgetAvant = c.getBudget();
        int reputationAvant = c.getReputation();

        c.finirJournee();

        assertEquals(0, c.getPatients().size());
        assertEquals(1, c.getDecedesDuJour().size());
        assertEquals(budgetAvant - 500, c.getBudget());
        assertEquals(reputationAvant - 10, c.getReputation());
    }




    // Tests complémentaires pour tester le réel comportement de la classe
    // ==================================================================

    /**
     * Vérifie que payerSalaires paie toujours les salaires, même si le budget
     * passe sous 0 (faillite).
     *
     * @author Johanna Ballo
     * @author DJELGOU Hamidou (exception retirée, V2)
     */
    @Test
    void payerSalairesSansAssezDArgentFaitPasserLeBudgetSousZero() {
        Clinique c = new Clinique(100);
        c.ajouterSoignant(unMedecin());
        int salaire = unMedecin().getSalaire();

        c.payerSalaires();
        assertEquals(100 - salaire, c.getBudget());
    }

    /**
     * Vérifie que l'amende d'un décès est toujours payée, même si elle fait passer
     * le budget sous 0 (faillite).
     *
     * @author Johanna Ballo
     * @author DJELGOU Hamidou (exception retirée, V2)
     */
    @Test
    void finirJourneeAmendeFaitPasserLeBudgetSousZero() {
        Clinique c = new Clinique(100);
        c.accueillir(new Patient("Paul", "P", GRIPPE, 4));

        c.finirJournee();
        assertEquals(100 - 500, c.getBudget());
    }

    /**
     * Vérifie qu'augmenterCapacite ignore un nombre négatif ou nul
     * (correction V2 de Johanna Ballo) et accepte un nombre positif.
     *
     * @author Johanna Ballo
     */
    @Test
    void augmenterCapaciteIgnoreLesNombresNegatifsOuNuls() {
        Clinique c = new Clinique(5000);
        c.augmenterCapacite(-2);
        c.augmenterCapacite(0);
        assertEquals(Clinique.CAPACITE_NORMALE, remplir(c));

        Clinique d = new Clinique(5000);
        d.augmenterCapacite(2);
        assertEquals(Clinique.CAPACITE_NORMALE + 2, remplir(d));
    }

    /**
     * Vérifie qu'un patient soigné mais pas encore guéri reste dans la clinique,
     * sans être aggravé (cas de Lina, infarctus soigné par le médecin).
     * Le test est ignoré si l'infarctus ne dure pas plus d'un jour.
     *
     * @author Johanna Ballo
     */
    @Test
    void unPatientSoigneMaisPasGueriResteDansLaClinique() throws Exception {
        assumeTrue(Maladie.INFARCTUS.getDureeSoin() > 1, "Ce test suppose que l'infarctus dure plus d'un jour");
        Clinique c = new Clinique(5000);
        Medecin sow = unMedecin();
        Patient lina = new Patient("Lina", "L", Maladie.INFARCTUS, 4);
        c.ajouterSoignant(sow);
        c.accueillir(lina);
        c.acheterMedicaments(Maladie.INFARCTUS.getMedicament(), 1);
        c.affecter(sow, lina);

        c.finirJournee();

        assertEquals(1, c.getPatients().size());
        assertEquals(0, c.getGuerisDuJour().size());
        assertEquals(4, lina.getGravite());
    }

    /**
     * Vérifie que getPatients retourne une copie : vider la liste reçue
     * ne vide pas la clinique.
     *
     * @author Johanna Ballo
     */
    @Test
    void getPatientsRetourneUneCopie() {
        Clinique c = new Clinique(5000);
        c.accueillir(new Patient("Awa", "A", GRIPPE, 2));

        c.getPatients().clear();

        assertEquals(1, c.getPatients().size());
    }
    /**
     * Vérifie qu'un patient déjà soigné aujourd'hui ne réapparaît pas dans les patients
     * disponibles, et qu'un autre soignant ne peut pas le soigner le même jour.
     *
     * @author Johanna Ballo
     */
    @Test
    void patientDejaSoigneNeReapparaitPasLeMemeJour() {
        Clinique c = new Clinique(5000);
        Medecin medecin = new Medecin("Sow", "Amadou", 200);
        Infirmier infirmiere = new Infirmier("Martin", "Léa", 100);
        c.ajouterSoignant(medecin);
        c.ajouterSoignant(infirmiere);

        Patient p = new Patient("Test", "Patient", Maladie.GRIPPE, 1);
        assertTrue(c.accueillir(p));

        // Stock suffisant pour deux soins, afin que seul le filtre "déjà soigné" soit testé
        c.acheterMedicaments(p.getMaladie().getMedicament(), 2);

        // Avant le soin, le patient est disponible
        assertTrue(c.getPatientsDisponibles().contains(p));

        // Le médecin soigne le patient
        assertTrue(c.affecter(medecin, p));

        // Après le soin, il n'apparaît plus dans la liste proposée
        assertFalse(c.getPatientsDisponibles().contains(p));

        // L'infirmière ne peut pas le soigner le même jour
        assertFalse(c.affecter(infirmiere, p));
    }
    /**
     * Vérifie qu'ajouterSoignant ignore une référence null.
     *
     * @author Johanna Ballo
     */
    @Test
    void ajouterSoignantIgnoreNull() {
        Clinique c = new Clinique(5000);

        c.ajouterSoignant(null);

        assertEquals(0, c.getSoignants().size());
    }

    /**
     * Vérifie qu'utiliserMedicament retire un seul médicament du stock
     * (mauvais médicament donné par le joueur).
     *
     * @author Fangnon Akouavi
     */
    @Test
    void utiliserMedicamentRetireUnSeulMedicament() {
        Clinique c = new Clinique(5000);
        Medicament m = Medicament.PLATRE;
        c.acheterMedicaments(m, 2);

        assertTrue(c.utiliserMedicament(m));
        assertEquals(1, c.compterMedicaments(m));
    }

        /**
     * Vérifie qu'utiliserMedicament renvoie false quand le médicament
     * n'est pas en stock, sans rien changer.
     *
     * @author Fangnon Akouavi
     */
    @Test
    void utiliserMedicamentSansStockRenvoieFalse() {
        Clinique c = new Clinique(5000);

        assertFalse(c.utiliserMedicament(Medicament.PLATRE));
        assertEquals(0, c.compterMedicaments(Medicament.PLATRE));
    }
}