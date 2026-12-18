package application.metier.xml;

import java.io.FileOutputStream;
import java.io.IOException;

import org.jdom2.DocType;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

import application.metier.architecture_donnees.*;


/*
 * Écrit un projet dans un fichier XML conforme à la DTD.
 * C'est l'inverse de LectureXML : ce qui est lu est reecrit de la meme facon.
 */
public class EcritureXML
{
	private static final String ATTR_VISIBILITE = "visibilite";
	private static final String BALISE_STEREOTYPE = "stereotype";
	private static final String BALISE_PROPRIETE = "propriete";
	private static final String PROPRIETE_STATIC = "static";

	private EcritureXML() {}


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

			try (FileOutputStream fichierSortie = new FileOutputStream(fichier))
			{
				sortie.output(document, fichierSortie);
			}

			return null;
		}
		catch (IOException e)
		{
			return "Ecriture impossible : " + e.getMessage();
		}
	}

	/*===== CLASSE =====*/
	private static Element creerClasse(Classe classe)
	{
		Element eClasse = new Element("classe");

		eClasse.setAttribute("nom",        classe.getNom());
		eClasse.setAttribute(EcritureXML.ATTR_VISIBILITE, classe.getVisibilite().getValeur());

		if (classe.getPosX() >= 0 && classe.getPosY() >= 0)
		{
			eClasse.setAttribute("position_x", "" + classe.getPosX());
			eClasse.setAttribute("position_y", "" + classe.getPosY());
		}

		// N'ecrit que les options qui different de la valeur par defaut.
		if (!classe.getAfficherAttributs()) eClasse.setAttribute("affiche_attributs", "non");
		if (!classe.getAfficherMethodes())  eClasse.setAttribute("affiche_methodes",  "non");

		/*===== STEREOTYPES ET PROPRIETES =====*/
		for (String stereotype : classe.getStereotypes())
			eClasse.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_STEREOTYPE, stereotype) );

		if (classe.estAbstract())             eClasse.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, "abstract") );
		if (classe.estStatic())               eClasse.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, EcritureXML.PROPRIETE_STATIC) );
		if (classe.estFinal())                eClasse.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, "leaf") );

		for (String propriete : classe.getProprietes())
			eClasse.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, propriete) );

		/*===== ATTRIBUTS ET CONSTANTES =====*/
		for (ConstanteEnum constante : classe.getConstantesEnum())
		{
			Element eAttribut = new Element("attribut");

			eAttribut.setAttribute("nom",        constante.getNom());
			eAttribut.setAttribute("type",       classe.getNom());
			eAttribut.setAttribute(EcritureXML.ATTR_VISIBILITE, "public");
			eAttribut.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, EcritureXML.PROPRIETE_STATIC) );
			eAttribut.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, "frozen") );

			eClasse.addContent( eAttribut );
		}

		for (Attribut attribut : classe.getAttributs())
			eClasse.addContent( EcritureXML.creerAttribut(attribut) );

		/*===== CONSTRUCTEURS ET METHODES =====*/
		for (Constructeur constructeur : classe.getConstructeurs())
		{
			Element eMethode = new Element("methode");

			eMethode.setAttribute("nom",        classe.getNom());
			eMethode.setAttribute(EcritureXML.ATTR_VISIBILITE, constructeur.getVisibilite().getValeur());

			if (constructeur.getParametres().size() > 0)
				eMethode.setAttribute("parametre", EcritureXML.texteParametres(constructeur));

			eClasse.addContent( eMethode );
		}

		for (Methode methode : classe.getMethodes())
			eClasse.addContent( EcritureXML.creerMethode(methode) );

		return eClasse;
	}

	/*===== ATTRIBUT =====*/
	private static Element creerAttribut(Attribut attribut)
	{
		Element eAttribut = new Element("attribut");

		eAttribut.setAttribute("nom",        attribut.getNom());
		eAttribut.setAttribute("type",       attribut.getType());
		eAttribut.setAttribute(EcritureXML.ATTR_VISIBILITE, attribut.getVisibilite().getValeur());

		if (!attribut.getMultiplicite().equals("1"))
			eAttribut.setAttribute("multiplicite", attribut.getMultiplicite());

		if (!attribut.estAffiche())
			eAttribut.setAttribute("affiche", "non");

		for (String stereotype : attribut.getStereotypes())
			eAttribut.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_STEREOTYPE, stereotype) );

		if (attribut.estStatic())   eAttribut.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, EcritureXML.PROPRIETE_STATIC) );
		if (attribut.estFinal())    eAttribut.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, "frozen") );

		for (String propriete : attribut.getProprietes())
			eAttribut.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, propriete) );

		return eAttribut;
	}

	/*===== METHODE =====*/
	private static Element creerMethode(Methode methode)
	{
		Element eMethode = new Element("methode");

		eMethode.setAttribute("nom",        methode.getNom());
		eMethode.setAttribute("type",       methode.getTypeRetour());
		eMethode.setAttribute(EcritureXML.ATTR_VISIBILITE, methode.getVisibilite().getValeur());

		if (methode.getParametres().size() > 0)
			eMethode.setAttribute("parametre", EcritureXML.texteParametres(methode));

		if (!methode.getMultiplicite().equals("1"))
			eMethode.setAttribute("multiplicite", methode.getMultiplicite());

		if (!methode.estAffiche())
			eMethode.setAttribute("affiche", "non");

		for (String stereotype : methode.getStereotypes())
			eMethode.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_STEREOTYPE, stereotype) );

		if (methode.estAbstract()) eMethode.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, "abstract") );
		if (methode.estStatic())   eMethode.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, EcritureXML.PROPRIETE_STATIC) );
		if (methode.estFinal())    eMethode.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, "leaf") );

		for (String propriete : methode.getProprietes())
			eMethode.addContent( EcritureXML.creerTexte(EcritureXML.BALISE_PROPRIETE, propriete) );

		return eMethode;
	}

	/*===== RELATION =====*/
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

	/*===== OUTILS =====*/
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
		StringBuilder texte = new StringBuilder();

		for (int i = 0; i < membre.getParametres().size(); i++)
		{
			Variable parametre = membre.getParametres().get(i);

			if (i > 0) texte.append(", ");
			texte.append(parametre.getNom()).append(" : ").append(parametre.getType());
		}

		return texte.toString();
	}
}
