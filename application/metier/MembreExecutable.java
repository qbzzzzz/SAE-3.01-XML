package application.metier;

import java.util.ArrayList;

public abstract class MembreExecutable
{
	/*===== ATTRIBUTS =====*/
	private       String              nom;
	private       Visibilite          visibilite;
	private final ArrayList<Variable> parametres;


	/*===== CONSTRUCTEURS =====*/
	protected MembreExecutable()
	{
		this("", Visibilite.PUBLIC, new ArrayList<Variable>());
	}

	protected MembreExecutable(String nom, Visibilite visibilite, ArrayList<Variable> parametres)
	{
		this.nom        = nom;
		this.visibilite = visibilite;
		this.parametres = new ArrayList<Variable>(parametres);
	}


	/*===== GETTERS =====*/
	public String              getNom()        { return this.nom;        }
	public Visibilite          getVisibilite() { return this.visibilite; }
	public ArrayList<Variable> getParametres() { return this.parametres; }


	/*===== SETTERS =====*/
	public void setNom(String nom)                   { this.nom = nom;               }
	public void setVisibilite(Visibilite visibilite) { this.visibilite = visibilite; }


	/*===== AJOUTS =====*/
	public void ajouterParametre()                  { this.parametres.add( new Variable() ); }
	public void ajouterParametre(Variable variable) { this.parametres.add( variable );       }


	/*===== SUPPRESSIONS =====*/
	public void supprimerParametre(int indice)        { this.parametres.remove( indice );   }
	public void supprimerParametre(Variable variable) { this.parametres.remove( variable ); }
}
