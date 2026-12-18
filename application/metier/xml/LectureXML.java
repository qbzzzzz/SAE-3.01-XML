package application.metier.xml;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.xml.XMLConstants;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;

import application.metier.Verification;
import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;


/*
 * Lit un fichier XML conforme à la DTD : diagramme, classes, attributs, méthodes,
 * stéréotypes, propriétés et relations.
 *
 * Proprietes reconnues (le reste est garde tel quel pour etre reecrit) :
 *   classe   : abstract, static, leaf
 *   attribut : static, frozen
 *   methode  : abstract, static, leaf
 *
 * Les options d'affichage sont lues dans les attributs XML (DTD V4) :
 *   classe   : affiche_attributs="non", affiche_methodes="non"
 *   attribut, methode : affiche="non"
 */
public class LectureXML
{
	private static final Logger LOGGER = Logger.getLogger(LectureXML.class.getName());

	private static final String BALISE_STEREOTYPE = "stereotype";
	private static final String BALISE_PROPRIETE = "propriete";
	private static final String PROPRIETE_STATIC = "static";
	private static final String PREFIXE_ERREUR_CLASSE = "Classe \"";
	private static final String SEPARATEUR_ERREUR_CLASSE = "\" : ";

	// Donnees lues
	private ArrayList<Classe>   lstClasses;
	private ArrayList<Relation> lstRelations;

	private String erreur;     // null si la lecture s'est bien passee


	// Lecture du fichier
	public LectureXML(String fichier)
	{
		this.lstClasses   = new ArrayList<Classe>();
		this.lstRelations = new ArrayList<Relation>();
		this.erreur       = null;

		try
		{
			SAXBuilder sxb = new SAXBuilder();

			// Le fichier XML est lu sans charger sa DTD externe.
			sxb.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			sxb.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			sxb.setFeature("http://xml.org/sax/features/external-general-entities", false);
			sxb.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

			Document document = sxb.build(new File(fichier));
			Element  racine   = document.getRootElement();

			if ( !racine.getName().equals("diagramme") )
			{
				this.erreur = "Ce fichier ne contient pas de balise <diagramme>";
				return;
			}

			this.lireClasses(racine);
			if ( this.erreur != null ) return;

			this.lireRelations(racine);
		}
		catch (Exception e)
		{
			this.erreur = "Lecture impossible : " + e.getMessage();
		}
	}


	// Resultats de la lecture
	public List<Classe>   getClasses()   { return this.lstClasses;   }
	public List<Relation> getRelations() { return this.lstRelations; }
	public String              getErreur()    { return this.erreur;       }


	// Classes
	private void lireClasses(Element racine)
	{
		for (Element eClasse : racine.getChildren("classe"))
		{
			Classe classe = this.lireClasse(eClasse);
			if (classe == null) return;
			this.lstClasses.add(classe);
		}
	}

	private Classe lireClasse(Element eClasse)
	{
		String nom = eClasse.getAttributeValue("nom");
		String erreurNom = this.verifierNomClasse(nom);
		if (erreurNom != null)
		{
			this.erreur = erreurNom;
			return null;
		}

		Classe classe = new Classe(nom, this.lireVisibilite(eClasse, Visibilite.PUBLIC),
		                           Declaration.CLASS, false, false, false);
		List<String> stereotypes = this.lireStereotypes(eClasse);
		String erreurStereotypes = Verification.verifierStereotypesClasse(String.join(", ", stereotypes));

		if (erreurStereotypes != null)
		{
			this.erreur = this.formaterErreurClasse(nom, erreurStereotypes);
			return null;
		}

		classe.setPosX(this.lireEntier(eClasse, "position_x"));
		classe.setPosY(this.lireEntier(eClasse, "position_y"));
		classe.setAfficherAttributs(this.lireOuiNon(eClasse, "affiche_attributs"));
		classe.setAfficherMethodes(this.lireOuiNon(eClasse, "affiche_methodes"));

		for (String stereotype : stereotypes)
			classe.ajouterStereotype(stereotype);

		this.lireProprietesClasse(eClasse, classe);
		String erreurMembres = this.lireAttributs(eClasse, classe);
		if (erreurMembres == null) erreurMembres = this.lireMethodes(eClasse, classe);
		if (erreurMembres != null)
		{
			this.erreur = this.formaterErreurClasse(nom, erreurMembres);
			return null;
		}

		String erreurRegles = Verification.verifierReglesClasse(
			classe, classe.getDeclaration(), classe.getNom(), classe.estAbstract(), classe.estFinal());
		if (erreurRegles != null)
		{
			this.erreur = this.formaterErreurClasse(nom, erreurRegles);
			return null;
		}

		return classe;
	}

