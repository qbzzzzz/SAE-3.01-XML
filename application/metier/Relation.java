package application.metier;

public class Relation
{
    private String nom;
    private String type;
    private String classeEnvoie;
    private String classeRecois;

    public Relation(String nom, String type, String classeEnvoie, String classeRecois)
    {
        this.nom          = nom;
        this.type         = type;
        this.classeEnvoie = classeEnvoie;
        this.classeRecois = classeRecois;
    }

    public String getNom()          { return this.nom;          }
    public String getType()         { return this.type;         }
    public String getClasseEnvoie() { return this.classeEnvoie; }
    public String getClasseRecois() { return this.classeRecois; }

    public void setNom(String nom)                  { this.nom          = nom;       }
    public void setType(String type)                { this.type         = type;      }
    public void setClasseEnvoie(String nomClasse)   { this.classeEnvoie = nomClasse; }
    public void setClasseRecois(String nomClasse)   { this.classeRecois = nomClasse; }
}