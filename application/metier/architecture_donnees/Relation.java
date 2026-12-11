package application.metier.architecture_donnees;

public class Relation
{
	/*===== ATTRIBUTS =====*/
	private String       nom;
	private TypeRelation type;
	private Classe       classeDepart;
	private Classe       classeArrivee;


	/*===== CONSTRUCTEURS =====*/
	public Relation()
	{
		this("Relation", TypeRelation.ASSOCIATION, null, null);
	}

	public Relation(String nom, TypeRelation type, Classe classeDepart, Classe classeArrivee)
	{
		this.nom           = nom;
		this.type          = type;
		this.classeDepart  = classeDepart;
		this.classeArrivee = classeArrivee;
	}


	/*===== GETTERS =====*/
	public String getNom()           { return this.nom;           }
	public TypeRelation getType()    { return this.type;          }
	public Classe getClasseDepart()  { return this.classeDepart;  }
	public Classe getClasseArrivee() { return this.classeArrivee; }


	/*===== SETTERS =====*/
	public void setNom(String nom)                     { this.nom           = nom;           }
	public void setType(TypeRelation type)             { this.type          = type;          }
	public void setClasseDepart(Classe classeDepart)   { this.classeDepart  = classeDepart;  }
	public void setClasseArrivee(Classe classeArrivee) { this.classeArrivee = classeArrivee; }


	/*===== COPIE =====*/
	public Relation copier(Classe depart, Classe arrivee)
	{
		return new Relation(this.nom, this.type, depart, arrivee);
	}
}
