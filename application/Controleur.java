package application;

import application.metier.architecture_donnees.enums.*;
import application.metier.architecture_donnees.*;
import application.metier.actions_realisees.*;
import application.metier.xml.*;

import application.ihm.FrameApplication;

import application.metier.Verification;
import application.metier.pdf.EcriturePDF;

import java.util.ArrayList;
import java.util.List;


public class Controleur
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/

	private Projet           projet;
	private FrameApplication ihm;
	private final Actions    actions;

	private String           fichier;      // fichier XML ouvert (null si nouveau diagramme)
	private boolean          estModifie;   // vrai s'il y a des modifications non enregistrees


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/

	public Controleur()
	{
		this.projet     = new Projet();
		this.actions    = new Actions();
		this.fichier    = null;
		this.estModifie = false;

		this.enregistrerAction();

		this.ihm     = new FrameApplication(this);
	}


	/*==================*/
	/*===== PROJET =====*/
	/*==================*/

	/*===== GETTERS =====*/

	public int     getNbClasses()   { return this.projet == null ? 0 : this.projet.getClasses().size();   }
	public int     getNbRelations() { return this.projet == null ? 0 : this.projet.getRelations().size(); }


	/*===================*/
	/*===== CLASSES =====*/
	/*===================*/

	/*===== AJOUTS ET SUPPRESSIONS =====*/

	public void supprimerClasse(int i)
	{
		this.projet.supprimerClasse( this.getClasse(i) );
		this.enregistrerAction();
		this.notifier();
	}


	/*=====================*/
	/*===== RELATIONS =====*/
	/*=====================*/

	/*===== AJOUTS ET SUPPRESSIONS =====*/

	public void supprimerRelation(int i)
	{
		this.projet.supprimerRelation( this.getRelation(i) );
		this.enregistrerAction();
		this.notifier();
	}


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/

	/*===== AJOUTS ET SUPPRESSIONS =====*/

	public void supprimerAttribut(int i, int j)
	{
		this.getClasse(i).getAttributs().remove( j );
		this.enregistrerAction();
		this.notifier();
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	/*===== AJOUTS ET SUPPRESSIONS =====*/

	public void supprimerMethode(int i, int j)
	{
		this.getClasse(i).getMethodes().remove( j );
		this.enregistrerAction();
		this.notifier();
	}


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/

	/*===== AJOUTS ET SUPPRESSIONS =====*/

	public void supprimerConstructeur(int i, int j)
	{
		this.getClasse(i).getConstructeurs().remove( j );
		this.enregistrerAction();
		this.notifier();
	}


	/*===========================*/
	/*===== CONSTANTES ENUM =====*/
	/*===========================*/

	/*===== AJOUTS ET SUPPRESSIONS =====*/

	public void supprimerConstanteEnum(int i, int j)
	{
		this.getClasse(i).getConstantesEnum().remove( j );
		this.enregistrerAction();
		this.notifier();
	}


	/*============================*/
	/*===== METHODES PRIVEES =====*/
	/*============================*/

	private Classe        getClasse(int i)   { return this.projet.getClasse(i);   }
	private Relation      getRelation(int i) { return this.projet.getRelation(i); }

	private Attribut      getAttribut(int i, int j)      { return this.getClasse(i).getAttributs().get(j);      }
	private Methode       getMethode(int i, int j)       { return this.getClasse(i).getMethodes().get(j);       }
	private Constructeur  getConstructeur(int i, int j)  { return this.getClasse(i).getConstructeurs().get(j);  }
	private ConstanteEnum getConstanteEnum(int i, int j) { return this.getClasse(i).getConstantesEnum().get(j); }

	// Previent l'IHM que le modele a change (l'IHM est null pendant sa propre creation)
	private void notifier()
	{
		if (this.ihm != null)
			this.ihm.majProjet();
	}


	/*=====================================*/
	/*===== FICHIERS (L1, S1, S2, S3) =====*/
	/*=====================================*/

	public Projet  getProjet()   { return this.projet;     }
	public String  getFichier()  { return this.fichier;    }
	public boolean estModifie()  { return this.estModifie; }

	// Nouveau diagramme vide
	public void nouveau()
	{
		this.projet     = new Projet();
		this.fichier    = null;

		this.viderHistorique();
		this.enregistrerAction();
		this.estModifie = false;

		this.ihm.majProjet();
	}

	// L1 : appelee par "Ouvrir". Retourne null si tout va bien, sinon le message d'erreur
	public String ouvrir(String fichier)
	{
		LectureXML lecture = new LectureXML(fichier);

		if ( lecture.getErreur() != null )
			return lecture.getErreur();

		this.projet  = new Projet(lecture.getClasses(), lecture.getRelations());
		this.fichier = fichier;

		// Les classes sans position_x / position_y sont placees sous les autres
		this.projet.placerClassesSansPosition();

		this.viderHistorique();
		this.enregistrerAction();
		this.estModifie = false;

		this.ihm.majProjet();
		return null;
	}

	// S1 : enregistrer dans le fichier d'origine
	public String enregistrer()
	{
		if ( this.fichier == null )
			return "Aucun fichier : utilisez \"Enregistrer sous\"";

		return this.enregistrerSous( this.fichier );
	}

	// S2 : enregistrer dans un nouveau fichier
	public String enregistrerSous(String fichier)
	{
		String erreur = EcritureXML.ecrire(this.projet, fichier);

		if ( erreur == null )
		{
			this.fichier    = fichier;
			this.estModifie = false;
			this.ihm.majProjet();
		}

		return erreur;
	}

	// S3 : l'IHM fournit la capture JPEG du diagramme, le metier ecrit le PDF
	public String exporterPdf(byte[] jpeg, int largeurImage, int hauteurImage,
	                          int largeurPage, int hauteurPage, String fichier)
	{
		EcriturePDF pdf = new EcriturePDF();

		return pdf.ecrire(jpeg, largeurImage, hauteurImage, largeurPage, hauteurPage, fichier);
	}


	/*====================================*/
	/*===== M2 / A4 : POSITIONNEMENT =====*/
	/*====================================*/

	// Pendant le glisser-deposer : on change seulement la position (pas de rafraichissement)
	public void deplacerClasse(int i, int x, int y)
	{
		this.getClasse(i).setPosX( x );
		this.getClasse(i).setPosY( y );
	}

	// Quand on relache la souris : on garde le deplacement dans l'historique
	public void finDeplacement()
	{
		this.enregistrerAction();
		this.notifier();
	}

	// A4 : disposition automatique sur une grille
	public void positionnerAutomatiquement()
	{
		this.projet.positionnerAutomatiquement();

		this.enregistrerAction();
		this.notifier();
	}


	/*==================================================*/
	/*===== A1 / M4 : CREER ET MODIFIER UNE CLASSE =====*/
	/*==================================================*/

	// Retourne null si la classe a ete creee, sinon le message d'erreur
	public String creerClasse(String nom, int x, int y)
	{
		String erreur = Verification.verifierClasse(this.projet, nom, null);
		if ( erreur != null ) return erreur;

		Classe classe = new Classe(nom);
		classe.setPosX( x );
		classe.setPosY( y );

		this.projet.ajouterClasse( classe );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	// A1 sans fenetre de saisie : la classe recoit un nom libre (Classe1, Classe2...)
	// et l'utilisateur la renomme ensuite dans le Cadre Parametrage
	public void creerClasse(int x, int y)
	{
		int numero = 1;
		while ( this.projet.getClasse("Classe" + numero) != null )
			numero++;

		this.creerClasse( "Classe" + numero, x, y );
	}

	// stereotypes : texte saisi, separe par des virgules (ex : "interface")
	public String modifierClasse(int i, String nom, Visibilite visibilite, String stereotypes,
	                             boolean estAbstract, boolean estFinal, boolean estStatic,
	                             boolean afficherAttributs, boolean afficherMethodes,
	                             int posX, int posY)
	{
		Classe classe = this.getClasse(i);

		String erreur = Verification.verifierClasse(this.projet, nom, classe);
		if ( erreur != null ) return erreur;

		if ( posX < 0 || posY < 0 ) return "La position doit etre positive";

		erreur = Verification.verifierStereotypesClasse(stereotypes);
		if ( erreur != null ) return erreur;

		Declaration declaration = Verification.declarationDepuisStereotypes(stereotypes);
		erreur = Verification.verifierReglesClasse(classe, declaration, nom, estAbstract, estFinal);
		if ( erreur != null ) return erreur;

		classe.setNom( nom );
		classe.setVisibilite( visibilite );
		classe.setEstAbstract( estAbstract );
		classe.setEstFinal( estFinal );
		classe.setEstStatic( estStatic );
		classe.setAfficherAttributs( afficherAttributs );
		classe.setAfficherMethodes( afficherMethodes );
		classe.setPosX( posX );
		classe.setPosY( posY );

		// On remplace la liste des stereotypes
		while ( classe.getNbStereotypes() > 0 )
			classe.supprimerStereotype( 0 );

		if ( stereotypes != null )
			for ( String stereotype : stereotypes.split(",") )
				if ( !stereotype.trim().isEmpty() )
					classe.ajouterStereotype( stereotype.trim() );

		this.enregistrerAction();
		this.notifier();
		return null;
	}


	/*===================================================*/
	/*===== A2 / M4 : CREER ET MODIFIER UN ATTRIBUT =====*/
	/*===================================================*/

	public String creerAttribut(int i, String nom, String type, Visibilite visibilite)
	{
		Classe classe = this.getClasse(i);

		// Dans une enumeration, on ajoute une constante (seul le nom compte)
		if ( classe.getDeclaration() == Declaration.ENUM )
		{
			if ( !Verification.estIdentifiant(nom) ) return "Le nom de la constante n'est pas valide";

			classe.getConstantesEnum().add( new ConstanteEnum(nom) );
		}
		else
		{
			String erreur = Verification.verifierAttribut(classe, nom, type, "1", null);
			if ( erreur != null ) return erreur;

			Declaration declaration = classe.getDeclaration();
			erreur = Verification.verifierReglesAttribut(
				declaration, visibilite, declaration == Declaration.INTERFACE, declaration == Declaration.INTERFACE );
			if ( erreur != null ) return erreur;

			boolean estInterface = declaration == Declaration.INTERFACE;
			classe.getAttributs().add(
				new Attribut(new Variable(nom, type), visibilite, estInterface, estInterface) );
		}

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	// A2 sans fenetre de saisie : attribut1 : int (ou CONSTANTE1 dans une enumeration).
	public void creerAttribut(int i)
	{
		Classe classe = this.getClasse(i);
		int    numero = 1;

		if ( classe.getDeclaration() == Declaration.ENUM )
		{
			while ( this.nomConstanteUtilise(classe, "CONSTANTE" + numero) ) numero++;
			this.creerAttribut( i, "CONSTANTE" + numero, "", Visibilite.PUBLIC );
		}
		else if ( classe.getDeclaration() == Declaration.INTERFACE )
		{
			while ( this.nomAttributUtilise(classe, "attribut" + numero) ) numero++;
			this.creerAttribut( i, "attribut" + numero, "int", Visibilite.PUBLIC );
		}
		else
		{
			while ( this.nomAttributUtilise(classe, "attribut" + numero) ) numero++;
			this.creerAttribut( i, "attribut" + numero, "int", Visibilite.PRIVATE );
		}
	}

	private boolean nomAttributUtilise(Classe classe, String nom)
	{
		for ( Attribut attribut : classe.getAttributs() )
			if ( attribut.getNom().equals(nom) ) return true;
		return false;
	}

	private boolean nomConstanteUtilise(Classe classe, String nom)
	{
		for ( ConstanteEnum constante : classe.getConstantesEnum() )
			if ( constante.getNom().equals(nom) ) return true;
		return false;
	}

	public String modifierAttribut(int i, int j, String nom, String type, Visibilite visibilite,
	                               String multiplicite, boolean estStatic, boolean estFinal, boolean estAffiche)
	{
		Classe   classe   = this.getClasse(i);
		Attribut attribut = this.getAttribut(i, j);

		String erreur = Verification.verifierAttribut(classe, nom, type, multiplicite, attribut);
		if ( erreur != null ) return erreur;

		erreur = Verification.verifierReglesAttribut(
			classe.getDeclaration(), visibilite, estStatic, estFinal );
		if ( erreur != null ) return erreur;

		if ( multiplicite.isEmpty() ) multiplicite = "1";

		attribut.setNom( nom );
		attribut.setType( type );
		attribut.setVisibilite( visibilite );
		attribut.setMultiplicite( multiplicite );
		attribut.setEstStatic( estStatic );
		attribut.setEstFinal( estFinal );
		attribut.setEstAffiche( estAffiche );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	public String modifierConstanteEnum(int i, int j, String nom)
	{
		if ( !Verification.estIdentifiant(nom) ) return "Le nom de la constante n'est pas valide";

		this.getConstanteEnum(i, j).setNom( nom );

		this.enregistrerAction();
		this.notifier();
		return null;
	}


	/*===================================================*/
	/*===== A2 / M4 : CREER ET MODIFIER UNE METHODE =====*/
	/*===================================================*/

	// parametres : texte "a : int, b : String"
	public String creerMethode(int i, String nom, String typeRetour, Visibilite visibilite, String parametres)
	{
		String erreur = Verification.verifierMethode(nom, typeRetour, parametres);
		if ( erreur != null ) return erreur;

		Classe classe = this.getClasse(i);

		// Une methode qui porte le nom de la classe est un constructeur
		if ( nom.equals(classe.getNom()) )
		{
			erreur = Verification.verifierReglesConstructeur(classe.getDeclaration(), visibilite);
			if ( erreur != null ) return erreur;

			classe.getConstructeurs().add( new Constructeur(nom, visibilite, Controleur.lireParametres(parametres)) );
		}
		else
		{
			boolean estAbstract = classe.getDeclaration() == Declaration.INTERFACE;
			erreur = Verification.verifierReglesMethode(
				classe.getDeclaration(), classe.getNom(), nom, visibilite, false, estAbstract, false );
			if ( erreur != null ) return erreur;

			classe.getMethodes().add( new Methode(nom, visibilite, Controleur.lireParametres(parametres),
			                                      typeRetour, estAbstract, false, false) );
		}

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	// A2 sans fenetre de saisie : methode1()
	public void creerMethode(int i)
	{
		Classe classe = this.getClasse(i);
		int    numero = 1;

		boolean utilise = true;
		while ( utilise )
		{
			utilise = false;
			for ( Methode methode : classe.getMethodes() )
				if ( methode.getNom().equals("methode" + numero) ) utilise = true;

			if ( utilise ) numero++;
		}

		this.creerMethode( i, "methode" + numero, "void", Visibilite.PUBLIC, "" );
	}

	public String modifierMethode(int i, int j, String nom, String typeRetour, Visibilite visibilite,
	                              String parametres, boolean estStatic, boolean estAbstract,
	                              boolean estFinal, boolean estAffiche)
	{
		String erreur = Verification.verifierMethode(nom, typeRetour, parametres);
		if ( erreur != null ) return erreur;

		Methode methode = this.getMethode(i, j);
		Classe classe = this.getClasse(i);

		erreur = Verification.verifierReglesMethode(
			classe.getDeclaration(), classe.getNom(), nom, visibilite, estStatic, estAbstract, estFinal );
		if ( erreur != null ) return erreur;

		methode.setNom( nom );
		methode.setTypeRetour( typeRetour );
		methode.setVisibilite( visibilite );
		methode.setEstStatic( estStatic );
		methode.setEstAbstract( estAbstract );
		methode.setEstFinal( estFinal );
		methode.setEstAffiche( estAffiche );

		// On remplace les parametres
		while ( methode.getParametres().size() > 0 )
			methode.supprimerParametre( 0 );

		for ( Variable parametre : Controleur.lireParametres(parametres) )
			methode.ajouterParametre( parametre );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	public String modifierConstructeur(int i, int j, Visibilite visibilite, String parametres)
	{
		String erreur = Verification.verifierParametres(parametres);
		if ( erreur != null ) return erreur;

		Classe classe = this.getClasse(i);
		Constructeur constructeur = this.getConstructeur(i, j);

		erreur = Verification.verifierReglesConstructeur(classe.getDeclaration(), visibilite);
		if ( erreur != null ) return erreur;

		constructeur.setVisibilite( visibilite );

		while ( constructeur.getParametres().size() > 0 )
			constructeur.supprimerParametre( 0 );

		for ( Variable parametre : Controleur.lireParametres(parametres) )
			constructeur.ajouterParametre( parametre );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	// "a : int, b : String"  ->  liste de Variable
	public static List<Variable> lireParametres(String texte)
	{
		ArrayList<Variable> parametres = new ArrayList<Variable>();

		if ( texte == null || texte.trim().isEmpty() ) return parametres;

		for ( String parametre : texte.split(",") )
		{
			String[] morceaux = parametre.split(":");

			String type = "";
			if ( morceaux.length > 1 ) type = morceaux[1].trim();

			parametres.add( new Variable(morceaux[0].trim(), type) );
		}

		return parametres;
	}

	// liste de Variable  ->  "a : int, b : String"
	public static String texteParametres(List<Variable> parametres)
	{
		String texte = "";

		for ( int i = 0; i < parametres.size(); i++ )
		{
			if ( i > 0 ) texte += ", ";
			texte += parametres.get(i).getNom() + " : " + parametres.get(i).getType();
		}

		return texte;
	}


	/*===============================================*/
	/*===== A3 / M4 : CREER ET MODIFIER UN LIEN =====*/
	/*===============================================*/

	// iAssociation : indice de la classe-association (-1 : aucune)
	public String creerRelation(String nom, TypeRelation type, int iDepart, int iArrivee,
	                            String multDepart, String multArrivee, boolean versArrivee,
	                            String roleDepart, String roleArrivee, int iAssociation)
	{
		Relation relation = new Relation(nom, type, null, null);

		String erreur = this.remplirRelation( relation, true, nom, type, iDepart, iArrivee, multDepart, multArrivee,
		                                      versArrivee, roleDepart, roleArrivee, iAssociation );
		if ( erreur != null ) return erreur;

		this.projet.ajouterRelation( relation );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	public String modifierRelation(int i, String nom, TypeRelation type, int iDepart, int iArrivee,
	                               String multDepart, String multArrivee, boolean versArrivee,
	                               String roleDepart, String roleArrivee, int iAssociation)
	{
		String erreur = this.remplirRelation( this.getRelation(i), false, nom, type, iDepart, iArrivee, multDepart,
		                                      multArrivee, versArrivee, roleDepart, roleArrivee, iAssociation );
		if ( erreur != null ) return erreur;

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	// Verifie les valeurs puis les met dans la relation (rien n'est change en cas d'erreur)
	private String remplirRelation(Relation relation, boolean estNouvelle, String nom, TypeRelation type,
	                               int iDepart, int iArrivee, String multDepart, String multArrivee,
	                               boolean versArrivee, String roleDepart, String roleArrivee, int iAssociation)
	{
		Classe depart      = iDepart      < 0 ? null : this.getClasse(iDepart);
		Classe arrivee     = iArrivee     < 0 ? null : this.getClasse(iArrivee);
		Classe association = iAssociation < 0 ? null : this.getClasse(iAssociation);

		Relation relationModifiee = estNouvelle ? null : relation;

		String erreur = Verification.verifierRelation(this.projet, type, depart, arrivee, multDepart, multArrivee,
		                                              roleDepart, roleArrivee, association, relationModifiee);
		if ( erreur != null ) return erreur;

		relation.setNom( nom );
		relation.setType( type );
		relation.setClasseDepart( depart );
		relation.setClasseArrivee( arrivee );
		relation.setMultipliciteDepart ( multDepart  );
		relation.setMultipliciteArrivee( multArrivee );
		relation.setVersArrivee( versArrivee );
		relation.setRoleDepart ( roleDepart  );
		relation.setRoleArrivee( roleArrivee );
		relation.setClasseAssociation( association );

		return null;
	}

	// M4 : changer le sens d'un lien (on echange depart et arrivee)
	public void inverserRelation(int i)
	{
		Relation relation = this.getRelation(i);

		Classe depart     = relation.getClasseDepart();
		String multDepart = relation.getMultipliciteDepart();

		relation.setClasseDepart( relation.getClasseArrivee() );
		relation.setMultipliciteDepart( relation.getMultipliciteArrivee() );
		relation.setClasseArrivee( depart );
		relation.setMultipliciteArrivee( multDepart );

		String roleDepart = relation.getRoleDepart();
		relation.setRoleDepart ( relation.getRoleArrivee() );
		relation.setRoleArrivee( roleDepart );

		this.enregistrerAction();
		this.notifier();
	}


	/*======================*/
	/*===== HISTORIQUE =====*/
	/*======================*/

	/*===== GETTERS =====*/
	public boolean peutAnnuler()  { return this.actions.peutAnnuler();  }
	public boolean peutRetablir() { return this.actions.peutRetablir(); }


	/*===== METHODES =====*/
	public void enregistrerAction()
	{
		this.actions.ajouterAction( new Action(this.projet) );

		if ( this.actions.getNbActions() > 1 ) this.estModifie = true;
	}
	public void viderHistorique()   { this.actions.vider();                                  }

	public void annuler()
	{
		Action act = this.actions.annuler();

		if ( act != null )
		{
			this.projet     = act.getProjet();
			this.estModifie = true;
			this.ihm.majProjet();
		}
	}

	public void retablir()
	{
		Action act = this.actions.retablir();

		if ( act != null )
		{
			this.projet     = act.getProjet();
			this.estModifie = true;
			this.ihm.majProjet();
		}
	}


	/*================*/
	/*===== MAIN =====*/
	/*================*/

	public static void main(String[] a)
	{
		new Controleur();
	}
}
