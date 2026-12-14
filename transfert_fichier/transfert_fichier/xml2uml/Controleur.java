package xml2uml;

import xml2uml.metier.Classe;
import xml2uml.metier.Diagramme;
import xml2uml.metier.EcritureXml;
import xml2uml.metier.LectureXml;
import xml2uml.metier.Lien;
import xml2uml.metier.TypeLien;
import xml2uml.metier.Visibilite;

import xml2uml.dessin.DessinPdf;
import xml2uml.dessin.Traceur;

import xml2uml.ihm.FrameUml;

/** Controleur de l'application XML2UML (structure MVC du TP8 de R2.02).
  * Toutes les actions de l'IHM passent par cette classe.
  *
  * Compilation (dossier source) : javac @compile.list -d ../class
  * Lancement   (dossier projet) : java -cp class xml2uml.Controleur
  *
  * @author Equipe SAE 3.01
  */
public class Controleur
{
	private FrameUml  ihm;
	private Diagramme metier;

	private String    nomFichier;     // le fichier XML d'origine (null tant qu'aucun fichier n'est ouvert)

	// la selection (-1 : rien de selectionne)
	private int       numClasseSel;
	private int       numLienSel;
	private int       numAttSel;
	private int       numMetSel;

	public Controleur()
	{
		this.metier       = new Diagramme();
		this.nomFichier   = null;
		this.numClasseSel = -1;
		this.numLienSel   = -1;
		this.numAttSel    = -1;
		this.numMetSel    = -1;

		this.ihm = new FrameUml ( this );
	}

	/*-------------------------------*/
	/* Accesseurs                    */
	/*-------------------------------*/
	public Diagramme getDiagramme () { return this.metier;     }
	public String    getNomFichier() { return this.nomFichier; }

	public int    getNbClasse()          { return this.metier.getNbClasse();      }
	public Classe getClasse  ( int num ) { return this.metier.getClasse  ( num ); }
	public Lien   getLien    ( int num ) { return this.metier.getLien    ( num ); }

	public int getNumClasseSel() { return this.numClasseSel; }
	public int getNumLienSel  () { return this.numLienSel;   }
	public int getNumAttSel   () { return this.numAttSel;    }
	public int getNumMetSel   () { return this.numMetSel;    }

	public int getIndice ( Classe classe ) { return this.metier.getIndice ( classe ); }

	/** Les noms de toutes les classes (pour les listes deroulantes) */
	public String[] getNomsClasses()
	{
		String[] tabNoms = new String[this.metier.getNbClasse()];

		for ( int cpt = 0; cpt < tabNoms.length; cpt++ )
			tabNoms[cpt] = this.metier.getClasse ( cpt ).getNom();

		return tabNoms;
	}

	/*-------------------------------*/
	/* L1, S1, S2, S3 : fichiers     */
	/*-------------------------------*/
	public void ouvrir ( String fichier )
	{
		LectureXml lecture = new LectureXml ( fichier );

		if ( lecture.getDiagramme() == null )
		{
			this.ihm.afficherMessage ( lecture.getErreur(), true );
			return;
		}

		this.metier     = lecture.getDiagramme();
		this.nomFichier = fichier;

		this.deselectionner();
		this.ihm.afficherMessage ( "Fichier ouvert : " + fichier, false );
	}

	public void enregistrer()
	{
		if ( this.nomFichier == null )
		{
			this.ihm.afficherMessage ( "Aucun fichier ouvert", true );
			return;
		}

		this.enregistrerSous ( this.nomFichier );
	}

	public void enregistrerSous ( String fichier )
	{
		if ( EcritureXml.ecrire ( this.metier, fichier ) )
		{
			this.nomFichier = fichier;
			this.ihm.afficherMessage ( "Diagramme enregistre dans " + fichier, false );
		}
		else
		{
			this.ihm.afficherMessage ( "Impossible d'ecrire le fichier " + fichier, true );
		}
	}

	public void exporterPdf ( String fichier )
	{
		DessinPdf pdf = new DessinPdf ( this.metier.getLargeurTotale(), this.metier.getHauteurTotale() );

		new Traceur ( pdf ).tracer ( this.metier, -1, -1, -1, -1 );

		if ( pdf.enregistrer ( fichier ) )
			this.ihm.afficherMessage ( "Diagramme exporte dans " + fichier, false );
		else
			this.ihm.afficherMessage ( "Impossible d'ecrire le fichier " + fichier, true );
	}

	/*-------------------------------*/
	/* M1 : selection                */
	/*-------------------------------*/
	public Integer getIndiceClasse ( int x, int y ) { return this.metier.getIndiceClasse ( x, y ); }
	public Integer getIndiceLien   ( int x, int y ) { return this.metier.getIndiceLien   ( x, y ); }

	public int getNumAttributA ( int numClasse, int y ) { return this.metier.getClasse ( numClasse ).getNumAttributA ( y ); }
	public int getNumMethodeA  ( int numClasse, int y ) { return this.metier.getClasse ( numClasse ).getNumMethodeA  ( y ); }

	public void deselectionner()
	{
		this.numClasseSel = -1;
		this.numLienSel   = -1;
		this.numAttSel    = -1;
		this.numMetSel    = -1;

		this.ihm.majTout();
	}

	public void selectionnerClasse ( int numClasse, int numAtt, int numMet )
	{
		this.numClasseSel = numClasse;
		this.numLienSel   = -1;
		this.numAttSel    = numAtt;
		this.numMetSel    = numMet;

		this.ihm.majTout();
	}

