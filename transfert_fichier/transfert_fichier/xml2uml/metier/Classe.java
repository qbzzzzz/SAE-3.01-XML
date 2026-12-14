package xml2uml.metier;

import java.util.ArrayList;
import java.util.List;

/** Une classe du diagramme : nom, visibilite, stereotypes, proprietes,
  * position (x, y), attributs et methodes.
  *
  * Deux proprietes sont gerees a part (L3.3) :
  *  - attributsCaches : le compartiment des attributs n'est pas affiche
  *  - methodesCaches  : le compartiment des methodes n'est pas affiche
  *
  * La classe calcule elle-meme sa taille a partir de son contenu.
  * @author Equipe SAE 3.01
  */
public class Classe
{
	/*-------------------------------*/
	/* Constantes pour le dessin     */
	/*-------------------------------*/
	public static final int LARG_CAR   = 8;   // largeur d'un caractere (police a chasse fixe)
	public static final int HAUT_LIGNE = 16;  // hauteur d'une ligne de texte
	public static final int MARGE      = 6;   // marge a gauche et a droite du texte
	public static final int MARGE_V    = 4;   // marge en haut et en bas d'un compartiment
	public static final int LARG_MIN   = 100; // largeur minimum d'une classe
	public static final int HAUT_VIDE  = 8;   // hauteur d'un compartiment vide

	/*-------------------------------*/
	/* Attributs                     */
	/*-------------------------------*/
	private String         nom;
	private Visibilite     visibilite;
	private List<String>   lstStereotypes;
	private List<String>   lstProprietes;   // abstract, leaf...
	private int            x;
	private int            y;
	private boolean        voirAttributs;
	private boolean        voirMethodes;

	private List<Attribut> lstAttributs;
	private List<Methode>  lstMethodes;

	public Classe ( String nom, Visibilite visibilite, int x, int y )
	{
		this.nom            = nom;
		this.visibilite     = visibilite;
		this.lstStereotypes = new ArrayList<String>();
		this.lstProprietes  = new ArrayList<String>();
		this.x              = x;
		this.y              = y;
		this.voirAttributs  = true;
		this.voirMethodes   = true;

		this.lstAttributs   = new ArrayList<Attribut>();
		this.lstMethodes    = new ArrayList<Methode> ();
	}

	/*-------------------------------*/
	/* Accesseurs                    */
	/*-------------------------------*/
	public String       getNom          () { return this.nom;            }
	public Visibilite   getVisibilite   () { return this.visibilite;     }
	public List<String> getStereotypes  () { return this.lstStereotypes; }
	public List<String> getProprietes   () { return this.lstProprietes;  }
	public int          getX            () { return this.x;              }
	public int          getY            () { return this.y;              }
	public boolean      getVoirAttributs() { return this.voirAttributs;  }
	public boolean      getVoirMethodes () { return this.voirMethodes;   }

	public int      getNbAttribut()          { return this.lstAttributs.size();   }
	public int      getNbMethode ()          { return this.lstMethodes .size();   }
	public Attribut getAttribut  ( int num ) { return this.lstAttributs.get(num); }
	public Methode  getMethode   ( int num ) { return this.lstMethodes .get(num); }

	/*-------------------------------*/
	/* Modificateurs (paquetage)     */
	/*-------------------------------*/
	void setNom          ( String nom             ) { this.nom            = nom;        }
	void setVisibilite   ( Visibilite visibilite  ) { this.visibilite     = visibilite; }
	void setStereotypes  ( List<String> lstStereo ) { this.lstStereotypes = lstStereo;  }
	void setProprietes   ( List<String> lstProp   ) { this.lstProprietes  = lstProp;    }
	void setVoirAttributs( boolean voir           ) { this.voirAttributs  = voir;       }
	void setVoirMethodes ( boolean voir           ) { this.voirMethodes   = voir;       }

	void setPosition ( int x, int y )
	{
		// une classe ne sort pas de la zone de dessin
		if ( x < 0 ) x = 0;
		if ( y < 0 ) y = 0;

		this.x = x;
		this.y = y;
	}

	void deplacer ( int dx, int dy )
	{
		this.setPosition ( this.x + dx, this.y + dy );
	}

	/** Ajoute une propriete lue dans le fichier XML */
	void ajouterPropriete ( String propriete )
	{
		if      ( propriete.equals ( "attributsCaches" ) ) this.voirAttributs = false;
		else if ( propriete.equals ( "methodesCaches"  ) ) this.voirMethodes  = false;
		else                                               this.lstProprietes.add ( propriete );
	}

	void ajouterStereotype ( String stereotype ) { this.lstStereotypes.add ( stereotype ); }

	void ajouterAttribut ( Attribut att ) { this.lstAttributs.add ( att ); }
	void ajouterMethode  ( Methode  met ) { this.lstMethodes .add ( met ); }

	/*-------------------------------*/
	/* Calculs pour l'affichage      */
	/*-------------------------------*/

	/** Les lignes du compartiment 1 : les stereotypes, le nom, puis les proprietes */
	public List<String> getLignesTitre()
	{
		List<String> lstLignes = new ArrayList<String>();

		for ( String stereo : this.lstStereotypes )
			lstLignes.add ( "«" + stereo + "»" );

		lstLignes.add ( this.nom );

		if ( this.lstProprietes.size() > 0 )
			lstLignes.add ( "{" + Verif.ecrireListe ( this.lstProprietes ) + "}" );

		return lstLignes;
	}

	public boolean aDesAttributsMasques()
	{
		for ( Attribut att : this.lstAttributs )
			if ( ! att.estVisible() ) return true;

		return false;
	}

	public boolean aDesMethodesMasquees()
	{
		for ( Methode met : this.lstMethodes )
			if ( ! met.estVisible() ) return true;

		return false;
	}

