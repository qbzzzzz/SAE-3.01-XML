package application.metier;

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
