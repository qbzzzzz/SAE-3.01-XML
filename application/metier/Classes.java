package application.metier;

import java.util.ArrayList;

public class Classes 
{
    private ArrayList<Classe> listeClasses;

    public Classes()
    {
        this.listeClasses = new ArrayList<>();
    }

    public Classes(ArrayList<Classe> classes)
    {
        this.listeClasses = classes;
    }

    public ArrayList<Classe> getClasses()
    {
        return listeClasses;
    }

    public Classe getClasse(int i)
    {
        return listeClasses.get(i);
    }

    public Classe getClasse(String nom)
    {
        for (Classe classe : listeClasses)
        {
            if (classe.getNom().equals(nom))
            {
                return classe;
            }
        }
        return null;
    }

    public void ajouterClasse(Classe classe)
    {
        this.listeClasses.add(classe);
    }

    public void supprimmerClasse(Classe classe)
    {
        this.listeClasses.remove(classe);
    }
}