	/** Lignes du compartiment 2 : attributs visibles, plus "..." si des attributs sont masques */
	public int getNbLigneAttribut()
	{
		int nbLigne = 0;

		for ( Attribut att : this.lstAttributs )
			if ( att.estVisible() ) nbLigne++;

		if ( this.aDesAttributsMasques() ) nbLigne++;

		return nbLigne;
	}

	public int getNbLigneMethode()
	{
		int nbLigne = 0;

		for ( Methode met : this.lstMethodes )
			if ( met.estVisible() ) nbLigne++;

		if ( this.aDesMethodesMasquees() ) nbLigne++;

		return nbLigne;
	}

	public int getHauteurTitre()
	{
		return this.getLignesTitre().size() * Classe.HAUT_LIGNE + 2 * Classe.MARGE_V;
	}

	public int getHauteurAttributs()
	{
		int hauteur;

		if ( ! this.voirAttributs ) return 0;

		hauteur = this.getNbLigneAttribut() * Classe.HAUT_LIGNE;
		if ( hauteur < Classe.HAUT_VIDE ) hauteur = Classe.HAUT_VIDE;

		return hauteur + 2 * Classe.MARGE_V;
	}

	public int getHauteurMethodes()
	{
		int hauteur;

		if ( ! this.voirMethodes ) return 0;

		hauteur = this.getNbLigneMethode() * Classe.HAUT_LIGNE;
		if ( hauteur < Classe.HAUT_VIDE ) hauteur = Classe.HAUT_VIDE;

		return hauteur + 2 * Classe.MARGE_V;
	}

	public int getHauteur()
	{
		return this.getHauteurTitre() + this.getHauteurAttributs() + this.getHauteurMethodes();
	}

	public int getLargeur()
	{
		int nbCarMax, largeur;

		// on cherche la ligne la plus longue
		nbCarMax = 0;

		for ( String ligne : this.getLignesTitre() )
			if ( ligne.length() > nbCarMax ) nbCarMax = ligne.length();

		if ( this.voirAttributs )
			for ( Attribut att : this.lstAttributs )
				if ( att.estVisible() && att.getTexteUml().length() > nbCarMax )
					nbCarMax = att.getTexteUml().length();

		if ( this.voirMethodes )
			for ( Methode met : this.lstMethodes )
				if ( met.estVisible() && met.getTexteUml().length() > nbCarMax )
					nbCarMax = met.getTexteUml().length();

		largeur = nbCarMax * Classe.LARG_CAR + 2 * Classe.MARGE;
		if ( largeur < Classe.LARG_MIN ) largeur = Classe.LARG_MIN;

		return largeur;
	}

	public int getCentreX() { return this.x + this.getLargeur() / 2; }
	public int getCentreY() { return this.y + this.getHauteur() / 2; }

	/** Indique si le point (x, y) est dans la classe */
	public boolean possede ( int x, int y )
	{
		return x >= this.x && x <= this.x + this.getLargeur() &&
		       y >= this.y && y <= this.y + this.getHauteur();
	}

	/** Indice de l'attribut situe a la hauteur y, ou -1 */
	public int getNumAttributA ( int y )
	{
		int yDeb, numLigne, cptVisible;

		if ( ! this.voirAttributs ) return -1;

		yDeb = this.y + this.getHauteurTitre() + Classe.MARGE_V;
		if ( y < yDeb ) return -1;

		numLigne   = ( y - yDeb ) / Classe.HAUT_LIGNE;
		cptVisible = 0;

		for ( int cpt = 0; cpt < this.lstAttributs.size(); cpt++ )
		{
			if ( this.lstAttributs.get(cpt).estVisible() )
			{
				if ( cptVisible == numLigne ) return cpt;
				cptVisible++;
			}
		}

		return -1;
	}

	/** Indice de la methode situee a la hauteur y, ou -1 */
	public int getNumMethodeA ( int y )
	{
		int yDeb, numLigne, cptVisible;

		if ( ! this.voirMethodes ) return -1;

		yDeb = this.y + this.getHauteurTitre() + this.getHauteurAttributs() + Classe.MARGE_V;
		if ( y < yDeb ) return -1;

		numLigne   = ( y - yDeb ) / Classe.HAUT_LIGNE;
		cptVisible = 0;

		for ( int cpt = 0; cpt < this.lstMethodes.size(); cpt++ )
		{
			if ( this.lstMethodes.get(cpt).estVisible() )
			{
				if ( cptVisible == numLigne ) return cpt;
				cptVisible++;
			}
		}

		return -1;
	}

	/** Point du bord de la classe, sur la droite qui va du centre vers (versX, versY) : { x, y } */
	public int[] getPointBord ( int versX, int versY )
	{
		double dx, dy, coef, coefX, coefY;
		int    cx, cy;

		cx = this.getCentreX();
		cy = this.getCentreY();

		dx = versX - cx;
		dy = versY - cy;

		if ( dx == 0 && dy == 0 ) return new int[] { cx, cy };

		// coefficient pour atteindre le bord vertical, puis le bord horizontal
		coefX = 1000;
		coefY = 1000;
		if ( dx != 0 ) coefX = ( this.getLargeur() / 2.0 ) / Math.abs ( dx );
		if ( dy != 0 ) coefY = ( this.getHauteur() / 2.0 ) / Math.abs ( dy );

		// on garde le plus petit : c'est le premier bord touche
		coef = coefX;
		if ( coefY < coefX ) coef = coefY;

		return new int[] { (int) Math.round ( cx + dx * coef ), (int) Math.round ( cy + dy * coef ) };
	}

	public String toString()
	{
		return this.nom;
	}
}
