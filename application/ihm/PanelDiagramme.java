package application.ihm;

import application.Controleur;
import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;


/*
 * Cadre Graphique (L2) : affiche les classes (PanelClasse) a leur position (x, y)
 * et dessine les liens entre elles.
 *
 *   M1 : clic sur une classe, un membre ou un lien pour le selectionner
 *   M2 : glisser-deposer d'une classe, les liens suivent
 *   M3 : le panneau s'agrandit avec le diagramme (barres de defilement),
 *        et on peut faire glisser le fond pour se deplacer
 *        le zoom se regle uniquement avec la barre de zoom
 *
 * Seul le bouton gauche de la souris est utilise : le clic droit ne fait rien.
 */
public class PanelDiagramme extends JPanel
{
	/*=====================*/
	/*===== CONSTANTES =====*/
	/*=====================*/
	private static final Color COULEUR_FOND      = new Color(240, 242, 245);
	private static final Color COULEUR_LIEN      = Color.DARK_GRAY;
	private static final Color COULEUR_SELECTION = Color.BLUE;
	private static final Font  POLICE_LIEN       = new Font("SansSerif", Font.PLAIN, 12);

	public static final double ZOOM_MIN = 0.30;
	public static final double ZOOM_MAX = 3.00;
	public static final double ZOOM_PAS = 0.10;


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private FrameApplication frmAppli;
	private Controleur       ctrl;

	// Glisser-deposer d'une classe (M2)
	private PanelClasse classeDeplacee;
	private int         decalageX;
	private int         decalageY;
	private boolean     aBouge;

	// Glisser le fond pour se deplacer dans le diagramme (M3)
	private Point       pointDepartFond;

	// Zoom (barre de zoom) : les positions du modele restent a 100 %, seul l'affichage change
	private double zoom = 1.0;

	private GestionSouris souris;
	private boolean       clicDansDiagramme;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelDiagramme(FrameApplication frmAppli, Controleur ctrl)
	{
		this.frmAppli = frmAppli;
		this.ctrl     = ctrl;

		this.setLayout    ( null );
		this.setBackground( PanelDiagramme.COULEUR_FOND );

		this.classeDeplacee  = null;
		this.pointDepartFond = null;

		/*----- Souris -----*/
		this.souris = new GestionSouris();
		this.addMouseListener      ( this.souris );
		this.addMouseMotionListener( this.souris );
	}


	/*=========================*/
	/*===== MISE A JOUR =====*/
	/*=========================*/

	// L2 : reconstruit toutes les classes a partir du modele
	public void majProjet()
	{
		this.removeAll();

		Projet projet = this.ctrl.getProjet();

		for ( int i = 0; i < projet.getNbClasses(); i++ )
		{
			Classe      classe = projet.getClasse(i);
			PanelClasse panel  = new PanelClasse(this.frmAppli, classe, i, this.zoom);

			panel.setLocation( this.aEchelle(Math.max(0, classe.getPosX())), this.aEchelle(Math.max(0, classe.getPosY())) );

			this.add( panel );
			this.ajouterEcouteurs( panel );
		}

		this.majSelection();
		this.majTaille();
	}

	// M1 : met en evidence le composant selectionne
	public void majSelection()
	{
		String type = this.frmAppli.getTypeSel();
		int    i    = this.frmAppli.getISel();
		int    j    = this.frmAppli.getJSel();

		for ( Component composant : this.getComponents() )
		{
			PanelClasse panel = (PanelClasse) composant;

			if ( type != null && !type.equals(FrameApplication.RELATION) && panel.getIndice() == i )
				panel.majSelection( type, j );
			else
				panel.majSelection( null, -1 );
		}

		if ( !this.clicDansDiagramme && type != null && !type.equals(FrameApplication.RELATION) &&
		     i < this.getComponentCount() )
			this.scrollRectToVisible( this.getComponent(i).getBounds() );

		this.repaint();
	}

	// M3 : la taille du panneau suit le diagramme (pour les barres de defilement)
	private void majTaille()
	{
		Rectangle contenu = this.getZoneContenu();

		this.setPreferredSize( new Dimension(contenu.x + contenu.width  + 200,
		                                     contenu.y + contenu.height + 200) );
		this.revalidate();
		this.repaint();
	}

