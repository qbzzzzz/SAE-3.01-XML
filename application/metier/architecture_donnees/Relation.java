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

	private boolean      versArrivee;          // Sens du lien : vers l'arrivee ou dans les deux sens
	private String       roleDepart;
	private String       roleArrivee;
	private Classe       classeAssociation;    // null s'il n'y a pas de classe-association


	/*===== CONSTRUCTEURS =====*/
	public Relation(String nom, TypeRelation type, Classe classeDepart, Classe classeArrivee)
	{
		this.nom           = nom;
		this.type          = type;
		this.classeDepart  = classeDepart;
		this.classeArrivee = classeArrivee;
		this.multipliciteDepart  = null;
		this.multipliciteArrivee = null;

		this.versArrivee       = false;
		this.roleDepart        = null;
		this.roleArrivee       = null;
		this.classeAssociation = null;
	}


	/*===== GETTERS =====*/
	public String getNom()           { return this.nom;           }
	public TypeRelation getType()    { return this.type;          }
	public Classe getClasseDepart()  { return this.classeDepart;  }
	public Classe getClasseArrivee() { return this.classeArrivee; }
	public String getMultipliciteDepart()  { return this.multipliciteDepart;  }
	public String getMultipliciteArrivee() { return this.multipliciteArrivee; }

	public boolean estVersArrivee()        { return this.versArrivee;       }
	public String  getRoleDepart()         { return this.roleDepart;        }
	public String  getRoleArrivee()        { return this.roleArrivee;       }
	public Classe  getClasseAssociation()  { return this.classeAssociation; }


	/*===== SETTERS =====*/
	public void setNom(String nom)                     { this.nom           = nom;           }
	public void setType(TypeRelation type)             { this.type          = type;          }
	public void setClasseDepart(Classe classeDepart)   { this.classeDepart  = classeDepart;  }
	public void setClasseArrivee(Classe classeArrivee) { this.classeArrivee = classeArrivee; }
	public void setMultipliciteDepart(String multipliciteDepart)   { this.multipliciteDepart  = multipliciteDepart;  }
	public void setMultipliciteArrivee(String multipliciteArrivee) { this.multipliciteArrivee = multipliciteArrivee; }

	public void setVersArrivee(boolean versArrivee)          { this.versArrivee       = versArrivee;       }
	public void setRoleDepart(String roleDepart)             { this.roleDepart        = roleDepart;        }
	public void setRoleArrivee(String roleArrivee)           { this.roleArrivee       = roleArrivee;       }
	public void setClasseAssociation(Classe classe)          { this.classeAssociation = classe;            }


	/*===== COPIE =====*/
	public Relation copier(Classe depart, Classe arrivee)
	{
		Relation copie = new Relation(this.nom, this.type, depart, arrivee);

		copie.setMultipliciteDepart ( this.multipliciteDepart  );
		copie.setMultipliciteArrivee( this.multipliciteArrivee );
		copie.setVersArrivee        ( this.versArrivee         );
		copie.setRoleDepart         ( this.roleDepart          );
		copie.setRoleArrivee        ( this.roleArrivee         );
		// La classe-association est reliee a sa copie par Projet.copier().

		return copie;
	}
}
