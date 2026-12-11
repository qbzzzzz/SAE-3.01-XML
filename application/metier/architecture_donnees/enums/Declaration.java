package application.metier.architecture_donnees.enums;

public enum Declaration
{
	CLASS     ("class"    ),
	INTERFACE ("interface"),
	ENUM      ("enum"     );

	private final String valeur;

	Declaration(String valeur)
	{
		this.valeur = valeur;
	}

	public String getValeur() { return this.valeur; }
}
