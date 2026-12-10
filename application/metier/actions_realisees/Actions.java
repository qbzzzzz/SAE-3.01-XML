package application.metier.actions_realisees;

import java.util.ArrayList;

import application.metier.architecture_donnees.Projet;

public class Actions
{
	/*===== ATTRIBUTS =====*/
	private final ArrayList<Action> lstAction;
	private int                     actionActuelle;   // -1 = historique vide


	/*===== CONSTRUCTEUR =====*/
	public Actions()
	{
		this.lstAction      = new ArrayList<Action>();
		this.actionActuelle = -1;
	}


	/*===== ETAT =====*/
	public boolean peutAnnuler()  { return this.actionActuelle > 0;                        }
	public boolean peutRetablir() { return this.actionActuelle < this.lstAction.size() - 1; }


	/*===== METHODES =====*/
	public void ajouterAction(Projet projet)
	{
		// On efface le "futur" : les actions qui avaient ete annulees
		while ( this.lstAction.size() > this.actionActuelle + 1 )
			this.lstAction.remove( this.lstAction.size() - 1 );

		// On garde une COPIE, pour que l'historique ne change pas quand le projet change
		this.lstAction.add( new Action( new Projet(projet) ) );
		this.actionActuelle = this.lstAction.size() - 1;
	}

	// Retourne l'etat precedent du projet, ou null s'il n'y en a pas
	public Projet annuler()
	{
		if ( !this.peutAnnuler() )
			return null;

		this.actionActuelle--;
		return new Projet( this.lstAction.get(this.actionActuelle).getProjet() );
	}

	// Retourne l'etat suivant du projet, ou null s'il n'y en a pas
	public Projet retablir()
	{
		if ( !this.peutRetablir() )
			return null;

		this.actionActuelle++;
		return new Projet( this.lstAction.get(this.actionActuelle).getProjet() );
	}

	public void vider()
	{
		this.lstAction.clear();
		this.actionActuelle = -1;
	}
}