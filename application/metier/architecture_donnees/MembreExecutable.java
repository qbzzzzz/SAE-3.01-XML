package application.metier.architecture_donnees;

import application.metier.architecture_donnees.enums.Visibilite;

import java.util.ArrayList;
import java.util.List;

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

	protected MembreExecutable(String nom, Visibilite visibilite, List<Variable> parametres)
	{
		this.nom        = nom;
		this.visibilite = visibilite;
		this.parametres = new ArrayList<Variable>(parametres);
	}


	/*===== GETTERS =====*/
	public String              getNom()        { return this.nom;        }
	public Visibilite          getVisibilite() { return this.visibilite; }
	public List<Variable> getParametres() { return this.parametres; }

	// Formate les parametres pour l'affichage sous la forme « type nom ».
	public String getParametre()
	{
		StringBuilder texte = new StringBuilder();

		for (int i = 0; i < this.parametres.size(); i++)
		{
			Variable variable = this.parametres.get(i);

			texte.append(variable.getType()).append(" ").append(variable.getNom());

			if (i < this.parametres.size() - 1)
			{
				texte.append(", ");
			}
		}

		return texte.toString();
	}


	/*===== SETTERS =====*/
	public void setNom(String nom)                   { this.nom = nom;               }
	public void setVisibilite(Visibilite visibilite) { this.visibilite = visibilite; }


	/*===== AJOUTS =====*/
	public void ajouterParametre(Variable variable) { this.parametres.add( variable );       }


	/*===== COPIE =====*/
	protected void copierParametres(MembreExecutable copie)
	{
		for ( Variable variable : this.getParametres() )
			copie.getParametres().add( variable.copier() );
	}


	/*===== SUPPRESSIONS =====*/
	public void supprimerParametre(int indice)        { this.parametres.remove( indice );   }
}
