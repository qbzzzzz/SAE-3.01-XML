package application.ihm;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.*;

import javax.swing.*;

import application.Controleur;


public class PanelPropriete extends JPanel implements ActionListener
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private JButton btnRenommer;
	private JButton btnAjouterAttribut;
	private JButton btnAjouterMethode;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelPropriete(frameApplication frmAppli, Controleur ctrl)
	{
		this.setLayout( new GridLayout(3, 1, 10, 10) );

		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/

		this.btnRenommer        = new JButton("Renommer");
		this.btnAjouterAttribut = new JButton("Ajouter un attribut");
		this.btnAjouterMethode  = new JButton("Ajouter une méthode");

		Font fontBtn = new Font("Arial", Font.BOLD, 16);

		this.btnRenommer        .setFont( fontBtn );
		this.btnAjouterAttribut .setFont( fontBtn );
		this.btnAjouterMethode  .setFont( fontBtn );

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/

		this.add( this.btnRenommer        );
		this.add( this.btnAjouterAttribut );
		this.add( this.btnAjouterMethode  );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/

		this.btnRenommer        .addActionListener( this );
		this.btnAjouterAttribut .addActionListener( this );
		this.btnAjouterMethode  .addActionListener( this );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/
	public void actionPerformed(ActionEvent e)
	{
		if ( e.getSource() == this.btnRenommer        ) { System.out.println( "Renommer"            ); }
		if ( e.getSource() == this.btnAjouterAttribut ) { System.out.println( "Ajouter un attribut" ); }
		if ( e.getSource() == this.btnAjouterMethode  ) { System.out.println( "Ajouter une méthode" ); }
	}
}