	private String formaterErreurClasse(String nom, String message)
	{
		return LectureXML.PREFIXE_ERREUR_CLASSE + nom + LectureXML.SEPARATEUR_ERREUR_CLASSE + message;
	}

	private String verifierNomClasse(String nom)
	{
		if (nom == null || nom.trim().isEmpty())
			return "Le nom de la classe est obligatoire";
		if (!Verification.estIdentifiant(nom))
			return "Le nom de classe \"" + nom + "\" n'est pas valide";
		if (this.chercherClasse(nom) != null)
			return "Une classe s'appelle deja " + nom;
		return null;
	}

	private List<String> lireStereotypes(Element eClasse)
	{
		ArrayList<String> stereotypes = new ArrayList<String>();
		for (Element eStereotype : eClasse.getChildren(LectureXML.BALISE_STEREOTYPE))
			stereotypes.add(eStereotype.getText().trim());
		return stereotypes;
	}

	private void lireProprietesClasse(Element eClasse, Classe classe)
	{
		for (Element ePropriete : eClasse.getChildren(LectureXML.BALISE_PROPRIETE))
		{
			String propriete = ePropriete.getText().trim();

			if ("abstract".equals(propriete))                 classe.setEstAbstract(true);
			else if (LectureXML.PROPRIETE_STATIC.equals(propriete)) classe.setEstStatic(true);
			else if ("leaf".equals(propriete))                 classe.setEstFinal(true);
			else                                                classe.getProprietes().add(propriete);
		}
	}


	// Attributs
	private String lireAttributs(Element eClasse, Classe c)
	{
		for (Element eAttribut : eClasse.getChildren("attribut"))
		{
			String messageErreur = this.lireAttribut(eAttribut, c);
			if (messageErreur != null) return messageErreur;
		}
		return null;
	}

	private String lireAttribut(Element eAttribut, Classe classe)
	{
		String nom = eAttribut.getAttributeValue("nom");
		String type = eAttribut.getAttributeValue("type", "");
		String multiplicite = eAttribut.getAttributeValue("multiplicite", "1");

		if (classe.getDeclaration() == Declaration.ENUM && type.equals(classe.getNom()))
			return this.lireConstanteEnum(classe, nom);

		String messageErreur = Verification.verifierAttribut(classe, nom, type, multiplicite, null);
		if (messageErreur != null) return messageErreur;

		Attribut attribut = new Attribut(
			new Variable(nom, type), this.lireVisibilite(eAttribut, Visibilite.PRIVATE), false, false);
		attribut.setMultiplicite(multiplicite);
		attribut.setEstAffiche(this.lireOuiNon(eAttribut, "affiche"));
		this.lireProprietesAttribut(eAttribut, attribut);

		messageErreur = Verification.verifierReglesAttribut(
			classe.getDeclaration(), attribut.getVisibilite(), attribut.estStatic(), attribut.estFinal());
		if (messageErreur != null) return messageErreur;

		classe.getAttributs().add(attribut);
		return null;
	}

	private String lireConstanteEnum(Classe classe, String nom)
	{
		if (!Verification.estIdentifiant(nom))
			return "Le nom de la constante \"" + nom + "\" n'est pas valide";
		for (ConstanteEnum constante : classe.getConstantesEnum())
			if (constante.getNom().equals(nom))
				return "La constante " + nom + " existe deja";
		classe.getConstantesEnum().add(new ConstanteEnum(nom));
		return null;
	}

