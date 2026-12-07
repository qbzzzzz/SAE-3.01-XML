package application;

import application.ihm.frameApplication;

import application.ihm.panelGestion;


import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Toolkit;
import java.io.File;
import java.util.ArrayList;
import javax.swing.ImageIcon;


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
