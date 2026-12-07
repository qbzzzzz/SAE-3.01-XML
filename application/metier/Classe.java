package application.metier;

import java.util.ArrayList;

public class Classe 
{
	private ArrayList<Attribut> listeAttribut;
    private ArrayList<Methode>  listeMethode;
    private String nom;

    public Classe() 
    {
        this.listeAttribut = new ArrayList<Attribut>();
        this.listeMethode  = new ArrayList<Methode>();
        this.nom = "";
    }

    public Classe(ArrayList<Attribut> attribut, ArrayList<Methode> methode, String nom) 
    {
        this.listeAttribut = attribut;
        this.listeMethode = methode;
        this.nom = nom;
    }

    public ArrayList<Attribut> getAttributs() 
    {
        return listeAttribut;
    }

    public ArrayList<Methode> getMethodes() 
    {
        return listeMethode;
    }

    public String getNom() 
    {
        return nom;
    }

    public void ajouterAttribut(Attribut attribut)
    {
        this.listeAttribut.add(attribut);
    }

    public void supprimerAttribut(Attribut attribut)
    {
        this.listeAttribut.remove(attribut);
    }

    public void ajouterMethode(Methode methode)
    {
        this.listeMethode.add(methode);
    }

    public void supprimerMethode(Methode methode)
    {
        this.listeMethode.remove(methode);
    }
}
