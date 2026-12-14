package application.metier.architecture_donnees;

import application.metier.architecture_donnees.enums.Visibilite;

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

	public String getParametre()
	{
		String parametres = "";

		for (int i = 0; i < this.parametres.size(); i++)
		{
			Variable variable = this.parametres.get(i);

			parametres += variable.getType() + " " + variable.getNom();

			if (i < this.parametres.size() - 1)
			{
				parametres += ", ";
			}
		}

		return parametres;
	}


	/*===== SETTERS =====*/
	public void setNom(String nom)                   { this.nom = nom;               }
	public void setVisibilite(Visibilite visibilite) { this.visibilite = visibilite; }


	/*===== AJOUTS =====*/
	public void ajouterParametre()                  { this.parametres.add( new Variable() ); }
	public void ajouterParametre(Variable variable) { this.parametres.add( variable );       }


	/*===== COPIE =====*/
	protected void copierParametres(MembreExecutable copie)
	{
		for ( Variable variable : this.getParametres() )
			copie.getParametres().add( variable.copier() );
	}


	/*===== SUPPRESSIONS =====*/
	public void supprimerParametre(int indice)        { this.parametres.remove( indice );   }
	public void supprimerParametre(Variable variable) { this.parametres.remove( variable ); }
}
