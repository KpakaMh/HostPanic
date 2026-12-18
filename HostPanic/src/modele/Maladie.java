package modele;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Énumération Maladie.
 * Chaque maladie nécessite un nombre donné de jours de soin pour être guérie.
 * À chaque maladie est associée une prime, encaissée par la clinique à la guérison.
 * Chaque maladie se soigne avec son propre médicament (ajout V2).
 *
 * @author Fangnon Akouavi
 * @author DJELGOU Hamidou (ajout du médicament, V2)
 */
public enum Maladie {
    GRIPPE(1, 200, Medicament.ANTIGRIPPAL),
    GASTRO_ENTERITE(1, 180, Medicament.REHYDRATANT),
    ENTORSE(1, 180, Medicament.BANDAGE),
    CRISE_ASTHME(1, 220, Medicament.BRONCHODILATATEUR),
    MENINGITE(2, 420, Medicament.ANTIBIOTIQUE),
    FRACTURE(2, 400, Medicament.PLATRE),
    PNEUMONIE(2, 420, Medicament.ANTIBIOTIQUE),
    APPENDICITE(2, 450, Medicament.ANESTHESIQUE),
    INFARCTUS(3, 650, Medicament.ANTICOAGULANT),
    AVC(3, 700, Medicament.THROMBOLYTIQUE);


    private final int dureeSoin;
    private final int prime;
    /** Le médicament qui soigne cette maladie (ajout V2). */
    private final Medicament medicament;

    Maladie(int dureeSoin, int prime, Medicament medicament) {
        this.dureeSoin = dureeSoin;
        this.prime = prime;
        this.medicament = medicament;
    }

    /**
     * @return le nombre de jours de soin nécessaires pour guérir
     *
     * @author Fangnon Akouavi
     */
    public int getDureeSoin() {
        return this.dureeSoin;
    }

    /**
     * @return la prime (en €) encaissée quand le patient est guéri
     *
     * @author Fangnon Akouavi
     */
    public int getPrime() {
        return this.prime;
    }

    /**
     * Donne le médicament qui soigne cette maladie.
     *
     * @return le médicament de cette maladie
     * @author DJELGOU Hamidou
     */
    public Medicament getMedicament() {
        return this.medicament;
    }

    /**
     * Indique si un médicament permet de soigner cette maladie.
     *
     * @param m le médicament choisi par le joueur
     * @return true si c'est le bon médicament, false sinon
     * @author Fangnon Akouavi
     */
    public boolean seSoignePar(Medicament m) {
        return this.medicament == m;
    }

    /**
     * Propose plusieurs médicaments au joueur, dont celui qui soigne cette maladie.
     * Les autres sont tirés au hasard, sans doublon, et la liste est mélangée
     * pour que le bon médicament ne soit pas toujours à la même place.
     *
     * @param nombre le nombre de médicaments proposés, fixé par la difficulté
     * @return la liste mélangée des médicaments proposés
     * @author Fangnon Akouavi
     */
    public List<Medicament> proposerMedicaments(int nombre) {
        List<Medicament> autres = new ArrayList<>(Arrays.asList(Medicament.values()));
        autres.remove(this.medicament);
        Collections.shuffle(autres);

        List<Medicament> propositions = new ArrayList<>();
        propositions.add(this.medicament);
        for (int i = 0; i < nombre - 1 && i < autres.size(); i++) {
            propositions.add(autres.get(i));
        }
        Collections.shuffle(propositions);
        return propositions;
    }
}