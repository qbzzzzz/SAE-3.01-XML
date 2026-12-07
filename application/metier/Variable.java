package application.metier;

public class Variable 
{
	private String nom;
    private String type;

    public Variable(String nom, String type) 
    {
        this.nom  = nom;
        this.type = type;
    }

    public String getNom() 
    {
        return nom;
    }

    public String getType()
    {
        return type;
    }

    public String toString()
    {
        return type + " " + nom;
    }
}
