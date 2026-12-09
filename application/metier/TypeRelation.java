package application.metier;

public enum TypeRelation
{
<<<<<<< HEAD
	ASSOCIATION ("association"),
	HERITAGE    ("heritage"),
	DEPENDANCE  ("dependance");
=======
	ASSOCIATION    ("association"),
	HERITAGE       ("heritage"),
	IMPLEMENTATION ("implementation");
>>>>>>> metier

	private final String valeur;

	TypeRelation(String valeur)
	{
		this.valeur = valeur;
	}

	public String getValeur() { return this.valeur; }
}
