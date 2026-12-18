package application.ihm;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.*;

import javax.swing.*;


/*
 * Panneau de gauche, de haut en bas : commandes du diagramme, propriétés de l'élément
 * sélectionné et options d'affichage.
 */
public class PanelOutils extends JPanel implements ActionListener
{


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private final FrameApplication frmAppli;

	private final JButton    btnNouvelleClasse;
	private final JButton    btnNouveauLien;
	private final JButton    btnSupprimer;

	private final JButton    boutonCacher;
	private final Dimension  dimBouton;

	private final JPanel     panelCommun;

	private final JPanel        panelBoutons;
	private final JScrollPane   scrollProprietes;
	private final PanelAffichage panelAffichage;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelOutils(FrameApplication frmAppli, PanelFormulaire panelFormulaire)
	{
		this.frmAppli = frmAppli;

		this.boutonCacher = new JButton(">");
		this.dimBouton    = new Dimension(20, 0);

		this.boutonCacher.setPreferredSize(dimBouton);
		this.boutonCacher.setMargin(new Insets(0, 0, 0, 0));
		this.boutonCacher.setFocusPainted(false);

		this.setLayout( new BorderLayout() );

		/*===== CREATION DES COMPOSANTS =====*/
		this.panelCommun = new JPanel();
		this.panelCommun.setLayout( new BorderLayout() );

		// Boutons sur 2 colonnes pour laisser de la place aux proprietes
		this.panelBoutons = new JPanel( new GridLayout(0, 1, 6, 6) );
		this.panelBoutons.setBorder( BorderFactory.createTitledBorder("Diagramme") );

		this.btnNouvelleClasse = this.creerBouton( "Ajouter une classe" );
		this.btnNouveauLien    = this.creerBouton( "Ajouter un lien"    );
		this.btnSupprimer      = this.creerBouton( "Supprimer"          );

		this.panelAffichage = new PanelAffichage(frmAppli);

		/*===== POSITIONNEMENT DES COMPOSANTS =====*/
		this.panelBoutons.add( this.btnNouvelleClasse );
		this.panelBoutons.add( this.btnNouveauLien    );
		this.panelBoutons.add( this.btnSupprimer      );

		// Les proprietes prennent toute la hauteur restante (avec une barre de defilement)
		this.scrollProprietes = new JScrollPane(panelFormulaire,
		                                               ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
		                                               ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		this.scrollProprietes.getVerticalScrollBar().setUnitIncrement( 16 );
		this.scrollProprietes.setBorder( BorderFactory.createTitledBorder("Propriétés") );

		this.panelCommun.add( this.panelBoutons,     BorderLayout.NORTH  );
		this.panelCommun.add( this.scrollProprietes, BorderLayout.CENTER );
		this.panelCommun.add( this.panelAffichage,   BorderLayout.SOUTH  );

		this.panelCommun.setPreferredSize( new Dimension(320, 0) );

		this.add( this.boutonCacher, BorderLayout.EAST   );
		this.add( this.panelCommun,  BorderLayout.CENTER );

		/*===== ACTIVATION DES COMPOSANTS =====*/
		this.boutonCacher.addActionListener( this );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/
	public JPanel getPanelCommun() { return this.panelCommun; }   // panneau bloque en lecture seule (sans le bouton > / <)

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
		if ( e.getSource() == this.boutonCacher )
		{
			boolean estVisible = !this.panelCommun.isVisible();
			this.panelCommun.setVisible(estVisible);

			if (estVisible)
				this.boutonCacher.setText(">");
			else
				this.boutonCacher.setText("<");
		}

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
