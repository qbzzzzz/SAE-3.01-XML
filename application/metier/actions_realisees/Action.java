package application.metier.actions_realisees;

import application.metier.architecture_donnees.*;

public class Action
{
	/*===== ATTRIBUTS =====*/
	private final Projet projet;
	// Future point de vue


	/*===== CONSTRUCTEURS =====*/
	public Action(Projet projet)
	{
		this.projet = null;
		//this.projet = projet.copier();
	}


	/*===== GETTERS =====*/
	//public Projet getProjet() { return this.projet.copier(); }
}
