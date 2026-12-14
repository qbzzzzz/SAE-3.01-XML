package xml2uml.metier;

import java.util.ArrayList;
import java.util.List;

/** Le diagramme de classes : point d'entree de la partie Metier.
  * Les methodes de mise a jour retournent null si tout s'est bien passe,
  * sinon un message qui explique pourquoi la saisie est refusee.
  * @author Equipe SAE 3.01
  */
public class Diagramme
{
	private List<Classe> lstClasses;
	private List<Lien>   lstLiens;

	public Diagramme()
	{
		this.lstClasses = new ArrayList<Classe>();
		this.lstLiens   = new ArrayList<Lien>  ();
	}

	/*-------------------------------*/
	/* Accesseurs                    */
	/*-------------------------------*/
	public int getNbClasse() { return this.lstClasses.size(); }
	public int getNbLien  () { return this.lstLiens  .size(); }

	public Classe getClasse ( int num )
	{
		if ( num < 0 || num >= this.lstClasses.size() ) return null;
		return this.lstClasses.get ( num );
	}

	public Lien getLien ( int num )
	{
		if ( num < 0 || num >= this.lstLiens.size() ) return null;
		return this.lstLiens.get ( num );
	}

	/** Retourne la classe qui porte ce nom, ou null */
	public Classe getClasse ( String nom )
	{
		for ( Classe classe : this.lstClasses )
			if ( classe.getNom().equals ( nom ) ) return classe;

		return null;
	}

	/** Indice de la classe dans le diagramme, ou -1 */
	public int getIndice ( Classe classe )
	{
		for ( int cpt = 0; cpt < this.lstClasses.size(); cpt++ )
			if ( this.lstClasses.get ( cpt ) == classe ) return cpt;

		return -1;
	}

	/** Indice de la classe qui contient le point (x, y), ou null.
	  * On cherche de la fin vers le debut : la derniere classe est dessinee au dessus. */
	public Integer getIndiceClasse ( int x, int y )
	{
		for ( int cpt = this.lstClasses.size() - 1; cpt >= 0; cpt-- )
			if ( this.lstClasses.get(cpt).possede ( x, y ) )
				return cpt;

		return null;
	}

	/** Indice du lien qui passe par le point (x, y), ou null */
	public Integer getIndiceLien ( int x, int y )
	{
		for ( int cpt = 0; cpt < this.lstLiens.size(); cpt++ )
			if ( this.lstLiens.get(cpt).possede ( x, y ) )
				return cpt;

		return null;
	}

	/** Largeur necessaire pour afficher tout le diagramme (M3, S3) */
	public int getLargeurTotale()
	{
		int max = 0;

		for ( Classe classe : this.lstClasses )
			if ( classe.getX() + classe.getLargeur() > max )
				max = classe.getX() + classe.getLargeur();

		return max + 40;
	}

	/** Hauteur necessaire pour afficher tout le diagramme (M3, S3) */
	public int getHauteurTotale()
	{
		int max = 0;

		for ( Classe classe : this.lstClasses )
			if ( classe.getY() + classe.getHauteur() > max )
				max = classe.getY() + classe.getHauteur();

		return max + 40;
	}

	/*-------------------------------*/
	/* Utilise par LectureXml        */
	/*-------------------------------*/
	void ajouter ( Classe classe ) { this.lstClasses.add ( classe ); }
	void ajouter ( Lien   lien   ) { this.lstLiens  .add ( lien   ); }

	/** Les classes sans position dans le fichier (position_x et position_y sont facultatifs)
	  * sont placees sur une ligne, sous les autres classes */
	void placerSansPosition ( List<Classe> lstSansPosition )
	{
		int yBas, x;

		// le bas des classes qui ont une position
		yBas = 0;
		for ( Classe classe : this.lstClasses )
			if ( ! lstSansPosition.contains ( classe ) && classe.getY() + classe.getHauteur() > yBas )
				yBas = classe.getY() + classe.getHauteur();

		x = 40;
		for ( Classe classe : lstSansPosition )
		{
			classe.setPosition ( x, yBas + 60 );
			x += classe.getLargeur() + 60;
		}
	}

	/*-------------------------------*/
	/* Verifications                 */
	/*-------------------------------*/

