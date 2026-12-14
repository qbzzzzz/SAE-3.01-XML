package xml2uml.metier;

/** Une methode : "+ renouveler(emprunt : Emprunt)"
  * Les parametres sont ecrits dans un seul texte (attribut parametre de la DTD) :
  * "nom : type, nom : type". Le type "void" n'est pas affiche.
  * @author Equipe SAE 3.01
  */
public class Methode extends Membre
{
	private String parametres;

	public Methode ( Visibilite visibilite, String nom, String type, String parametres, String multiplicite )
	{
		super ( visibilite, nom, type, multiplicite );

		this.parametres = parametres;
	}

	public String getParametres() { return this.parametres; }

	void setParametres ( String parametres ) { this.parametres = parametres; }

	public String getTexteUml()
	{
		String sRet = this.getTexteStereotypes() + this.visibilite.getSymbole() + " " + this.nom +
		              "(" + this.parametres + ")";

		if ( ! this.type.equals ( "" ) && ! this.type.equals ( "void" ) )
			sRet += " : " + this.type;

		return sRet + this.getTexteFin();
	}
}
