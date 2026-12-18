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
	private static final String PREFIXE_ATTRIBUT = "attribut";


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private Projet                 projet;
	private final FrameApplication ihm;
	private final Actions          actions;

	private String  fichier;       // Fichier XML ouvert, ou null pour un nouveau diagramme
	private boolean estModifie;    // Indique si le diagramme a ete modifie
	private boolean lectureSeule;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public Controleur()
	{
		this.projet       = new Projet();
		this.actions      = new Actions();
		this.fichier      = null;
		this.estModifie   = false;
		this.lectureSeule = false;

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


	/*==================*/
	/*===== FICHIERS =====*/
	/*==================*/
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

	// Charge un fichier XML ; retourne null si la lecture reussit.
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

	public String enregistrer()
	{
		if ( this.fichier == null )
			return "Aucun fichier : utilisez \"Enregistrer sous\"";

		return this.enregistrerSous( this.fichier );
	}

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

	public String exporterPdf(byte[] jpeg, int largeurImage, int hauteurImage,
	                          int largeurPage, int hauteurPage, String fichier)
	{
		EcriturePDF pdf = new EcriturePDF();

		return pdf.ecrire(jpeg, largeurImage, hauteurImage, largeurPage, hauteurPage, fichier);
	}


	/*=================================*/
	/*===== POSITIONNEMENT AUTO =====*/
	/*=================================*/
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

	// Dispose les classes sur une grille sans les faire se chevaucher.
	public void positionnerAutomatiquement()
	{
		this.projet.positionnerAutomatiquement();

		this.enregistrerAction();
		this.notifier();
	}


	/*=============================*/
	/*===== CLASSES =====*/
	/*=============================*/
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

	// Cree une classe avec le premier nom disponible.
	public void creerClasse(int x, int y)
	{
		int numero = 1;
		while ( this.projet.getClasse("Classe" + numero) != null )
			numero++;

		this.creerClasse( "Classe" + numero, x, y );
	}

	public String modifierClasse(int i, Classe modification)
	{
		Classe classe = this.getClasse(i);

		String erreur = Verification.verifierClasse(this.projet, modification.getNom(), classe);
		if ( erreur != null ) return erreur;

		if ( modification.getPosX() < 0 || modification.getPosY() < 0 )
			return "La position doit etre positive";

		String stereotypes = String.join(", ", modification.getStereotypes());
		erreur = Verification.verifierStereotypesClasse(stereotypes);
		if ( erreur != null ) return erreur;

		erreur = Verification.verifierReglesClasse(classe, modification.getDeclaration(),
		                                           modification.getNom(), modification.estAbstract(),
		                                           modification.estFinal());
		if ( erreur != null ) return erreur;

		classe.setNom( modification.getNom() );
		classe.setVisibilite( modification.getVisibilite() );
		classe.setEstAbstract( modification.estAbstract() );
		classe.setEstFinal( modification.estFinal() );
		classe.setEstStatic( modification.estStatic() );
		classe.setAfficherAttributs( modification.getAfficherAttributs() );
		classe.setAfficherMethodes( modification.getAfficherMethodes() );
		classe.setPosX( modification.getPosX() );
		classe.setPosY( modification.getPosY() );

		// On remplace la liste des stereotypes
		while ( classe.getNbStereotypes() > 0 )
			classe.supprimerStereotype( 0 );

		for ( String stereotype : modification.getStereotypes() )
			if ( !stereotype.trim().isEmpty() )
				classe.ajouterStereotype( stereotype.trim() );

		this.enregistrerAction();
		this.notifier();
		return null;
	}


	/*==============================*/
	/*===== ATTRIBUTS =====*/
	/*==============================*/
	public String creerAttribut(int i, String nom, String type, Visibilite visibilite)
	{
		Classe classe = this.getClasse(i);

		// Dans une enumeration, on ajoute une constante (seul le nom compte)
		if ( classe.getDeclaration() == Declaration.ENUM )
		{
			if ( !Verification.estIdentifiant(nom) ) return "Le nom de la constante n'est pas valide";
			if ( this.nomConstanteUtilise(classe, nom) ) return "La constante " + nom + " existe deja";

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

	// Cree un attribut ou une constante avec le premier nom disponible.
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
			while ( this.nomAttributUtilise(classe, Controleur.PREFIXE_ATTRIBUT + numero) ) numero++;
			this.creerAttribut( i, Controleur.PREFIXE_ATTRIBUT + numero, "int", Visibilite.PUBLIC );
		}
		else
		{
			while ( this.nomAttributUtilise(classe, Controleur.PREFIXE_ATTRIBUT + numero) ) numero++;
			this.creerAttribut( i, Controleur.PREFIXE_ATTRIBUT + numero, "int", Visibilite.PRIVATE );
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

	public String modifierAttribut(int i, int j, Attribut modification)
	{
		Classe   classe   = this.getClasse(i);
		Attribut attribut = this.getAttribut(i, j);

		String erreur = Verification.verifierAttribut(classe, modification.getNom(), modification.getType(),
		                                              modification.getMultiplicite(), attribut);
		if ( erreur != null ) return erreur;

		erreur = Verification.verifierReglesAttribut(
			classe.getDeclaration(), modification.getVisibilite(), modification.estStatic(), modification.estFinal() );
		if ( erreur != null ) return erreur;

		String multiplicite = modification.getMultiplicite();
		if ( multiplicite == null || multiplicite.isEmpty() ) multiplicite = "1";

		attribut.setNom( modification.getNom() );
		attribut.setType( modification.getType() );
		attribut.setVisibilite( modification.getVisibilite() );
		attribut.setMultiplicite( multiplicite );
		attribut.setEstStatic( modification.estStatic() );
		attribut.setEstFinal( modification.estFinal() );
		attribut.setEstAffiche( modification.estAffiche() );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	public String modifierConstanteEnum(int i, int j, String nom)
	{
		if ( !Verification.estIdentifiant(nom) ) return "Le nom de la constante n'est pas valide";

		Classe classe = this.getClasse(i);
		for (int indice = 0; indice < classe.getConstantesEnum().size(); indice++)
			if (indice != j && classe.getConstantesEnum().get(indice).getNom().equals(nom))
				return "La constante " + nom + " existe deja";

		this.getConstanteEnum(i, j).setNom(nom);

		this.enregistrerAction();
		this.notifier();
		return null;
	}


	/*=============================*/
	/*===== METHODES =====*/
	/*=============================*/
	// Le texte des parametres suit le format « nom : type ».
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

	// Cree une methode avec le premier nom disponible.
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

	public String modifierMethode(int i, int j, Methode modification, String parametres)
	{
		String erreur = Verification.verifierMethode(modification.getNom(), modification.getTypeRetour(),
		                                             parametres);
		if ( erreur != null ) return erreur;

		Methode methode = this.getMethode(i, j);
		Classe classe = this.getClasse(i);

		erreur = Verification.verifierReglesMethode(
			classe.getDeclaration(), classe.getNom(), modification.getNom(), modification.getVisibilite(),
			modification.estStatic(), modification.estAbstract(), modification.estFinal() );
		if ( erreur != null ) return erreur;

		methode.setNom( modification.getNom() );
		methode.setTypeRetour( modification.getTypeRetour() );
		methode.setVisibilite( modification.getVisibilite() );
		methode.setEstStatic( modification.estStatic() );
		methode.setEstAbstract( modification.estAbstract() );
		methode.setEstFinal( modification.estFinal() );
		methode.setEstAffiche( modification.estAffiche() );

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

		for ( String parametre : Verification.separerParametres(texte) )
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
		StringBuilder texte = new StringBuilder();

		for ( int i = 0; i < parametres.size(); i++ )
		{
			if ( i > 0 ) texte.append(", ");
			texte.append(parametres.get(i).getNom()).append(" : ").append(parametres.get(i).getType());
		}

		return texte.toString();
	}


	/*=============================*/
	/*===== RELATIONS =====*/
	/*=============================*/
	public String creerRelation(Relation saisie)
	{
		if (saisie == null) return "Le lien est invalide";
		Relation relation = new Relation(saisie.getNom(), saisie.getType(), null, null);

		String erreur = this.remplirRelation(relation, saisie, null);
		if ( erreur != null ) return erreur;

		this.projet.ajouterRelation( relation );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	public String modifierRelation(int i, Relation saisie)
	{
		Relation relation = this.getRelation(i);
		String erreur = this.remplirRelation(relation, saisie, relation);
		if ( erreur != null ) return erreur;

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	// Valide les donnees avant de modifier la relation.
	private String remplirRelation(Relation cible, Relation saisie, Relation relationModifiee)
	{
		String erreur = Verification.verifierRelation(this.projet, saisie, relationModifiee);
		if ( erreur != null ) return erreur;

		cible.setNom( saisie.getNom() );
		cible.setType( saisie.getType() );
		cible.setClasseDepart( saisie.getClasseDepart() );
		cible.setClasseArrivee( saisie.getClasseArrivee() );
		cible.setMultipliciteDepart ( saisie.getMultipliciteDepart()  );
		cible.setMultipliciteArrivee( saisie.getMultipliciteArrivee() );
		cible.setVersArrivee( saisie.estVersArrivee() );
		cible.setRoleDepart ( saisie.getRoleDepart()  );
		cible.setRoleArrivee( saisie.getRoleArrivee() );
		cible.setClasseAssociation( saisie.getClasseAssociation() );

		return null;
	}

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
		boolean modificationProjet = this.actions.getNbActions() > 0;
		this.actions.ajouterAction(
			new Action(this.projet, this.lectureSeule, modificationProjet) );

		if ( modificationProjet ) this.estModifie = true;
	}
	public void viderHistorique()   { this.actions.vider();                                  }

	public void changerVue(boolean lectureSeule)
	{
		if (this.lectureSeule == lectureSeule) return;

		this.lectureSeule = lectureSeule;
		this.actions.ajouterAction(new Action(this.projet, lectureSeule, false));
		this.ihm.appliquerModeLecture(lectureSeule);
	}

	public void annuler()
	{
		Action actionAnnulee = this.actions.getActionActuelle();
		Action act = this.actions.annuler();

		if ( act != null )
		{
			this.projet     = act.getProjet();
			this.lectureSeule = act.isLectureSeule();
			if (actionAnnulee != null && actionAnnulee.estModificationProjet()) this.estModifie = true;
			this.ihm.appliquerModeLecture(this.lectureSeule);
			this.ihm.majProjet();
		}
	}

	public void retablir()
	{
		Action actionRetablie = this.actions.getActionSuivante();
		Action act = this.actions.retablir();

		if ( act != null )
		{
			this.projet     = act.getProjet();
			this.lectureSeule = act.isLectureSeule();
			if (actionRetablie != null && actionRetablie.estModificationProjet()) this.estModifie = true;
			this.ihm.appliquerModeLecture(this.lectureSeule);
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
