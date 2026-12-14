
package application.ihm;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;

import application.Controleur;
import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;

<<<<<<< HEAD
import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.AbstractAction;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.event.KeyEvent;
import java.awt.event.InputEvent;
import java.awt.event.ActionEvent;
import java.awt.Point;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;


public class PanelDiagramme extends JPanel
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private PanelClasse classeSelectionnee;

	private int decalageX;
	private int decalageY;

	private MouseAdapter souris;
	private Projet       projet;
	private Runnable     ecouteurSelection;

	// Zoom : 1.0 = 100 %
	private static final double ZOOM_MIN   = 0.3;
	private static final double ZOOM_MAX   = 3.0;
	private static final double ZOOM_PAS   = 1.25;
	private static final int    LARGEUR_BASE = 1200;
	private static final int    HAUTEUR_BASE = 800;

	private double zoom = 1.0;

	private boolean modeRelier = false;
	private String nomRelation;
	private TypeRelation typeRelation;
	private PanelClasse classeDepartRelation;
	private Controleur ctrlRelation;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelDiagramme()
	{
		this.setLayout       ( null                     );
		this.setBackground   ( new Color(240, 242, 245) );
		this.setPreferredSize( new Dimension(LARGEUR_BASE, HAUTEUR_BASE) );

		this.classeSelectionnee = null;

		this.souris = new MouseAdapter()
		{
			public void mousePressed(MouseEvent e)
			{
				// Si le mode liaison est activé
				if (PanelDiagramme.this.modeRelier)
				{
					traiterClicRelation(trouverPanelClasse(e.getComponent()));
					return;
				}

				PanelClasse classe = PanelDiagramme.this.trouverPanelClasse(e.getComponent());
				if ( classe == null ) return;

				PanelDiagramme.this.selectionnerClasse( classe );

				// Position de la souris dans le repere du diagramme
				Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), PanelDiagramme.this);

				PanelDiagramme.this.decalageX = p.x - classe.getX();
				PanelDiagramme.this.decalageY = p.y - classe.getY();
			}

			public void mouseDragged(MouseEvent e)
			{
				if (modeRelier){return;}

				PanelClasse classe = PanelDiagramme.this.trouverPanelClasse(e.getComponent());
				if ( classe == null ) return;

				Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), PanelDiagramme.this);

				int x = p.x - PanelDiagramme.this.decalageX;
				int y = p.y - PanelDiagramme.this.decalageY;

				// On ne sort pas du diagramme par le haut ou la gauche
				if ( x < 0 ) x = 0;
				if ( y < 0 ) y = 0;

				PanelDiagramme.this.deplacerClasse  ( classe, x, y );
				PanelDiagramme.this.agrandirSiBesoin( classe       );
			}
		};

		// Clic dans le vide : on désélectionne la classe
		this.addMouseListener( new MouseAdapter()
		{
			public void mousePressed(MouseEvent e)
			{
				if ( PanelDiagramme.this.modeRelier ) return;

				PanelDiagramme.this.selectionnerClasse( null );
			}
		});

		// Ctrl + molette : zoom centré sur le curseur (sinon, défilement normal)
		this.addMouseWheelListener( e -> this.traiterMolette(e) );

		// Raccourcis clavier : Ctrl + / Ctrl - / Ctrl 0
		this.ajouterRaccourci( KeyEvent.VK_EQUALS,   InputEvent.CTRL_DOWN_MASK,                         "zoomAvant"  );
		this.ajouterRaccourci( KeyEvent.VK_EQUALS,   InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, "zoomAvant"  );
		this.ajouterRaccourci( KeyEvent.VK_PLUS,     InputEvent.CTRL_DOWN_MASK,                         "zoomAvant"  );
		this.ajouterRaccourci( KeyEvent.VK_ADD,      InputEvent.CTRL_DOWN_MASK,                         "zoomAvant"  );
		this.ajouterRaccourci( KeyEvent.VK_MINUS,    InputEvent.CTRL_DOWN_MASK,                         "zoomArriere" );
		this.ajouterRaccourci( KeyEvent.VK_SUBTRACT, InputEvent.CTRL_DOWN_MASK,                         "zoomArriere" );
		this.ajouterRaccourci( KeyEvent.VK_0,        InputEvent.CTRL_DOWN_MASK,                         "zoomReset"  );
		this.ajouterRaccourci( KeyEvent.VK_NUMPAD0,  InputEvent.CTRL_DOWN_MASK,                         "zoomReset"  );

		this.getActionMap().put( "zoomAvant",   new AbstractAction() { public void actionPerformed(ActionEvent e) { PanelDiagramme.this.zoomAvant();          } } );
		this.getActionMap().put( "zoomArriere", new AbstractAction() { public void actionPerformed(ActionEvent e) { PanelDiagramme.this.zoomArriere();        } } );
		this.getActionMap().put( "zoomReset",   new AbstractAction() { public void actionPerformed(ActionEvent e) { PanelDiagramme.this.reinitialiserZoom();  } } );
	}


	/*===================*/
	/*===== GETTERS =====*/
	/*===================*/
	public PanelClasse getClasseSelectionnee() { return this.classeSelectionnee; }
	public double      getZoom()               { return this.zoom;               }

	// Retourne l'indice de la classe dans le projet
	public int getIndiceClasse(PanelClasse classe)
	{
		if ( this.projet == null || classe == null ) return -1;

		return this.projet.getClasses().indexOf( classe.getClasse() );
	}


	/*===================*/
	/*===== SETTERS =====*/
	/*===================*/

	// Le programme appelé est prévenu à chaque changement de sélection
	public void setEcouteurSelection(Runnable ecouteur) { this.ecouteurSelection = ecouteur; }

	private void notifierSelection()
	{
		if ( this.ecouteurSelection != null ) this.ecouteurSelection.run();
	}


	/*=====================*/
	/*===== AFFICHAGE =====*/
	/*=====================*/

	// Afficher toutes les classes d'un projet (3 par ligne)
	public void afficherProjet(Projet projet)
	{
		// On vide le diagramme
		this.removeAll();
		this.classeSelectionnee = null;
		this.projet             = projet;
		this.notifierSelection();

		int marge      = this.echelle(20);
		int x          = marge;
		int y          = marge;
		int hauteurMax = 0;
		int nb         = 0;

		for ( Classe c : projet.getClasses() )
		{
			PanelClasse panel = this.creerPanelClasse(c);
			this.ajouterClasse( panel, x, y );

			x = x + panel.getLargeur() + this.echelle(120);
			if ( panel.getHeight() > hauteurMax )
				hauteurMax = panel.getHeight();

			nb++;
			if ( nb % 3 == 0 )
			{
				x          = marge;
				y          = y + hauteurMax + this.echelle(80);
				hauteurMax = 0;
			}
		}

		this.ajusterTaille();
		this.repaint();
	}

	// Transforme une Classe du metier en PanelClasse
	private PanelClasse creerPanelClasse(Classe c)
	{
		String titre = c.getNom();
=======

public class PanelDiagramme extends JPanel
{
    private PanelClasse classeSelectionnee;

    private int decalageX;
    private int decalageY;

    private MouseAdapter souris;
    private Projet projet;

    private boolean modeRelier = false;
    private String nomRelation;
    private TypeRelation typeRelation;
    private PanelClasse classeDepartRelation;
    private Controleur ctrlRelation;


    /*=========================*/
    /*===== CONSTRUCTEUR =======*/
    /*=========================*/

    public PanelDiagramme()
    {
        this.setLayout(null);
        this.setBackground(new Color(240, 242, 245));
        this.setPreferredSize(new Dimension(1200, 800));

        this.classeSelectionnee = null;

        this.souris = new MouseAdapter()
        {
            @Override
            public void mousePressed(MouseEvent e)
            {
                if (PanelDiagramme.this.modeRelier)
                {
                    PanelDiagramme.this.traiterClicRelation(
                        PanelDiagramme.this.trouverPanelClasse(e.getComponent())
                    );
                    return;
                }
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

                PanelClasse classe =
                    PanelDiagramme.this.trouverPanelClasse(e.getComponent());

<<<<<<< HEAD
		PanelClasse panel = new PanelClasse(titre);
		panel.setZoom  ( this.zoom );
		panel.setClasse( c );
=======
                // Clic sur une zone vide
                if (classe == null)
                {
                    PanelDiagramme.this.selectionnerClasse(null);
                    return;
                }
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

                PanelDiagramme.this.selectionnerClasse(classe);

                Point p = SwingUtilities.convertPoint(
                    e.getComponent(),
                    e.getPoint(),
                    PanelDiagramme.this
                );

                PanelDiagramme.this.decalageX = p.x - classe.getX();
                PanelDiagramme.this.decalageY = p.y - classe.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e)
            {
                if (PanelDiagramme.this.modeRelier)
                    return;

                PanelClasse classe =
                    PanelDiagramme.this.trouverPanelClasse(e.getComponent());

<<<<<<< HEAD
		for ( Constructeur constructeur : c.getConstructeurs() )
		{
			String parametres = "";

			for ( Variable v : constructeur.getParametres() )
			{
				if ( !parametres.isEmpty() ) parametres += ", ";
				parametres += v.getNom() + " : " + v.getType();
			}

			String symbole = constructeur.getVisibilite() != null ? constructeur.getVisibilite().getSymbole() : "";
			String texte   = symbole + " " + constructeur.getNom() + "(" + parametres + ")";

			panel.ajouterMethode( texte );
		}

		for ( Methode m : c.getMethodes() )
		{
			String symbole = m.getVisibilite() != null ? m.getVisibilite().getSymbole() : "";
			String texte   = symbole + " " + m.getNom() + "(" + m.getParametre() + ")";

			if ( m.getTypeRetour() != null && !m.getTypeRetour().equals("void") ) texte += " : " + m.getTypeRetour();
			if ( m.estStatic()                                                  ) texte += " {static}";
			if ( m.estAbstraite()                                               ) texte += " {abstract}";

			panel.ajouterMethode( texte );
		}

		return panel;
	}

	// Affiche UNE classe deja presente dans le projet (sans redessiner tout le diagramme)
	public PanelClasse ajouterClasseDuProjet(Classe classe, int x, int y)
	{
		PanelClasse panel = this.creerPanelClasse(classe);
		this.ajouterClasse( panel, x, y );

		return panel;
	}

	// Redessine une classe après modification de son contenu (nom, attributs, méthodes)
	// Elle garde sa position et reste sélectionnée
	public PanelClasse rafraichirClasse(PanelClasse ancien)
	{
		if ( ancien == null || ancien.getParent() != this ) return ancien;

		Classe classe = ancien.getClasse();
		int    x      = ancien.getX();
		int    y      = ancien.getY();

		// On retire l'ancien affichage (la sélection est rétablie juste après)
		if ( ancien == this.classeSelectionnee )
			this.classeSelectionnee = null;

		this.remove( ancien );

		PanelClasse nouveau = this.ajouterClasseDuProjet( classe, x, y );

		this.selectionnerClasse( nouveau );
		this.agrandirSiBesoin  ( nouveau );

		return nouveau;
	}


	/*===============================*/
	/*===== GESTION DES CLASSES =====*/
	/*===============================*/

	// Ajouter une classe
	public void ajouterClasse(PanelClasse classe, int x, int y)
	{
		Dimension taille = classe.getPreferredSize();
		Rectangle zone   = new Rectangle(x, y, taille.width, taille.height);

		// Rechercher un emplacement libre
		while ( !this.zoneLibre(zone, null) )
			zone.y += 20;

		classe.setBounds( zone.x, zone.y, zone.width, zone.height );
		classe.putClientProperty( "bordureInitiale", classe.getBorder() );
		this.memoriserPosition( classe );

		// Ajouter d'abord la classe au diagramme
		this.add( classe );

		// Installer ensuite les écouteurs
		this.ajouterEcouteurClic( classe );

		this.revalidate();
		this.repaint();
	}
=======
                if (classe == null)
                    return;
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

                Point p = SwingUtilities.convertPoint(
                    e.getComponent(),
                    e.getPoint(),
                    PanelDiagramme.this
                );

                int x = p.x - PanelDiagramme.this.decalageX;
                int y = p.y - PanelDiagramme.this.decalageY;

                if (x < 0) x = 0;
                if (y < 0) y = 0;

<<<<<<< HEAD
		this.notifierSelection();
		this.repaint();
	}

	// Déplacer une classe
	public void deplacerClasse(PanelClasse classe, int x, int y)
	{
		if ( classe.getParent() == this )
		{
			Rectangle zone = classe.getBounds();

			int pasX = Integer.compare(x, zone.x);
			int pasY = Integer.compare(y, zone.y);

			// Déplacement horizontal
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
			this.memoriserPosition( classe );

			this.revalidate();
			this.repaint();
		}
	}

	// Supprimer une classe
	public void supprimerClasse(PanelClasse classe)
	{
		if ( classe == this.classeSelectionnee )
		{
			this.classeSelectionnee = null;
			this.notifierSelection();
		}

		if ( classe.getParent() == this )
		{
			this.remove( classe );
			this.revalidate();
			this.repaint();
		}
	}


	/*====================*/
	/*===== LE ZOOM  =====*/
	/*====================*/

	public void zoomAvant()         { this.zoomer( this.zoom * ZOOM_PAS, this.centreVue() ); }
	public void zoomArriere()       { this.zoomer( this.zoom / ZOOM_PAS, this.centreVue() ); }
	public void reinitialiserZoom() { this.zoomer( 1.0,                  this.centreVue() ); }

	// Change le zoom en gardant fixe le point "ancre" (coordonnées du diagramme)
	public void zoomer(double nouveauZoom, Point ancre)
	{
		nouveauZoom = Math.max( ZOOM_MIN, Math.min(ZOOM_MAX, nouveauZoom) );

		if ( Math.abs(nouveauZoom - this.zoom) < 0.001 ) return;

		double rapport = nouveauZoom / this.zoom;

		JViewport vue = (JViewport) SwingUtilities.getAncestorOfClass( JViewport.class, this );
		Point     pos = vue != null ? vue.getViewPosition() : new Point(0, 0);

		this.zoom = nouveauZoom;

		// Chaque classe est redessinée à la nouvelle échelle, à partir de sa position d'origine
		for ( Component composant : this.getComponents() )
		{
			if ( composant instanceof PanelClasse )
			{
				PanelClasse panel = (PanelClasse) composant;

				double xLogique = (Double) panel.getClientProperty("xLogique");
				double yLogique = (Double) panel.getClientProperty("yLogique");

				panel.setZoom    ( this.zoom );
				panel.setLocation( (int) Math.round(xLogique * this.zoom),
				                   (int) Math.round(yLogique * this.zoom) );
			}
		}

		this.ajusterTaille();
		this.repaint();

		// Le point sous le curseur doit rester au même endroit à l'écran
		if ( vue != null && ancre != null )
		{
			final int nx = (int) Math.round( ancre.x * rapport - (ancre.x - pos.x) );
			final int ny = (int) Math.round( ancre.y * rapport - (ancre.y - pos.y) );

			SwingUtilities.invokeLater( () ->
			{
				int maxX = Math.max( 0, vue.getView().getWidth () - vue.getWidth () );
				int maxY = Math.max( 0, vue.getView().getHeight() - vue.getHeight() );

				vue.setViewPosition( new Point( Math.max(0, Math.min(nx, maxX)),
				                                Math.max(0, Math.min(ny, maxY)) ) );
			});
		}
	}

	private void traiterMolette(MouseWheelEvent e)
	{
		if ( e.isControlDown() )
		{
			double pas = Math.pow( 1.1, -e.getPreciseWheelRotation() );

			this.zoomer( this.zoom * pas, e.getPoint() );
			e.consume();
		}
		else
		{
			// Sans Ctrl : on laisse le JScrollPane faire défiler
			Container defilement = SwingUtilities.getAncestorOfClass( JScrollPane.class, this );

			if ( defilement != null )
				defilement.dispatchEvent( SwingUtilities.convertMouseEvent(this, e, defilement) );
		}
	}

	private void ajouterRaccourci(int touche, int modificateurs, String nomAction)
	{
		this.getInputMap( JComponent.WHEN_IN_FOCUSED_WINDOW ).put( KeyStroke.getKeyStroke(touche, modificateurs), nomAction );
	}

	// Centre de la zone visible (utilisé pour les boutons et le clavier)
	private Point centreVue()
	{
		JViewport vue = (JViewport) SwingUtilities.getAncestorOfClass( JViewport.class, this );

		if ( vue == null ) return new Point( this.getWidth() / 2, this.getHeight() / 2 );

		Point pos = vue.getViewPosition();

		return new Point( pos.x + vue.getWidth() / 2, pos.y + vue.getHeight() / 2 );
	}

	// Retient la position d'une classe à l'échelle 100 % pour éviter les erreurs d'arrondi
	private void memoriserPosition(PanelClasse classe)
	{
		classe.putClientProperty( "xLogique", classe.getX() / this.zoom );
		classe.putClientProperty( "yLogique", classe.getY() / this.zoom );
	}

	private int echelle(int valeur)
	{
		return (int) Math.round( valeur * this.zoom );
	}

	// Recalcule la taille du diagramme : zone de base mise à l'échelle, agrandie si besoin pour contenir les classes
	private void ajusterTaille()
	{
		int largeur = this.echelle( LARGEUR_BASE );
		int hauteur = this.echelle( HAUTEUR_BASE );

		for ( Component composant : this.getComponents() )
		{
			largeur = Math.max( largeur, composant.getX() + composant.getWidth()  + 50 );
			hauteur = Math.max( hauteur, composant.getY() + composant.getHeight() + 50 );
		}

		this.setPreferredSize( new Dimension(largeur, hauteur) );
		this.revalidate();
	}


	/*============================*/
	/*===== METHODES PRIVEES =====*/
	/*============================*/
	private void ajouterEcouteurClic(Component composant)
	{
		composant.addMouseListener      ( this.souris );
		composant.addMouseMotionListener( this.souris );

		if ( composant instanceof Container )
		{
			Container conteneur = (Container) composant;

			for ( Component enfant : conteneur.getComponents() )
				this.ajouterEcouteurClic( enfant );
		}
	}

	// Remonte les parents jusqu'au PanelClasse (null si on n'en trouve pas)
	private PanelClasse trouverPanelClasse(Component composant)
	{
		Component element = composant;

		while ( element != null && !(element instanceof PanelClasse) )
			element = element.getParent();

		return (PanelClasse) element;
	}

	// Agrandit la zone si une classe s'approche du bord droit ou du bas
	private void agrandirSiBesoin(PanelClasse classe)
	{
		int largeur = this.getPreferredSize().width;
		int hauteur = this.getPreferredSize().height;

		if ( classe.getX() + classe.getWidth() + 50 > largeur )
			largeur = classe.getX() + classe.getWidth() + 50;

		if ( classe.getY() + classe.getHeight() + 50 > hauteur )
			hauteur = classe.getY() + classe.getHeight() + 50;

		this.setPreferredSize( new Dimension(largeur, hauteur) );
		this.revalidate();
	}

	// Retrouve la case affichée d'une classe du métier (null si absente)
	private PanelClasse trouverPanel(Classe classe)
	{
		for ( Component composant : this.getComponents() )
		{
			if ( composant instanceof PanelClasse )
			{
				PanelClasse panel = (PanelClasse) composant;

				if ( panel.getClasse() == classe ) return panel;
			}
		}

		return null;
	}

	// Detection des collisions
	private boolean zoneLibre(Rectangle zone, PanelClasse classeIgnoree)
	{
		for ( Component composant : this.getComponents() )
		{
			if ( composant instanceof PanelClasse && composant != classeIgnoree )
			{
				if ( zone.intersects(composant.getBounds()) ) return false;
			}
		}

		return true;
	}

	private Point pointBordure(PanelClasse classe, PanelClasse autre)
	{
		double centreX = classe.getX() + classe.getWidth()  / 2.0;
		double centreY = classe.getY() + classe.getHeight() / 2.0;

		double dx = autre.getX() + autre.getWidth()  / 2.0 - centreX;
		double dy = autre.getY() + autre.getHeight() / 2.0 - centreY;

		if ( dx == 0 && dy == 0 )
			return new Point((int) centreX, (int) centreY);

		double facteur = 1.0 / Math.max(
			Math.abs(dx) / (classe.getWidth()  / 2.0),
			Math.abs(dy) / (classe.getHeight() / 2.0)
		);

		return new Point(
			(int) Math.round(centreX + dx * facteur),
			(int) Math.round(centreY + dy * facteur)
		);
	}


	/*================================*/
	/*===== DESSIN DES RELATIONS =====*/
	/*================================*/
	public void activerModeRelier(String nomRelation, TypeRelation type, Controleur ctrl)
	{
		this.modeRelier = true;
		this.nomRelation = nomRelation;
		this.typeRelation = type;
		this.classeDepartRelation = null;
		this.ctrlRelation = ctrl;
	}

	private void traiterClicRelation(PanelClasse classe)
	{
		if (classe == null)
			return;

		// Premier clic : choisir la classe de départ
		if (this.classeDepartRelation == null)
		{
			this.classeDepartRelation = classe;
			this.selectionnerClasse(classe);

			return;
		}

		// Deuxième clic : choisir la classe d'arrivée
		int indiceDepart  = this.getIndiceClasse(this.classeDepartRelation);
		int indiceArrivee = this.getIndiceClasse(classe);

		if (indiceDepart == -1 || indiceArrivee == -1)
		{
			JOptionPane.showMessageDialog(this, "Impossible de trouver les classes.");
			this.annulerModeRelier();
			return;
		}

		// Créer la relation dans le projet
		this.ctrlRelation.ajouterRelation();

		int indiceRelation = this.ctrlRelation.getNbRelations() - 1;

		this.ctrlRelation.setNomRelation(indiceRelation, this.nomRelation);
		this.ctrlRelation.setTypeRelation(indiceRelation, this.typeRelation);
		this.ctrlRelation.setClasseDepartRelation(indiceRelation, indiceDepart);
		this.ctrlRelation.setClasseArriveeRelation(indiceRelation, indiceArrivee);

		// Terminer le mode de liaison
		this.selectionnerClasse(classe);
		this.annulerModeRelier();

		this.repaint();
	}

	private void annulerModeRelier()
	{
		this.modeRelier = false;
		this.typeRelation = null;
		this.classeDepartRelation = null;
		this.ctrlRelation = null;
	}

	protected void paintComponent(Graphics g)
	{
		super.paintComponent( g );

		if ( this.projet == null ) return;

		Graphics2D g2 = (Graphics2D) g.create();
		g2.setColor( Color.DARK_GRAY );

		for ( Relation r : this.projet.getRelations() )
		{
			PanelClasse depart  = this.trouverPanel(r.getClasseDepart());
			PanelClasse arrivee = this.trouverPanel(r.getClasseArrivee());
			TypeRelation type   = r.getType();

			if ( depart == null || arrivee == null || type == null ) continue;

			Point[] points;

			// Relation d'une classe avec elle-meme
			if ( depart == arrivee )
			{
				int x  = depart.getX() + depart.getWidth();
				int y1 = depart.getY() + depart.getHeight() / 3;
				int y2 = depart.getY() + depart.getHeight() * 2 / 3;

				points = new Point[]{ new Point(x,      y1),
				                      new Point(x + 30, y1),
				                      new Point(x + 30, y2),
				                      new Point(x,      y2) };
			}
			else
			{
				points = new Point[]{ this.pointBordure(depart, arrivee),
				                      this.pointBordure(arrivee, depart) };
			}

			// Dessiner les segments de la relation
			for ( int i = 0; i < points.length - 1; i++ )
				this.dessinerSegment( g2, type, points[i], points[i + 1], i == points.length - 2 );

			// Afficher le nom de la relation
			String nom = r.getNom();

			if ( nom != null && !nom.isEmpty() )
			{
				int x = (points[0].x + points[1].x) / 2;
				int y = (points[0].y + points[1].y) / 2;

				if ( depart == arrivee )
				{
					x = points[1].x + 5;
					y = (points[1].y + points[2].y) / 2;
				}
				else
				{
					x -= g2.getFontMetrics().stringWidth(nom) / 2;
					y -= 5;
				}

				g2.drawString( nom, x, y );
			}
		}

		g2.dispose();
	}

	private void dessinerSegment(Graphics2D g, TypeRelation type, Point depart, Point arrivee, boolean symbole)
	{
		double dx = arrivee.x - depart.x;
		double dy = arrivee.y - depart.y;

		int longueur = (int) Math.round(Math.hypot(dx, dy));
		if ( longueur == 0 ) return;

		Graphics2D g2 = (Graphics2D) g.create();

		// Orienter le repere dans la direction de la relation
		g2.translate( depart.x, depart.y );
		g2.rotate   ( Math.atan2(dy, dx) );

		int taille = Math.min(16, longueur);
		int demi   = Math.min(7, taille / 2);

		// L'heritage et l'implementation possedent un triangle
		boolean triangle = symbole && (type == TypeRelation.HERITAGE || type == TypeRelation.IMPLEMENTATION);
		int fin = triangle ? longueur - taille : longueur;

		// Dessiner en pointilles pour une implementation
		if ( type == TypeRelation.IMPLEMENTATION )
			g2.setStroke( new BasicStroke(1, BasicStroke.CAP_BUTT,
			                             BasicStroke.JOIN_MITER, 10, new float[]{6, 4}, 0) );

		g2.drawLine( 0, 0, fin, 0 );

		// Dessiner le triangle avec un trait continu
		if ( triangle )
		{
			g2.setStroke( new BasicStroke(1) );

			g2.drawPolygon( new int[]{longueur, longueur - taille, longueur - taille},
			                new int[]{0, -demi, demi}, 3 );
		}

		g2.dispose();
	}
=======
                PanelDiagramme.this.deplacerClasse(classe, x, y);
                PanelDiagramme.this.agrandirSiBesoin(classe);
            }
        };
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

        // Permet de détecter les clics sur le fond du diagramme
        this.addMouseListener(this.souris);
        this.addMouseMotionListener(this.souris);
    }


    /*===================*/
    /*===== GETTERS =====*/
    /*===================*/

    public PanelClasse getClasseSelectionnee()
    {
        return this.classeSelectionnee;
    }

    public int getIndiceClasse(PanelClasse classe)
    {
        if (this.projet == null || classe == null)
            return -1;

        return this.projet.getClasses().indexOf(classe.getClasse());
    }


    /*=====================*/
    /*===== AFFICHAGE =====*/
    /*=====================*/

    public void afficherProjet(Projet projet)
    {
        this.removeAll();

        this.classeSelectionnee = null;
        this.projet = projet;

        this.actualiserVisibiliteProprietes();

        int x = 20;
        int y = 20;
        int hauteurMax = 0;
        int nb = 0;

        for (Classe c : projet.getClasses())
        {
            PanelClasse panel = this.creerPanelClasse(c);
            this.ajouterClasse(panel, x, y);

            x = x + panel.getLargeur() + 120;

            if (panel.getHeight() > hauteurMax)
                hauteurMax = panel.getHeight();

            nb++;

            if (nb % 3 == 0)
            {
                x = 20;
                y = y + hauteurMax + 80;
                hauteurMax = 0;
            }
        }

        this.revalidate();
        this.repaint();
    }


    private PanelClasse creerPanelClasse(Classe c)
    {
        String titre = c.getNom();

        if (c.getDeclaration() == Declaration.INTERFACE)
            titre = "<<interface>> " + titre;

        if (c.getDeclaration() == Declaration.ENUM)
            titre = "<<enumeration>> " + titre;

        if (c.estAbstraite())
            titre = titre + " {abstract}";

        PanelClasse panel = new PanelClasse(titre);
        panel.setClasse(c);

        for (ConstanteEnum ce : c.getConstantesEnum())
            panel.ajouterAttribut(ce.getNom());

        for (Attribut a : c.getAttributs())
        {
            String symbole = a.getVisibilite() != null
                ? a.getVisibilite().getSymbole() : "";

            String texte = symbole + " " + a.getNom() + " : " + a.getType();

            if (a.estStatic()) texte += " {static}";
            if (a.estFinal()) texte += " {frozen}";

            panel.ajouterAttribut(texte);
        }

        for (Constructeur constructeur : c.getConstructeurs())
        {
            String parametres = "";

            for (Variable v : constructeur.getParametres())
            {
                if (!parametres.isEmpty())
                    parametres += ", ";

                parametres += v.getNom() + " : " + v.getType();
            }

            String symbole = constructeur.getVisibilite() != null
                ? constructeur.getVisibilite().getSymbole() : "";

            String texte = symbole + " " + constructeur.getNom()
                + "(" + parametres + ")";

            panel.ajouterMethode(texte);
        }

        for (Methode m : c.getMethodes())
        {
            String symbole = m.getVisibilite() != null
                ? m.getVisibilite().getSymbole() : "";

            String texte = symbole + " " + m.getNom()
                + "(" + m.getParametre() + ")";

            if (m.getTypeRetour() != null && !m.getTypeRetour().equals("void"))
                texte += " : " + m.getTypeRetour();

            if (m.estStatic()) texte += " {static}";
            if (m.estAbstraite()) texte += " {abstract}";

            panel.ajouterMethode(texte);
        }

        return panel;
    }


    public PanelClasse ajouterClasseDuProjet(Classe classe, int x, int y)
    {
        PanelClasse panel = this.creerPanelClasse(classe);
        this.ajouterClasse(panel, x, y);

        return panel;
    }


    /*===============================*/
    /*===== GESTION DES CLASSES =====*/
    /*===============================*/

    public void ajouterClasse(PanelClasse classe, int x, int y)
    {
        Dimension taille = classe.getPreferredSize();

        Rectangle zone = new Rectangle(
            x, y, taille.width, taille.height
        );

        while (!this.zoneLibre(zone, null))
            zone.y += 20;

        classe.setBounds(zone.x, zone.y, zone.width, zone.height);
        classe.putClientProperty("bordureInitiale", classe.getBorder());

        this.add(classe);
        this.ajouterEcouteurClic(classe);

        this.revalidate();
        this.repaint();
    }


    public void selectionnerClasse(PanelClasse classe)
    {
        if (this.classeSelectionnee != null)
        {
            Border ancienneBordure =
                (Border) this.classeSelectionnee.getClientProperty("bordureInitiale");

            this.classeSelectionnee.setBorder(ancienneBordure);
        }

        this.classeSelectionnee = classe;

        if (classe != null)
            classe.setBorder(new LineBorder(Color.BLUE, 3));

        this.actualiserVisibiliteProprietes();

        this.repaint();
    }


    public void deplacerClasse(PanelClasse classe, int x, int y)
    {
        if (classe.getParent() == this)
        {
            Rectangle zone = classe.getBounds();

            int pasX = Integer.compare(x, zone.x);
            int pasY = Integer.compare(y, zone.y);

            while (zone.x != x)
            {
                zone.x += pasX;

                if (!this.zoneLibre(zone, classe))
                {
                    zone.x -= pasX;
                    break;
                }
            }

            while (zone.y != y)
            {
                zone.y += pasY;

                if (!this.zoneLibre(zone, classe))
                {
                    zone.y -= pasY;
                    break;
                }
            }

            classe.setLocation(zone.x, zone.y);

            this.revalidate();
            this.repaint();
        }
    }


    public void supprimerClasse(PanelClasse classe)
    {
        if (classe == this.classeSelectionnee)
            this.selectionnerClasse(null);

        if (classe.getParent() == this)
        {
            this.remove(classe);
            this.revalidate();
            this.repaint();
        }
    }


    public void actualiserClasse(PanelClasse ancienne)
    {
        if (ancienne == null || ancienne.getParent() != this)
            return;

        Classe classe = ancienne.getClasse();
        Rectangle position = ancienne.getBounds();

        boolean etaitSelectionnee =
            (ancienne == this.classeSelectionnee);

        this.remove(ancienne);

        PanelClasse nouveau = this.creerPanelClasse(classe);

        nouveau.setBounds(position);
        nouveau.putClientProperty("bordureInitiale", nouveau.getBorder());

        this.add(nouveau);
        this.ajouterEcouteurClic(nouveau);

        if (etaitSelectionnee)
        {
            this.classeSelectionnee = null;
            this.selectionnerClasse(nouveau);
        }

        this.revalidate();
        this.repaint();
    }


    /*==========================================*/
    /*===== AFFICHAGE DU PANNEAU PROPRIETES =====*/
    /*==========================================*/

    private void actualiserVisibiliteProprietes()
    {
        Container fenetre = SwingUtilities.getWindowAncestor(this);

        if (fenetre == null)
            return;

        PanelPropriete panel = this.trouverPanelPropriete(fenetre);

        if (panel != null)
        {
            panel.setVisible(this.classeSelectionnee != null);

            panel.getParent().revalidate();
            panel.getParent().repaint();
        }
    }


    private PanelPropriete trouverPanelPropriete(Container conteneur)
    {
        for (Component composant : conteneur.getComponents())
        {
            if (composant instanceof PanelPropriete)
                return (PanelPropriete) composant;

            if (composant instanceof Container)
            {
                PanelPropriete resultat =
                    this.trouverPanelPropriete((Container) composant);

                if (resultat != null)
                    return resultat;
            }
        }

        return null;
    }


    /*============================*/
    /*===== METHODES PRIVEES =====*/
    /*============================*/

    private void ajouterEcouteurClic(Component composant)
    {
        composant.addMouseListener(this.souris);
        composant.addMouseMotionListener(this.souris);

        if (composant instanceof Container)
        {
            Container conteneur = (Container) composant;

            for (Component enfant : conteneur.getComponents())
                this.ajouterEcouteurClic(enfant);
        }
    }


    private PanelClasse trouverPanelClasse(Component composant)
    {
        Component element = composant;

        while (element != null && !(element instanceof PanelClasse))
            element = element.getParent();

        return (PanelClasse) element;
    }


    private void agrandirSiBesoin(PanelClasse classe)
    {
        int largeur = this.getPreferredSize().width;
        int hauteur = this.getPreferredSize().height;

        if (classe.getX() + classe.getWidth() + 50 > largeur)
            largeur = classe.getX() + classe.getWidth() + 50;

        if (classe.getY() + classe.getHeight() + 50 > hauteur)
            hauteur = classe.getY() + classe.getHeight() + 50;

        this.setPreferredSize(new Dimension(largeur, hauteur));
        this.revalidate();
    }


    private PanelClasse trouverPanel(Classe classe)
    {
        for (Component composant : this.getComponents())
        {
            if (composant instanceof PanelClasse)
            {
                PanelClasse panel = (PanelClasse) composant;

                if (panel.getClasse() == classe)
                    return panel;
            }
        }

        return null;
    }


    private boolean zoneLibre(Rectangle zone, PanelClasse classeIgnoree)
    {
        for (Component composant : this.getComponents())
        {
            if (composant instanceof PanelClasse && composant != classeIgnoree)
            {
                if (zone.intersects(composant.getBounds()))
                    return false;
            }
        }

        return true;
    }


    private Point pointBordure(PanelClasse classe, PanelClasse autre)
    {
        double centreX = classe.getX() + classe.getWidth() / 2.0;
        double centreY = classe.getY() + classe.getHeight() / 2.0;

        double dx = autre.getX() + autre.getWidth() / 2.0 - centreX;
        double dy = autre.getY() + autre.getHeight() / 2.0 - centreY;

        if (dx == 0 && dy == 0)
            return new Point((int) centreX, (int) centreY);

        double facteur = 1.0 / Math.max(
            Math.abs(dx) / (classe.getWidth() / 2.0),
            Math.abs(dy) / (classe.getHeight() / 2.0)
        );

        return new Point(
            (int) Math.round(centreX + dx * facteur),
            (int) Math.round(centreY + dy * facteur)
        );
    }


    /*================================*/
    /*===== DESSIN DES RELATIONS =====*/
    /*================================*/

    public void activerModeRelier(String nomRelation, TypeRelation type, Controleur ctrl)
    {
        this.modeRelier = true;
        this.nomRelation = nomRelation;
        this.typeRelation = type;
        this.classeDepartRelation = null;
        this.ctrlRelation = ctrl;
    }


    private void traiterClicRelation(PanelClasse classe)
    {
        if (classe == null)
            return;

        if (this.classeDepartRelation == null)
        {
            this.classeDepartRelation = classe;
            this.selectionnerClasse(classe);
            return;
        }

        int indiceDepart = this.getIndiceClasse(this.classeDepartRelation);
        int indiceArrivee = this.getIndiceClasse(classe);

        if (indiceDepart == -1 || indiceArrivee == -1)
        {
            this.annulerModeRelier();
            return;
        }

        this.ctrlRelation.ajouterRelation();

        int indiceRelation = this.ctrlRelation.getNbRelations() - 1;

        this.ctrlRelation.setNomRelation(indiceRelation, this.nomRelation);
        this.ctrlRelation.setTypeRelation(indiceRelation, this.typeRelation);
        this.ctrlRelation.setClasseDepartRelation(indiceRelation, indiceDepart);
        this.ctrlRelation.setClasseArriveeRelation(indiceRelation, indiceArrivee);

        this.selectionnerClasse(classe);
        this.annulerModeRelier();

        this.repaint();
    }


    private void annulerModeRelier()
    {
        this.modeRelier = false;
        this.nomRelation = null;
        this.typeRelation = null;
        this.classeDepartRelation = null;
        this.ctrlRelation = null;
    }


    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        if (this.projet == null)
            return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(Color.DARK_GRAY);

        for (Relation r : this.projet.getRelations())
        {
            PanelClasse depart = this.trouverPanel(r.getClasseDepart());
            PanelClasse arrivee = this.trouverPanel(r.getClasseArrivee());
            TypeRelation type = r.getType();

            if (depart == null || arrivee == null || type == null)
                continue;

            Point[] points;

            if (depart == arrivee)
            {
                int x = depart.getX() + depart.getWidth();
                int y1 = depart.getY() + depart.getHeight() / 3;
                int y2 = depart.getY() + depart.getHeight() * 2 / 3;

                points = new Point[] {
                    new Point(x, y1),
                    new Point(x + 30, y1),
                    new Point(x + 30, y2),
                    new Point(x, y2)
                };
            }
            else
            {
                points = new Point[] {
                    this.pointBordure(depart, arrivee),
                    this.pointBordure(arrivee, depart)
                };
            }

            for (int i = 0; i < points.length - 1; i++)
            {
                this.dessinerSegment(
                    g2, type, points[i], points[i + 1],
                    i == points.length - 2
                );
            }

            String nom = r.getNom();

            if (nom != null && !nom.isEmpty())
            {
                int x = (points[0].x + points[1].x) / 2;
                int y = (points[0].y + points[1].y) / 2;

                if (depart == arrivee)
                {
                    x = points[1].x + 5;
                    y = (points[1].y + points[2].y) / 2;
                }
                else
                {
                    x -= g2.getFontMetrics().stringWidth(nom) / 2;
                    y -= 5;
                }

                g2.drawString(nom, x, y);
            }
        }

        g2.dispose();
    }


    private void dessinerSegment(
        Graphics2D g,
        TypeRelation type,
        Point depart,
        Point arrivee,
        boolean symbole
    )
    {
        double dx = arrivee.x - depart.x;
        double dy = arrivee.y - depart.y;

        int longueur = (int) Math.round(Math.hypot(dx, dy));

        if (longueur == 0)
            return;

        Graphics2D g2 = (Graphics2D) g.create();

        g2.translate(depart.x, depart.y);
        g2.rotate(Math.atan2(dy, dx));

        int taille = Math.min(16, longueur);
        int demi = Math.min(7, taille / 2);

        boolean triangle = symbole &&
            (type == TypeRelation.HERITAGE ||
             type == TypeRelation.IMPLEMENTATION);

        int fin = triangle ? longueur - taille : longueur;

        if (type == TypeRelation.IMPLEMENTATION)
        {
            g2.setStroke(new BasicStroke(
                1,
                BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER,
                10,
                new float[] {6, 4},
                0
            ));
        }

        g2.drawLine(0, 0, fin, 0);

        if (triangle)
        {
            g2.setStroke(new BasicStroke(1));

            g2.drawPolygon(
                new int[] {longueur, longueur - taille, longueur - taille},
                new int[] {0, -demi, demi},
                3
            );
        }

        g2.dispose();
    }
}