	public void selectionnerLien ( int numLien )
	{
		this.numClasseSel = -1;
		this.numLienSel   = numLien;
		this.numAttSel    = -1;
		this.numMetSel    = -1;

		this.ihm.majTout();
	}

	/** L5 : un clic sur une ligne du tableau des attributs selectionne aussi l'attribut dans le dessin */
	public void selectionnerAttribut ( int numAtt )
	{
		this.numAttSel = numAtt;
		this.numMetSel = -1;
		this.ihm.majDessin();
	}

	public void selectionnerMethode ( int numMet )
	{
		this.numAttSel = -1;
		this.numMetSel = numMet;
		this.ihm.majDessin();
	}

	/*-------------------------------*/
	/* M2, A4 : position             */
	/*-------------------------------*/
	public void deplacerClasse ( Integer numClasse, int dx, int dy )
	{
		this.metier.deplacerClasse ( numClasse, dx, dy );

		// L5 : le Cadre Parametrage suit le deplacement (x et y)
		this.ihm.majDessin();
		this.ihm.majPosition();
	}

	public void placerAutomatiquement()
	{
		this.metier.placerAutomatiquement();
		this.ihm.majTout();
	}

	/*-------------------------------*/
	/* A1, M2.1 : classes            */
	/*-------------------------------*/
	public void ajouterClasse ( String nom )
	{
		int    decalage = 20 * ( this.metier.getNbClasse() % 10 );
		String erreur   = this.metier.ajouterClasse ( nom, 40 + decalage, 40 + decalage );

		if ( this.afficherErreur ( erreur ) ) return;

		// la nouvelle classe est selectionnee pour pouvoir la completer
		this.selectionnerClasse ( this.metier.getNbClasse() - 1, -1, -1 );
		this.ihm.afficherMessage ( "Classe ajoutee", false );
	}

	public void majClasse ( String nom, Visibilite vis, String stereotypes, String proprietes, int x, int y,
	                        boolean voirAttributs, boolean voirMethodes )
	{
		String erreur = this.metier.majClasse ( this.numClasseSel, nom, vis, stereotypes, proprietes, x, y,
		                                        voirAttributs, voirMethodes );

		if ( this.afficherErreur ( erreur ) ) return;

		this.ihm.majTout();
	}

	/*-------------------------------*/
	/* A2, M2.2 : membres            */
	/*-------------------------------*/
	public void ajouterAttribut ( Visibilite vis, String nom, String type, String mult, String stereotypes,
	                              String proprietes, boolean statique, boolean visible )
	{
		String erreur = this.metier.ajouterAttribut ( this.numClasseSel, vis, nom, type, mult, stereotypes,
		                                              proprietes, statique, visible );

		if ( this.afficherErreur ( erreur ) ) return;

		this.numAttSel = this.metier.getClasse ( this.numClasseSel ).getNbAttribut() - 1;
		this.numMetSel = -1;
		this.ihm.majTout();
	}

	public void majAttribut ( Visibilite vis, String nom, String type, String mult, String stereotypes,
	                          String proprietes, boolean statique, boolean visible )
	{
		String erreur = this.metier.majAttribut ( this.numClasseSel, this.numAttSel, vis, nom, type, mult,
		                                          stereotypes, proprietes, statique, visible );

		if ( this.afficherErreur ( erreur ) ) return;

		this.ihm.majTout();
	}

	public void ajouterMethode ( Visibilite vis, String nom, String parametres, String type, String mult,
	                             String stereotypes, String proprietes, boolean statique, boolean visible )
	{
		String erreur = this.metier.ajouterMethode ( this.numClasseSel, vis, nom, parametres, type, mult,
		                                             stereotypes, proprietes, statique, visible );

		if ( this.afficherErreur ( erreur ) ) return;

		this.numMetSel = this.metier.getClasse ( this.numClasseSel ).getNbMethode() - 1;
		this.numAttSel = -1;
		this.ihm.majTout();
	}

	public void majMethode ( Visibilite vis, String nom, String parametres, String type, String mult,
	                         String stereotypes, String proprietes, boolean statique, boolean visible )
	{
		String erreur = this.metier.majMethode ( this.numClasseSel, this.numMetSel, vis, nom, parametres, type, mult,
		                                         stereotypes, proprietes, statique, visible );

		if ( this.afficherErreur ( erreur ) ) return;

		this.ihm.majTout();
	}

	/*-------------------------------*/
	/* A3, M2.3 : relations          */
	/*-------------------------------*/

	/** Ajoute une relation qui part de la classe selectionnee */
	public void ajouterLien ( TypeLien type, int numCible )
	{
		String erreur = this.metier.ajouterLien ( type, this.numClasseSel, numCible );

		if ( this.afficherErreur ( erreur ) ) return;

		// la nouvelle relation est selectionnee pour pouvoir la completer
		this.selectionnerLien ( this.metier.getNbLien() - 1 );
		this.ihm.afficherMessage ( "Relation ajoutee", false );
	}

	public void majLien ( String nom, TypeLien type, String multSource, String multCible )
	{
		String erreur = this.metier.majLien ( this.numLienSel, nom, type, multSource, multCible );

		if ( this.afficherErreur ( erreur ) ) return;

		this.ihm.majTout();
	}

	/*-------------------------------*/
	/* Messages                      */
	/*-------------------------------*/

	/** Affiche l'erreur s'il y en a une. Retourne true s'il y avait une erreur. */
	private boolean afficherErreur ( String erreur )
	{
		if ( erreur == null )
		{
			this.ihm.afficherMessage ( "", false );
			return false;
		}

		this.ihm.afficherMessage ( erreur, true );
		return true;
	}

	public static void main ( String[] a )
	{
		new Controleur();
	}
}
