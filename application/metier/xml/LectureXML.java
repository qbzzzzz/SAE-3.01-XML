package application.metier.xml;

import java.io.File;
import java.util.ArrayList;

import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;

import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;


public class LectureXML
{
	private ArrayList<Classe>   lstClasses;
	private ArrayList<Relation> lstRelations;


	public LectureXML(String fichier)
	{
		this.lstClasses   = new ArrayList<Classe>();
		this.lstRelations = new ArrayList<Relation>();

		try
		{
			SAXBuilder sxb      = new SAXBuilder();
			Document   document = sxb.build(new File(fichier));
			Element    racine   = document.getRootElement();

			this.lireClasses(racine);
			this.lireRelations(racine);
		}
		catch (Exception e)
		{
			System.out.println("Erreur : " + e.getMessage());
		}
	}


	public ArrayList<Classe>   getClasses()   { return this.lstClasses;   }
	public ArrayList<Relation> getRelations() { return this.lstRelations; }


	/*-----------*/
	/*  Classes  */
	/*-----------*/
	private void lireClasses(Element racine)
	{
		for (Element eClasse : racine.getChildren("classe"))
		{
			String nom = eClasse.getAttributeValue("nom");

			// interface / enum : donnes par <stereotype>
			Declaration declaration = Declaration.CLASS;
			String stereotype = eClasse.getChildText("stereotype");
			if (stereotype != null)
			{
				if (stereotype.trim().equals("interface"))   declaration = Declaration.INTERFACE;
				if (stereotype.trim().equals("enumeration")) declaration = Declaration.ENUM;
			}

			Classe c = new Classe(nom,
			                      this.lireVisibilite(eClasse, Visibilite.PUBLIC),
			                      declaration,
			                      this.aPropriete(eClasse, "abstract"),
			                      this.aPropriete(eClasse, "static"),
			                      this.aPropriete(eClasse, "leaf"));     // {leaf} = final

			this.lireAttributs(eClasse, c);
			this.lireMethodes (eClasse, c);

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

			boolean statique = this.aPropriete(eAttribut, "static");
			boolean fin      = this.aPropriete(eAttribut, "frozen") ||
			                   this.aPropriete(eAttribut, "read only");   // {frozen} = final

			Attribut a = new Attribut(new Variable(nom, type),
			                          this.lireVisibilite(eAttribut, Visibilite.PRIVATE),
			                          statique,
			                          fin);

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

			Methode m = new Methode(nom,
			                        this.lireVisibilite(eMethode, Visibilite.PUBLIC),
			                        this.lireParametres(eMethode),
			                        type,
			                        this.aPropriete(eMethode, "abstract"),
			                        this.aPropriete(eMethode, "static"),
			                        this.aPropriete(eMethode, "leaf"));

			c.getMethodes().add(m);
		}
	}

	// parametre="emprunt : Emprunt"  ou  parametre="a : int, b : String"
	private ArrayList<Variable> lireParametres(Element eMethode)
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

			this.lstRelations.add(new Relation(nom, typeRelation, cDepart, cArrivee));
		}
	}


	/*-----------*/
	/*  Outils   */
	/*-----------*/
	// Accepte "public" ou "+", "private" ou "-", "protected" ou "#", "~"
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

	// Vrai si l'element contient <propriete>nomPropriete</propriete>
	private boolean aPropriete(Element e, String nomPropriete)
	{
		for (Element ePropriete : e.getChildren("propriete"))
			if (ePropriete.getText().trim().equals(nomPropriete))
				return true;

		return false;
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
