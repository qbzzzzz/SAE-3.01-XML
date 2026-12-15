package application.metier.architecture_donnees;

import application.metier.architecture_donnees.enums.Visibilite;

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


	/*===== COPIE =====*/
	public Constructeur copier()
	{
		Constructeur copie = new Constructeur();

		copie.setNom       ( this.getNom()        );
		copie.setVisibilite( this.getVisibilite() );

		this.copierParametres( copie );

		return copie;
	}
}
