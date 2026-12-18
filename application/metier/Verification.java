package application.metier;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;


/*
 * Vérifie les informations saisies avant leur enregistrement.
 * Chaque methode retourne null si tout est bon, sinon un message d'erreur.
 */
public class Verification
{
	private static final String FIN_MESSAGE_NON_VALIDE = "\" n'est pas valide";

	private Verification() {}


	/*=====================*/
	/*===== OUTILS =====*/
	/*=====================*/
	// Un identifiant Java : commence par une lettre ou _, puis lettres, chiffres ou _
	public static boolean estIdentifiant(String texte)
	{
		if ( texte == null || texte.isEmpty() ) return false;

		char premier = texte.charAt(0);
		if ( !Character.isLetter(premier) && premier != '_' ) return false;

		for ( int i = 1; i < texte.length(); i++ )
		{
			char car = texte.charAt(i);
			if ( !Character.isLetterOrDigit(car) && car != '_' ) return false;
		}

		return true;
	}

	// Un type : un identifiant, eventuellement suivi de <...> ou de [] (ex : List<String>, int[])
	public static boolean estType(String texte)
	{
		return texte != null && !texte.trim().isEmpty() && Verification.estType(texte.trim(), 0);
	}

	private static boolean estType(String texte, int profondeur)
	{
		if (profondeur > 32) return false;
		while (texte.endsWith("[]"))
		{
			texte = texte.substring(0, texte.length() - 2).trim();
		}
		if (texte.startsWith("?")) return false;

		int debutGeneriques = texte.indexOf('<');
		if (debutGeneriques < 0) return Verification.estNomType(texte);
		if (!texte.endsWith(">") ||
		    !Verification.estNomType(texte.substring(0, debutGeneriques).trim()))
			return false;

		try
		{
			List<String> arguments = Verification.separerParametres(
				texte.substring(debutGeneriques + 1, texte.length() - 1));
			if (arguments.isEmpty()) return false;
			for (String argument : arguments)
				if (!Verification.estArgumentType(argument.trim(), profondeur + 1))
					return false;
		}
		catch (IllegalArgumentException e)
		{
			return false;
		}
		return true;
	}

	private static boolean estArgumentType(String texte, int profondeur)
	{
		if (texte.equals("?")) return true;
		if (texte.startsWith("? extends "))
			return Verification.estType(texte.substring(10).trim(), profondeur);
		if (texte.startsWith("? super "))
			return Verification.estType(texte.substring(8).trim(), profondeur);
		return Verification.estType(texte, profondeur);
	}

	private static boolean estNomType(String texte)
	{
		for (String partie : texte.split("\\.", -1))
			if (!Verification.estIdentifiant(partie)) return false;
		return true;
	}

	// Une multiplicite : vide, *, n, n..m ou n..*
	public static boolean estMultiplicite(String texte)
	{
		if ( texte == null || texte.isEmpty() ) return true;
		if ( texte.equals("*") )                return true;

		String[] bornes = texte.split("\\.\\.", -1);

		if ( bornes.length == 1 ) return Verification.estNombre(bornes[0]);

		if ( bornes.length == 2 )
		{
			if ( !Verification.estNombre(bornes[0]) ) return false;
			if ( bornes[1].equals("*") )             return true;
			if ( !Verification.estNombre(bornes[1]) ) return false;

			return Verification.nombreInferieurOuEgal(bornes[0], bornes[1]);
		}

		return false;
	}

	private static boolean estNombre(String texte)
	{
		if ( texte.isEmpty() ) return false;

		for ( int i = 0; i < texte.length(); i++ )
			if ( Character.digit(texte.charAt(i), 10) < 0 ) return false;

		return true;
	}

	private static boolean nombreInferieurOuEgal(String gauche, String droite)
	{
		return new BigInteger(gauche).compareTo(new BigInteger(droite)) <= 0;
	}


