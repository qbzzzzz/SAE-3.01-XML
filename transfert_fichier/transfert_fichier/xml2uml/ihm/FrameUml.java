package xml2uml.ihm;

import xml2uml.Controleur;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.*;

/** Fenetre principale : Cadre Graphique au centre, Cadre Parametrage a droite,
  * barre de messages en bas.
  * @author Equipe SAE 3.01
  */
public class FrameUml extends JFrame
{
	private static final Color FOND_NORMAL = new Color ( 235, 235, 235 );
	private static final Color FOND_ERREUR = new Color ( 255, 190, 190 );

	private Controleur       ctrl;

	private PanelDessin      panelDessin;
	private PanelParametrage panelParam;
	private JLabel           lblMessage;

	public FrameUml ( Controleur ctrl )
	{
		JScrollPane spDessin, spParam;

		this.ctrl = ctrl;

		this.setTitle    ( "XML2UML" );
		this.setSize     ( 1300, 800 );
		this.setLocation (   30,  30 );

		/*-------------------------*/
		/* Creation des composants */
		/*-------------------------*/
		this.setJMenuBar ( new BarreMenu ( this.ctrl, this ) );

		// Cadre Graphique dans un JScrollPane : on navigue dans un grand diagramme (M3)
		this.panelDessin = new PanelDessin ( this.ctrl );
		spDessin         = new JScrollPane ( this.panelDessin );

		// Cadre Parametrage
		this.panelParam = new PanelParametrage ( this.ctrl );
		spParam         = new JScrollPane ( this.panelParam );
		spParam.setPreferredSize ( new Dimension ( 470, 0 ) );

		this.lblMessage = new JLabel ( " " );
		this.lblMessage.setOpaque     ( true );
		this.lblMessage.setBackground ( FrameUml.FOND_NORMAL );

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		this.add ( spDessin,        BorderLayout.CENTER );
		this.add ( spParam,         BorderLayout.EAST   );
		this.add ( this.lblMessage, BorderLayout.SOUTH  );

		this.majTout();

		this.setDefaultCloseOperation ( JFrame.EXIT_ON_CLOSE );
		this.setVisible ( true );
	}

	/** L2, L5 : on redessine le diagramme et on met a jour le Cadre Parametrage */
	public void majTout()
	{
		this.panelDessin.maj();
		this.panelParam .maj();
	}

	/** On ne redessine que le Cadre Graphique */
	public void majDessin()
	{
		this.panelDessin.maj();
	}

	/** Pendant un deplacement a la souris : x et y du Cadre Parametrage */
	public void majPosition()
	{
		this.panelParam.majPosition();
	}

	/** Message en bas de la fenetre (fond rouge pour une erreur) */
	public void afficherMessage ( String message, boolean estErreur )
	{
		if ( estErreur ) this.lblMessage.setBackground ( FrameUml.FOND_ERREUR );
		else             this.lblMessage.setBackground ( FrameUml.FOND_NORMAL );

		this.lblMessage.setText ( " " + message );

		if ( this.ctrl.getNomFichier() != null )
			this.setTitle ( "XML2UML - " + this.ctrl.getNomFichier() );
	}
}
