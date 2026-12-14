package application.ihm;

import application.Controleur;
import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;

import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
		this.setPreferredSize( new Dimension(1200, 800) );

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
	}


	/*===================*/
	/*===== GETTERS =====*/
	/*===================*/
	public PanelClasse getClasseSelectionnee() { return this.classeSelectionnee; }

	// Retourne l'indice de la classe dans le projet
	public int getIndiceClasse(PanelClasse classe)
	{
		if ( this.projet == null || classe == null ) return -1;

		return this.projet.getClasses().indexOf( classe.getClasse() );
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

		int x          = 20;
		int y          = 20;
		int hauteurMax = 0;
		int nb         = 0;

		for ( Classe c : projet.getClasses() )
		{
			PanelClasse panel = this.creerPanelClasse(c);
			this.ajouterClasse( panel, x, y );

			x = x + panel.getLargeur() + 120;
			if ( panel.getHeight() > hauteurMax )
				hauteurMax = panel.getHeight();

			nb++;
			if ( nb % 3 == 0 )
			{
				x          = 20;
				y          = y + hauteurMax + 80;
				hauteurMax = 0;
			}
		}

		this.revalidate();
		this.repaint();
	}

	// Transforme une Classe du metier en PanelClasse
	private PanelClasse creerPanelClasse(Classe c)
	{
		String titre = c.getNom();

		if ( c.getDeclaration() == Declaration.INTERFACE ) titre = "<<interface>> "   + titre;
		if ( c.getDeclaration() == Declaration.ENUM      ) titre = "<<enumeration>> " + titre;
		if ( c.estAbstraite()                            ) titre = titre + " {abstract}";

		PanelClasse panel = new PanelClasse(titre);
		panel.setClasse( c );

		for ( ConstanteEnum ce : c.getConstantesEnum() )
			panel.ajouterAttribut( ce.getNom() );

		for ( Attribut a : c.getAttributs() )
		{
			String symbole = a.getVisibilite() != null ? a.getVisibilite().getSymbole() : "";
			String texte   = symbole + " " + a.getNom() + " : " + a.getType();

			if ( a.estStatic() ) texte += " {static}";
			if ( a.estFinal()  ) texte += " {frozen}";

			panel.ajouterAttribut( texte );
		}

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

		// Ajouter d'abord la classe au diagramme
		this.add( classe );

		// Installer ensuite les écouteurs
		this.ajouterEcouteurClic( classe );

		this.revalidate();
		this.repaint();
	}

	// Sélectionner une classe
	public void selectionnerClasse(PanelClasse classe)
	{
		if ( this.classeSelectionnee != null )
		{
			Border ancienneBordure = (Border) this.classeSelectionnee.getClientProperty("bordureInitiale");
			this.classeSelectionnee.setBorder( ancienneBordure );
		}

		this.classeSelectionnee = classe;

		if ( classe != null )
			classe.setBorder( new LineBorder(Color.BLUE, 3) );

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

			this.revalidate();
			this.repaint();
		}
	}

	// Supprimer une classe
	public void supprimerClasse(PanelClasse classe)
	{
		if ( classe == this.classeSelectionnee )
			this.classeSelectionnee = null;

		if ( classe.getParent() == this )
		{
			this.remove( classe );
			this.revalidate();
			this.repaint();
		}
	}


	public void actualiserClasse(PanelClasse ancienne)
	{
		if (ancienne == null || ancienne.getParent() != this)
			return;

		// Récupérer les informations de l'ancien panneau
		Classe classe = ancienne.getClasse();
		Rectangle position = ancienne.getBounds();

		boolean etaitSelectionnee = (ancienne == this.classeSelectionnee);

		// Supprimer l'ancien panneau
		this.remove(ancienne);

		// Créer un nouveau panneau avec les informations actualisées
		PanelClasse nouveau = this.creerPanelClasse(classe);

		nouveau.setBounds(position);
		nouveau.putClientProperty("bordureInitiale", nouveau.getBorder());

		this.add(nouveau);

		// Installer les écouteurs pour conserver le déplacement et la sélection
		this.ajouterEcouteurClic(nouveau);

		// Conserver la sélection si nécessaire
		if (etaitSelectionnee)
		{
			this.classeSelectionnee = null;
			this.selectionnerClasse(nouveau);
		}

		this.revalidate();
		this.repaint();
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

}