	/*=================*/
	/*===== CLASSE =====*/
	/*=================*/
	// classeModifiee : la classe que l'on renomme (null pour une nouvelle classe)
	public static String verifierClasse(Projet projet, String nom, Classe classeModifiee)
	{
		if ( nom == null || nom.trim().isEmpty() ) return "Le nom de la classe est obligatoire";
		if ( !Verification.estIdentifiant(nom) )
			return "Le nom de classe \"" + nom + Verification.FIN_MESSAGE_NON_VALIDE;

		Classe autre = projet.getClasse(nom);
		if ( autre != null && autre != classeModifiee ) return "Une classe s'appelle deja " + nom;

		return null;
	}

	public static String verifierStereotypesClasse(String stereotypes)
	{
		if ( stereotypes == null || stereotypes.trim().isEmpty() ) return null;

		int declarations = 0;
		for ( String stereotype : stereotypes.split(",") )
		{
			String valeur = stereotype.trim();
			if ( Stereotype.CLASS.getValeur().equals(valeur) ||
			     Stereotype.INTERFACE.getValeur().equals(valeur) ||
			     Stereotype.ENUM.getValeur().equals(valeur) )
				declarations++;
		}

		if ( declarations > 1 )
			return "Les stéréotypes class, interface et enumeration sont mutuellement exclusifs";

		return null;
	}

	public static Declaration declarationDepuisStereotypes(String stereotypes)
	{
		if ( stereotypes != null )
		{
			for ( String stereotype : stereotypes.split(",") )
			{
				String valeur = stereotype.trim();
				if ( Stereotype.INTERFACE.getValeur().equals(valeur) ) return Declaration.INTERFACE;
				if ( Stereotype.ENUM.getValeur().equals(valeur) )      return Declaration.ENUM;
			}
		}

		return Declaration.CLASS;
	}

	public static String verifierReglesClasse(Classe classe, Declaration declaration, String nomClasse,
	                                          boolean estAbstract, boolean estFinal)
	{
		if ( estAbstract && estFinal )
			return "Une classe ne peut pas être à la fois abstraite et finale";

		for ( Attribut attribut : classe.getAttributs() )
		{
			String erreur = Verification.verifierReglesAttribut(
				declaration, attribut.getVisibilite(), attribut.estStatic(), attribut.estFinal() );
			if ( erreur != null ) return erreur;
		}

		for ( Methode methode : classe.getMethodes() )
		{
			String erreur = Verification.verifierReglesMethode(
				declaration, nomClasse, methode.getNom(), methode.getVisibilite(),
				methode.estStatic(), methode.estAbstract(), methode.estFinal() );
			if ( erreur != null ) return erreur;
		}

		for ( Constructeur constructeur : classe.getConstructeurs() )
		{
			String erreur = Verification.verifierReglesConstructeur(
				declaration, constructeur.getVisibilite() );
			if ( erreur != null ) return erreur;
		}

		return null;
	}


	/*====================*/
	/*===== ATTRIBUT =====*/
	/*====================*/
	public static String verifierReglesAttribut(Declaration declaration, Visibilite visibilite,
	                                            boolean estStatic, boolean estFinal)
	{
		if ( declaration == Declaration.INTERFACE &&
		     (visibilite != Visibilite.PUBLIC || !estStatic || !estFinal) )
			return "Un attribut d'interface doit être public, static et final";

		return null;
	}

	public static String verifierAttribut(Classe classe, String nom, String type, String multiplicite,
	                                      Attribut attributModifie)
	{
		if ( nom == null || nom.isEmpty() )            return "Le nom de l'attribut est obligatoire";
		if ( !Verification.estIdentifiant(nom) )
			return "Le nom d'attribut \"" + nom + Verification.FIN_MESSAGE_NON_VALIDE;
		if ( type == null || type.isEmpty() )          return "Le type de l'attribut est obligatoire";
		if ( !Verification.estType(type) )
			return "Le type \"" + type + Verification.FIN_MESSAGE_NON_VALIDE;
		if ( !Verification.estMultiplicite(multiplicite) )
			return "La multiplicite \"" + multiplicite + Verification.FIN_MESSAGE_NON_VALIDE +
			       " (ex : 1, 0..*, 2..5)";

		for ( Attribut attribut : classe.getAttributs() )
			if ( attribut != attributModifie && attribut.getNom().equals(nom) )
				return "La classe " + classe.getNom() + " a deja un attribut " + nom;

		return null;
	}


