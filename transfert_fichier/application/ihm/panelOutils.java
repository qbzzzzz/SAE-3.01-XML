package application.ihm;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.*;

import javax.swing.*;

import application.Controleur;


/*
 * Panneau de gauche : boutons d'ajout (A1, A3), positionnement automatique (A4)
 * et options d'affichage (L3, panneau PanelAffichage).
 */
public class panelOutils extends JPanel implements ActionListener
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private frameApplication frmAppli;
	private Controleur       ctrl;

	private JButton btnNouvelleClasse;
	private JButton btnNouveauLien;
	private JButton btnPositionner;
	private JButton btnSupprimer;
	private JButton btnAnnuler;
	private JButton btnRetablir;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public panelOutils(frameApplication frmAppli, Controleur ctrl)
	{
		this.frmAppli = frmAppli;
		this.ctrl     = ctrl;

		this.setLayout( new BorderLayout() );
		this.setPreferredSize( new Dimension(210, 0) );

		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/
		JPanel panelBoutons = new JPanel();
		panelBoutons.setLayout( new BoxLayout(panelBoutons, BoxLayout.Y_AXIS) );
		panelBoutons.setBorder( BorderFactory.createTitledBorder("Diagramme") );

		this.btnNouvelleClasse = this.creerBouton( "Ajouter une classe"          );
		this.btnNouveauLien    = this.creerBouton( "Ajouter un lien"             );
		this.btnSupprimer      = this.creerBouton( "Supprimer la sélection"      );
		this.btnPositionner    = this.creerBouton( "Disposition automatique" );
		this.btnAnnuler        = this.creerBouton( "Annuler"                     );
		this.btnRetablir       = this.creerBouton( "Rétablir"                    );

		PanelAffichage panelAffichage = new PanelAffichage(frmAppli, ctrl);

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		panelBoutons.add( this.btnNouvelleClasse );
		panelBoutons.add( Box.createVerticalStrut(8) );
		panelBoutons.add( this.btnNouveauLien );
		panelBoutons.add( Box.createVerticalStrut(8) );
		panelBoutons.add( this.btnSupprimer );
		panelBoutons.add( Box.createVerticalStrut(20) );
		panelBoutons.add( this.btnPositionner );
		panelBoutons.add( Box.createVerticalStrut(20) );
		panelBoutons.add( this.btnAnnuler );
		panelBoutons.add( Box.createVerticalStrut(8) );
		panelBoutons.add( this.btnRetablir );

		JPanel panelHaut = new JPanel(new BorderLayout());
		panelHaut.add( panelBoutons,   BorderLayout.NORTH  );
		panelHaut.add( panelAffichage, BorderLayout.CENTER );

		this.add( panelHaut, BorderLayout.NORTH );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/
	private JButton creerBouton(String texte)
	{
		JButton bouton = new JButton(texte);

		bouton.setFont( new Font("Arial", Font.BOLD, 13) );
		bouton.setAlignmentX( Component.CENTER_ALIGNMENT );
		bouton.setMaximumSize( new Dimension(Integer.MAX_VALUE, 32) );
		bouton.setFocusable( false );
		bouton.addActionListener( this );

		return bouton;
	}

	public void actionPerformed(ActionEvent e)
	{
		if ( e.getSource() == this.btnNouvelleClasse ) this.frmAppli.nouvelleClasse( -1, -1 );
		if ( e.getSource() == this.btnSupprimer      ) this.frmAppli.supprimerSelection();
		if ( e.getSource() == this.btnPositionner    ) this.ctrl.positionnerAutomatiquement();
		if ( e.getSource() == this.btnAnnuler        ) this.frmAppli.annuler();
		if ( e.getSource() == this.btnRetablir       ) this.frmAppli.retablir();

		if ( e.getSource() == this.btnNouveauLien )
		{
			int iDepart = -1;
			if ( frameApplication.CLASSE.equals(this.frmAppli.getTypeSel()) )
				iDepart = this.frmAppli.getISel();

			this.frmAppli.nouveauLien( iDepart );
		}
	}
}
