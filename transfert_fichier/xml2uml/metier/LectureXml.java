package xml2uml.metier;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** L1 : lecture d'un fichier XML qui respecte la DTD (diagramme, classe, attribut,
  * methode, stereotype, propriete, relation) et creation du Diagramme.
  *
  * Le fichier est suppose bien forme et valide (P2). On le lit avec un Scanner,
  * puis on le parcourt caractere par caractere (charAt) : on repere chaque balise
  * entre < et >, on lit ses attributs nom="valeur", et pour stereotype et propriete
  * on lit le texte qui suit la balise.
  *
  * @author Equipe SAE 3.01
  */
public class LectureXml
{
	private Diagramme      diagramme;
	private String         erreur;

	private Classe         classeCourante;    // la classe en cours de lecture
	private Membre         membreCourant;     // l'attribut ou la methode en cours de lecture
	private List<Classe>   lstSansPosition;   // les classes sans position_x / position_y
	private List<String[]> lstRelations;      // les relations sont creees a la fin

	// resultat de l'analyse de la balise courante
	private String         nomBalise;
	private List<String>   lstNomsAttr;
	private List<String>   lstValeursAttr;

	public LectureXml ( String nomFichier )
	{
		this.diagramme       = new Diagramme();
		this.erreur          = null;
		this.lstSansPosition = new ArrayList<Classe>();
		this.lstRelations    = new ArrayList<String[]>();

		this.lireFichier ( nomFichier );
	}

	/** Retourne le diagramme lu, ou null si la lecture a echoue */
	public Diagramme getDiagramme()
	{
		if ( this.erreur != null ) return null;
		return this.diagramme;
	}

	public String getErreur() { return this.erreur; }

	/*-------------------------------*/
	/* Lecture du fichier            */
	/*-------------------------------*/
	private void lireFichier ( String nomFichier )
	{
		Scanner scFic;
		String  contenu, balise, texte;
		int     pos, profondeur;

		// 1. tout le fichier dans une chaine
		contenu = "";
		try
		{
			scFic = new Scanner ( new FileInputStream ( nomFichier ), "UTF8" );

			while ( scFic.hasNextLine() )
				contenu += scFic.nextLine() + "\n";

			scFic.close();
		}
		catch ( Exception e )
		{
			this.erreur = "Impossible de lire le fichier " + nomFichier;
			return;
		}

		// 2. parcours des balises
		pos = 0;
		while ( pos < contenu.length() )
		{
			if ( contenu.charAt ( pos ) != '<' )
			{
				pos++;
			}
			else if ( LectureXml.commencePar ( contenu, pos, "<?" ) )         // <?xml ... ?>
			{
				pos = LectureXml.chercher ( contenu, pos, "?>" ) + 2;
			}
			else if ( LectureXml.commencePar ( contenu, pos, "<!--" ) )       // commentaire
			{
				pos = LectureXml.chercher ( contenu, pos, "-->" ) + 3;
			}
			else if ( LectureXml.commencePar ( contenu, pos, "<!" ) )         // DOCTYPE (la DTD peut etre entre [ ])
			{
				profondeur = 0;
				pos++;
				while ( pos < contenu.length() && ! ( contenu.charAt ( pos ) == '>' && profondeur == 0 ) )
				{
					if ( contenu.charAt ( pos ) == '[' ) profondeur++;
					if ( contenu.charAt ( pos ) == ']' ) profondeur--;
					pos++;
				}
				pos++;
			}
			else                                                              // une balise
			{
				balise = "";
				pos++;
				while ( pos < contenu.length() && contenu.charAt ( pos ) != '>' )
				{
					balise += contenu.charAt ( pos );
					pos++;
				}
				pos++;

				this.traiterBalise ( balise );

				// <stereotype> et <propriete> contiennent un texte : on le lit jusqu'au <
				if ( this.nomBalise.equals ( "stereotype" ) || this.nomBalise.equals ( "propriete" ) )
				{
					texte = "";
					while ( pos < contenu.length() && contenu.charAt ( pos ) != '<' )
					{
						texte += contenu.charAt ( pos );
						pos++;
					}

					this.traiterTexte ( Verif.enleverBlancs ( LectureXml.decoder ( texte ) ) );
				}
			}
		}

		this.creerRelations();
		this.diagramme.placerSansPosition ( this.lstSansPosition );
	}

