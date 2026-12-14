package application.metier.xml;

import java.io.FileOutputStream;

import org.jdom2.DocType;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;


/*
 * S1 / S2 : ecriture d'un Projet dans un fichier XML qui respecte la DTD.
 * C'est l'inverse de LectureXML : ce qui est lu est reecrit de la meme facon.
 */
public class EcritureXML
{
	/*=====================*/
	/*===== ECRITURE =====*/
	/*=====================*/

	// Retourne null si tout va bien, sinon le message d'erreur
	public static String ecrire(Projet projet, String fichier)
	{
		Element racine = new Element("diagramme");

		for (Classe classe : projet.getClasses())
			racine.addContent( EcritureXML.creerClasse(classe) );

		for (Relation relation : projet.getRelations())
			racine.addContent( EcritureXML.creerRelation(relation) );

		Document document = new Document(racine, new DocType("diagramme", "diagramme.dtd"));

		try
		{
			XMLOutputter sortie = new XMLOutputter(Format.getPrettyFormat());

			FileOutputStream fichierSortie = new FileOutputStream(fichier);
			sortie.output(document, fichierSortie);
			fichierSortie.close();

			return null;
		}
		catch (Exception e)
		{
			return "Ecriture impossible : " + e.getMessage();
		}
	}


	/*-----------*/
	/*  Classe   */
	/*-----------*/
	private static Element creerClasse(Classe classe)
	{
		Element eClasse = new Element("classe");

		eClasse.setAttribute("nom",        classe.getNom());
		eClasse.setAttribute("visibilite", classe.getVisibilite().getValeur());

		if (classe.getPosX() >= 0 && classe.getPosY() >= 0)
		{
			eClasse.setAttribute("position_x", "" + classe.getPosX());
			eClasse.setAttribute("position_y", "" + classe.getPosY());
		}

		// L3 : on n'ecrit que ce qui differe de la valeur par defaut ("oui")
		if (!classe.getAfficherAttributs()) eClasse.setAttribute("affiche_attributs", "non");
		if (!classe.getAfficherMethodes())  eClasse.setAttribute("affiche_methodes",  "non");

		// 1) stereotypes et proprietes
		for (String stereotype : classe.getStereotypes())
			eClasse.addContent( EcritureXML.creerTexte("stereotype", stereotype) );

		if (classe.estAbstract())             eClasse.addContent( EcritureXML.creerTexte("propriete", "abstract") );
		if (classe.estStatic())               eClasse.addContent( EcritureXML.creerTexte("propriete", "static") );
		if (classe.estFinal())                eClasse.addContent( EcritureXML.creerTexte("propriete", "leaf") );

		for (String propriete : classe.getProprietes())
			eClasse.addContent( EcritureXML.creerTexte("propriete", propriete) );

		// 2) attributs (les constantes d'une enum d'abord)
		for (ConstanteEnum constante : classe.getConstantesEnum())
		{
			Element eAttribut = new Element("attribut");

			eAttribut.setAttribute("nom",        constante.getNom());
			eAttribut.setAttribute("type",       classe.getNom());
			eAttribut.setAttribute("visibilite", "public");
			eAttribut.addContent( EcritureXML.creerTexte("propriete", "static") );
			eAttribut.addContent( EcritureXML.creerTexte("propriete", "frozen") );

			eClasse.addContent( eAttribut );
		}

		for (Attribut attribut : classe.getAttributs())
			eClasse.addContent( EcritureXML.creerAttribut(attribut) );

		// 3) methodes (les constructeurs sont des methodes qui portent le nom de la classe)
		for (Constructeur constructeur : classe.getConstructeurs())
		{
			Element eMethode = new Element("methode");

			eMethode.setAttribute("nom",        classe.getNom());
			eMethode.setAttribute("visibilite", constructeur.getVisibilite().getValeur());

			if (constructeur.getParametres().size() > 0)
				eMethode.setAttribute("parametre", EcritureXML.texteParametres(constructeur));

			eClasse.addContent( eMethode );
		}

		for (Methode methode : classe.getMethodes())
			eClasse.addContent( EcritureXML.creerMethode(methode) );

		return eClasse;
	}