	// Rectangle qui contient toutes les classes
	private Rectangle getZoneContenu()
	{
		if ( this.getComponentCount() == 0 ) return new Rectangle(0, 0, 0, 0);

		Rectangle zone = this.getComponent(0).getBounds();

		for ( Component composant : this.getComponents() )
			zone = zone.union( composant.getBounds() );

		return zone;
	}


	/*===========================================*/
	/*===== ZOOM : BARRE DE ZOOM =====*/
	/*===========================================*/

	/*===== GETTERS =====*/
	public double getZoom() { return this.zoom; }

	/*===== SETTERS =====*/
	public void setZoom(double zoom)
	{
		this.zoomer( zoom, this.getCentreVisible() );
	}

	private Point getCentreVisible()
	{
		if ( !(this.getParent() instanceof JViewport) ) return new Point(0, 0);

		JViewport vue = (JViewport) this.getParent();
		Point     pos = vue.getViewPosition();

		return new Point( pos.x + vue.getWidth() / 2, pos.y + vue.getHeight() / 2 );
	}

	private int aEchelle(int valeur)
	{
		return (int) Math.round( valeur * this.zoom );
	}

<<<<<<< HEAD
	// Change le zoom ; "ancre" (en pixels du diagramme) est le point qui reste au meme endroit a l'ecran
=======
>>>>>>> 096b4e7 (Modification des relations diagonal en relations ortogonal avec calcul du meilleur chemin automatique)
	private void zoomer(double nouveauZoom, Point ancre)
	{
		nouveauZoom = Math.max( PanelDiagramme.ZOOM_MIN, Math.min(PanelDiagramme.ZOOM_MAX, nouveauZoom) );
		nouveauZoom = Math.round( nouveauZoom * 100 ) / 100.0;

		if ( nouveauZoom == this.zoom ) return;

		double rapport    = nouveauZoom / this.zoom;
		double ancienZoom = this.zoom;
		this.zoom = nouveauZoom;

		this.clicDansDiagramme = true;
		this.majProjet();
		this.clicDansDiagramme = false;

		this.setSize( this.getPreferredSize() );

		if ( this.getParent() instanceof JViewport )
		{
			JViewport vue = (JViewport) this.getParent();
			Point     pos = vue.getViewPosition();

			int x = (int) Math.round( ancre.x * rapport ) - (ancre.x - pos.x);
			int y = (int) Math.round( ancre.y * rapport ) - (ancre.y - pos.y);

			vue.setViewPosition( new Point(Math.max(0, x), Math.max(0, y)) );
		}

<<<<<<< HEAD
		// Previent la barre de zoom (elle reste a jour)
=======
>>>>>>> 096b4e7 (Modification des relations diagonal en relations ortogonal avec calcul du meilleur chemin automatique)
		this.firePropertyChange( "zoom", ancienZoom, this.zoom );
	}

	private void deplacerClasse(PanelClasse classe, int x, int y)
	{
		Rectangle zone = classe.getBounds();

		int pasX = Integer.compare(x, zone.x);
		int pasY = Integer.compare(y, zone.y);

		while ( zone.x != x )
		{
			zone.x += pasX;

			if ( !this.zoneLibre(zone, classe) )
			{
				zone.x -= pasX;
				break;
			}
		}

		while ( zone.y != y )
		{
			zone.y += pasY;

			if ( !this.zoneLibre(zone, classe) )
			{
				zone.y -= pasY;
				break;
			}
		}

		classe.setLocation( zone.x, zone.y );

		this.ctrl.deplacerClasse( classe.getIndice(), (int) Math.round(zone.x / this.zoom), (int) Math.round(zone.y / this.zoom) );

		Dimension taille = this.getPreferredSize();
		if ( zone.x + zone.width + 100 > taille.width || zone.y + zone.height + 100 > taille.height )
		{
			this.setPreferredSize( new Dimension(Math.max(taille.width,  zone.x + zone.width  + 200),
			                                     Math.max(taille.height, zone.y + zone.height + 200)) );
			this.revalidate();
		}

		this.repaint();
	}

