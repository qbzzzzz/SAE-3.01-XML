package xml2uml.dessin;

import xml2uml.metier.Attribut;
import xml2uml.metier.Classe;
import xml2uml.metier.Diagramme;
import xml2uml.metier.Lien;
import xml2uml.metier.Methode;
import xml2uml.metier.TypeLien;

import java.awt.Color;

/** L2 : dessine le diagramme de classes sur un IDessin (ecran ou PDF).
  * @author Equipe SAE 3.01
  */
public class Traceur
{
	public static final Color COULEUR_TRAIT     = Color.BLACK;
	public static final Color COULEUR_SELECTION = new Color (  30, 110, 220 );
	public static final Color COULEUR_FOND      = new Color ( 255, 250, 225 );
	public static final Color COULEUR_MEMBRE    = new Color ( 190, 215, 255 );

	private IDessin dessin;

	public Traceur ( IDessin dessin )
	{
		this.dessin = dessin;
	}

	/** Dessine tout le diagramme. Les numeros de selection valent -1 si rien n'est selectionne. */
	public void tracer ( Diagramme diagramme, int numClasseSel, int numLienSel, int numAttSel, int numMetSel )
	{
		// 1. les traits des liens (les classes seront dessinees par dessus)
		for ( int cpt = 0; cpt < diagramme.getNbLien(); cpt++ )
			this.tracerTrait ( diagramme.getLien ( cpt ), cpt == numLienSel );

		// 2. les classes
		for ( int cpt = 0; cpt < diagramme.getNbClasse(); cpt++ )
		{
			if ( cpt == numClasseSel )
				this.tracerClasse ( diagramme.getClasse ( cpt ), true, numAttSel, numMetSel );
			else
				this.tracerClasse ( diagramme.getClasse ( cpt ), false, -1, -1 );
		}

		// 3. les fleches, multiplicites et roles, par dessus le reste
		for ( int cpt = 0; cpt < diagramme.getNbLien(); cpt++ )
			this.tracerBouts ( diagramme.getLien ( cpt ), cpt == numLienSel );
	}

	/*-------------------------------*/
	/* Une classe                    */
	/*-------------------------------*/
	private void tracerClasse ( Classe classe, boolean selectionnee, int numAttSel, int numMetSel )
	{
		int x, y, largeur, hauteur, yLigne;

		x       = classe.getX();
		y       = classe.getY();
		largeur = classe.getLargeur();
		hauteur = classe.getHauteur();

		// le fond
		this.dessin.setCouleur ( Traceur.COULEUR_FOND );
		this.rectangle ( x, y, largeur, hauteur, true );
		this.dessin.setCouleur ( Traceur.COULEUR_TRAIT );

		/* - - - - - - - - - - - - - - - - - - - - - - - - - - - - */
		/* compartiment 1 : stereotypes, nom en gras, {proprietes}  */
		/* - - - - - - - - - - - - - - - - - - - - - - - - - - - - */
		yLigne = y + Classe.MARGE_V;

		for ( String ligne : classe.getLignesTitre() )
		{
			this.texteCentre ( ligne, x, largeur, yLigne, ligne.equals ( classe.getNom() ) );
			yLigne += Classe.HAUT_LIGNE;
		}

		/* - - - - - - - - - - - - - - - - - */
		/* compartiment 2 : les attributs    */
		/* - - - - - - - - - - - - - - - - - */
		yLigne = y + classe.getHauteurTitre();

		if ( classe.getVoirAttributs() )
		{
			this.dessin.ligne ( x, yLigne, x + largeur, yLigne );
			yLigne += Classe.MARGE_V;

			for ( int cpt = 0; cpt < classe.getNbAttribut(); cpt++ )
			{
				Attribut att = classe.getAttribut ( cpt );

				if ( att.estVisible() )
				{
					this.tracerMembre ( att.getTexteUml(), x, yLigne, largeur, att.estStatique(), cpt == numAttSel );
					yLigne += Classe.HAUT_LIGNE;
				}
			}

			// des attributs masques : le symbole de vue incomplete
			if ( classe.aDesAttributsMasques() )
				this.dessin.texte ( "...", x + Classe.MARGE, yLigne + Classe.HAUT_LIGNE - 4, false );

			yLigne = y + classe.getHauteurTitre() + classe.getHauteurAttributs();
		}

		/* - - - - - - - - - - - - - - - - - */
		/* compartiment 3 : les methodes     */
		/* - - - - - - - - - - - - - - - - - */
		if ( classe.getVoirMethodes() )
		{
			this.dessin.ligne ( x, yLigne, x + largeur, yLigne );
			yLigne += Classe.MARGE_V;

			for ( int cpt = 0; cpt < classe.getNbMethode(); cpt++ )
			{
				Methode met = classe.getMethode ( cpt );

				if ( met.estVisible() )
				{
					this.tracerMembre ( met.getTexteUml(), x, yLigne, largeur, met.estStatique(), cpt == numMetSel );
					yLigne += Classe.HAUT_LIGNE;
				}
			}

			if ( classe.aDesMethodesMasquees() )
				this.dessin.texte ( "...", x + Classe.MARGE, yLigne + Classe.HAUT_LIGNE - 4, false );
		}

		// le cadre (en bleu et double si la classe est selectionnee)
		if ( selectionnee )
		{
			this.dessin.setCouleur ( Traceur.COULEUR_SELECTION );
			this.rectangle ( x - 1, y - 1, largeur + 2, hauteur + 2, false );
		}

		this.rectangle ( x, y, largeur, hauteur, false );
		this.dessin.setCouleur ( Traceur.COULEUR_TRAIT );
	}