	/** Indique si texte contient mot a partir de la position pos */
	private static boolean commencePar ( String texte, int pos, String mot )
	{
		if ( pos + mot.length() > texte.length() ) return false;

		for ( int cpt = 0; cpt < mot.length(); cpt++ )
			if ( texte.charAt ( pos + cpt ) != mot.charAt ( cpt ) ) return false;

		return true;
	}

	/** Position de mot dans texte a partir de pos (la fin du texte s'il n'y est pas) */
	private static int chercher ( String texte, int pos, String mot )
	{
		while ( pos < texte.length() && ! LectureXml.commencePar ( texte, pos, mot ) )
			pos++;

		return pos;
	}

	/** Traite une balise (le texte entre < et >) */
	private void traiterBalise ( String balise )
	{
		Classe  classe;
		boolean autoFermante;

		this.nomBalise = "";

		// balise fermante
		if ( balise.charAt ( 0 ) == '/' )
		{
			if ( LectureXml.commencePar ( balise, 1, "classe"   ) ) this.classeCourante = null;
			if ( LectureXml.commencePar ( balise, 1, "attribut" ) ) this.membreCourant  = null;
			if ( LectureXml.commencePar ( balise, 1, "methode"  ) ) this.membreCourant  = null;
			return;
		}

		autoFermante = balise.charAt ( balise.length() - 1 ) == '/';   // <attribut ... />

		this.analyserBalise ( balise );

		if ( this.nomBalise.equals ( "classe" ) )
		{
			classe = new Classe ( this.getValeur ( "nom", "" ),
			                      this.getVisibilite ( Visibilite.PUBLIC ),
			                      this.getEntier ( "position_x" ),
			                      this.getEntier ( "position_y" ) );

			// position_x et position_y sont facultatives
			if ( this.getValeur ( "position_x", null ) == null || this.getValeur ( "position_y", null ) == null )
				this.lstSansPosition.add ( classe );

			this.diagramme.ajouter ( classe );

			if ( autoFermante ) this.classeCourante = null;
			else                this.classeCourante = classe;
		}

		if ( this.nomBalise.equals ( "attribut" ) && this.classeCourante != null )
		{
			Attribut att = new Attribut ( this.getVisibilite ( Visibilite.PRIVE ),
			                              this.getValeur ( "nom",          ""  ),
			                              this.getValeur ( "type",         ""  ),
			                              this.getValeur ( "multiplicite", "1" ) );

			this.classeCourante.ajouterAttribut ( att );

			if ( autoFermante ) this.membreCourant = null;
			else                this.membreCourant = att;
		}

		if ( this.nomBalise.equals ( "methode" ) && this.classeCourante != null )
		{
			Methode met = new Methode ( this.getVisibilite ( Visibilite.PUBLIC ),
			                            this.getValeur ( "nom",          ""     ),
			                            this.getValeur ( "type",         "void" ),
			                            this.getValeur ( "parametre",    ""     ),
			                            this.getValeur ( "multiplicite", "1"    ) );

			this.classeCourante.ajouterMethode ( met );

			if ( autoFermante ) this.membreCourant = null;
			else                this.membreCourant = met;
		}

		if ( this.nomBalise.equals ( "relation" ) )
		{
			this.lstRelations.add ( new String[] { this.getValeur ( "type_relation",        "association" ),
			                                       this.getValeur ( "classe_depart",        ""            ),
			                                       this.getValeur ( "classe_arrivee",       ""            ),
			                                       this.getValeur ( "nom",                  ""            ),
			                                       this.getValeur ( "multiplicite_depart",  ""            ),
			                                       this.getValeur ( "multiplicite_arrivee", ""            ) } );
		}
	}

	/** Le texte d'une balise stereotype ou propriete : il appartient au membre en cours,
	  * sinon a la classe en cours */
	private void traiterTexte ( String texte )
	{
		if ( texte.equals ( "" ) ) return;

		if ( this.membreCourant != null )
		{
			if ( this.nomBalise.equals ( "stereotype" ) ) this.membreCourant.ajouterStereotype ( texte );
			else                                          this.membreCourant.ajouterPropriete  ( texte );
		}
		else if ( this.classeCourante != null )
		{
			if ( this.nomBalise.equals ( "stereotype" ) ) this.classeCourante.ajouterStereotype ( texte );
			else                                          this.classeCourante.ajouterPropriete  ( texte );
		}
	}

