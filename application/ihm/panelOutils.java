package application.ihm;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.*;

import javax.swing.*;

import application.Controleur;


public class panelOutils extends JPanel
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private frameApplication frmAppli;
	private Controleur       ctrl;

	private PanelPropriete   panelModifPropriete;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public panelOutils(frameApplication frmAppli, Controleur ctrl)
	{
		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/

		PanelModifClasses panelModifClass = new PanelModifClasses(frmAppli, ctrl);
		PanelAffichage    panelAffichage  = new PanelAffichage(frmAppli, ctrl);

		this.panelModifPropriete = new PanelPropriete(frmAppli, ctrl);

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/

		this.setLayout( new GridBagLayout() );

		panelModifClass          .setOpaque( false );
		this.panelModifPropriete .setOpaque( false );
		panelAffichage           .setOpaque( false );

		this.setLayout( new GridLayout(3, 1, 10, 10) );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/

		this.add( panelModifClass          );
		this.add( this.panelModifPropriete );
		this.add( panelAffichage           );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	// Affiche ou cache les boutons de propriété selon la sélection
	public void majSelection(boolean classeSelectionnee)
	{
		this.panelModifPropriete.majSelection( classeSelectionnee );
	}
}
