package application.ihm;

import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.*;

import javax.swing.*;

import application.Controleur;


/*
 * L3 : options d'affichage generales du Cadre Graphique.
 * (Les options propres a une classe ou a un membre sont dans le Cadre Parametrage
 *  et sont enregistrees dans le fichier XML.)
 */
public class PanelAffichage extends JPanel implements ActionListener
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private FrameApplication frmAppli;

	private JCheckBox cbAffichageMultiplicites;
	private JCheckBox cbAffichageNom;
	private JCheckBox cbAffichageAttributs;
	private JCheckBox cbAffichageMethode;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelAffichage(FrameApplication frmAppli, Controleur ctrl)
	{
		this.frmAppli = frmAppli;

		this.setLayout( new GridLayout(0, 1, 2, 2) );
		this.setBorder( BorderFactory.createTitledBorder("Affichage") );

		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/

		// true = cochée au démarrage (tout est affiché par défaut)
		this.cbAffichageAttributs     = new JCheckBox("Afficher les attributs",     true);
		this.cbAffichageMethode       = new JCheckBox("Afficher les méthodes",      true);
		this.cbAffichageNom           = new JCheckBox("Afficher les noms des liens", true);
		this.cbAffichageMultiplicites = new JCheckBox("Afficher les multiplicités", true);

		Font fontCb = new Font("Arial", Font.BOLD, 12);

		this.cbAffichageAttributs     .setFont( fontCb );
		this.cbAffichageMethode       .setFont( fontCb );
		this.cbAffichageNom           .setFont( fontCb );
		this.cbAffichageMultiplicites .setFont( fontCb );

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		this.add( this.cbAffichageAttributs     );
		this.add( this.cbAffichageMethode       );
		this.add( this.cbAffichageNom           );
		this.add( this.cbAffichageMultiplicites );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/
		this.cbAffichageAttributs     .addActionListener( this );
		this.cbAffichageMethode       .addActionListener( this );
		this.cbAffichageNom           .addActionListener( this );
		this.cbAffichageMultiplicites .addActionListener( this );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/
	public void actionPerformed(ActionEvent e)
	{
		this.frmAppli.setOptionsAffichage( this.cbAffichageAttributs    .isSelected(),
		                                   this.cbAffichageMethode      .isSelected(),
		                                   this.cbAffichageNom          .isSelected(),
		                                   this.cbAffichageMultiplicites.isSelected() );
	}
}
