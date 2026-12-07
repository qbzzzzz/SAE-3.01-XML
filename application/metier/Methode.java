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

    public Methode(String nom, String parametre, boolean estPrive) 
    {
        this.nom = nom;
        this.parametre = parametre;
        this.prive = estPrive;
    }

    public String getNom() 
    {
        return nom;
    }

    public String getParametre()
    {
        return parametre;
    }

    public boolean estPrive()
    {
        return prive;
    }
}
