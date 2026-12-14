package application.metier.architecture_donnees.enums;

public enum TypeRelation
{
	ASSOCIATION    ("association"),
	HERITAGE       ("heritage"),
	IMPLEMENTATION ("implementation"),
	AGREGATION     ("agregation"),
	COMPOSITION    ("composition"),
	DEPENDANCE     ("dependance");

	private final String valeur;

	TypeRelation(String valeur)
	{
		this.valeur = valeur;
	}

	public String getValeur() { return this.valeur; }

	// Texte affiche dans les listes deroulantes
	public String toString() { return this.valeur; }
}
