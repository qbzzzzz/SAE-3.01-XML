package application.metier;

import java.util.ArrayList;

public class Classe 
{
	private ArrayList<Attribut> lstAttribut;
    private ArrayList<Methode>  lstMethode;
    private String nom;

    public Classe() 
    {
        this.lstAttribut = new ArrayList<Attribut>();
        this.lstMethode  = new ArrayList<Methode>();
        this.nom = "";
    }

    public Classe(ArrayList<Attribut> attribut, ArrayList<Methode> methode, String nom) 
    {
        this.lstAttribut = attribut;
        this.lstMethode = methode;
        this.nom = nom;
    }

    public ArrayList<Attribut> getAttributs() 
    {
        return lstAttribut;
    }

    public ArrayList<Methode> getMethodes() 
    {
        return lstMethode;
    }

    public String getNom() 
    {
        return nom;
    }

    public void ajouterAttribut(Attribut attribut)
    {
        this.lstAttribut.add(attribut);
    }

    public void supprimerAttribut(Attribut attribut)
    {
        this.lstAttribut.remove(attribut);
    }

    public void ajouterMethode(Methode methode)
    {
        this.lstMethode.add(methode);
    }

    public void supprimerMethode(Methode methode)
    {
        this.lstMethode.remove(methode);
    }
}