	/** Une ligne d'attribut ou de methode (yHaut : le haut de la ligne) */
	private void tracerMembre ( String texte, int x, int yHaut, int largeur, boolean statique, boolean selectionne )
	{
		int xTexte = x + Classe.MARGE;
		int yBase  = yHaut + Classe.HAUT_LIGNE - 4;

		// le membre selectionne est surligne
		if ( selectionne )
		{
			this.dessin.setCouleur ( Traceur.COULEUR_MEMBRE );
			this.rectangle ( x + 1, yHaut, largeur - 2, Classe.HAUT_LIGNE, true );
			this.dessin.setCouleur ( Traceur.COULEUR_TRAIT );
		}

		this.dessin.texte ( texte, xTexte, yBase, false );

		// un membre statique est souligne
		if ( statique )
			this.dessin.ligne ( xTexte, yBase + 2, xTexte + texte.length() * Classe.LARG_CAR, yBase + 2 );
	}

	private void texteCentre ( String texte, int x, int largeur, int yHaut, boolean gras )
	{
		int xTexte = x + ( largeur - texte.length() * Classe.LARG_CAR ) / 2;

		this.dessin.texte ( texte, xTexte, yHaut + Classe.HAUT_LIGNE - 4, gras );
	}

	/** Rectangle dessine avec un polygone a 4 sommets */
	private void rectangle ( int x, int y, int largeur, int hauteur, boolean plein )
	{
		int[] tabX = { x, x + largeur, x + largeur, x           };
		int[] tabY = { y, y,           y + hauteur, y + hauteur };

		this.dessin.polygone ( tabX, tabY, plein );
	}

	/*-------------------------------*/
	/* Un lien                       */
	/*-------------------------------*/
	private void choisirCouleur ( boolean selectionne )
	{
		if ( selectionne ) this.dessin.setCouleur ( Traceur.COULEUR_SELECTION );
		else               this.dessin.setCouleur ( Traceur.COULEUR_TRAIT     );
	}

	/** Le trait de la relation : pointille pour une implementation ou une dependance */
	private void tracerTrait ( Lien lien, boolean selectionne )
	{
		int[] seg = lien.getSegment();

		this.choisirCouleur ( selectionne );

		this.trait ( seg[0], seg[1], seg[2], seg[3],
		             lien.getType() == TypeLien.IMPLEMENTATION || lien.getType() == TypeLien.DEPENDANCE );

		this.dessin.setCouleur ( Traceur.COULEUR_TRAIT );
	}

	/** Les fleches, losanges, multiplicites et le nom de la relation */
	private void tracerBouts ( Lien lien, boolean selectionne )
	{
		int[] seg = lien.getSegment();   // { xDepart, yDepart, xArrivee, yArrivee }
		int   xMil, yMil;

		this.choisirCouleur ( selectionne );

		// heritage et implementation : triangle vide du cote de la classe d'arrivee
		if ( lien.getType() == TypeLien.HERITAGE || lien.getType() == TypeLien.IMPLEMENTATION )
			this.triangle ( seg[2], seg[3], seg[0], seg[1] );

		// dependance : fleche ouverte du cote de la classe d'arrivee
		if ( lien.getType() == TypeLien.DEPENDANCE )
			this.fleche ( seg[2], seg[3], seg[0], seg[1] );

		// agregation (losange vide) et composition (losange plein) : du cote de la classe de depart
		if ( lien.getType() == TypeLien.AGREGATION  ) this.losange ( seg[0], seg[1], seg[2], seg[3], false );
		if ( lien.getType() == TypeLien.COMPOSITION ) this.losange ( seg[0], seg[1], seg[2], seg[3], true  );

		// les multiplicites, a chaque bout
		this.texteBout ( lien.getMultSource(), seg[0], seg[1], seg[2], seg[3] );
		this.texteBout ( lien.getMultCible (), seg[2], seg[3], seg[0], seg[1] );

		// le nom de la relation, au milieu du trait
		if ( ! lien.getNom().equals ( "" ) )
		{
			xMil = ( seg[0] + seg[2] ) / 2;
			yMil = ( seg[1] + seg[3] ) / 2;
			this.dessin.texte ( lien.getNom(), xMil - lien.getNom().length() * Classe.LARG_CAR / 2, yMil - 6, false );
		}

		this.dessin.setCouleur ( Traceur.COULEUR_TRAIT );
	}