	/*===================*/
	/*===== METHODE =====*/
	/*===================*/
	public static String verifierReglesMethode(Declaration declaration, String nomClasse, String nom,
	                                            Visibilite visibilite, boolean estStatic,
	                                            boolean estAbstract, boolean estFinal)
	{
		if (nomClasse != null && nomClasse.equals(nom))
		{
			if (declaration == Declaration.INTERFACE)
				return "Une interface ne peut pas avoir de constructeur";
			return "Une methode portant le nom de sa classe doit etre un constructeur";
		}

		if ( estAbstract && (estStatic || estFinal) )
			return "Une méthode abstraite ne peut pas être static ou finale";

		if ( declaration == Declaration.INTERFACE )
		{
			if ( visibilite != Visibilite.PUBLIC )
				return "Une méthode d'interface doit être publique";
			if ( estFinal )
				return "Une méthode d'interface ne peut pas être finale";
			if ( !estAbstract && !estStatic )
				return "Une méthode d'interface doit être abstraite ou static";
		}

		return null;
	}

	// parametres : le texte saisi, ex "a : int, b : String"
	public static String verifierMethode(String nom, String typeRetour, String parametres)
	{
		if ( nom == null || nom.isEmpty() )            return "Le nom de la methode est obligatoire";
		if ( !Verification.estIdentifiant(nom) )
			return "Le nom de methode \"" + nom + Verification.FIN_MESSAGE_NON_VALIDE;
		if ( typeRetour == null || typeRetour.isEmpty() ) return "Le type de retour est obligatoire (void si rien)";
		if ( !Verification.estType(typeRetour) )
			return "Le type \"" + typeRetour + Verification.FIN_MESSAGE_NON_VALIDE;

		return Verification.verifierParametres(parametres);
	}

	public static String verifierReglesConstructeur(Declaration declaration, Visibilite visibilite)
	{
		if ( declaration == Declaration.INTERFACE )
			return "Une interface ne peut pas avoir de constructeur";

		if ( declaration == Declaration.ENUM &&
		     (visibilite == Visibilite.PUBLIC || visibilite == Visibilite.PROTECTED) )
			return "Un constructeur d'énumération doit être privé ou de visibilité package";

		return null;
	}

	public static String verifierParametres(String parametres)
	{
		List<String> valeurs;
		List<String> noms = new ArrayList<String>();
		try
		{
			valeurs = Verification.separerParametres(parametres);
		}
		catch (IllegalArgumentException e)
		{
			return "Les paramètres sont mal formés";
		}

		for ( String parametre : valeurs )
		{
			String[] morceaux = parametre.split(":", -1);

			if ( morceaux.length != 2 )
				return "Parametre \"" + parametre.trim() + "\" : il faut ecrire nom : type";

			String nom = morceaux[0].trim();
			if ( !Verification.estIdentifiant(nom) )
				return "Nom de parametre \"" + nom + "\" pas valide";
			if (noms.contains(nom))
				return "Le parametre \"" + nom + "\" est declare plusieurs fois";
			noms.add(nom);

			if ( !Verification.estType(morceaux[1].trim()) )
				return "Type de parametre \"" + morceaux[1].trim() + "\" pas valide";
		}

		return null;
	}

