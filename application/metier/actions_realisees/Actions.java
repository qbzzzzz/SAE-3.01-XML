package application.metier.actions_realisees;

import java.util.ArrayList;

public class Actions
{


	/*===== ATTRIBUTS =====*/
	private final ArrayList<Action> lstAction;
	private       int               actionActuelle;


	/*===== CONSTRUCTEURS =====*/
	public Actions()
	{
		this.lstAction      = new ArrayList<Action>();
		this.actionActuelle = -1;
	}


	/*===== GETTERS =====*/
	public boolean peutAnnuler()  { return this.actionActuelle > 0;                         }
	public boolean peutRetablir() { return this.actionActuelle < this.lstAction.size() - 1; }

	public int     getNbActions()      { return this.lstAction.size(); }


	/*===== METHODES =====*/
	public void ajouterAction(Action act)
	{
		while ( this.lstAction.size() > this.actionActuelle + 1 )
		{
			this.lstAction.remove( this.lstAction.size() - 1 );
		}

		this.lstAction.add( act );
		this.actionActuelle++;
	}

	public Action annuler()
	{
		if ( !this.peutAnnuler() ) return null;

		this.actionActuelle--;

		return this.lstAction.get( this.actionActuelle );
	}

	public Action getActionActuelle()
	{
		return this.actionActuelle < 0 ? null : this.lstAction.get(this.actionActuelle);
	}

	public Action getActionSuivante()
	{
		return this.peutRetablir() ? this.lstAction.get(this.actionActuelle + 1) : null;
	}

	public Action retablir()
	{
		if ( !this.peutRetablir() ) return null;

		this.actionActuelle++;

		return this.lstAction.get( this.actionActuelle );
	}

	public void vider()
	{
		this.lstAction.clear();
		this.actionActuelle = -1;
	}
}
