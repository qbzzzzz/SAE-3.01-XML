package application.metier.architecture_donnees.enums;

public enum TypeRelation
{
	ASSOCIATION    ("association"),
	HERITAGE       ("heritage"),
	IMPLEMENTATION ("implementation");

	private final String valeur;

	TypeRelation(String valeur)
	{
		this.valeur = valeur;
	}

	public String getValeur() { return this.valeur; }
}
