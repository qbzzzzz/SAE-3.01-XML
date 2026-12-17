package application.metier.xml;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;

import application.metier.Verification;
import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;


/*
 * L1 : lecture d'un fichier XML qui respecte la DTD (diagramme, classe, attribut,
 * methode, stereotype, propriete, relation).
 *
 * Proprietes reconnues (le reste est garde tel quel pour etre reecrit) :
 *   classe   : abstract, static, leaf
 *   attribut : static, frozen
 *   methode  : abstract, static, leaf
 *
 * L3 : l'option d'affichage est lue dans les attributs XML (DTD V4)
 *   classe   : affiche_attributs="non", affiche_methodes="non"
 *   attribut, methode : affiche="non"
 */
public class LectureXML
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private ArrayList<Classe>   lstClasses;
	private ArrayList<Relation> lstRelations;

	private String erreur;     // null si la lecture s'est bien passee


	/*========================*/
	/*===== CONSTRUCTEUR =====*/
	/*========================*/
	public LectureXML(String fichier)
	{
		this.lstClasses   = new ArrayList<Classe>();
		this.lstRelations = new ArrayList<Relation>();
		this.erreur       = null;

		try
		{
			SAXBuilder sxb = new SAXBuilder();

			// On ne va pas chercher le fichier .dtd : le XML est suppose valide (P2)
			sxb.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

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


	/*===================*/
	/*===== GETTERS =====*/
	/*===================*/
	public List<Classe>   getClasses()   { return this.lstClasses;   }
	public List<Relation> getRelations() { return this.lstRelations; }
	public String              getErreur()    { return this.erreur;       }


	/*-----------*/
	/*  Classes  */
	/*-----------*/
	private void lireClasses(Element racine)
	{
		for (Element eClasse : racine.getChildren("classe"))
		{
			String nom = eClasse.getAttributeValue("nom");

			Classe c = new Classe(nom,
			                      this.lireVisibilite(eClasse, Visibilite.PUBLIC),
			                      Declaration.CLASS,
			                      false, false, false);

			ArrayList<String> stereotypes = new ArrayList<String>();
			for (Element eStereotype : eClasse.getChildren("stereotype"))
				stereotypes.add( eStereotype.getText().trim() );

			String erreur = Verification.verifierStereotypesClasse(String.join(", ", stereotypes));
			if ( erreur != null )
			{
				this.erreur = "Classe \"" + nom + "\" : " + erreur;
				return;
			}

			// Position (x, y) : -1 si elle n'est pas donnee
			c.setPosX( this.lireEntier(eClasse, "position_x") );
			c.setPosY( this.lireEntier(eClasse, "position_y") );

			// L3 : affichage des compartiments
			c.setAfficherAttributs( this.lireOuiNon(eClasse, "affiche_attributs") );
			c.setAfficherMethodes ( this.lireOuiNon(eClasse, "affiche_methodes")  );

			// Tous les stereotypes : interface, enumeration, ...
			for (String stereotype : stereotypes)
				c.ajouterStereotype( stereotype );

			// Les proprietes
			for (Element ePropriete : eClasse.getChildren("propriete"))
			{
				String propriete = ePropriete.getText().trim();

				if      (propriete.equals("abstract"))          c.setEstAbstract(true);
				else if (propriete.equals("static"))            c.setEstStatic(true);
				else if (propriete.equals("leaf"))              c.setEstFinal(true);      // {leaf} = final
				else                                            c.getProprietes().add(propriete);
			}

			this.lireAttributs(eClasse, c);
			this.lireMethodes (eClasse, c);

			erreur = Verification.verifierReglesClasse(
				c, c.getDeclaration(), c.getNom(), c.estAbstract(), c.estFinal() );
			if ( erreur != null )
			{
				this.erreur = "Classe \"" + nom + "\" : " + erreur;
				return;
			}

			this.lstClasses.add(c);
		}
	}


	/*-------------*/
	/*  Attributs  */
	/*-------------*/
	private void lireAttributs(Element eClasse, Classe c)
	{
		for (Element eAttribut : eClasse.getChildren("attribut"))
		{
			String nom  = eAttribut.getAttributeValue("nom");
			String type = eAttribut.getAttributeValue("type", "");

			// Dans une enum, les attributs du type de l'enum sont ses constantes
			if (c.getDeclaration() == Declaration.ENUM && type.equals(c.getNom()))
			{
				c.getConstantesEnum().add(new ConstanteEnum(nom));
				continue;
			}

			Attribut a = new Attribut(new Variable(nom, type),
			                          this.lireVisibilite(eAttribut, Visibilite.PRIVATE),
			                          false,
			                          false);

			a.setMultiplicite( eAttribut.getAttributeValue("multiplicite", "1") );
			a.setEstAffiche  ( this.lireOuiNon(eAttribut, "affiche") );

			for (Element eStereotype : eAttribut.getChildren("stereotype"))
				a.ajouterStereotype( eStereotype.getText().trim() );

			for (Element ePropriete : eAttribut.getChildren("propriete"))
			{
				String propriete = ePropriete.getText().trim();

				if      (propriete.equals("static")) a.setEstStatic(true);
				else if (propriete.equals("frozen")) a.setEstFinal(true);     // {frozen} = final
				else                                 a.getProprietes().add(propriete);
			}

			c.getAttributs().add(a);
		}
	}


	/*------------*/
	/*  Methodes  */
	/*------------*/
	private void lireMethodes(Element eClasse, Classe c)
	{
		for (Element eMethode : eClasse.getChildren("methode"))
		{
			String nom  = eMethode.getAttributeValue("nom");
			String type = eMethode.getAttributeValue("type", "void");

			// Une methode qui porte le nom de la classe est un constructeur
			if (nom.equals(c.getNom()))
			{
				Constructeur constructeur = new Constructeur(nom,
				                                             this.lireVisibilite(eMethode, Visibilite.PUBLIC),
				                                             this.lireParametres(eMethode));
				c.getConstructeurs().add(constructeur);
				continue;
			}

			Methode m = new Methode(nom,
			                        this.lireVisibilite(eMethode, Visibilite.PUBLIC),
			                        this.lireParametres(eMethode),
			                        type,
			                        false, false, false);

			m.setMultiplicite( eMethode.getAttributeValue("multiplicite", "1") );
			m.setEstAffiche  ( this.lireOuiNon(eMethode, "affiche") );

			for (Element eStereotype : eMethode.getChildren("stereotype"))
				m.ajouterStereotype( eStereotype.getText().trim() );

			for (Element ePropriete : eMethode.getChildren("propriete"))
			{
				String propriete = ePropriete.getText().trim();

				if      (propriete.equals("abstract")) m.setEstAbstract(true);
				else if (propriete.equals("static"))   m.setEstStatic(true);
				else if (propriete.equals("leaf"))     m.setEstFinal(true);
				else                                   m.getProprietes().add(propriete);
			}

			c.getMethodes().add(m);
		}
	}

	// parametre="emprunt : Emprunt"  ou  parametre="a : int, b : String"
	private List<Variable> lireParametres(Element eMethode)
	{
		ArrayList<Variable> parametres = new ArrayList<Variable>();

		String texte = eMethode.getAttributeValue("parametre");
		if (texte == null || texte.trim().isEmpty())
			return parametres;

		for (String param : texte.split(","))
		{
			String[] morceaux = param.split(":");

			String nomParam  = morceaux[0].trim();
			String typeParam = "";
			if (morceaux.length > 1)
				typeParam = morceaux[1].trim();

			parametres.add(new Variable(nomParam, typeParam));
		}

		return parametres;
	}


	/*-------------*/
	/*  Relations  */
	/*-------------*/
	// A appeler APRES lireClasses, sinon les classes n'existent pas encore
	private void lireRelations(Element racine)
	{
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
				System.out.println("Relation ignoree : " + type + " " + depart + " -> " + arrivee);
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
				r.setClasseAssociation( this.chercherClasse(association) );

			this.lstRelations.add(r);
		}
	}


	/*-----------*/
	/*  Outils   */
	/*-----------*/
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