	private void lireProprietesAttribut(Element eAttribut, Attribut attribut)
	{
		for (Element eStereotype : eAttribut.getChildren(LectureXML.BALISE_STEREOTYPE))
			attribut.ajouterStereotype(eStereotype.getText().trim());

		for (Element ePropriete : eAttribut.getChildren(LectureXML.BALISE_PROPRIETE))
		{
			String propriete = ePropriete.getText().trim();
			if (LectureXML.PROPRIETE_STATIC.equals(propriete)) attribut.setEstStatic(true);
			else if ("frozen".equals(propriete)) attribut.setEstFinal(true);
			else attribut.getProprietes().add(propriete);
		}
	}


	// Methodes et constructeurs
	private String lireMethodes(Element eClasse, Classe c)
	{
		for (Element eMethode : eClasse.getChildren("methode"))
		{
			String messageErreur = this.lireMethode(eMethode, c);
			if (messageErreur != null) return messageErreur;
		}
		return null;
	}

	private String lireMethode(Element eMethode, Classe classe)
	{
		String nom = eMethode.getAttributeValue("nom");
		String type = eMethode.getAttributeValue("type", "void");
		String parametres = eMethode.getAttributeValue("parametre", "");

		if (classe.getNom().equals(nom))
			return this.lireConstructeur(eMethode, classe, nom, parametres);

		String messageErreur = Verification.verifierMethode(nom, type, parametres);
		if (messageErreur != null) return messageErreur;

		Methode methode = new Methode(nom,
		                              this.lireVisibilite(eMethode, Visibilite.PUBLIC),
		                              this.lireParametres(eMethode), type, false, false, false);
		methode.setMultiplicite(eMethode.getAttributeValue("multiplicite", "1"));
		methode.setEstAffiche(this.lireOuiNon(eMethode, "affiche"));
		this.lireProprietesMethode(eMethode, methode);

		messageErreur = Verification.verifierReglesMethode(
			classe.getDeclaration(), classe.getNom(), nom, methode.getVisibilite(),
			methode.estStatic(), methode.estAbstract(), methode.estFinal());
		if (messageErreur != null) return messageErreur;

		classe.getMethodes().add(methode);
		return null;
	}

	private String lireConstructeur(Element eMethode, Classe classe, String nom, String parametres)
	{
		String messageErreur = Verification.verifierParametres(parametres);
		if (messageErreur != null) return messageErreur;

		classe.getConstructeurs().add(new Constructeur(
			nom, this.lireVisibilite(eMethode, Visibilite.PUBLIC), this.lireParametres(eMethode)));
		return null;
	}

	private void lireProprietesMethode(Element eMethode, Methode methode)
	{
		for (Element eStereotype : eMethode.getChildren(LectureXML.BALISE_STEREOTYPE))
			methode.ajouterStereotype(eStereotype.getText().trim());

		for (Element ePropriete : eMethode.getChildren(LectureXML.BALISE_PROPRIETE))
		{
			String propriete = ePropriete.getText().trim();
			if ("abstract".equals(propriete)) methode.setEstAbstract(true);
			else if (LectureXML.PROPRIETE_STATIC.equals(propriete)) methode.setEstStatic(true);
			else if ("leaf".equals(propriete)) methode.setEstFinal(true);
			else methode.getProprietes().add(propriete);
		}
	}

	// parametre="emprunt : Emprunt"  ou  parametre="a : int, b : String"
	private List<Variable> lireParametres(Element eMethode)
	{
		ArrayList<Variable> parametres = new ArrayList<Variable>();

		String texte = eMethode.getAttributeValue("parametre");
		if (texte == null || texte.trim().isEmpty())
			return parametres;

		for (String param : Verification.separerParametres(texte))
		{
			String[] morceaux = param.split(":", -1);

			String nomParam  = morceaux[0].trim();
			String typeParam = "";
			if (morceaux.length > 1)
				typeParam = morceaux[1].trim();

			parametres.add(new Variable(nomParam, typeParam));
		}

		return parametres;
	}


