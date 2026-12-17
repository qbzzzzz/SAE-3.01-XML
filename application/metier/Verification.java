package application.metier;

import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;


/*
 * A1, A2, A3, M4 : verifie que les informations saisies sont presentes et valides.
 * Chaque methode retourne null si tout est bon, sinon un message d'erreur.
 */
public class Verification
{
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
		if ( texte == null || texte.isEmpty() ) return false;

		int fin = 0;
		while ( fin < texte.length() && (Character.isLetterOrDigit(texte.charAt(fin)) || texte.charAt(fin) == '_' || texte.charAt(fin) == '.') )
			fin++;

		if ( !Verification.estIdentifiant(texte.substring(0, fin).replace(".", "")) ) return false;

		String reste = texte.substring(fin).replace(" ", "");
		return reste.isEmpty() || reste.startsWith("<") || reste.startsWith("[");
	}

	// Une multiplicite : vide, *, n, n..m ou n..*
	public static boolean estMultiplicite(String texte)
	{
		if ( texte == null || texte.isEmpty() ) return true;
		if ( texte.equals("*") )                return true;

		String[] bornes = texte.split("\\.\\.");

		if ( bornes.length == 1 ) return Verification.estNombre(bornes[0]);

		if ( bornes.length == 2 )
		{
			if ( !Verification.estNombre(bornes[0]) ) return false;
			if ( bornes[1].equals("*") )             return true;
			if ( !Verification.estNombre(bornes[1]) ) return false;

			return Integer.parseInt(bornes[0]) <= Integer.parseInt(bornes[1]);
		}

		return false;
	}

	private static boolean estNombre(String texte)
	{
		if ( texte.isEmpty() ) return false;

		for ( int i = 0; i < texte.length(); i++ )
			if ( !Character.isDigit(texte.charAt(i)) ) return false;

		return true;
	}


	/*=================*/
	/*===== CLASSE =====*/
	/*=================*/

	// classeModifiee : la classe que l'on renomme (null pour une nouvelle classe)
	public static String verifierClasse(Projet projet, String nom, Classe classeModifiee)
	{
		if ( nom == null || nom.trim().isEmpty() ) return "Le nom de la classe est obligatoire";
		if ( !Verification.estIdentifiant(nom) )   return "Le nom de classe \"" + nom + "\" n'est pas valide";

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
		if ( !Verification.estIdentifiant(nom) )       return "Le nom d'attribut \"" + nom + "\" n'est pas valide";
		if ( type == null || type.isEmpty() )          return "Le type de l'attribut est obligatoire";
		if ( !Verification.estType(type) )             return "Le type \"" + type + "\" n'est pas valide";
		if ( !Verification.estMultiplicite(multiplicite) )
			return "La multiplicite \"" + multiplicite + "\" n'est pas valide (ex : 1, 0..*, 2..5)";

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
		if ( estAbstract && (estStatic || estFinal) )
			return "Une méthode abstraite ne peut pas être static ou finale";

		if ( declaration == Declaration.INTERFACE )
		{
			if ( nom.equals(nomClasse) )
				return "Une interface ne peut pas avoir de constructeur";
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
		if ( !Verification.estIdentifiant(nom) )       return "Le nom de methode \"" + nom + "\" n'est pas valide";
		if ( typeRetour == null || typeRetour.isEmpty() ) return "Le type de retour est obligatoire (void si rien)";
		if ( !Verification.estType(typeRetour) )       return "Le type \"" + typeRetour + "\" n'est pas valide";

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
		if ( parametres == null || parametres.trim().isEmpty() ) return null;

		for ( String parametre : parametres.split(",") )
		{
			String[] morceaux = parametre.split(":");

			if ( morceaux.length != 2 )
				return "Parametre \"" + parametre.trim() + "\" : il faut ecrire nom : type";

			if ( !Verification.estIdentifiant(morceaux[0].trim()) )
				return "Nom de parametre \"" + morceaux[0].trim() + "\" pas valide";

			if ( !Verification.estType(morceaux[1].trim()) )
				return "Type de parametre \"" + morceaux[1].trim() + "\" pas valide";
		}

		return null;
	}


	/*====================*/
	/*===== RELATION =====*/
	/*====================*/

	public static String verifierRelation(Projet projet, TypeRelation type, Classe depart, Classe arrivee,
	                                      String multDepart, String multArrivee,
	                                      String roleDepart, String roleArrivee, Classe classeAssociation,
	                                      Relation relationModifiee)
	{
		if ( type == null )                     return "Il faut choisir un type de lien";
		if ( depart == null || arrivee == null ) return "Il faut choisir les deux classes du lien";

		if ( !Verification.estMultiplicite(multDepart) )
			return "La multiplicite de depart \"" + multDepart + "\" n'est pas valide";
		if ( !Verification.estMultiplicite(multArrivee) )
			return "La multiplicite d'arrivee \"" + multArrivee + "\" n'est pas valide";

		if ( !roleDepart.isEmpty()  && !Verification.estIdentifiant(roleDepart) )
			return "Le role de depart \"" + roleDepart + "\" n'est pas valide";
		if ( !roleArrivee.isEmpty() && !Verification.estIdentifiant(roleArrivee) )
			return "Le role d'arrivee \"" + roleArrivee + "\" n'est pas valide";

		if ( classeAssociation != null )
		{
			if ( type != TypeRelation.ASSOCIATION )
				return "Seule une association peut avoir une classe-association";
			if ( classeAssociation == depart || classeAssociation == arrivee )
				return "La classe-association doit etre une troisieme classe";
		}

		if ( type == TypeRelation.HERITAGE || type == TypeRelation.IMPLEMENTATION )
		{
			if ( depart == arrivee ) return "Une classe ne peut pas heriter d'elle-meme";

			if ( type == TypeRelation.IMPLEMENTATION && arrivee.getDeclaration() != Declaration.INTERFACE )
				return arrivee.getNom() + " n'est pas une interface : on ne peut pas l'implementer";

			// Pas deux fois le meme heritage / la meme implementation
			for ( Relation relation : projet.getRelations() )
				if ( relation != relationModifiee && relation.getType() == type &&
				     relation.getClasseDepart() == depart && relation.getClasseArrivee() == arrivee )
					return "Ce lien existe deja";
		}

		return null;
	}
}
