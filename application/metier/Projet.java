package application.metier;

import java.util.ArrayList;

import javax.management.relation.Relation;

public class Projet 
{
    private String nom;
    private ArrayList<Classe> lstClasses;
    private ArrayList<Relation> lstRelations;

    public Projet(String nom)
    {
        this.nom = nom;
        this.lstClasses = new ArrayList<>();
        this.lstRelations = new ArrayList<>();
    }

    public Projet(String nom, ArrayList<Classe> classes, ArrayList<Relation> relations)
    {
        this.nom = nom;
        this.lstClasses = classes;
        this.lstRelations = relations;
    }

    public ArrayList<Classe> getClasses()
    {
        return lstClasses;
    }

    public ArrayList<Relation> getRelations()
    {
        return lstRelations;
    }

    public Classe getClasse(int i)
    {
        return lstClasses.get(i);
    }

    public Classe getClasse(String nom)
    {
        for (Classe classe : lstClasses)
        {
            if (classe.getNom().equals(nom))
            {
                return classe;
            }
        }
        return null;
    }

    public Relation getRelation(int i)
    {
        return lstRelations.get(i);
    }

    public Relation getRelation(String nom)
    {
        for (Relation relation : lstRelations)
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
        this.lstClasses.add(classe);
    }
    
    public void ajouterRelation(Relation relation)
    {
        this.lstRelations.add(relation );
    }

    public void supprimmerClasse(Classe classe)
    {
        this.lstClasses.remove(classe);
    }

    public void supprimmerRelation(Relation relation)
    {
        this.lstRelations.remove(relation);
    }
}