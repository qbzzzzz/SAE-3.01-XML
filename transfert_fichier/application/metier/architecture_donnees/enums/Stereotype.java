package application.metier.architecture_donnees.enums;

public enum Stereotype
{
	CLASS     ("class"    ),
	INTERFACE ("interface"),
	ENUM      ("enumeration");

	private final String valeur;

	Stereotype(String valeur)
	{
		this.valeur = valeur;
	}

	public String getValeur() { return this.valeur; }
}