	public static List<String> separerParametres(String texte)
	{
		ArrayList<String> parametres = new ArrayList<String>();
		if (texte == null || texte.trim().isEmpty()) return parametres;

		int debut = 0;
		int profondeurGenerique = 0;
		for (int i = 0; i < texte.length(); i++)
		{
			char caractere = texte.charAt(i);
			if (caractere == '<')
				profondeurGenerique++;
			else if (caractere == '>')
			{
				if (profondeurGenerique == 0) throw new IllegalArgumentException("Unexpected >");
				profondeurGenerique--;
			}
			else if (caractere == ',' && profondeurGenerique == 0)
			{
				parametres.add(texte.substring(debut, i));
				debut = i + 1;
			}
		}

		if (profondeurGenerique != 0) throw new IllegalArgumentException("Unclosed generic type");
		parametres.add(texte.substring(debut));
		return parametres;
	}


	/*====================*/
	/*===== RELATION =====*/
	/*====================*/
	public static String verifierRelation(Projet projet, Relation saisie, Relation relationModifiee)
	{
		String erreur = Verification.verifierChampsRelation(saisie);
		if ( erreur != null ) return erreur;

		return Verification.verifierReglesHeritage(projet, saisie, relationModifiee);
	}

	private static String verifierChampsRelation(Relation saisie)
	{
		if ( saisie == null ) return "Le lien est invalide";
		if ( saisie.getType() == null ) return "Il faut choisir un type de lien";
		if ( saisie.getClasseDepart() == null || saisie.getClasseArrivee() == null )
			return "Il faut choisir les deux classes du lien";
		if ( !Verification.estMultiplicite(saisie.getMultipliciteDepart()) )
			return "La multiplicite de depart \"" + saisie.getMultipliciteDepart() +
			       Verification.FIN_MESSAGE_NON_VALIDE;
		if ( !Verification.estMultiplicite(saisie.getMultipliciteArrivee()) )
			return "La multiplicite d'arrivee \"" + saisie.getMultipliciteArrivee() +
			       Verification.FIN_MESSAGE_NON_VALIDE;
		if ( saisie.getRoleDepart() != null && !saisie.getRoleDepart().isEmpty() &&
		     !Verification.estIdentifiant(saisie.getRoleDepart()) )
			return "Le role de depart \"" + saisie.getRoleDepart() + Verification.FIN_MESSAGE_NON_VALIDE;
		if ( saisie.getRoleArrivee() != null && !saisie.getRoleArrivee().isEmpty() &&
		     !Verification.estIdentifiant(saisie.getRoleArrivee()) )
			return "Le role d'arrivee \"" + saisie.getRoleArrivee() + Verification.FIN_MESSAGE_NON_VALIDE;
		if (saisie.getClasseAssociation() != null &&
		    saisie.getType() != TypeRelation.ASSOCIATION)
			return "Seule une association peut avoir une classe-association";
		if (saisie.getClasseAssociation() != null &&
		    (saisie.getClasseAssociation() == saisie.getClasseDepart() ||
		     saisie.getClasseAssociation() == saisie.getClasseArrivee()))
			return "La classe-association doit etre une troisieme classe";

		return null;
	}

	private static String verifierReglesHeritage(Projet projet, Relation saisie, Relation relationModifiee)
	{
		TypeRelation type = saisie.getType();
		Classe depart = saisie.getClasseDepart();
		Classe arrivee = saisie.getClasseArrivee();
		if (type != TypeRelation.HERITAGE && type != TypeRelation.IMPLEMENTATION)
			return null;
		if (depart == arrivee)
			return "Une classe ne peut pas heriter d'elle-meme";
		if (type == TypeRelation.IMPLEMENTATION && arrivee.getDeclaration() != Declaration.INTERFACE)
			return arrivee.getNom() + " n'est pas une interface : on ne peut pas l'implementer";

		for (Relation relation : projet.getRelations())
			if (relation != relationModifiee && relation.getType() == type &&
			    relation.getClasseDepart() == depart && relation.getClasseArrivee() == arrivee)
				return "Ce lien existe deja";

		return null;
	}
}
