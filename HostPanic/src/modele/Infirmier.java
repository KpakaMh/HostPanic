package modele;

// CORRECTION COMPILATION (21/11/2026) : import "Modele.Soignant" supprime (package inexistant, Soignant est dans le meme package).

/**
 * Représente un infirmier
 * peut soigner seulement les gravités 1à3
 * n'importe quelle maladie
 * 
 * @author Valentin Painceira
*/
public class Infirmier extends Soignant {
    /** 
     * constructeur de l'infirmier avec le nom prenom et le salaire
     * 
     * caracteristique de l'infirmier
     * @param nom nom de famille
     * @param prenom prenom
     * @param salaire salaire par jour
     * @author Valentin Painceira
     */
    public Infirmier(String nom, String prenom, int salaire){
        super(nom, prenom, salaire);
    }
    /**    
     * indique si l'infirmier peut soigner
     * selon ca limite de gravite 3 maximum
     * 
    * @param p patient examiner
     * @return true si 1;2;3;4
     * @return false si 5
     * 
 * @author Valentin Painceira
     */
@Override 
public boolean peutSoigner (Patient p){
return p.getGravite() < 4;}

    /**
     * Renvoie le titre de l'infirmier, affiché devant son nom.
     *
     * @return "Infirmier"
     * @author DJELGOU Hamidou
     */
    @Override
    public String getTitre() {
        return "Infirmier";
    }
}
