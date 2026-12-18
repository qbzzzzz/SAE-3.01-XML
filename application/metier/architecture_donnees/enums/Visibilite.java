package application.metier.architecture_donnees.enums;

public enum Visibilite
{
	PUBLIC    ("public",    "+"),
	PRIVATE   ("private",   "-"),
	PROTECTED ("protected", "#"),
	PACKAGE   ("package",   "~");

	private final String valeur;
	private final String symbole;

	Visibilite(String valeur, String symbole)
	{
		this.valeur  = valeur;
		this.symbole = symbole;
	}

	public String getValeur()  { return this.valeur;  }
	public String getSymbole() { return this.symbole; }

	// Texte affiche dans les listes deroulantes
	public String toString() { return this.symbole + " " + this.valeur; }
}
