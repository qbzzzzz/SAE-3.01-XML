package application.metier.architecture_donnees;

public class Variable
{


	/*===== ATTRIBUTS =====*/
	private String nom;
	private String type;


	/*===== CONSTRUCTEURS =====*/
	public Variable()
	{
		this("variable", "int");
	}

	public Variable(String nom, String type)
	{
		this.nom  = nom;
		this.type = type;
	}


	/*===== GETTERS =====*/
	public String getNom()  { return this.nom;  }
	public String getType() { return this.type; }


	/*===== SETTERS =====*/
	public void setNom(String nom)   { this.nom  = nom;  }
	public void setType(String type) { this.type = type; }


	/*===== COPIE =====*/
	public Variable copier()
	{
		return new Variable(this.getNom(), this.getType());
	}
}