	/** Cree les relations une fois que toutes les classes sont connues */
	private void creerRelations()
	{
		Classe   source, cible;
		TypeLien type;
		Lien     lien;

		for ( String[] tab : this.lstRelations )
		{
			type   = TypeLien.valueOfLibelle ( tab[0] );
			source = this.diagramme.getClasse ( tab[1] );
			cible  = this.diagramme.getClasse ( tab[2] );

			if ( type == null || source == null || cible == null )
			{
				this.erreur = "La relation entre " + tab[1] + " et " + tab[2] + " est incorrecte";
				return;
			}

			lien = new Lien ( type, source, cible );
			lien.setNom        ( tab[3] );
			lien.setMultSource ( tab[4] );
			lien.setMultCible  ( tab[5] );

			this.diagramme.ajouter ( lien );
		}
	}

	/*-------------------------------*/
	/* Analyse d'une balise          */
	/*-------------------------------*/

	/** Lit le nom de la balise, puis chaque attribut nom="valeur" */
	private void analyserBalise ( String balise )
	{
		int    pos;
		char   guillemet;
		String nomAttr, valeur;

		this.lstNomsAttr    = new ArrayList<String>();
		this.lstValeursAttr = new ArrayList<String>();

		// le nom de la balise
		pos = 0;
		while ( pos < balise.length() && ! Verif.estBlanc ( balise.charAt ( pos ) ) && balise.charAt ( pos ) != '/' )
		{
			this.nomBalise += balise.charAt ( pos );
			pos++;
		}

		// les attributs
		while ( pos < balise.length() )
		{
			// on saute les blancs
			while ( pos < balise.length() && Verif.estBlanc ( balise.charAt ( pos ) ) ) pos++;

			if ( pos >= balise.length() || balise.charAt ( pos ) == '/' ) return;

			// le nom de l'attribut, jusqu'au signe =
			nomAttr = "";
			while ( pos < balise.length() && balise.charAt ( pos ) != '=' && ! Verif.estBlanc ( balise.charAt ( pos ) ) )
			{
				nomAttr += balise.charAt ( pos );
				pos++;
			}

			// on avance jusqu'au guillemet ouvrant
			while ( pos < balise.length() && balise.charAt ( pos ) != '"' && balise.charAt ( pos ) != '\'' ) pos++;
			if ( pos >= balise.length() ) return;

			guillemet = balise.charAt ( pos );
			pos++;

			// la valeur, jusqu'au guillemet fermant
			valeur = "";
			while ( pos < balise.length() && balise.charAt ( pos ) != guillemet )
			{
				valeur += balise.charAt ( pos );
				pos++;
			}
			pos++;

			this.lstNomsAttr   .add ( nomAttr );
			this.lstValeursAttr.add ( LectureXml.decoder ( valeur ) );
		}
	}

	/** Remplace les entites &lt; &gt; &amp; &quot; &apos; par leur caractere */
	private static String decoder ( String texte )
	{
		String sRet, entite;
		int    pos;

		sRet = "";
		pos  = 0;
		while ( pos < texte.length() )
		{
			if ( texte.charAt ( pos ) != '&' )
			{
				sRet += texte.charAt ( pos );
				pos++;
			}
			else
			{
				// on lit l'entite jusqu'au ;
				entite = "";
				pos++;
				while ( pos < texte.length() && texte.charAt ( pos ) != ';' )
				{
					entite += texte.charAt ( pos );
					pos++;
				}
				pos++;

				if ( entite.equals ( "lt"   ) ) sRet += "<";
				if ( entite.equals ( "gt"   ) ) sRet += ">";
				if ( entite.equals ( "amp"  ) ) sRet += "&";
				if ( entite.equals ( "quot" ) ) sRet += "\"";
				if ( entite.equals ( "apos" ) ) sRet += "'";
			}
		}

		return sRet;
	}

	/** Valeur de l'attribut, ou valDefaut s'il n'est pas dans la balise */
	private String getValeur ( String nomAttr, String valDefaut )
	{
		for ( int cpt = 0; cpt < this.lstNomsAttr.size(); cpt++ )
			if ( this.lstNomsAttr.get ( cpt ).equals ( nomAttr ) )
				return this.lstValeursAttr.get ( cpt );

		return valDefaut;
	}

	/** La visibilite ecrite avec un symbole ou un mot ; visDefaut si elle est absente ou inconnue */
	private Visibilite getVisibilite ( Visibilite visDefaut )
	{
		Visibilite vis = Visibilite.lire ( this.getValeur ( "visibilite", "" ) );

		if ( vis == null ) return visDefaut;
		return vis;
	}

	private int getEntier ( String nomAttr )
	{
		try
		{
			return Integer.parseInt ( this.getValeur ( nomAttr, "0" ) );
		}
		catch ( Exception e )
		{
			return 0;
		}
	}
}
