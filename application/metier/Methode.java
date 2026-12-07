package application.metier;

public class Methode 
{
	private String nom;
    private String parametre;
    private boolean prive;

    public Methode(String nom, boolean estPrive) 
    {
        this.nom = nom;
        this.prive = estPrive;
    }

    public String getNom() 
    {
        return nom;
    }
    
    public boolean estPrive()
    {
        return prive;
    }
}