	// Relations
	// A appeler APRES lireClasses, sinon les classes n'existent pas encore
	private void lireRelations(Element racine)
	{
		Projet projetCourant = new Projet(this.lstClasses, this.lstRelations);
		for (Element eRelation : racine.getChildren("relation"))
		{
			String nom     = eRelation.getAttributeValue("nom", "");
			String type    = eRelation.getAttributeValue("type_relation", "");
			String depart  = eRelation.getAttributeValue("classe_depart");
			String arrivee = eRelation.getAttributeValue("classe_arrivee");

			TypeRelation typeRelation = this.chercherTypeRelation(type);
			Classe       cDepart      = this.chercherClasse(depart);
			Classe       cArrivee     = this.chercherClasse(arrivee);

			if (typeRelation == null || cDepart == null || cArrivee == null)
			{
				LectureXML.LOGGER.log(Level.WARNING, "Relation ignoree : {0} {1} -> {2}",
				                      new Object[] { type, depart, arrivee });
				continue;
			}

			Relation r = new Relation(nom, typeRelation, cDepart, cArrivee);

			r.setMultipliciteDepart ( eRelation.getAttributeValue("multiplicite_depart")  );
			r.setMultipliciteArrivee( eRelation.getAttributeValue("multiplicite_arrivee") );

			r.setVersArrivee( eRelation.getAttributeValue("sens", "bidirectionnel").equals("vers_arrivee") );
			r.setRoleDepart ( eRelation.getAttributeValue("role_depart")  );
			r.setRoleArrivee( eRelation.getAttributeValue("role_arrivee") );

			// classe-association (null si absente ou introuvable)
			String association = eRelation.getAttributeValue("classe_association");
			if (association != null)
			{
				Classe classeAssociation = this.chercherClasse(association);
				if (classeAssociation == null)
				{
					this.erreur = "Classe-association introuvable : " + association;
					return;
				}
				r.setClasseAssociation(classeAssociation);
			}

			String erreurRelation = Verification.verifierRelation(projetCourant, r, null);
			if (erreurRelation != null)
			{
				this.erreur = "Relation " + type + " " + depart + " -> " + arrivee + " : " + erreurRelation;
				return;
			}

			this.lstRelations.add(r);
			projetCourant.ajouterRelation(r);
		}
	}


	// Outils de lecture
	// Accepte "public" ou "+", "private" ou "-", "protected" ou "#", "package" ou "~"
	private Visibilite lireVisibilite(Element e, Visibilite defaut)
	{
		String texte = e.getAttributeValue("visibilite");
		if (texte == null)
			return defaut;

		for (Visibilite v : Visibilite.values())
			if (texte.equals(v.getValeur()) || texte.equals(v.getSymbole()))
				return v;

		return defaut;
	}

	// "non" -> faux, "oui" ou absent -> vrai (valeur par defaut de la DTD)
	private boolean lireOuiNon(Element e, String nomAttribut)
	{
		return !"non".equals( e.getAttributeValue(nomAttribut) );
	}

	// Lit un attribut XML entier (-1 s'il est absent ou mal ecrit)
	private int lireEntier(Element e, String nomAttribut)
	{
		String texte = e.getAttributeValue(nomAttribut);
		if (texte == null)
			return -1;

		try
		{
			return Integer.parseInt(texte.trim());
		}
		catch (NumberFormatException ex)
		{
			return -1;
		}
	}

	// "heritage" -> TypeRelation.HERITAGE  (null si le type n'existe pas)
	private TypeRelation chercherTypeRelation(String texte)
	{
		for (TypeRelation t : TypeRelation.values())
			if (t.getValeur().equals(texte))
				return t;

		return null;
	}

	// Retrouve une classe a partir de son nom (null si elle n'existe pas)
	private Classe chercherClasse(String nom)
	{
		for (Classe c : this.lstClasses)
			if (c.getNom().equals(nom))
				return c;

		return null;
	}
}
