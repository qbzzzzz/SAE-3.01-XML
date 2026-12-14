package xml2uml.ihm;

import xml2uml.Controleur;
import xml2uml.dessin.Traceur;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.*;
import javax.swing.*;

/** Le Cadre Graphique : dessine le diagramme (L2) et gere la souris :
  * selection (M1) et deplacement des classes (M2), comme au TP12 de R2.02.
  * @author Equipe SAE 3.01
  */
public class PanelDessin extends JPanel
{
	private Controleur ctrl;

	public PanelDessin ( Controleur ctrl )
	{
		GereSouris gereSouris;

		this.ctrl = ctrl;
		this.setBackground ( Color.WHITE );

		/*-------------------------------*/
		/* Activation des composants     */
		/*-------------------------------*/
		gereSouris = new GereSouris();
		this.addMouseListener       ( gereSouris );
		this.addMouseMotionListener ( gereSouris );
	}

	/** M3 : le panel prend la taille du diagramme, le JScrollPane affiche des barres de defilement */
	public void maj()
	{
		this.setPreferredSize ( new Dimension ( this.ctrl.getDiagramme().getLargeurTotale(),
		                                        this.ctrl.getDiagramme().getHauteurTotale() ) );
		this.revalidate();
		this.repaint();
	}

	public void paintComponent ( Graphics g )
	{
		Graphics2D g2;

		super.paintComponent ( g );

		g2 = (Graphics2D) g;

		new Traceur ( new DessinEcran ( g2 ) ).tracer ( this.ctrl.getDiagramme(),
		                                                this.ctrl.getNumClasseSel(),
		                                                this.ctrl.getNumLienSel  (),
		                                                this.ctrl.getNumAttSel   (),
		                                                this.ctrl.getNumMetSel   () );
	}

	/*-----------------------------------------*/
	/* Classe interne : gestion de la souris   */
	/*-----------------------------------------*/
	private class GereSouris extends MouseAdapter
	{
		private Integer numClasseActive = null;
		private int     posX, posY;

		public void mousePressed ( MouseEvent e )
		{
			Integer numClasse, numLien;
			int     numAtt, numMet;

			numClasse = PanelDessin.this.ctrl.getIndiceClasse ( e.getX(), e.getY() );

			// clic sur une classe, peut-etre sur un de ses membres
			if ( numClasse != null )
			{
				numAtt = PanelDessin.this.ctrl.getNumAttributA ( numClasse, e.getY() );
				numMet = PanelDessin.this.ctrl.getNumMethodeA  ( numClasse, e.getY() );

				PanelDessin.this.ctrl.selectionnerClasse ( numClasse, numAtt, numMet );

				this.numClasseActive = numClasse;
				this.posX            = e.getX();
				this.posY            = e.getY();
				return;
			}

			this.numClasseActive = null;

			// clic sur un lien, sinon dans le vide
			numLien = PanelDessin.this.ctrl.getIndiceLien ( e.getX(), e.getY() );

			if ( numLien != null ) PanelDessin.this.ctrl.selectionnerLien ( numLien );
			else                   PanelDessin.this.ctrl.deselectionner   ();
		}

		public void mouseDragged ( MouseEvent e )
		{
			if ( this.numClasseActive != null )
			{
				PanelDessin.this.ctrl.deplacerClasse ( this.numClasseActive, e.getX() - this.posX, e.getY() - this.posY );

				// ne pas oublier de mettre a jour les futures anciennes coordonnees de la souris
				this.posX = e.getX();
				this.posY = e.getY();
			}
		}

		public void mouseReleased ( MouseEvent e )
		{
			this.numClasseActive = null;
		}
	}
}
