package application.metier.architecture_donnees;

import application.metier.architecture_donnees.enums.TypeRelation;

public class Relation
{
	/*===== ATTRIBUTS =====*/
	private String       nom;
	private TypeRelation type;
	private Classe       classeDepart;
	private Classe       classeArrivee;
	private String       multipliciteDepart;
	private String       multipliciteArrivee;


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
		this.multipliciteDepart  = null;
		this.multipliciteArrivee = null;
	}


	/*===== GETTERS =====*/
	public String getNom()           { return this.nom;           }
	public TypeRelation getType()    { return this.type;          }
	public Classe getClasseDepart()  { return this.classeDepart;  }
	public Classe getClasseArrivee() { return this.classeArrivee; }
	public String getMultipliciteDepart()  { return this.multipliciteDepart;  }
	public String getMultipliciteArrivee() { return this.multipliciteArrivee; }


	/*===== SETTERS =====*/
	public void setNom(String nom)                     { this.nom           = nom;           }
	public void setType(TypeRelation type)             { this.type          = type;          }
	public void setClasseDepart(Classe classeDepart)   { this.classeDepart  = classeDepart;  }
	public void setClasseArrivee(Classe classeArrivee) { this.classeArrivee = classeArrivee; }
	public void setMultipliciteDepart(String multipliciteDepart)   { this.multipliciteDepart  = multipliciteDepart;  }
	public void setMultipliciteArrivee(String multipliciteArrivee) { this.multipliciteArrivee = multipliciteArrivee; }


	/*===== COPIE =====*/
	public Relation copier(Classe depart, Classe arrivee)
	{
		Relation copie = new Relation(this.nom, this.type, depart, arrivee);

		copie.setMultipliciteDepart ( this.multipliciteDepart  );
		copie.setMultipliciteArrivee( this.multipliciteArrivee );

		return copie;
	}
}