	/** Verifie le nom d'une classe (classeModifiee : la classe que l'on renomme, ou null) */
	private String verifierNomClasse ( String nom, Classe classeModifiee )
	{
		Classe autre;

		if ( nom.equals ( "" ) ) return "Le nom de la classe est obligatoire";

		if ( ! Verif.estIdentifiant ( nom ) )
			return "Nom de classe invalide : une lettre, puis lettres, chiffres ou _";

		autre = this.getClasse ( nom );
		if ( autre != null && autre != classeModifiee )
			return "Il existe deja une classe " + nom;

		return null;
	}

	/** Verifie une liste de stereotypes ou de proprietes ; motReserve1 et 2 sont geres par des cases a cocher */
	private String verifierListe ( List<String> lstMots, String quoi, String motReserve1, String motReserve2 )
	{
		if ( lstMots == null )
			return quoi + " invalides : des mots separes par des virgules (ex : abstract, leaf)";

		if ( lstMots.contains ( motReserve1 ) || lstMots.contains ( motReserve2 ) )
			return "Pour " + motReserve1 + " et " + motReserve2 + ", utiliser les cases a cocher";

		return null;
	}

	/*-------------------------------*/
	/* Classes                       */
	/*-------------------------------*/

	/** A1 : ajouter une classe */
	public String ajouterClasse ( String nom, int x, int y )
	{
		String erreur;

		nom    = Verif.enleverBlancs ( nom );
		erreur = this.verifierNomClasse ( nom, null );
		if ( erreur != null ) return erreur;

		this.lstClasses.add ( new Classe ( nom, Visibilite.PUBLIC, x, y ) );
		return null;
	}

	/** M2.1 : modifier une classe */
	public String majClasse ( int num, String nom, Visibilite vis, String texteStereo, String texteProp,
	                          int x, int y, boolean voirAttributs, boolean voirMethodes )
	{
		Classe       classe = this.getClasse ( num );
		List<String> lstStereo, lstProp;
		String       erreur;

		if ( classe == null ) return "Aucune classe selectionnee";
		if ( vis    == null ) return "Choisir une visibilite";

		nom    = Verif.enleverBlancs ( nom );
		erreur = this.verifierNomClasse ( nom, classe );
		if ( erreur != null ) return erreur;

		lstStereo = Verif.lireListe ( texteStereo );
		lstProp   = Verif.lireListe ( texteProp   );

		erreur = this.verifierListe ( lstStereo, "Stereotypes", "", "" );
		if ( erreur != null ) return erreur;

		erreur = this.verifierListe ( lstProp, "Proprietes", "attributsCaches", "methodesCaches" );
		if ( erreur != null ) return erreur;

		classe.setNom           ( nom           );
		classe.setVisibilite    ( vis           );
		classe.setStereotypes   ( lstStereo     );
		classe.setProprietes    ( lstProp       );
		classe.setPosition      ( x, y          );
		classe.setVoirAttributs ( voirAttributs );
		classe.setVoirMethodes  ( voirMethodes  );

		return null;
	}

	/** M2 : deplacer une classe a la souris */
	public void deplacerClasse ( Integer num, int dx, int dy )
	{
		if ( num != null && num >= 0 && num < this.lstClasses.size() )
			this.lstClasses.get ( num ).deplacer ( dx, dy );
	}

	/** A4 : placer les classes sur une grille */
	public void placerAutomatiquement()
	{
		int   nbClasse, nbColonne, nbLigne, numCol, numLig, x, y;
		int[] tabLargeur, tabHauteur;
		final int ECART = 100;

		nbClasse = this.lstClasses.size();
		if ( nbClasse == 0 ) return;

		nbColonne = (int) Math.ceil ( Math.sqrt ( nbClasse ) );
		nbLigne   = (int) Math.ceil ( nbClasse / (double) nbColonne );

		// largeur de chaque colonne et hauteur de chaque ligne de la grille
		tabLargeur = new int[nbColonne];
		tabHauteur = new int[nbLigne];

		for ( int cpt = 0; cpt < nbClasse; cpt++ )
		{
			numCol = cpt % nbColonne;
			numLig = cpt / nbColonne;

			if ( this.lstClasses.get(cpt).getLargeur() > tabLargeur[numCol] )
				tabLargeur[numCol] = this.lstClasses.get(cpt).getLargeur();

			if ( this.lstClasses.get(cpt).getHauteur() > tabHauteur[numLig] )
				tabHauteur[numLig] = this.lstClasses.get(cpt).getHauteur();
		}

		// placement de chaque classe dans sa case
		for ( int cpt = 0; cpt < nbClasse; cpt++ )
		{
			numCol = cpt % nbColonne;
			numLig = cpt / nbColonne;

			x = 40;
			for ( int col = 0; col < numCol; col++ ) x += tabLargeur[col] + ECART;

			y = 40;
			for ( int lig = 0; lig < numLig; lig++ ) y += tabHauteur[lig] + ECART;

			this.lstClasses.get ( cpt ).setPosition ( x, y );
		}
	}

