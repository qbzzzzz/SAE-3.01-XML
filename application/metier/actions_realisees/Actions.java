package application.metier.actions_realisees;

import java.util.ArrayList;

public class Action
{
	/*===== ATTRIBUTS =====*/
	private ArrayList<Action> lstAction;
	private int               actionActuelle;
	private boolean           peutAnnuler;
	private boolean           peutRetablir;


	/*===== CONSTRUCTEURS =====*/
	public void Actions()
	{
		this.lstAction      = new ArrayList<Action>();
		this.actionActuelle = true;
		this.peutAnnuler    = false;
		this.peutRetablir   = false;
	}


	/*===== Methodes =====*/
	public void AjouterAction(Action act)
	{
		if ( this.lstAction.get(this.actionActuelle + 1) != null )
			for ( int cpt=this.actionActuelle; this.lstAction.get(cpt) == null; cpt++ )
				this.lstAction.get(cpt) = null;
		this.lstAction.add(act);
	}

	public Action Annuler()
	{
		if ( peutAnnuler )
		{
			this.actionActuelle - 1
			return this.lstAction.get(this.actionActuelle);
		}
		return null;
	}

	public Action Retablir()
	{
		if ( peutRetablir )
		{
			this.actionActuelle + 1
			return this.lstAction.get(this.actionActuelle);
		}
		return null;
	}


	public void vider()
	{
		if ( this.lstAction.get(this.actionActuelle + 1) != null )
			for ( int cpt=0; this.lstAction.get(cpt) == null; cpt++ )
				this.lstAction.get(cpt) = null;
	}
}
