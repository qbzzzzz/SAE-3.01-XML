package application.metier.architecture_donnees;

public class Constante extends Variable
{
	/*===== ATTRIBUTS =====*/
	private String valeur;


	/*===== CONSTRUCTEURS =====*/
	public Constante()
	{
		this("CONSTANTE", "int", "0");
	}

	public Constante(String nom, String type, String valeur)
	{
		super(nom, type);
		this.valeur = valeur;
	}


	/*===== GETTERS =====*/
	public String getValeur() { return this.valeur; }


	/*===== SETTERS =====*/
	public void setValeur(String valeur) { this.valeur = valeur; }


	/*===== COPIE =====*/
	public Constante copier()
	{
		return new Constante(this.getNom(), this.getType(), this.getValeur());
	}
}