	/*-------------------------------*/
	/* Membres                       */
	/*-------------------------------*/

	/** Verifie les informations communes aux attributs et aux methodes,
	  * puis les recopie dans le membre si elles sont valides */
	private String verifierMembre ( Membre membre, Visibilite vis, String nom, String type, String mult,
	                                String texteStereo, String texteProp, boolean statique, boolean visible )
	{
		List<String> lstStereo, lstProp;
		String       erreur;

		nom  = Verif.enleverBlancs ( nom  );
		type = Verif.enleverBlancs ( type );
		mult = Verif.enleverBlancs ( mult );

		if ( vis == null )                      return "Choisir une visibilite";
		if ( nom.equals ( "" ) )                return "Le nom est obligatoire";
		if ( ! Verif.estIdentifiant ( nom ) )   return "Nom invalide : une lettre, puis lettres, chiffres ou _";
		if ( type.equals ( "" ) )               return "Le type est obligatoire";
		if ( ! Verif.estType ( type ) )         return "Type invalide (exemples : int, String, List<Livre>)";
		if ( ! Verif.estMultiplicite ( mult ) ) return "Multiplicite invalide (exemples : 1, 0..1, *, 1..*)";

		lstStereo = Verif.lireListe ( texteStereo );
		lstProp   = Verif.lireListe ( texteProp   );

		erreur = this.verifierListe ( lstStereo, "Stereotypes", "", "" );
		if ( erreur != null ) return erreur;

		erreur = this.verifierListe ( lstProp, "Proprietes", "static", "cache" );
		if ( erreur != null ) return erreur;

		// multiplicite 1 par defaut (comme dans la DTD)
		if ( mult.equals ( "" ) ) mult = "1";

		membre.setVisibilite   ( vis       );
		membre.setNom          ( nom       );
		membre.setType         ( type      );
		membre.setMultiplicite ( mult      );
		membre.setStereotypes  ( lstStereo );
		membre.setProprietes   ( lstProp   );
		membre.setStatique     ( statique  );
		membre.setVisible      ( visible   );

		return null;
	}

	/** Un attribut avec ce nom existe-t-il deja dans la classe (en dehors de attModifie) ? */
	private boolean existeAttribut ( Classe classe, Attribut attModifie, String nom )
	{
		for ( int cpt = 0; cpt < classe.getNbAttribut(); cpt++ )
			if ( classe.getAttribut(cpt) != attModifie && classe.getAttribut(cpt).getNom().equals ( nom ) )
				return true;

		return false;
	}

	/** A2 : ajouter un attribut */
	public String ajouterAttribut ( int numClasse, Visibilite vis, String nom, String type, String mult,
	                                String texteStereo, String texteProp, boolean statique, boolean visible )
	{
		Classe   classe = this.getClasse ( numClasse );
		Attribut att;
		String   erreur;

		if ( classe == null ) return "Aucune classe selectionnee";

		att    = new Attribut ( Visibilite.PRIVE, "", "", "1" );
		erreur = this.verifierMembre ( att, vis, nom, type, mult, texteStereo, texteProp, statique, visible );
		if ( erreur != null ) return erreur;

		if ( this.existeAttribut ( classe, null, att.getNom() ) )
			return "L'attribut " + att.getNom() + " existe deja dans " + classe.getNom();

		classe.ajouterAttribut ( att );
		return null;
	}

	/** M2.2 : modifier un attribut */
	public String majAttribut ( int numClasse, int numAtt, Visibilite vis, String nom, String type, String mult,
	                            String texteStereo, String texteProp, boolean statique, boolean visible )
	{
		Classe   classe = this.getClasse ( numClasse );
		Attribut essai;
		String   erreur;

		if ( classe == null || numAtt < 0 || numAtt >= classe.getNbAttribut() )
			return "Aucun attribut selectionne";

		// on verifie sur un essai, pour ne rien modifier si une valeur est invalide
		essai  = new Attribut ( Visibilite.PRIVE, "", "", "1" );
		erreur = this.verifierMembre ( essai, vis, nom, type, mult, texteStereo, texteProp, statique, visible );
		if ( erreur != null ) return erreur;

		if ( this.existeAttribut ( classe, classe.getAttribut ( numAtt ), essai.getNom() ) )
			return "L'attribut " + essai.getNom() + " existe deja dans " + classe.getNom();

		return this.verifierMembre ( classe.getAttribut ( numAtt ), vis, nom, type, mult,
		                             texteStereo, texteProp, statique, visible );
	}

