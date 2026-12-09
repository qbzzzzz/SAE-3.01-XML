package application.metier.architecture_donnees;

import java.util.ArrayList;

public class Constructeur extends MembreExecutable
{
	/*===== CONSTRUCTEURS =====*/
	public Constructeur()
	{
		super();
	}

	public Constructeur(String nom, Visibilite visibilite, ArrayList<Variable> parametres)
	{
		super(nom, visibilite, parametres);
	}
}