	/*------------*/
	/*  Attribut  */
	/*------------*/
	private static Element creerAttribut(Attribut attribut)
	{
		Element eAttribut = new Element("attribut");

		eAttribut.setAttribute("nom",        attribut.getNom());
		eAttribut.setAttribute("type",       attribut.getType());
		eAttribut.setAttribute("visibilite", attribut.getVisibilite().getValeur());

		if (!attribut.getMultiplicite().equals("1"))
			eAttribut.setAttribute("multiplicite", attribut.getMultiplicite());

		if (!attribut.estAffiche())
			eAttribut.setAttribute("affiche", "non");

		for (String stereotype : attribut.getStereotypes())
			eAttribut.addContent( EcritureXML.creerTexte("stereotype", stereotype) );

		if (attribut.estStatic())   eAttribut.addContent( EcritureXML.creerTexte("propriete", "static") );
		if (attribut.estFinal())    eAttribut.addContent( EcritureXML.creerTexte("propriete", "frozen") );

		for (String propriete : attribut.getProprietes())
			eAttribut.addContent( EcritureXML.creerTexte("propriete", propriete) );

		return eAttribut;
	}


	/*-----------*/
	/*  Methode  */
	/*-----------*/
	private static Element creerMethode(Methode methode)
	{
		Element eMethode = new Element("methode");

		eMethode.setAttribute("nom",        methode.getNom());
		eMethode.setAttribute("type",       methode.getTypeRetour());
		eMethode.setAttribute("visibilite", methode.getVisibilite().getValeur());

		if (methode.getParametres().size() > 0)
			eMethode.setAttribute("parametre", EcritureXML.texteParametres(methode));

		if (!methode.getMultiplicite().equals("1"))
			eMethode.setAttribute("multiplicite", methode.getMultiplicite());

		if (!methode.estAffiche())
			eMethode.setAttribute("affiche", "non");

		for (String stereotype : methode.getStereotypes())
			eMethode.addContent( EcritureXML.creerTexte("stereotype", stereotype) );

		if (methode.estAbstract()) eMethode.addContent( EcritureXML.creerTexte("propriete", "abstract") );
		if (methode.estStatic())   eMethode.addContent( EcritureXML.creerTexte("propriete", "static") );
		if (methode.estFinal())    eMethode.addContent( EcritureXML.creerTexte("propriete", "leaf") );

		for (String propriete : methode.getProprietes())
			eMethode.addContent( EcritureXML.creerTexte("propriete", propriete) );

		return eMethode;
	}


	/*------------*/
	/*  Relation  */
	/*------------*/
	private static Element creerRelation(Relation relation)
	{
		Element eRelation = new Element("relation");

		if (relation.getNom() != null && !relation.getNom().isEmpty())
			eRelation.setAttribute("nom", relation.getNom());

		eRelation.setAttribute("type_relation",  relation.getType().getValeur());
		eRelation.setAttribute("classe_depart",  relation.getClasseDepart() .getNom());
		eRelation.setAttribute("classe_arrivee", relation.getClasseArrivee().getNom());

		if (relation.estVersArrivee())
			eRelation.setAttribute("sens", "vers_arrivee");

		if (relation.getMultipliciteDepart() != null && !relation.getMultipliciteDepart().isEmpty())
			eRelation.setAttribute("multiplicite_depart", relation.getMultipliciteDepart());

		if (relation.getMultipliciteArrivee() != null && !relation.getMultipliciteArrivee().isEmpty())
			eRelation.setAttribute("multiplicite_arrivee", relation.getMultipliciteArrivee());

		if (relation.getRoleDepart() != null && !relation.getRoleDepart().isEmpty())
			eRelation.setAttribute("role_depart", relation.getRoleDepart());

		if (relation.getRoleArrivee() != null && !relation.getRoleArrivee().isEmpty())
			eRelation.setAttribute("role_arrivee", relation.getRoleArrivee());

		if (relation.getClasseAssociation() != null)
			eRelation.setAttribute("classe_association", relation.getClasseAssociation().getNom());

		return eRelation;
	}


	/*----------*/
	/*  Outils  */
	/*----------*/
	// <balise>texte</balise>
	private static Element creerTexte(String balise, String texte)
	{
		Element element = new Element(balise);
		element.setText(texte);
		return element;
	}

	// "a : int, b : String" (meme format que dans le fichier XML)
	private static String texteParametres(MembreExecutable membre)
	{
		String texte = "";

		for (int i = 0; i < membre.getParametres().size(); i++)
		{
			Variable parametre = membre.getParametres().get(i);

			if (i > 0) texte += ", ";
			texte += parametre.getNom() + " : " + parametre.getType();
		}

		return texte;
	}
}
