package xml2uml.metier;

/** Un attribut : "«id» - id : int {frozen}"
  * @author Equipe SAE 3.01
  */
public class Attribut extends Membre
{
	public Attribut ( Visibilite visibilite, String nom, String type, String multiplicite )
	{
		super ( visibilite, nom, type, multiplicite );
	}

	public String getTexteUml()
	{
		return this.getTexteStereotypes() + this.visibilite.getSymbole() + " " + this.nom + " : " + this.type +
		       this.getTexteFin();
	}
}
