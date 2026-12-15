package application.ihm;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.*;

import javax.swing.*;

import application.Controleur;


/*
 * Panneau de gauche, de haut en bas :
 *   1) Diagramme  : boutons d'ajout (A1, A3), suppression, disposition automatique (A4), annuler
 *   2) Proprietes : caracteristiques du composant selectionne (PanelFormulaire, L4 / M4)
 *   3) Affichage  : options d'affichage (PanelAffichage, L3)
 */
public class PanelOutils extends JPanel implements ActionListener
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private FrameApplication frmAppli;
	private Controleur       ctrl;

	private JButton btnNouvelleClasse;
	private JButton btnNouveauLien;
	private JButton btnSupprimer;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelOutils(FrameApplication frmAppli, Controleur ctrl, PanelFormulaire panelFormulaire)
	{
		this.frmAppli = frmAppli;
		this.ctrl     = ctrl;

		this.setLayout( new BorderLayout() );
		this.setPreferredSize( new Dimension(320, 0) );

		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/
		// Boutons sur 2 colonnes pour laisser de la place aux proprietes
		JPanel panelBoutons = new JPanel(new GridLayout(0, 1, 6, 6));
		panelBoutons.setBorder( BorderFactory.createTitledBorder("Diagramme") );

		this.btnNouvelleClasse = this.creerBouton( "Ajouter une classe" );
		this.btnNouveauLien    = this.creerBouton( "Ajouter un lien"    );
		this.btnSupprimer      = this.creerBouton( "Supprimer"          );

		PanelAffichage panelAffichage = new PanelAffichage(frmAppli, ctrl);

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		panelBoutons.add( this.btnNouvelleClasse );
		panelBoutons.add( this.btnNouveauLien    );
		panelBoutons.add( this.btnSupprimer      );

		// Les proprietes prennent toute la hauteur restante (avec une barre de defilement)
		JScrollPane scrollProprietes = new JScrollPane(panelFormulaire,
		                                               JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
		                                               JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrollProprietes.getVerticalScrollBar().setUnitIncrement( 16 );
		scrollProprietes.setBorder( BorderFactory.createTitledBorder("Propriétés") );

		this.add( panelBoutons,     BorderLayout.NORTH  );
		this.add( scrollProprietes, BorderLayout.CENTER );
		this.add( panelAffichage,   BorderLayout.SOUTH  );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/
	private JButton creerBouton(String texte)
	{
		JButton bouton = new JButton(texte);

		bouton.setFont( new Font("Arial", Font.BOLD, 12) );
		bouton.setFocusable( false );
		bouton.addActionListener( this );

		return bouton;
	}

	public void actionPerformed(ActionEvent e)
	{
		if ( e.getSource() == this.btnNouvelleClasse ) this.frmAppli.nouvelleClasse();
		if ( e.getSource() == this.btnSupprimer      ) this.frmAppli.supprimerSelection();

		if ( e.getSource() == this.btnNouveauLien )
		{
			int iDepart = -1;
			if ( FrameApplication.CLASSE.equals(this.frmAppli.getTypeSel()) )
				iDepart = this.frmAppli.getISel();

			this.frmAppli.nouveauLien( iDepart );
		}
	}
}
