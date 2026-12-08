package application.metier;

import java.util.ArrayList;
<<<<<<< HEAD
=======
>>>>>>> c253fec (Modification de projet.java)

public class Projet 
{
	private String              nom;
	private ArrayList<Classe>   lstClasse;
	private ArrayList<Relation> lstRelation;

	public Projet(String nom)
	{
		this.nom         = nom;
		this.lstClasse   = new ArrayList<Classe>();
		this.lstRelation = new ArrayList<Relation>();
	}

	public ArrayList<Classe> getClasses()
	{
		return lstClasse;
	}

	public ArrayList<Relation> getRelations()
	{
		return lstRelation;
	}

	public Classe getClasse(int i)
	{
		return lstClasse.get(i);
	}

	public Classe getClasse(String nom)
	{
		for (Classe classe : lstClasse)
		{
			if (classe.getNom().equals(nom))
			{
				return classe;
				break;
			}
		}
		return null;
	}

	public Relation getRelation(int i)
	{
		return lstRelation.get(i);
	}

	public Relation getRelation(String nom)
	{
		for (Relation relation : lstRelation)
		{
			if (relation.getNom().equals(nom))
			{
				return relation;
			}
		}
		return null;
	}

	public void ajouterClasse(Classe classe)
	{
		this.lstClasse.add(classe);
	}
	
	public void ajouterRelation(Relation relation)
	{
		this.lstRelation.add(relation);
	}

	public void supprimmerClasse(Classe classe)
	{
		this.lstClasse.remove(classe);
	}

	public void supprimmerRelation(Relation relation)
	{
		this.lstRelation.remove(relation);
	}
}
