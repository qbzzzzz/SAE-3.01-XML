package application.metier.actions_realisees;

public class Action
{
	/*===== ATTRIBUTS =====*/
	private Projet projet;
	//private POINT DE VUE


	/*===== CONSTRUCTEURS =====*/
	public void Action(Projet projet)
	{
		this.projet = projet;
	}
	
	/* Future contructeur avec autre parametre
	public void Action()
	{
		this. = 
	}*/


	/*===== Getter =====*/
	public Projet getProjet() { return this.projet; }
	// FutureParametre


	/*===== Setter =====*/
	public void setProjet(Projet projet) { this.projet = projet; }
	// FutureParametre


	/*===== Methodes =====*/
	
}