	/** Trait plein, ou pointille (tirets de 6 pixels tous les 10 pixels) */
	private void trait ( int x1, int y1, int x2, int y2, boolean pointille )
	{
		double longueur, ux, uy, debut, fin;

		if ( ! pointille )
		{
			this.dessin.ligne ( x1, y1, x2, y2 );
			return;
		}

		longueur = Math.sqrt ( ( x2 - x1 ) * ( x2 - x1 ) + ( y2 - y1 ) * ( y2 - y1 ) );
		if ( longueur == 0 ) return;

		ux = ( x2 - x1 ) / longueur;
		uy = ( y2 - y1 ) / longueur;

		for ( debut = 0; debut < longueur; debut += 10 )
		{
			fin = debut + 6;
			if ( fin > longueur ) fin = longueur;

			this.dessin.ligne ( (int) Math.round ( x1 + ux * debut ), (int) Math.round ( y1 + uy * debut ),
			                    (int) Math.round ( x1 + ux * fin   ), (int) Math.round ( y1 + uy * fin   ) );
		}
	}

	/** { ux, uy, vx, vy } : u va du bout vers l'autre point, v est perpendiculaire a u */
	private double[] vecteurs ( int xBout, int yBout, int xAutre, int yAutre )
	{
		double longueur, ux, uy;

		longueur = Math.sqrt ( ( xAutre - xBout ) * ( xAutre - xBout ) + ( yAutre - yBout ) * ( yAutre - yBout ) );

		if ( longueur == 0 ) return new double[] { 1, 0, 0, 1 };

		ux = ( xAutre - xBout ) / longueur;
		uy = ( yAutre - yBout ) / longueur;

		return new double[] { ux, uy, -uy, ux };
	}

	/** Triangle vide, la pointe sur (xBout, yBout) */
	private void triangle ( int xBout, int yBout, int xAutre, int yAutre )
	{
		double[] vec   = this.vecteurs ( xBout, yBout, xAutre, yAutre );
		double   xBase = xBout + vec[0] * 14;
		double   yBase = yBout + vec[1] * 14;

		int[] tabX = { xBout, (int) Math.round ( xBase + vec[2] * 8 ), (int) Math.round ( xBase - vec[2] * 8 ) };
		int[] tabY = { yBout, (int) Math.round ( yBase + vec[3] * 8 ), (int) Math.round ( yBase - vec[3] * 8 ) };

		// fond blanc pour cacher le bout du trait, puis le contour
		this.dessin.setCouleur ( Color.WHITE );
		this.dessin.polygone   ( tabX, tabY, true );
		this.dessin.setCouleur ( Traceur.COULEUR_TRAIT );
		this.dessin.polygone   ( tabX, tabY, false );
	}

	/** Fleche ouverte, la pointe sur (xBout, yBout) */
	private void fleche ( int xBout, int yBout, int xAutre, int yAutre )
	{
		double[] vec   = this.vecteurs ( xBout, yBout, xAutre, yAutre );
		double   xBase = xBout + vec[0] * 12;
		double   yBase = yBout + vec[1] * 12;

		this.dessin.ligne ( xBout, yBout, (int) Math.round ( xBase + vec[2] * 7 ), (int) Math.round ( yBase + vec[3] * 7 ) );
		this.dessin.ligne ( xBout, yBout, (int) Math.round ( xBase - vec[2] * 7 ), (int) Math.round ( yBase - vec[3] * 7 ) );
	}

	/** Losange (vide ou plein), la pointe sur (xBout, yBout) */
	private void losange ( int xBout, int yBout, int xAutre, int yAutre, boolean plein )
	{
		double[] vec  = this.vecteurs ( xBout, yBout, xAutre, yAutre );
		double   xMil = xBout + vec[0] * 10;
		double   yMil = yBout + vec[1] * 10;

		int[] tabX = { xBout, (int) Math.round ( xMil + vec[2] * 6 ),
		               (int) Math.round ( xBout + vec[0] * 20 ), (int) Math.round ( xMil - vec[2] * 6 ) };
		int[] tabY = { yBout, (int) Math.round ( yMil + vec[3] * 6 ),
		               (int) Math.round ( yBout + vec[1] * 20 ), (int) Math.round ( yMil - vec[3] * 6 ) };

		// losange vide : fond blanc pour cacher le bout du trait
		if ( ! plein ) this.dessin.setCouleur ( Color.WHITE );
		this.dessin.polygone ( tabX, tabY, true );

		this.dessin.setCouleur ( Traceur.COULEUR_TRAIT );
		this.dessin.polygone   ( tabX, tabY, false );
	}

	/** Multiplicite ecrite pres d'un bout du trait */
	private void texteBout ( String texte, int xBout, int yBout, int xAutre, int yAutre )
	{
		double[] vec;
		double   px, py;

		if ( texte.equals ( "" ) ) return;

		vec = this.vecteurs ( xBout, yBout, xAutre, yAutre );

		px = xBout + vec[0] * 30 + vec[2] * 14;
		py = yBout + vec[1] * 30 + vec[3] * 14;

		this.dessin.texte ( texte, (int) Math.round ( px - texte.length() * Classe.LARG_CAR / 2.0 ),
		                           (int) Math.round ( py + 5 ), false );
	}
}
