package application.ihm;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.*;

import javax.swing.*;

import application.Controleur;


public class panelOutils extends JPanel implements ActionListener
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

		Font fontBtn = new Font("Arial", Font.BOLD, 16);

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/

		this.setLayout( new GridBagLayout() );

		PanelModifClasses panelModifClass     = new PanelModifClasses(frmAppli, ctrl);
		PanelPropriete    panelModifPropriete = new PanelPropriete(frmAppli, ctrl);
		PanelAffichage    panelAffichage      = new PanelAffichage(frmAppli, ctrl);

		panelModifClass     .setOpaque( false );
		panelModifPropriete .setOpaque( false );
		panelAffichage      .setOpaque( false );

		this.setLayout( new GridLayout(3, 1, 10, 10) );

		this.add( panelModifClass     );
		this.add( panelModifPropriete );
		this.add( panelAffichage      );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/
	public void actionPerformed(ActionEvent e)
	{
	}
}
