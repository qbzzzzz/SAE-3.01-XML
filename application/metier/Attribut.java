package application.metier;

public class Attribut 
{
	private Variable variable;
    private String visibilite;

    public Attribut(Variable variable, String visibilite) 
    {
        this.variable = variable;
        this.visibilite = visibilite;
    }

    public String getNom() 
    {
        return variable.getNom();
    }

    public String getType()
    {
        return variable.getType();
    }

    public String getVisibilite()
    {
        return visibilite;
    }

    public String toString()
    {
        switch (visibilite) {
            case "public":
                return "+ " + getNom() + " : " + getType();
            case "private":
                return "- " + getNom() + " : " + getType();
            case "protected":
                return "# " + getNom() + " : " + getType();
            case "package":
                return "~ " + getNom() + " : " + getType();
            default:
                return getNom() + " : " + getType();
        }
    }
}
