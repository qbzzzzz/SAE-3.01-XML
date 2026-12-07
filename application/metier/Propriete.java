package application.metier;

public class Propriete 
{
	private String nom;
    private String type;
    private boolean prive;

    public Propriete(String nom, String type, boolean estPrive) 
    {
        this.nom = nom;
        this.type = type;
        this.prive = estPrive;
    }

    public String getNom() 
    {
        return nom;
    }

    public String getType()
    {
        return type;
    }

    public boolean estPrive()
    {
        return prive;
    }
}