	/** A2 : ajouter une methode (type vide = void) */
	public String ajouterMethode ( int numClasse, Visibilite vis, String nom, String parametres, String type,
	                               String mult, String texteStereo, String texteProp, boolean statique, boolean visible )
	{
		Classe  classe = this.getClasse ( numClasse );
		Methode met;
		String  erreur;

		if ( classe == null ) return "Aucune classe selectionnee";

		if ( Verif.enleverBlancs ( type ).equals ( "" ) ) type = "void";

		if ( ! Verif.estParametres ( parametres ) )
			return "Parametres invalides : ecrire  nom : type, nom : type";

		met    = new Methode ( Visibilite.PUBLIC, "", "", Verif.enleverBlancs ( parametres ), "1" );
		erreur = this.verifierMembre ( met, vis, nom, type, mult, texteStereo, texteProp, statique, visible );
		if ( erreur != null ) return erreur;

		classe.ajouterMethode ( met );
		return null;
	}

	/** M2.2 : modifier une methode (y compris ses parametres) */
	public String majMethode ( int numClasse, int numMet, Visibilite vis, String nom, String parametres, String type,
	                           String mult, String texteStereo, String texteProp, boolean statique, boolean visible )
	{
		Classe  classe = this.getClasse ( numClasse );
		Methode met, essai;
		String  erreur;

		if ( classe == null || numMet < 0 || numMet >= classe.getNbMethode() )
			return "Aucune methode selectionnee";

		if ( Verif.enleverBlancs ( type ).equals ( "" ) ) type = "void";

		if ( ! Verif.estParametres ( parametres ) )
			return "Parametres invalides : ecrire  nom : type, nom : type";

		essai  = new Methode ( Visibilite.PUBLIC, "", "", "", "1" );
		erreur = this.verifierMembre ( essai, vis, nom, type, mult, texteStereo, texteProp, statique, visible );
		if ( erreur != null ) return erreur;

		met = classe.getMethode ( numMet );
		met.setParametres ( Verif.enleverBlancs ( parametres ) );

		return this.verifierMembre ( met, vis, nom, type, mult, texteStereo, texteProp, statique, visible );
	}

	/*-------------------------------*/
	/* Relations                     */
	/*-------------------------------*/

	/** A3 : ajouter une relation entre deux classes differentes */
	public String ajouterLien ( TypeLien type, int numSource, int numCible )
	{
		Classe source = this.getClasse ( numSource );
		Classe cible  = this.getClasse ( numCible  );

		if ( type == null )    return "Choisir le type de la relation";
		if ( source == null )  return "Aucune classe selectionnee";
		if ( cible  == null )  return "Choisir la classe d'arrivee";
		if ( source == cible ) return "La classe d'arrivee doit etre differente de la classe de depart";

		this.lstLiens.add ( new Lien ( type, source, cible ) );
		return null;
	}

	/** M2.3 : modifier une relation (nom, type, multiplicites) */
	public String majLien ( int numLien, String nom, TypeLien type, String multSource, String multCible )
	{
		Lien lien = this.getLien ( numLien );

		if ( lien == null ) return "Aucune relation selectionnee";
		if ( type == null ) return "Choisir le type de la relation";

		nom        = Verif.enleverBlancs ( nom        );
		multSource = Verif.enleverBlancs ( multSource );
		multCible  = Verif.enleverBlancs ( multCible  );

		if ( ! nom.equals ( "" ) && ! Verif.estIdentifiant ( nom ) ) return "Nom de relation invalide";

		if ( ! Verif.estMultiplicite ( multSource ) ) return "Multiplicite de depart invalide (exemples : 1, 0..1, *, 1..*)";
		if ( ! Verif.estMultiplicite ( multCible  ) ) return "Multiplicite d'arrivee invalide (exemples : 1, 0..1, *, 1..*)";

		lien.setNom        ( nom        );
		lien.setType       ( type       );
		lien.setMultSource ( multSource );
		lien.setMultCible  ( multCible  );

		return null;
	}
}
