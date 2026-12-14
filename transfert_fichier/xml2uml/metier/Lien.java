package xml2uml.metier;

/** Une relation entre deux classes (element relation de la DTD) :
  * un nom (facultatif), un type, une classe de depart, une classe d'arrivee
  * et une multiplicite a chaque bout.
  *
  *  - heritage, implementation, dependance : la fleche est du cote de la classe d'arrivee
  *  - agregation, composition             : le losange est du cote de la classe de depart (le tout)
  *
  * @author Equipe SAE 3.01
  */
public class Lien
{
	private String   nom;
	private TypeLien type;
	private Classe   source;      // classe_depart
	private Classe   cible;       // classe_arrivee
	private String   multSource;  // multiplicite_depart
	private String   multCible;   // multiplicite_arrivee

	public Lien ( TypeLien type, Classe source, Classe cible )
	{
		this.nom        = "";
		this.type       = type;
		this.source     = source;
		this.cible      = cible;
		this.multSource = "";
		this.multCible  = "";
	}

	/*-------------------------------*/
	/* Accesseurs                    */
	/*-------------------------------*/
	public String   getNom       () { return this.nom;        }
	public TypeLien getType      () { return this.type;       }
	public Classe   getSource    () { return this.source;     }
	public Classe   getCible     () { return this.cible;      }
	public String   getMultSource() { return this.multSource; }
	public String   getMultCible () { return this.multCible;  }

	/*-------------------------------*/
	/* Modificateurs (paquetage)     */
	/*-------------------------------*/
	void setNom        ( String nom    ) { this.nom        = nom;  }
	void setType       ( TypeLien type ) { this.type       = type; }
	void setMultSource ( String mult   ) { this.multSource = mult; }
	void setMultCible  ( String mult   ) { this.multCible  = mult; }

	/** Les deux bouts du trait, poses sur le bord des classes :
	  * { xSource, ySource, xCible, yCible } */
	public int[] getSegment()
	{
		int[] pSource, pCible;

		pSource = this.source.getPointBord ( this.cible .getCentreX(), this.cible .getCentreY() );
		pCible  = this.cible .getPointBord ( this.source.getCentreX(), this.source.getCentreY() );

		return new int[] { pSource[0], pSource[1], pCible[0], pCible[1] };
	}

	/** Indique si le point (x, y) est a moins de 5 pixels du trait */
	public boolean possede ( int x, int y )
	{
		int[]  seg = this.getSegment();
		double dx, dy, longueur2, t, projX, projY;

		dx        = seg[2] - seg[0];
		dy        = seg[3] - seg[1];
		longueur2 = dx * dx + dy * dy;

		if ( longueur2 == 0 ) return false;

		// position (entre 0 et 1) du point le plus proche sur le segment
		t = ( ( x - seg[0] ) * dx + ( y - seg[1] ) * dy ) / longueur2;
		if ( t < 0 ) t = 0;
		if ( t > 1 ) t = 1;

		projX = seg[0] + t * dx;
		projY = seg[1] + t * dy;

		return Math.sqrt ( ( x - projX ) * ( x - projX ) + ( y - projY ) * ( y - projY ) ) <= 5;
	}

	public String toString()
	{
		return this.type + " : " + this.source.getNom() + " -> " + this.cible.getNom();
	}
}
