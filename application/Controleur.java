package application;

import application.ihm.frameApplication;


public class Controleur
{
	private frameApplication  ihm;


	public Controleur()
	{
		//this.metier = new Plateau(10, 10);
		this.ihm    = new frameApplication(this);
	}

	public static void main(String[] a)
	{
		new Controleur();
	}
}
