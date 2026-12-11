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


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public panelOutils(frameApplication frmAppli, Controleur ctrl)
	{
		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/

		PanelModifClasses panelModifClass     = new PanelModifClasses(frmAppli, ctrl);
		PanelPropriete    panelModifPropriete = new PanelPropriete(frmAppli, ctrl);
		PanelAffichage    panelAffichage      = new PanelAffichage(frmAppli, ctrl);

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/

		this.setLayout( new GridBagLayout() );

		panelModifClass     .setOpaque( false );
		panelModifPropriete .setOpaque( false );
		panelAffichage      .setOpaque( false );

		this.setLayout( new GridLayout(3, 1, 10, 10) );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/

		this.add( panelModifClass     );
		this.add( panelModifPropriete );
		this.add( panelAffichage      );
	}
}
