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

	private frameApplication frmAppli;
	private JButton btnZoomMoins;
	private JButton btnZoomReset;
	private JButton btnZoomPlus;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/

	public PanelAffichage(frameApplication frmAppli, Controleur ctrl)
	{
		this.frmAppli = frmAppli;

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

		// Boutons de zoom
		this.btnZoomMoins = new JButton("-");
		this.btnZoomReset = new JButton("100 %");
		this.btnZoomPlus  = new JButton("+");

		this.btnZoomMoins.setToolTipText( "Dézoomer (Ctrl + molette vers le bas)" );
		this.btnZoomReset.setToolTipText( "Revenir à 100 % (Ctrl + 0)"             );
		this.btnZoomPlus .setToolTipText( "Zoomer (Ctrl + molette vers le haut)"   );

		this.btnZoomMoins.setFont( fontCb );
		this.btnZoomReset.setFont( fontCb );
		this.btnZoomPlus .setFont( fontCb );

		JPanel panelZoom = new JPanel( new GridLayout(1, 3, 5, 5) );
		panelZoom.setOpaque( false );
		panelZoom.add( this.btnZoomMoins );
		panelZoom.add( this.btnZoomReset );
		panelZoom.add( this.btnZoomPlus  );

		this.add( panelZoom );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/

		this.cbAffichageRole      .addActionListener( this );
		this.cbAffichageNom       .addActionListener( this );
		this.cbAffichageAttributs .addActionListener( this );
		this.cbAffichageMethode   .addActionListener( this );

		this.btnZoomMoins.addActionListener( this );
		this.btnZoomReset.addActionListener( this );
		this.btnZoomPlus .addActionListener( this );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	public void actionPerformed(ActionEvent e)
	{
		if ( e.getSource() == this.btnZoomMoins ) { this.frmAppli.getDiagramme().zoomArriere();         }
		if ( e.getSource() == this.btnZoomReset ) { this.frmAppli.getDiagramme().reinitialiserZoom();   }
		if ( e.getSource() == this.btnZoomPlus  ) { this.frmAppli.getDiagramme().zoomAvant();           }

		if ( e.getSource() == this.cbAffichageRole      ) { System.out.println( "Afficher rôles : "     + this.cbAffichageRole.isSelected()      ); }
		if ( e.getSource() == this.cbAffichageNom       ) { System.out.println( "Afficher noms : "      + this.cbAffichageNom.isSelected()       ); }
		if ( e.getSource() == this.cbAffichageAttributs ) { System.out.println( "Afficher attributs : " + this.cbAffichageAttributs.isSelected() ); }
		if ( e.getSource() == this.cbAffichageMethode   ) { System.out.println( "Afficher méthodes : "  + this.cbAffichageMethode.isSelected()   ); }
	}
}
