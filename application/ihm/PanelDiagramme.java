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
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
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
	private frameApplication frmAppli;
	private Controleur       ctrl;

	// Glisser-deposer d'une classe (M2)
	private PanelClasse classeDeplacee;
	private int         decalageX;
	private int         decalageY;
	private boolean     aBouge;

	// Glisser le fond pour se deplacer dans le diagramme (M3)
	private Point       pointDepartFond;

	// Zoom (Ctrl + molette) : les positions du modele restent a 100 %, seul l'affichage change
	private double zoom = 1.0;

	private GestionSouris souris;
	private boolean       clicDansDiagramme;   // vrai pendant le traitement d'un clic dans le diagramme


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelDiagramme(frameApplication frmAppli, Controleur ctrl)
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
		this.addMouseWheelListener ( new GestionMolette() );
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

			if ( type != null && !type.equals(frameApplication.RELATION) && panel.getIndice() == i )
				panel.majSelection( type, j );
			else
				panel.majSelection( null, -1 );
		}

		// La classe selectionnee doit etre visible (selection faite dans l'arborescence).
		// Si le clic vient du diagramme, on ne bouge pas la vue (sinon le glisser-deposer saute).
		if ( !this.clicDansDiagramme && type != null && !type.equals(frameApplication.RELATION) &&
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
	/*===== ZOOM : CTRL + MOLETTE DE LA SOURIS =====*/
	/*===========================================*/

	/*===== GETTERS =====*/
	public double getZoom() { return this.zoom; }

	/*===== SETTERS =====*/
	// Utilise par la barre de zoom : on zoome autour du centre de la partie visible
	public void setZoom(double zoom)
	{
		this.zoomer( zoom, this.getCentreVisible() );
	}

	// Centre de la partie visible du diagramme (dans le repere du diagramme)
	private Point getCentreVisible()
	{
		if ( !(this.getParent() instanceof JViewport) ) return new Point(0, 0);

		JViewport vue = (JViewport) this.getParent();
		Point     pos = vue.getViewPosition();

		return new Point( pos.x + vue.getWidth() / 2, pos.y + vue.getHeight() / 2 );
	}

	// Taille d'origine multipliee par le zoom
	private int aEchelle(int valeur)
	{
		return (int) Math.round( valeur * this.zoom );
	}

	// Change le zoom ; "ancre" (en pixels du diagramme) est le point qui reste sous le curseur
	private void zoomer(double nouveauZoom, Point ancre)
	{
		nouveauZoom = Math.max( PanelDiagramme.ZOOM_MIN, Math.min(PanelDiagramme.ZOOM_MAX, nouveauZoom) );
		nouveauZoom = Math.round( nouveauZoom * 100 ) / 100.0;

		if ( nouveauZoom == this.zoom ) return;

		double rapport    = nouveauZoom / this.zoom;
		double ancienZoom = this.zoom;
		this.zoom = nouveauZoom;

		// Les classes sont reconstruites a la nouvelle echelle
		// (clicDansDiagramme : la vue ne doit pas sauter vers la classe selectionnee)
		this.clicDansDiagramme = true;
		this.majProjet();
		this.clicDansDiagramme = false;

		this.setSize( this.getPreferredSize() );

		// On garde le point vise au meme endroit a l'ecran
		if ( this.getParent() instanceof JViewport )
		{
			JViewport vue = (JViewport) this.getParent();
			Point     pos = vue.getViewPosition();

			int x = (int) Math.round( ancre.x * rapport ) - (ancre.x - pos.x);
			int y = (int) Math.round( ancre.y * rapport ) - (ancre.y - pos.y);

			vue.setViewPosition( new Point(Math.max(0, x), Math.max(0, y)) );
		}

		// Previent la barre de zoom (molette, boutons ou curseur : elle reste a jour)
		this.firePropertyChange( "zoom", ancienZoom, this.zoom );
	}


	/*=====================================*/
	/*===== M2 : DEPLACER UNE CLASSE =====*/
	/*=====================================*/
	private void deplacerClasse(PanelClasse classe, int x, int y)
	{
		Rectangle zone = classe.getBounds();

		int pasX = Integer.compare(x, zone.x);
		int pasY = Integer.compare(y, zone.y);

		// Déplacement horizontal (on s'arrete si on touche une autre classe)
		while ( zone.x != x )
		{
			zone.x += pasX;

			if ( !this.zoneLibre(zone, classe) )
			{
				zone.x -= pasX;
				break;
			}
		}

		// Déplacement vertical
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

		// Le modele suit le deplacement (sans tout redessiner)
		this.ctrl.deplacerClasse( classe.getIndice(), (int) Math.round(zone.x / this.zoom), (int) Math.round(zone.y / this.zoom) );

		// Le panneau s'agrandit si on approche du bord
		Dimension taille = this.getPreferredSize();
		if ( zone.x + zone.width + 100 > taille.width || zone.y + zone.height + 100 > taille.height )
		{
			this.setPreferredSize( new Dimension(Math.max(taille.width,  zone.x + zone.width  + 200),
			                                     Math.max(taille.height, zone.y + zone.height + 200)) );
			this.revalidate();
		}

		this.repaint();
	}

	// Premiere position libre en partant de (x, y) et en descendant (pour une nouvelle classe)
	// (x, y) en pixels de l'ecran ; le point retourne est dans le repere du modele (a 100 %)
	public Point trouverPlaceLibre(int x, int y)
	{
		Rectangle zone = new Rectangle(x, y, this.aEchelle(140), this.aEchelle(90));

		while ( !this.zoneLibre(zone, null) )
			zone.y += this.aEchelle(20);

		return new Point( (int) Math.round(zone.x / this.zoom), (int) Math.round(zone.y / this.zoom) );
	}

	// Detection des collisions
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

			if ( points == null ) continue;

			boolean estSelectionnee = frameApplication.RELATION.equals(this.frmAppli.getTypeSel()) &&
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

			// Les segments (le symbole est dessine au bout du dernier segment)
			for ( int k = 0; k < points.length - 1; k++ )
				this.dessinerSegment( g2, r, points[k], points[k + 1], k == points.length - 2 );

			this.dessinerClasseAssociation( g2, r, points );
			this.dessinerTextes( g2, r, points );
		}

		g2.dispose();
	}

	// Points du trait d'une relation (null si une classe est introuvable)
	private Point[] getPointsRelation(int indiceRelation)
	{
		Projet   projet = this.ctrl.getProjet();
		Relation r      = projet.getRelation(indiceRelation);

		int iDepart  = projet.getClasses().indexOf( r.getClasseDepart()  );
		int iArrivee = projet.getClasses().indexOf( r.getClasseArrivee() );

		if ( iDepart < 0 || iArrivee < 0 || iDepart >= this.getComponentCount() || iArrivee >= this.getComponentCount() )
			return null;

		Component depart  = this.getComponent(iDepart);
		Component arrivee = this.getComponent(iArrivee);

		// Relation d'une classe avec elle-meme : une boucle sur la droite
		if ( depart == arrivee )
		{
			int x  = depart.getX() + depart.getWidth();
			int y1 = depart.getY() + depart.getHeight() / 3;
			int y2 = depart.getY() + depart.getHeight() * 2 / 3;

			int boucle = this.aEchelle(40);

			return new Point[]{ new Point(x,          y1),
			                    new Point(x + boucle, y1),
			                    new Point(x + boucle, y2),
			                    new Point(x,          y2) };
		}

		// Si plusieurs liens relient les deux memes classes, on les decale un peu
		int nbLiens = 0;
		int rang    = 0;

		for ( int k = 0; k < projet.getNbRelations(); k++ )
		{
			Relation autre = projet.getRelation(k);

			boolean memesClasses = (autre.getClasseDepart() == r.getClasseDepart()  && autre.getClasseArrivee() == r.getClasseArrivee()) ||
			                       (autre.getClasseDepart() == r.getClasseArrivee() && autre.getClasseArrivee() == r.getClasseDepart());
			if ( memesClasses )
			{
				if ( k < indiceRelation ) rang++;
				nbLiens++;
			}
		}

		double decalage = (rang - (nbLiens - 1) / 2.0) * this.aEchelle(18);

		Point p1 = this.pointBordure(depart,  arrivee, decalage);
		Point p2 = this.pointBordure(arrivee, depart,  -decalage);

		return new Point[]{ p1, p2 };
	}

	// Point du bord de "classe" sur la droite qui va vers le centre de "autre"
	private Point pointBordure(Component classe, Component autre, double decalage)
	{
		double centreX = classe.getX() + classe.getWidth()  / 2.0;
		double centreY = classe.getY() + classe.getHeight() / 2.0;

		double dx = autre.getX() + autre.getWidth()  / 2.0 - centreX;
		double dy = autre.getY() + autre.getHeight() / 2.0 - centreY;

		double longueur = Math.hypot(dx, dy);
		if ( longueur == 0 )
			return new Point((int) centreX, (int) centreY);

		// Decalage perpendiculaire (pour les liens paralleles)
		centreX = centreX - dy / longueur * decalage;
		centreY = centreY + dx / longueur * decalage;

		double facteur = 1.0 / Math.max( Math.abs(dx) / (classe.getWidth()  / 2.0),
		                                 Math.abs(dy) / (classe.getHeight() / 2.0) );

		return new Point( (int) Math.round(centreX + dx * facteur),
		                  (int) Math.round(centreY + dy * facteur) );
	}

	// Un segment, avec le symbole UML au bout si "symbole" est vrai :
	//   heritage       : trait plein + triangle vide
	//   implementation : pointilles  + triangle vide
	//   association    : trait plein, fleche ouverte si le lien va seulement vers l'arrivee
	private void dessinerSegment(Graphics2D g, Relation r, Point depart, Point arrivee, boolean symbole)
	{
		TypeRelation type = r.getType();

		double dx = arrivee.x - depart.x;
		double dy = arrivee.y - depart.y;

		int longueur = (int) Math.round(Math.hypot(dx, dy));
		if ( longueur == 0 ) return;

		Graphics2D g2 = (Graphics2D) g.create();

		// On tourne le repere : le segment va de (0, 0) a (longueur, 0)
		g2.translate( depart.x, depart.y );
		g2.rotate   ( Math.atan2(dy, dx) );

		BasicStroke traitPlein     = (BasicStroke) g2.getStroke();
		BasicStroke traitPointille = new BasicStroke(traitPlein.getLineWidth(), BasicStroke.CAP_BUTT,
		                                             BasicStroke.JOIN_MITER, 10, new float[]{6, 4}, 0);

		boolean triangle = symbole && (type == TypeRelation.HERITAGE || type == TypeRelation.IMPLEMENTATION);
		boolean fleche   = symbole && type == TypeRelation.ASSOCIATION && r.estVersArrivee();

		int tailleTri    = this.aEchelle(14);
		int demiTri      = this.aEchelle(8);
		int tailleFleche = this.aEchelle(12);
		int demiFleche   = this.aEchelle(6);

		int finTrait = longueur;
		if ( triangle ) finTrait = longueur - tailleTri;

		if ( type == TypeRelation.IMPLEMENTATION )
			g2.setStroke( traitPointille );

		g2.drawLine( 0, 0, finTrait, 0 );
		g2.setStroke( traitPlein );

		int l = longueur;

		// Triangle vide
		if ( triangle )
		{
			int[] tabX = { l, l - tailleTri, l - tailleTri };
			int[] tabY = { 0, -demiTri,      demiTri       };

			Color couleur = g2.getColor();
			g2.setColor( Color.WHITE );
			g2.fillPolygon( tabX, tabY, 3 );
			g2.setColor( couleur );
			g2.drawPolygon( tabX, tabY, 3 );
		}

		// Fleche ouverte (sens de navigation)
		if ( fleche )
		{
			g2.drawLine( l, 0, l - tailleFleche, -demiFleche );
			g2.drawLine( l, 0, l - tailleFleche,  demiFleche );
		}

		g2.dispose();
	}

	// Classe-association : trait en pointilles du milieu du lien vers la classe
	private void dessinerClasseAssociation(Graphics2D g, Relation r, Point[] points)
	{
		if ( r.getClasseAssociation() == null ) return;

		int iAssociation = this.ctrl.getProjet().getClasses().indexOf( r.getClasseAssociation() );
		if ( iAssociation < 0 || iAssociation >= this.getComponentCount() ) return;

		Component classe = this.getComponent(iAssociation);

		int milieu = points.length / 2;
		int x = (points[milieu - 1].x + points[milieu].x) / 2;
		int y = (points[milieu - 1].y + points[milieu].y) / 2;

		// Point du bord de la classe-association en direction du milieu du lien
		double centreX = classe.getX() + classe.getWidth()  / 2.0;
		double centreY = classe.getY() + classe.getHeight() / 2.0;
		double dx = x - centreX;
		double dy = y - centreY;
		if ( dx == 0 && dy == 0 ) return;

		double facteur = 1.0 / Math.max( Math.abs(dx) / (classe.getWidth()  / 2.0),
		                                 Math.abs(dy) / (classe.getHeight() / 2.0) );

		Graphics2D g2 = (Graphics2D) g.create();
		g2.setStroke( new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{6, 4}, 0) );
		g2.drawLine( x, y, (int) (centreX + dx * facteur), (int) (centreY + dy * facteur) );
		g2.dispose();
	}

	// Nom du lien au milieu, multiplicites aux deux bouts
	private void dessinerTextes(Graphics2D g2, Relation r, Point[] points)
	{
		Point debut  = points[0];
		Point avantDebut = points[1];
		Point fin    = points[points.length - 1];
		Point avantFin = points[points.length - 2];

		// Nom au milieu du trait
		String nom = r.getNom();
		if ( this.frmAppli.getAfficherNomsLiens() && nom != null && !nom.isEmpty() )
		{
			int milieu = points.length / 2;
			int x = (points[milieu - 1].x + points[milieu].x) / 2;
			int y = (points[milieu - 1].y + points[milieu].y) / 2;

			if ( points.length == 2 ) x -= g2.getFontMetrics().stringWidth(nom) / 2;
			else                      x += 5;

			g2.drawString( nom, x, y - 5 );
		}

		if ( this.frmAppli.getAfficherMultiplicites() )
		{
			this.dessinerTexteBout( g2, r.getMultipliciteDepart(),  debut, avantDebut,  12 );
			this.dessinerTexteBout( g2, r.getMultipliciteArrivee(), fin,   avantFin,   -12 );
		}

		// Les roles sont de l'autre cote du trait
		this.dessinerTexteBout( g2, r.getRoleDepart(),  debut, avantDebut, -12 );
		this.dessinerTexteBout( g2, r.getRoleArrivee(), fin,   avantFin,    12 );
	}

	// Ecrit un texte (multiplicite ou role) pres de "bout", le long du trait qui va vers "autre".
	// cote : decalage perpendiculaire au trait (positif d'un cote, negatif de l'autre)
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

		// Assez loin du bout pour ne pas toucher la classe ni le symbole
		int distance = this.aEchelle(18) + largeur / 2;

		int ecart = this.aEchelle(cote);

		int x = (int) (bout.x + dx * distance - dy * ecart);
		int y = (int) (bout.y + dy * distance + dx * ecart);

		g2.drawString( texte, x - largeur / 2, y + 5 );
	}

	// Indice de la relation proche du point (x, y), ou -1
	private int getRelationA(int x, int y)
	{
		Projet projet = this.ctrl.getProjet();

		for ( int i = 0; i < projet.getNbRelations(); i++ )
		{
			Point[] points = this.getPointsRelation(i);
			if ( points == null ) continue;

			for ( int k = 0; k < points.length - 1; k++ )
			{
				double distance = Line2D.ptSegDist( points[k].x, points[k].y, points[k + 1].x, points[k + 1].y, x, y );

				if ( distance < 6 ) return i;
			}
		}

		return -1;
	}


	/*=============================*/
	/*===== S3 : EXPORT PDF =====*/
	/*=============================*/

	// Le PDF est toujours a 100 % : on repasse a 100 % le temps de l'export
	public String exporterPdf(String fichier)
	{
		double zoomInitial = this.zoom;

		if ( zoomInitial != 1.0 )
		{
			this.zoom = 1.0;
			this.majProjet();
			this.validate();
		}

		String resultat = this.ecrirePdf( fichier );

		if ( zoomInitial != 1.0 )
		{
			this.zoom = zoomInitial;
			this.majProjet();
			this.validate();
		}

		return resultat;
	}

	// Dessine tout le diagramme dans une image puis demande au controleur d'ecrire le PDF
	private String ecrirePdf(String fichier)
	{
		Rectangle zone = this.getZoneContenu();

		// On garde seulement la zone des classes, avec une marge
		// (pour les boucles, les noms de liens et les multiplicites)
		int marge   = 40;
		int largeur = zone.width  + 2 * marge + 40;
		int hauteur = zone.height + 2 * marge;

		int echelle = 2;   // image deux fois plus grande pour un PDF net

		BufferedImage image = new BufferedImage(largeur * echelle, hauteur * echelle, BufferedImage.TYPE_INT_RGB);
		Graphics2D    g2    = image.createGraphics();

		g2.setColor( Color.WHITE );
		g2.fillRect( 0, 0, image.getWidth(), image.getHeight() );

		g2.scale    ( echelle, echelle );
		g2.translate( marge - zone.x, marge - zone.y );

		// Fond blanc pour le PDF
		this.setBackground( Color.WHITE );
		this.paint( g2 );
		this.setBackground( PanelDiagramme.COULEUR_FOND );
		g2.dispose();

		try
		{
			// Image -> JPEG de bonne qualite
			ByteArrayOutputStream octets = new ByteArrayOutputStream();

			ImageWriter       ecrivain   = ImageIO.getImageWritersByFormatName("jpeg").next();
			ImageWriteParam   parametres = ecrivain.getDefaultWriteParam();
			ImageOutputStream sortie     = ImageIO.createImageOutputStream(octets);

			parametres.setCompressionMode( ImageWriteParam.MODE_EXPLICIT );
			parametres.setCompressionQuality( 0.95f );

			ecrivain.setOutput( sortie );
			ecrivain.write( null, new IIOImage(image, null, null), parametres );
			sortie.close();
			ecrivain.dispose();

			// Taille de la page en points : 1 pixel du diagramme = 1 point
			return this.ctrl.exporterPdf( octets.toByteArray(), image.getWidth(), image.getHeight(),
			                              largeur, hauteur, fichier );
		}
		catch (Exception e)
		{
			return "Export impossible : " + e.getMessage();
		}
	}


	/*============================*/
	/*===== METHODES PRIVEES =====*/
	/*============================*/

	// La souris doit aussi fonctionner sur les composants a l'interieur des classes
	private void ajouterEcouteurs(Component composant)
	{
		composant.addMouseListener      ( this.souris );
		composant.addMouseMotionListener( this.souris );

		if ( composant instanceof Container )
		{
			for ( Component enfant : ((Container) composant).getComponents() )
				this.ajouterEcouteurs( enfant );
		}
	}

	// Remonte les parents jusqu'au PanelClasse (null si on a clique sur le fond)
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

			// Seul le bouton gauche est utilise (le clic droit ne fait rien)
			if ( !SwingUtilities.isLeftMouseButton(e) ) return;

			// Position de la souris dans le repere du diagramme
			Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), diagramme);

			PanelClasse classe = diagramme.trouverPanelClasse(e.getComponent());

			diagramme.clicDansDiagramme = true;
			this.traiterClic( e, p, classe );
			diagramme.clicDansDiagramme = false;
		}

		private void traiterClic(MouseEvent e, Point p, PanelClasse classe)
		{
			PanelDiagramme   diagramme = PanelDiagramme.this;
			frameApplication frm       = diagramme.frmAppli;

			/*----- Clic sur une classe -----*/
			if ( classe != null )
			{
				int i = classe.getIndice();

				// Clic sur une ligne de membre : on selectionne le membre
				String type = null;
				int    j    = -1;

				if ( e.getComponent() instanceof JLabel )
				{
					JLabel lbl = (JLabel) e.getComponent();
					type = (String) lbl.getClientProperty("type");

					if ( type != null ) j = (Integer) lbl.getClientProperty("indice");
				}

				if ( type == null ) frm.selectionner( frameApplication.CLASSE, i, -1 );
				else                frm.selectionner( type, i, j );

				// Preparation du glisser-deposer
				diagramme.classeDeplacee = classe;
				diagramme.decalageX      = p.x - classe.getX();
				diagramme.decalageY      = p.y - classe.getY();
				diagramme.aBouge         = false;
				return;
			}

			/*----- Clic sur le fond : un lien ou rien -----*/
			int iRelation = diagramme.getRelationA(p.x, p.y);

			if ( iRelation != -1 ) frm.selectionner( frameApplication.RELATION, iRelation, -1 );
			else                   frm.deselectionner();

			// Preparation du deplacement de la vue (en coordonnees ecran)
			diagramme.pointDepartFond = e.getLocationOnScreen();
		}

		public void mouseDragged(MouseEvent e)
		{
			PanelDiagramme diagramme = PanelDiagramme.this;

			if ( !SwingUtilities.isLeftMouseButton(e) ) return;

			/*----- M2 : deplacement d'une classe -----*/
			if ( diagramme.classeDeplacee != null )
			{
				Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), diagramme);

				int x = Math.max( 0, p.x - diagramme.decalageX );
				int y = Math.max( 0, p.y - diagramme.decalageY );

				diagramme.deplacerClasse( diagramme.classeDeplacee, x, y );
				diagramme.aBouge = true;
				return;
			}

			/*----- M3 : on fait glisser la vue -----*/
			if ( diagramme.pointDepartFond != null && diagramme.getParent() instanceof JViewport )
			{
				JViewport vue    = (JViewport) diagramme.getParent();
				Point     ecran  = e.getLocationOnScreen();
				Point     coin   = vue.getViewPosition();

				coin.x = coin.x - (ecran.x - diagramme.pointDepartFond.x);
				coin.y = coin.y - (ecran.y - diagramme.pointDepartFond.y);

				// On reste dans le diagramme
				coin.x = Math.max( 0, Math.min(coin.x, diagramme.getWidth()  - vue.getWidth())  );
				coin.y = Math.max( 0, Math.min(coin.y, diagramme.getHeight() - vue.getHeight()) );

				vue.setViewPosition( coin );
				diagramme.pointDepartFond = ecran;
			}
		}

		public void mouseReleased(MouseEvent e)
		{
			PanelDiagramme diagramme = PanelDiagramme.this;

			if ( !SwingUtilities.isLeftMouseButton(e) ) return;

			PanelClasse classe = diagramme.classeDeplacee;
			boolean     aBouge = diagramme.aBouge;

			diagramme.classeDeplacee  = null;
			diagramme.pointDepartFond = null;
			diagramme.aBouge          = false;

			// Fin du deplacement : enregistrement dans l'historique et mise a jour du Cadre Parametrage
			if ( classe != null && aBouge )
				diagramme.ctrl.finDeplacement();
		}
	}


	/*==========================================*/
	/*===== CLASSE INTERNE : LA MOLETTE ========*/
	/*==========================================*/
	private class GestionMolette implements MouseWheelListener
	{
		public void mouseWheelMoved(MouseWheelEvent e)
		{
			PanelDiagramme diagramme = PanelDiagramme.this;

			// Sans Ctrl, la molette doit continuer a faire defiler le diagramme
			if ( !e.isControlDown() )
			{
				Container parent = diagramme.getParent();

				if ( parent != null )
					parent.dispatchEvent( SwingUtilities.convertMouseEvent(diagramme, e, parent) );

				return;
			}

			// Molette vers le haut : on zoome, vers le bas : on dezoome
			if ( e.getWheelRotation() < 0 ) diagramme.zoomer( diagramme.zoom + PanelDiagramme.ZOOM_PAS, e.getPoint() );
			if ( e.getWheelRotation() > 0 ) diagramme.zoomer( diagramme.zoom - PanelDiagramme.ZOOM_PAS, e.getPoint() );
		}
	}
}
