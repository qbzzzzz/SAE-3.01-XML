package application.metier;

import java.util.ArrayList;

public class Classe 
{
	private ArrayList<Propriete> listeProprietes;
    private String nom;

    public Classe() 
    {
        this.listeProprietes = new ArrayList<Propriete>();
        this.nom = "";
    }

    public Classe(ArrayList<Propriete> proprietes, String nom) 
    {
        this.listeProprietes = proprietes;
        this.nom = nom;
    }

    public ArrayList<Propriete> getProprietes() 
    {
        return listeProprietes;
    }

    public String getNom() 
    {
        return nom;
    }

    public void ajouterPropriete(Propriete propriete)
    {
        this.listeProprietes.add(propriete);
    }

    public void supprimmerPropriete(Propriete propriete)
    {
        this.listeProprietes.remove(propriete);
    }
}