	public Point trouverPlaceLibre(int x, int y)
	{
		Rectangle zone = new Rectangle(x, y, this.aEchelle(140), this.aEchelle(90));

		while ( !this.zoneLibre(zone, null) )
			zone.y += this.aEchelle(20);

		return new Point( (int) Math.round(zone.x / this.zoom), (int) Math.round(zone.y / this.zoom) );
	}

	private boolean zoneLibre(Rectangle zone, PanelClasse classeIgnoree)
	{
		for ( Component composant : this.getComponents() )
		{
			if ( composant != classeIgnoree && zone.intersects(composant.getBounds()) )
				return false;
		}

		return true;
	}


	/*================================*/
	/*===== DESSIN DES RELATIONS =====*/
	/*================================*/
	protected void paintComponent(Graphics g)
	{
		super.paintComponent( g );

		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON );
		g2.setRenderingHint( RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON );
		g2.setFont( PanelDiagramme.POLICE_LIEN.deriveFont( (float) (PanelDiagramme.POLICE_LIEN.getSize2D() * this.zoom) ) );

		Projet projet = this.ctrl.getProjet();

		for ( int i = 0; i < projet.getNbRelations(); i++ )
		{
			Relation r      = projet.getRelation(i);
			Point[]  points = this.getPointsRelation(i);

			if ( points == null || points.length < 2 ) continue;

			boolean estSelectionnee = FrameApplication.RELATION.equals(this.frmAppli.getTypeSel()) &&
			                          this.frmAppli.getISel() == i;

			if ( estSelectionnee )
			{
				g2.setColor ( PanelDiagramme.COULEUR_SELECTION );
				g2.setStroke( new BasicStroke(2) );
			}
			else
			{
				g2.setColor ( PanelDiagramme.COULEUR_LIEN );
				g2.setStroke( new BasicStroke(1) );
			}

			// Le symbole est dessine sur le dernier segment, dans le sens vers la classe d'arrivee.
			for ( int k = 0; k < points.length - 1; k++ )
				this.dessinerSegment( g2, r, points[k], points[k + 1], k == points.length - 2 );

			this.dessinerClasseAssociation( g2, r, points );
			this.dessinerTextes( g2, r, points );
		}

