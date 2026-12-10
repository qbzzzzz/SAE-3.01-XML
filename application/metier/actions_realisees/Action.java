package application.metier.actions_realisees;

import application.metier.architecture_donnees.Projet;

public class Action
{
	private Projet projet;
	public Action(Projet projet)
	{
		this.projet = projet;
	}

	public Projet getProjet() { return this.projet; }
}