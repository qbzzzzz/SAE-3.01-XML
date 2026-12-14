package application.metier.architecture_donnees;

import java.util.ArrayList;
import java.util.Objects;

public class Projet
{
	/*===== ATTRIBUTS =====*/	
	private       String              nom;
	private final ArrayList<Classe>   lstClasse;
	private final ArrayList<Relation> lstRelation;


	/*===== CONSTRUCTEURS =====*/
	public Projet()
	{
		this("Projet");
	}

	public Projet(String nom)
	{
		this.nom         = nom;
		this.lstClasse   = new ArrayList<Classe>();
		this.lstRelation = new ArrayList<Relation>();
	}

	public Projet(String nom, ArrayList<Classe> lstClasse, ArrayList<Relation> lstRelation)
	{
		this(nom);
		this.lstClasse.addAll( lstClasse );
		this.lstRelation.addAll( lstRelation );
	}


	/*===== GETTERS =====*/
	public String              getNom()           { return this.nom;                }
	public int                 getNbClasses()     { return this.lstClasse.size();   }
	public int                 getNbRelations()   { return this.lstRelation.size(); }
	public Classe              getClasse(int i)   { return this.lstClasse.get(i);   }
	public Relation            getRelation(int i) { return this.lstRelation.get(i); }
	public ArrayList<Classe>   getClasses()       { return this.lstClasse;          }
	public ArrayList<Relation> getRelations()     { return this.lstRelation;        }

	public Classe getClasse(String nom)
	{
		for (Classe classe : this.lstClasse)
			if (classe.getNom().equals(nom))
				return classe;
		return null;
	}

	public Relation getRelation(String nom)
	{
		for (Relation relation : this.lstRelation)
			if (Objects.equals(relation.getNom(), nom))
				return relation;
		return null;
	}


	/*===== SETTERS =====*/
	public void setNom(String nom) { this.nom = nom; }


	/*===== AJOUTS =====*/
	public void ajouterClasse(Classe classe)       { this.lstClasse.add( classe );     }
	public void ajouterRelation(Relation relation) { this.lstRelation.add( relation ); }


	/*===== SUPPRESSIONS =====*/
	public void supprimerRelation(Relation relation) { this.lstRelation.remove( relation ); }

	public void supprimerClasse(Classe classe)
	{
		if (this.lstClasse.remove( classe ))
		{
			this.lstRelation.removeIf( r -> r.getClasseDepart()  == classe ||
			                                r.getClasseArrivee() == classe    );
		}
	}


	/*===== COPIE =====*/
	public Projet copier()
	{
		ArrayList<Classe>   lstClasseCopie   = new ArrayList<Classe>();
		ArrayList<Relation> lstRelationCopie = new ArrayList<Relation>();

		for ( Classe classe : this.lstClasse )
			lstClasseCopie.add( classe.copier() );

		for ( Relation relation : this.lstRelation )
		{
			int indiceDepart  = this.lstClasse.indexOf( relation.getClasseDepart() );
			int indiceArrivee = this.lstClasse.indexOf( relation.getClasseArrivee() );

			Classe depart  = indiceDepart  == -1 ? null : lstClasseCopie.get(indiceDepart);
			Classe arrivee = indiceArrivee == -1 ? null : lstClasseCopie.get(indiceArrivee);

			lstRelationCopie.add( relation.copier(depart, arrivee) );
		}

		return new Projet(this.nom, lstClasseCopie, lstRelationCopie);
	}
}
