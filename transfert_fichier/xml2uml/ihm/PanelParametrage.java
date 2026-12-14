package xml2uml.ihm;

import xml2uml.Controleur;

import java.awt.BorderLayout;
import java.awt.event.*;
import javax.swing.*;

/** Le Cadre Parametrage (L4).
  * En haut : le controle pour ajouter une classe (A1).
  * Dessous : uniquement les caracteristiques du composant selectionne
  * (PanelClasse ou PanelLien), et rien en l'absence de selection.
  * @author Equipe SAE 3.01
  */
public class PanelParametrage extends JPanel implements ActionListener
{
	private Controleur  ctrl;

	private JTextField  txtNomClasse;
	private JButton     btnAjouterClasse;

	private JPanel      panelZone;       // la zone sous le bouton d'ajout
	private JPanel      panelCaract;     // le panel des caracteristiques affiche actuellement
	private PanelClasse panelClasse;     // null si aucune classe n'est selectionnee

	public PanelParametrage ( Controleur ctrl )
	{
		JPanel panelAjout;

		this.ctrl = ctrl;
		this.setLayout ( new BorderLayout ( 0, 10 ) );

		/*-------------------------*/
		/* Creation des composants */
		/*-------------------------*/
		panelAjout = new JPanel();

		this.txtNomClasse     = new JTextField ( 14 );
		this.btnAjouterClasse = new JButton ( "Ajouter la classe" );

		this.panelZone   = new JPanel ( new BorderLayout() );
		this.panelCaract = new JPanel();
		this.panelClasse = null;

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		panelAjout.add ( new JLabel ( "Nouvelle classe :" ) );
		panelAjout.add ( this.txtNomClasse                 );
		panelAjout.add ( this.btnAjouterClasse             );

		// les caracteristiques sont placees en haut de la zone (elles ne sont pas etirees)
		this.panelZone.add ( this.panelCaract, BorderLayout.NORTH );

		this.add ( panelAjout,     BorderLayout.NORTH  );
		this.add ( this.panelZone, BorderLayout.CENTER );

		/*-------------------------------*/
		/* Activation des composants     */
		/*-------------------------------*/
		this.txtNomClasse    .addActionListener ( this );
		this.btnAjouterClasse.addActionListener ( this );
	}

	public void actionPerformed ( ActionEvent e )
	{
		int nbAvant = this.ctrl.getNbClasse();

		this.ctrl.ajouterClasse ( this.txtNomClasse.getText() );

		// la classe a ete ajoutee : on vide la zone de texte
		if ( this.ctrl.getNbClasse() > nbAvant ) this.txtNomClasse.setText ( "" );
	}

	/** Remplace les caracteristiques affichees par celles du composant selectionne */
	public void maj()
	{
		this.panelZone.remove ( this.panelCaract );
		this.panelClasse = null;

		if ( this.ctrl.getNumClasseSel() != -1 )
		{
			this.panelClasse = new PanelClasse ( this.ctrl );
			this.panelCaract = this.panelClasse;
		}
		else if ( this.ctrl.getNumLienSel() != -1 )
		{
			this.panelCaract = new PanelLien ( this.ctrl );
		}
		else
		{
			this.panelCaract = new JPanel();   // pas de selection : aucune caracteristique
		}

		this.panelZone.add ( this.panelCaract, BorderLayout.NORTH );
		this.revalidate();
		this.repaint();
	}

	public void majPosition()
	{
		if ( this.panelClasse != null ) this.panelClasse.majPosition();
	}
}
