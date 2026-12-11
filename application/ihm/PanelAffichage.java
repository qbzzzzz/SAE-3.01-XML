package application.ihm;

import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.*;

import javax.swing.*;

import application.Controleur;


public class PanelAffichage extends JPanel implements ActionListener
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/

	private JCheckBox cbAffichageRole;
	private JCheckBox cbAffichageNom;
	private JCheckBox cbAffichageAttributs;
	private JCheckBox cbAffichageMethode;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/

	public PanelAffichage(frameApplication frmAppli, Controleur ctrl)
	{
		this.setLayout( new GridLayout(0, 1, 10, 10) );

		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/

		// true = cochée au démarrage (tout est affiché par défaut)
		this.cbAffichageRole      = new JCheckBox("Afficher les rôles",     true);
		this.cbAffichageNom       = new JCheckBox("Afficher les noms",      true);
		this.cbAffichageAttributs = new JCheckBox("Afficher les attributs", true);
		this.cbAffichageMethode   = new JCheckBox("Afficher les méthodes",  true);

		Font fontCb = new Font("Arial", Font.BOLD, 16);

		this.cbAffichageRole      .setFont( fontCb );
		this.cbAffichageNom       .setFont( fontCb );
		this.cbAffichageAttributs .setFont( fontCb );
		this.cbAffichageMethode   .setFont( fontCb );

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/

		this.add( this.cbAffichageRole      );
		this.add( this.cbAffichageNom       );
		this.add( this.cbAffichageAttributs );
		this.add( this.cbAffichageMethode   );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/

		this.cbAffichageRole      .addActionListener( this );
		this.cbAffichageNom       .addActionListener( this );
		this.cbAffichageAttributs .addActionListener( this );
		this.cbAffichageMethode   .addActionListener( this );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	public void actionPerformed(ActionEvent e)
	{
		if ( e.getSource() == this.cbAffichageRole      ) { System.out.println( "Afficher rôles : "     + this.cbAffichageRole.isSelected()      ); }
		if ( e.getSource() == this.cbAffichageNom       ) { System.out.println( "Afficher noms : "      + this.cbAffichageNom.isSelected()       ); }
		if ( e.getSource() == this.cbAffichageAttributs ) { System.out.println( "Afficher attributs : " + this.cbAffichageAttributs.isSelected() ); }
		if ( e.getSource() == this.cbAffichageMethode   ) { System.out.println( "Afficher méthodes : "  + this.cbAffichageMethode.isSelected()   ); }
	}
}
