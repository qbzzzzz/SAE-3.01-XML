package xml2uml.metier;

import java.util.ArrayList;
import java.util.List;

/** Classe utilitaire (non instanciable) : verifie que les informations
  * saisies sont presentes et valides (A1, A2, A3, M4).
  * Les chaines sont parcourues caractere par caractere avec charAt.
  * @author Equipe SAE 3.01
  */
public class Verif
{
	private Verif() {}

	public static boolean estLettre ( char car )
	{
		return ( car >= 'a' && car <= 'z' ) || ( car >= 'A' && car <= 'Z' ) ||
		       ( car >= 192 && car <= 255 && car != 215 && car != 247 );   // lettres accentuees
	}

	public static boolean estChiffre ( char car )
	{
		return car >= '0' && car <= '9';
	}

	/** Retourne le texte sans les blancs du debut et de la fin */
	public static String enleverBlancs ( String texte )
	{
		int    debut, fin;
		String sRet;

		debut = 0;
		while ( debut < texte.length() && Verif.estBlanc ( texte.charAt ( debut ) ) ) debut++;

		fin = texte.length() - 1;
		while ( fin >= debut && Verif.estBlanc ( texte.charAt ( fin ) ) ) fin--;

		sRet = "";
		for ( int cpt = debut; cpt <= fin; cpt++ )
			sRet += texte.charAt ( cpt );

		return sRet;
	}

	public static boolean estBlanc ( char car )
	{
		return car == ' ' || car == '\t' || car == '\n' || car == '\r';
	}

	/** Un identifiant : une lettre, puis des lettres, des chiffres ou des _ */
	public static boolean estIdentifiant ( String texte )
	{
		char car;

		if ( texte.length() == 0 ) return false;

		if ( ! Verif.estLettre ( texte.charAt ( 0 ) ) ) return false;

		for ( int cpt = 1; cpt < texte.length(); cpt++ )
		{
			car = texte.charAt ( cpt );
			if ( ! Verif.estLettre ( car ) && ! Verif.estChiffre ( car ) && car != '_' ) return false;
		}

		return true;
	}

	/** Un type : une lettre, puis lettres, chiffres, _ < > [ ] , . ou espaces
	  * (exemples : int, String, List<Livre>, int[]) */
	public static boolean estType ( String texte )
	{
		char car;

		if ( texte.length() == 0 ) return false;

		if ( ! Verif.estLettre ( texte.charAt ( 0 ) ) ) return false;

		for ( int cpt = 1; cpt < texte.length(); cpt++ )
		{
			car = texte.charAt ( cpt );

			if ( ! Verif.estLettre ( car ) && ! Verif.estChiffre ( car ) &&
			     car != '_' && car != '<' && car != '>' && car != '[' && car != ']' &&
			     car != ',' && car != '.' && car != ' ' )
				return false;
		}

		return true;
	}

	/** Un mot de propriete ou de stereotype : lettres, chiffres, _ ou espaces (ex : read only) */
	public static boolean estMot ( String texte )
	{
		char car;

		if ( texte.length() == 0 ) return false;

		if ( ! Verif.estLettre ( texte.charAt ( 0 ) ) ) return false;

		for ( int cpt = 1; cpt < texte.length(); cpt++ )
		{
			car = texte.charAt ( cpt );
			if ( ! Verif.estLettre ( car ) && ! Verif.estChiffre ( car ) && car != '_' && car != ' ' ) return false;
		}

		return true;
	}

	/** Un nombre entier ecrit uniquement avec des chiffres */
	public static boolean estNombre ( String texte )
	{
		if ( texte.length() == 0 ) return false;

		for ( int cpt = 0; cpt < texte.length(); cpt++ )
			if ( ! Verif.estChiffre ( texte.charAt ( cpt ) ) ) return false;

		return true;
	}

	/** Multiplicites valides : vide, *, 1, 0..1, 1..*, 2..5 */
	public static boolean estMultiplicite ( String texte )
	{
		String min, max;
		int    cpt;

		if ( texte.equals ( "" ) || texte.equals ( "*" ) ) return true;

		// le minimum : ce qui est avant les ".."
		min = "";
		cpt = 0;
		while ( cpt < texte.length() && texte.charAt ( cpt ) != '.' )
		{
			min += texte.charAt ( cpt );
			cpt++;
		}

		// pas de ".." : un seul nombre
		if ( cpt == texte.length() ) return Verif.estNombre ( min );

		if ( cpt + 1 >= texte.length() || texte.charAt ( cpt + 1 ) != '.' ) return false;

		// le maximum : ce qui suit les ".."
		max = "";
		for ( cpt = cpt + 2; cpt < texte.length(); cpt++ )
			max += texte.charAt ( cpt );

		if ( ! Verif.estNombre ( min ) ) return false;

		if ( max.equals ( "*" ) ) return true;

		if ( ! Verif.estNombre ( max ) ) return false;

		return Integer.parseInt ( min ) <= Integer.parseInt ( max );
	}

	/** Les parametres d'une methode : vide, ou "nom : String, age : int" */
	public static boolean estParametres ( String texte )
	{
		String  nom, type;
		int     profondeur;
		boolean apresDeuxPoints;
		char    car;

		texte = Verif.enleverBlancs ( texte );
		if ( texte.length() == 0 ) return true;

		// une virgule a la fin pour traiter le dernier parametre comme les autres
		texte = texte + ",";

		nom             = "";
		type            = "";
		apresDeuxPoints = false;
		profondeur      = 0;      // pour ne pas couper sur la virgule de Map<String, Integer>

		for ( int cpt = 0; cpt < texte.length(); cpt++ )
		{
			car = texte.charAt ( cpt );

			if ( car == '<' ) profondeur++;
			if ( car == '>' ) profondeur--;

			if ( car == ',' && profondeur == 0 )
			{
				if ( ! apresDeuxPoints ||
				     ! Verif.estIdentifiant ( Verif.enleverBlancs ( nom  ) ) ||
				     ! Verif.estType       ( Verif.enleverBlancs ( type ) ) )
					return false;

				nom             = "";
				type            = "";
				apresDeuxPoints = false;
			}
			else if ( car == ':' && ! apresDeuxPoints ) apresDeuxPoints = true;
			else if ( apresDeuxPoints )                 type += car;
			else                                        nom  += car;
		}

		return true;
	}

	/** Decoupe une liste de mots separes par des virgules : "abstract, leaf".
	  * Retourne la liste, ou null si un mot est invalide. */
	public static List<String> lireListe ( String texte )
	{
		List<String> lstMots = new ArrayList<String>();
		String       mot;

		texte = texte + ",";
		mot   = "";

		for ( int cpt = 0; cpt < texte.length(); cpt++ )
		{
			if ( texte.charAt ( cpt ) == ',' )
			{
				mot = Verif.enleverBlancs ( mot );

				if ( ! mot.equals ( "" ) )
				{
					if ( ! Verif.estMot ( mot ) ) return null;
					lstMots.add ( mot );
				}

				mot = "";
			}
			else
			{
				mot += texte.charAt ( cpt );
			}
		}

		return lstMots;
	}

	/** Ecrit une liste de mots sous la forme "abstract, leaf" */
	public static String ecrireListe ( List<String> lstMots )
	{
		String sRet = "";

		for ( int cpt = 0; cpt < lstMots.size(); cpt++ )
		{
			if ( cpt > 0 ) sRet += ", ";
			sRet += lstMots.get ( cpt );
		}

		return sRet;
	}
}