		g2.dispose();
	}

	// Points du trait d'une relation : chemin orthogonal, en evitant les classes et les autres liens.
	private Point[] getPointsRelation(int indiceRelation)
	{
		Projet projet = this.ctrl.getProjet();
		Relation r = projet.getRelation(indiceRelation);

		int iDepart = projet.getClasses().indexOf(r.getClasseDepart());
		int iArrivee = projet.getClasses().indexOf(r.getClasseArrivee());

		if ( iDepart < 0 || iArrivee < 0 || iDepart >= this.getComponentCount() || iArrivee >= this.getComponentCount() )
			return null;

		Component depart = this.getComponent(iDepart);
		Component arrivee = this.getComponent(iArrivee);

		if ( depart == arrivee )
		{
			int x = depart.getX() + depart.getWidth();
			int y1 = depart.getY() + depart.getHeight() / 3;
			int y2 = depart.getY() + depart.getHeight() * 2 / 3;
			int boucle = this.aEchelle(40);

			return new Point[]{ new Point(x, y1), new Point(x + boucle, y1),
			                    new Point(x + boucle, y2), new Point(x, y2) };
		}

		int nbLiens = 0;
		int rang = 0;

		for ( int k = 0; k < projet.getNbRelations(); k++ )
		{
			Relation autre = projet.getRelation(k);

			boolean memesClasses = (autre.getClasseDepart() == r.getClasseDepart() && autre.getClasseArrivee() == r.getClasseArrivee()) ||
			                       (autre.getClasseDepart() == r.getClasseArrivee() && autre.getClasseArrivee() == r.getClasseDepart());
			if ( memesClasses )
			{
				if ( k < indiceRelation ) rang++;
				nbLiens++;
			}
		}

		double decalage = (rang - (nbLiens - 1) / 2.0) * this.aEchelle(18);

		return this.calculerCheminOrthogonal(depart, arrivee, decalage);
	}


	// Le dernier point est toujours sur le bord de la classe d'arrivee.
	// Le point precedent est a l'exterieur de ce meme cote : le dernier segment
	// entre donc dans la classe et son sens definit sans ambiguite la pointe.
	private Point[] calculerCheminOrthogonal(Component depart, Component arrivee, double decalage)
	{
		int marge = this.aEchelle(20);
		Point[] meilleur = null;
		double meilleurCout = Double.MAX_VALUE;

		for ( int coteDepart = 0; coteDepart < 4; coteDepart++ )
		{
			for ( int coteArrivee = 0; coteArrivee < 4; coteArrivee++ )
			{
				Point p1 = this.pointSurCote(depart, arrivee, coteDepart, decalage);
				Point p2 = this.pointSurCote(arrivee, depart, coteArrivee, -decalage);

				Point s1 = this.pointExterieur(p1, coteDepart, marge);
				Point s2 = this.pointExterieur(p2, coteArrivee, marge);

				Point[][] chemins =
				{
					{ p1, s1, new Point(s2.x, s1.y), s2, p2 },
					{ p1, s1, new Point(s1.x, s2.y), s2, p2 }
				};

				for ( Point[] chemin : chemins )
				{
					Point[] candidat = this.simplifierChemin(chemin);
					if ( candidat.length < 2 ) continue;

					double cout = this.coutChemin(candidat, depart, arrivee);

					// Penalise un chemin dont le dernier segment ne va pas vers l'interieur
					// de la classe d'arrivee. Cette verification protege aussi les cas limites
					// ou la simplification a supprime un point intermediaire.
					// Vérifie que la relation sort bien de la classe de départ
					if (!sortDeClasse( candidat[0], candidat[1],
						               depart, coteDepart ) )
						cout += 1000000;
					
					if ( !this.entreDansClasse( candidat[candidat.length - 2], candidat[candidat.length - 1],
					                            arrivee, coteArrivee ) )
						cout += 1000000;

					if ( cout < meilleurCout )
					{
						meilleur = candidat;
						meilleurCout = cout;
					}
				}
			}
		}

		return meilleur;
	}

	// Verifie que le dernier segment est bien dirige de l'exterieur vers le cote cible.
	private boolean entreDansClasse(Point avant, Point bord, Component classe, int cote)
	{
		switch ( cote )
		{
			case 0: return avant.x > bord.x && bord.x == classe.getX() + classe.getWidth();
			case 1: return avant.x < bord.x && bord.x == classe.getX();
			case 2: return avant.y > bord.y && bord.y == classe.getY() + classe.getHeight();
			default: return avant.y < bord.y && bord.y == classe.getY();
		}
	}

	private boolean sortDeClasse(Point bord, Point apres, Component classe, int cote)
	{
		switch (cote)
		{
			case 0: // Côté droit
				return apres.x > bord.x
					&& bord.x == classe.getX() + classe.getWidth();

			case 1: // Côté gauche
				return apres.x < bord.x
					&& bord.x == classe.getX();

			case 2: // Côté bas
				return apres.y > bord.y
					&& bord.y == classe.getY() + classe.getHeight();

			default: // Côté haut
				return apres.y < bord.y
					&& bord.y == classe.getY();
		}
	}

	private Point pointSurCote(Component classe, Component autre, int cote, double decalage)
	{
		int centreX = autre.getX() + autre.getWidth() / 2;
		int centreY = autre.getY() + autre.getHeight() / 2;
		int marge = this.aEchelle(8);

		switch ( cote )
		{
			case 0: return new Point(classe.getX() + classe.getWidth(),
			                         this.limiter(centreY + (int) decalage, classe.getY() + marge, classe.getY() + classe.getHeight() - marge));

			case 1: return new Point(classe.getX(),
			                         this.limiter(centreY + (int) decalage, classe.getY() + marge, classe.getY() + classe.getHeight() - marge));

			case 2: return new Point(this.limiter(centreX + (int) decalage, classe.getX() + marge, classe.getX() + classe.getWidth() - marge),
			                         classe.getY() + classe.getHeight());

			default: return new Point(this.limiter(centreX + (int) decalage, classe.getX() + marge, classe.getX() + classe.getWidth() - marge),
			                          classe.getY());
		}
	}

	private Point pointExterieur(Point point, int cote, int marge)
	{
		switch ( cote )
		{
			case 0: return new Point(point.x + marge, point.y);
			case 1: return new Point(point.x - marge, point.y);
			case 2: return new Point(point.x, point.y + marge);
			default: return new Point(point.x, point.y - marge);
		}
	}

	private int limiter(int valeur, int minimum, int maximum)
	{
		return Math.max(minimum, Math.min(maximum, valeur));
	}

	private Point[] simplifierChemin(Point[] points)
	{
		java.util.ArrayList<Point> resultat = new java.util.ArrayList<Point>();

		for ( Point point : points )
		{
			if ( resultat.isEmpty() || !resultat.get(resultat.size() - 1).equals(point) )
				resultat.add(point);
		}

		for ( int i = 1; i < resultat.size() - 1; )
		{
			Point a = resultat.get(i - 1);
			Point b = resultat.get(i);
			Point c = resultat.get(i + 1);

			if ( (a.x == b.x && b.x == c.x) || (a.y == b.y && b.y == c.y) )
				resultat.remove(i);
			else
				i++;
		}

		return resultat.toArray(new Point[resultat.size()]);
	}

	private double coutChemin(Point[] points, Component depart, Component arrivee)
	{
		double cout = 0;
		int marge = this.aEchelle(5);

		for ( int i = 0; i < points.length - 1; i++ )
		{
			Point a = points[i];
			Point b = points[i + 1];

			cout += Math.abs(b.x - a.x) + Math.abs(b.y - a.y);

			for ( Component composant : this.getComponents() )
			{
				if ( composant == depart || composant == arrivee ) continue;

				Rectangle obstacle = new Rectangle(composant.getBounds());
				obstacle.grow(marge, marge);

				if ( obstacle.intersectsLine(a.x, a.y, b.x, b.y) )
					cout += 1000000;
			}
		}

		cout += this.aEchelle(20) * Math.max(0, points.length - 2);

		return cout;
	}

	private Point pointBordure(Component classe, Component autre, double decalage)
	{
		double centreX = classe.getX() + classe.getWidth() / 2.0;
		double centreY = classe.getY() + classe.getHeight() / 2.0;

		double dx = autre.getX() + autre.getWidth() / 2.0 - centreX;
		double dy = autre.getY() + autre.getHeight() / 2.0 - centreY;

		double longueur = Math.hypot(dx, dy);
		if ( longueur == 0 )
			return new Point((int) centreX, (int) centreY);

		centreX = centreX - dy / longueur * decalage;
		centreY = centreY + dx / longueur * decalage;

		double facteur = 1.0 / Math.max(Math.abs(dx) / (classe.getWidth() / 2.0),
		                                 Math.abs(dy) / (classe.getHeight() / 2.0));

		return new Point((int) Math.round(centreX + dx * facteur),
		                 (int) Math.round(centreY + dy * facteur));
	}

	// Dessine un segment et, si demande, son symbole UML a son extremite.
	private void dessinerSegment(Graphics2D g, Relation r, Point depart, Point arrivee, boolean symbole)
	{
		TypeRelation type = r.getType();

		double dx = arrivee.x - depart.x;
		double dy = arrivee.y - depart.y;

		int longueur = (int) Math.round(Math.hypot(dx, dy));
		if ( longueur == 0 ) return;

		Graphics2D g2 = (Graphics2D) g.create();

		g2.translate(depart.x, depart.y);
		g2.rotate(Math.atan2(dy, dx));

		BasicStroke traitPlein = (BasicStroke) g2.getStroke();
		BasicStroke traitPointille = new BasicStroke(traitPlein.getLineWidth(), BasicStroke.CAP_BUTT,
		                                             BasicStroke.JOIN_MITER, 10, new float[]{6, 4}, 0);

		boolean triangle = symbole && (type == TypeRelation.HERITAGE || type == TypeRelation.IMPLEMENTATION);
		boolean fleche = symbole && type == TypeRelation.ASSOCIATION && r.estVersArrivee();

		int tailleTri = this.aEchelle(14);
		int demiTri = this.aEchelle(8);
		int tailleFleche = this.aEchelle(12);
		int demiFleche = this.aEchelle(6);

		// La pointe est exactement au dernier point du chemin, sur le bord d'arrivee.
		int pointe = longueur;
		int finTrait = longueur;

		if ( triangle ) finTrait = pointe - tailleTri;
		if ( fleche ) finTrait = pointe;

		if ( type == TypeRelation.IMPLEMENTATION )
			g2.setStroke(traitPointille);

		g2.drawLine(0, 0, Math.max(0, finTrait), 0);
		g2.setStroke(traitPlein);

		if ( triangle )
		{
			int[] tabX = { pointe, pointe - tailleTri, pointe - tailleTri };
			int[] tabY = { 0, -demiTri, demiTri };

			Color couleur = g2.getColor();
			g2.setColor(Color.WHITE);
			g2.fillPolygon(tabX, tabY, 3);
			g2.setColor(couleur);
			g2.drawPolygon(tabX, tabY, 3);
		}

		if ( fleche )
		{
			g2.drawLine(pointe, 0, pointe - tailleFleche, -demiFleche);
			g2.drawLine(pointe, 0, pointe - tailleFleche, demiFleche);
		}

		g2.dispose();
	}


	// Milieu geometrique d'un chemin, en tenant compte de la longueur de chaque segment.
	private Point pointMilieuChemin(Point[] points)
	{
		double longueurTotale = 0;

		for ( int i = 0; i < points.length - 1; i++ )
			longueurTotale += points[i].distance(points[i + 1]);

		double reste = longueurTotale / 2.0;

		for ( int i = 0; i < points.length - 1; i++ )
		{
			Point a = points[i];
			Point b = points[i + 1];
			double longueur = a.distance(b);

			if ( reste <= longueur )
			{
				double rapport = longueur == 0 ? 0 : reste / longueur;
				return new Point((int) Math.round(a.x + (b.x - a.x) * rapport),
				                 (int) Math.round(a.y + (b.y - a.y) * rapport));
			}

			reste -= longueur;
		}

		return points[points.length - 1];
	}

	private void dessinerClasseAssociation(Graphics2D g, Relation r, Point[] points)
	{
		if ( r.getClasseAssociation() == null ) return;

		int iAssociation = this.ctrl.getProjet().getClasses().indexOf(r.getClasseAssociation());
		if ( iAssociation < 0 || iAssociation >= this.getComponentCount() ) return;

		Component classe = this.getComponent(iAssociation);

		Point milieu = this.pointMilieuChemin(points);
		int x = milieu.x;
		int y = milieu.y;

		double centreX = classe.getX() + classe.getWidth() / 2.0;
		double centreY = classe.getY() + classe.getHeight() / 2.0;
		double dx = x - centreX;
		double dy = y - centreY;
		if ( dx == 0 && dy == 0 ) return;

		double facteur = 1.0 / Math.max(Math.abs(dx) / (classe.getWidth() / 2.0),
		                                 Math.abs(dy) / (classe.getHeight() / 2.0));

		Graphics2D g2 = (Graphics2D) g.create();
		g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{6, 4}, 0));
		g2.drawLine(x, y, (int) (centreX + dx * facteur), (int) (centreY + dy * facteur));
		g2.dispose();
	}

	private void dessinerTextes(Graphics2D g2, Relation r, Point[] points)
	{
		Point debut = points[0];
		Point avantDebut = points[1];
		Point fin = points[points.length - 1];
		Point avantFin = points[points.length - 2];

		String nom = r.getNom();
		if ( this.frmAppli.getAfficherNomsLiens() && nom != null && !nom.isEmpty() )
		{
			Point milieu = this.pointMilieuChemin(points);
			int x = milieu.x - g2.getFontMetrics().stringWidth(nom) / 2;

			g2.drawString(nom, x, milieu.y - 5);
		}

		if ( this.frmAppli.getAfficherMultiplicites() )
		{
			this.dessinerTexteBout(g2, r.getMultipliciteDepart(), debut, avantDebut, 12);
			this.dessinerTexteBout(g2, r.getMultipliciteArrivee(), fin, avantFin, -12);
		}

		this.dessinerTexteBout(g2, r.getRoleDepart(), debut, avantDebut, -12);
		this.dessinerTexteBout(g2, r.getRoleArrivee(), fin, avantFin, 12);
	}

	private void dessinerTexteBout(Graphics2D g2, String texte, Point bout, Point autre, int cote)
	{
		if ( texte == null || texte.isEmpty() ) return;

		double dx = autre.x - bout.x;
		double dy = autre.y - bout.y;
		double longueur = Math.hypot(dx, dy);
		if ( longueur == 0 ) return;

		dx = dx / longueur;
		dy = dy / longueur;

		int largeur = g2.getFontMetrics().stringWidth(texte);
		int distance = this.aEchelle(18) + largeur / 2;
		int ecart = this.aEchelle(cote);

		int x = (int) (bout.x + dx * distance - dy * ecart);
		int y = (int) (bout.y + dy * distance + dx * ecart);

		g2.drawString(texte, x - largeur / 2, y + 5);
	}

	private int getRelationA(int x, int y)
	{
		Projet projet = this.ctrl.getProjet();

		for ( int i = 0; i < projet.getNbRelations(); i++ )
		{
			Point[] points = this.getPointsRelation(i);
			if ( points == null ) continue;

			for ( int k = 0; k < points.length - 1; k++ )
			{
				double distance = Line2D.ptSegDist(points[k].x, points[k].y, points[k + 1].x, points[k + 1].y, x, y);

				if ( distance < 6 ) return i;
			}
		}

		return -1;
	}


	/*=============================*/
	/*===== S3 : EXPORT PDF =====*/
	/*=============================*/

	public String exporterPdf(String fichier)
	{
		double zoomInitial = this.zoom;

		if ( zoomInitial != 1.0 )
		{
			this.zoom = 1.0;
			this.majProjet();
			this.validate();
		}

		String resultat = this.ecrirePdf(fichier);

		if ( zoomInitial != 1.0 )
		{
			this.zoom = zoomInitial;
			this.majProjet();
			this.validate();
		}

		return resultat;
	}

	private String ecrirePdf(String fichier)
	{
		Rectangle zone = this.getZoneContenu();

		int marge = 40;
		int largeur = zone.width + 2 * marge + 40;
		int hauteur = zone.height + 2 * marge;

		int echelle = 2;

		BufferedImage image = new BufferedImage(largeur * echelle, hauteur * echelle, BufferedImage.TYPE_INT_RGB);
		Graphics2D g2 = image.createGraphics();

		g2.setColor(Color.WHITE);
		g2.fillRect(0, 0, image.getWidth(), image.getHeight());

		g2.scale(echelle, echelle);
		g2.translate(marge - zone.x, marge - zone.y);

		this.setBackground(Color.WHITE);
		this.paint(g2);
		this.setBackground(PanelDiagramme.COULEUR_FOND);
		g2.dispose();

		try
		{
			ByteArrayOutputStream octets = new ByteArrayOutputStream();

			ImageWriter ecrivain = ImageIO.getImageWritersByFormatName("jpeg").next();
			ImageWriteParam parametres = ecrivain.getDefaultWriteParam();
			ImageOutputStream sortie = ImageIO.createImageOutputStream(octets);

			parametres.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
			parametres.setCompressionQuality(0.95f);

			ecrivain.setOutput(sortie);
			ecrivain.write(null, new IIOImage(image, null, null), parametres);
			sortie.close();
			ecrivain.dispose();

			return this.ctrl.exporterPdf(octets.toByteArray(), image.getWidth(), image.getHeight(),
			                             largeur, hauteur, fichier);
		}
		catch (Exception e)
		{
			return "Export impossible : " + e.getMessage();
		}
	}


	/*============================*/
	/*===== METHODES PRIVEES =====*/
	/*============================*/

	private void ajouterEcouteurs(Component composant)
	{
		composant.addMouseListener(this.souris);
		composant.addMouseMotionListener(this.souris);

		if ( composant instanceof Container )
		{
			for ( Component enfant : ((Container) composant).getComponents() )
				this.ajouterEcouteurs(enfant);
		}
	}

	private PanelClasse trouverPanelClasse(Component composant)
	{
		Component element = composant;

		while ( element != null && !(element instanceof PanelClasse) )
			element = element.getParent();

		return (PanelClasse) element;
	}


	/*========================================*/
	/*===== CLASSE INTERNE : LA SOURIS =====*/
	/*========================================*/
	private class GestionSouris extends MouseAdapter
	{
		public void mousePressed(MouseEvent e)
		{
			PanelDiagramme diagramme = PanelDiagramme.this;

			if ( !SwingUtilities.isLeftMouseButton(e) ) return;

			Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), diagramme);
			PanelClasse classe = diagramme.trouverPanelClasse(e.getComponent());

			diagramme.clicDansDiagramme = true;
			this.traiterClic(e, p, classe);
			diagramme.clicDansDiagramme = false;
		}

		private void traiterClic(MouseEvent e, Point p, PanelClasse classe)
		{
			PanelDiagramme diagramme = PanelDiagramme.this;
			FrameApplication frm = diagramme.frmAppli;

			if ( classe != null )
			{
				int i = classe.getIndice();
				String type = null;
				int j = -1;

				if ( e.getComponent() instanceof JLabel )
				{
					JLabel lbl = (JLabel) e.getComponent();
					type = (String) lbl.getClientProperty("type");

					if ( type != null ) j = (Integer) lbl.getClientProperty("indice");
				}

				if ( type == null ) frm.selectionner(FrameApplication.CLASSE, i, -1);
				else frm.selectionner(type, i, j);

				diagramme.classeDeplacee = classe;
				diagramme.decalageX = p.x - classe.getX();
				diagramme.decalageY = p.y - classe.getY();
				diagramme.aBouge = false;
				return;
			}

			int iRelation = diagramme.getRelationA(p.x, p.y);

			if ( iRelation != -1 ) frm.selectionner(FrameApplication.RELATION, iRelation, -1);
			else frm.deselectionner();

			diagramme.pointDepartFond = e.getLocationOnScreen();
		}

		public void mouseDragged(MouseEvent e)
		{
			PanelDiagramme diagramme = PanelDiagramme.this;

			if ( !SwingUtilities.isLeftMouseButton(e) ) return;

			if ( diagramme.classeDeplacee != null )
			{
				Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), diagramme);

				int x = Math.max(0, p.x - diagramme.decalageX);
				int y = Math.max(0, p.y - diagramme.decalageY);

				diagramme.deplacerClasse(diagramme.classeDeplacee, x, y);
				diagramme.aBouge = true;
				return;
			}

			if ( diagramme.pointDepartFond != null && diagramme.getParent() instanceof JViewport )
			{
				JViewport vue = (JViewport) diagramme.getParent();
				Point ecran = e.getLocationOnScreen();
				Point coin = vue.getViewPosition();

				coin.x = coin.x - (ecran.x - diagramme.pointDepartFond.x);
				coin.y = coin.y - (ecran.y - diagramme.pointDepartFond.y);

				coin.x = Math.max(0, Math.min(coin.x, diagramme.getWidth() - vue.getWidth()));
				coin.y = Math.max(0, Math.min(coin.y, diagramme.getHeight() - vue.getHeight()));

				vue.setViewPosition(coin);
				diagramme.pointDepartFond = ecran;
			}
		}

		public void mouseReleased(MouseEvent e)
		{
			PanelDiagramme diagramme = PanelDiagramme.this;

			if ( !SwingUtilities.isLeftMouseButton(e) ) return;

			PanelClasse classe = diagramme.classeDeplacee;
			boolean aBouge = diagramme.aBouge;

			diagramme.classeDeplacee = null;
			diagramme.pointDepartFond = null;
			diagramme.aBouge = false;

			if ( classe != null && aBouge )
				diagramme.ctrl.finDeplacement();
		}
	}
<<<<<<< HEAD
}
=======


	/*==========================================*/
	/*===== CLASSE INTERNE : LA MOLETTE ========*/
	/*==========================================*/
	private class GestionMolette implements MouseWheelListener
	{
		public void mouseWheelMoved(MouseWheelEvent e)
		{
			PanelDiagramme diagramme = PanelDiagramme.this;

			if ( !e.isControlDown() )
			{
				Container parent = diagramme.getParent();

				if ( parent != null )
					parent.dispatchEvent(SwingUtilities.convertMouseEvent(diagramme, e, parent));

				return;
			}

			if ( e.getWheelRotation() < 0 ) diagramme.zoomer(diagramme.zoom + PanelDiagramme.ZOOM_PAS, e.getPoint());
			if ( e.getWheelRotation() > 0 ) diagramme.zoomer(diagramme.zoom - PanelDiagramme.ZOOM_PAS, e.getPoint());
		}
	}
}
>>>>>>> 096b4e7 (Modification des relations diagonal en relations ortogonal avec calcul du meilleur chemin automatique)
