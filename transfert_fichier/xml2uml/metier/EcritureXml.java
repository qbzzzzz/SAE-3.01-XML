package xml2uml.metier;

import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;

/** S1, S2 : ecriture du Diagramme dans un fichier XML qui respecte la DTD.
  * La DTD est recopiee au debut du fichier (DOCTYPE interne) :
  * le fichier peut ainsi etre verifie seul par un validateur XML.
  * Classe utilitaire non instanciable.
  * @author Equipe SAE 3.01
  */
public class EcritureXml
{
	/** La DTD du projet */
	public static final String DTD =
		"\t<!ELEMENT diagramme (classe+, relation*) >\n" +
		"\n" +
		"\t<!ELEMENT classe ((stereotype | propriete)*, attribut*, methode*)>\n" +
		"\t<!ATTLIST classe\n" +
		"\t    nom          ID         #REQUIRED\n" +
		"\t    visibilite   CDATA      \"public\"\n" +
		"\t    position_x   CDATA      #IMPLIED\n" +
		"\t    position_y   CDATA      #IMPLIED>\n" +
		"\n" +
		"\t<!ELEMENT attribut (stereotype | propriete)*>\n" +
		"\t<!ATTLIST attribut\n" +
		"\t    nom          CDATA      #REQUIRED\n" +
		"\t    type         CDATA      #REQUIRED\n" +
		"\t    visibilite   CDATA      \"private\"\n" +
		"\t    multiplicite CDATA      \"1\">\n" +
		"\n" +
		"\t<!ELEMENT methode (stereotype | propriete)*>\n" +
		"\t<!ATTLIST methode\n" +
		"\t    nom          CDATA      #REQUIRED\n" +
		"\t    type         CDATA      \"void\"\n" +
		"\t    visibilite   CDATA      \"public\"\n" +
		"\t    parametre    CDATA      #IMPLIED\n" +
		"\t    multiplicite CDATA      \"1\">\n" +
		"\n" +
		"\t<!ELEMENT stereotype (#PCDATA)>\n" +
		"\t<!ELEMENT propriete  (#PCDATA)>\n" +
		"\n" +
		"\t<!ELEMENT relation EMPTY>\n" +
		"\t<!ATTLIST relation\n" +
		"\t    nom                   CDATA                                 #IMPLIED\n" +
		"\t    type_relation         ( association | heritage | implementation |\n" +
		"\t                            agregation  | composition | dependance ) #REQUIRED\n" +
		"\t    classe_depart         IDREF                                 #REQUIRED\n" +
		"\t    classe_arrivee        IDREF                                 #REQUIRED\n" +
		"\t    multiplicite_depart   CDATA                                 #IMPLIED\n" +
		"\t    multiplicite_arrivee  CDATA                                 #IMPLIED>\n";

	private EcritureXml() {}

	/** Ecrit le diagramme dans le fichier. Retourne true si tout s'est bien passe. */
	public static boolean ecrire ( Diagramme diagramme, String nomFichier )
	{
		PrintWriter pw;
		Classe      classe;
		Methode     met;
		Lien        lien;

		try
		{
			pw = new PrintWriter ( new OutputStreamWriter ( new FileOutputStream ( nomFichier ), "UTF8" ) );

			pw.println ( "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" );
			pw.println ( "<!DOCTYPE diagramme [" );
			pw.print   ( EcritureXml.DTD );
			pw.println ( "]>" );
			pw.println ();
			pw.println ( "<diagramme>" );

			/* - - - - - - - */
			/* les classes   */
			/* - - - - - - - */
			for ( int numC = 0; numC < diagramme.getNbClasse(); numC++ )
			{
				classe = diagramme.getClasse ( numC );

				pw.println ();
				pw.println ( "    <classe nom=\""   + classe.getNom()                       + "\"" +
				             " visibilite=\""     + classe.getVisibilite().getLibelle()   + "\"" +
				             " position_x=\""     + classe.getX()                         + "\"" +
				             " position_y=\""     + classe.getY()                         + "\">" );

				for ( String stereo : classe.getStereotypes() )
					pw.println ( "        <stereotype>" + EcritureXml.coder ( stereo ) + "</stereotype>" );

				for ( String prop : classe.getProprietes() )
					pw.println ( "        <propriete>"  + EcritureXml.coder ( prop   ) + "</propriete>"  );

				// L3.3 : compartiments masques
				if ( ! classe.getVoirAttributs() ) pw.println ( "        <propriete>attributsCaches</propriete>" );
				if ( ! classe.getVoirMethodes () ) pw.println ( "        <propriete>methodesCaches</propriete>"  );

				for ( int numA = 0; numA < classe.getNbAttribut(); numA++ )
					EcritureXml.ecrireMembre ( pw, "attribut", classe.getAttribut ( numA ), "" );

				for ( int numM = 0; numM < classe.getNbMethode(); numM++ )
				{
					met = classe.getMethode ( numM );

					if ( met.getParametres().equals ( "" ) )
						EcritureXml.ecrireMembre ( pw, "methode", met, "" );
					else
						EcritureXml.ecrireMembre ( pw, "methode", met,
						                           " parametre=\"" + EcritureXml.coder ( met.getParametres() ) + "\"" );
				}

				pw.println ( "    </classe>" );
			}

			/* - - - - - - - */
			/* les relations */
			/* - - - - - - - */
			pw.println ();

			for ( int numL = 0; numL < diagramme.getNbLien(); numL++ )
			{
				lien = diagramme.getLien ( numL );

				pw.print ( "    <relation" );

				if ( ! lien.getNom().equals ( "" ) ) pw.print ( " nom=\"" + lien.getNom() + "\"" );

				pw.print ( " type_relation=\""  + lien.getType().getLibelle() + "\"" +
				           " classe_depart=\""  + lien.getSource().getNom()   + "\"" +
				           " classe_arrivee=\"" + lien.getCible ().getNom()   + "\"" );

				if ( ! lien.getMultSource().equals ( "" ) ) pw.print ( " multiplicite_depart=\""  + lien.getMultSource() + "\"" );
				if ( ! lien.getMultCible ().equals ( "" ) ) pw.print ( " multiplicite_arrivee=\"" + lien.getMultCible () + "\"" );

				pw.println ( "/>" );
			}

			pw.println ();
			pw.println ( "</diagramme>" );
			pw.close();

			return true;
		}
		catch ( Exception e )
		{
			e.printStackTrace();
			return false;
		}
	}

	/** Ecrit un attribut ou une methode, avec ses stereotypes et ses proprietes */
	private static void ecrireMembre ( PrintWriter pw, String balise, Membre membre, String autresAttributs )
	{
		boolean sansContenu;

		pw.print ( "        <" + balise + " nom=\"" + membre.getNom() + "\"" +
		           " type=\""         + EcritureXml.coder ( membre.getType() ) + "\"" +
		           " visibilite=\""   + membre.getVisibilite().getLibelle()  + "\"" +
		           autresAttributs );

		if ( ! membre.getMultiplicite().equals ( "1" ) )
			pw.print ( " multiplicite=\"" + membre.getMultiplicite() + "\"" );

		sansContenu = membre.getStereotypes().size() == 0 && membre.getProprietes().size() == 0 &&
		              ! membre.estStatique() && membre.estVisible();

		if ( sansContenu )
		{
			pw.println ( "/>" );
			return;
		}

		pw.println ( ">" );

		for ( String stereo : membre.getStereotypes() )
			pw.println ( "            <stereotype>" + EcritureXml.coder ( stereo ) + "</stereotype>" );

		if ( membre.estStatique() ) pw.println ( "            <propriete>static</propriete>" );

		for ( String prop : membre.getProprietes() )
			pw.println ( "            <propriete>" + EcritureXml.coder ( prop ) + "</propriete>" );

		// L3.1, L3.2 : membre masque
		if ( ! membre.estVisible() ) pw.println ( "            <propriete>cache</propriete>" );

		pw.println ( "        </" + balise + ">" );
	}

	/** Remplace < > & " par des entites */
	private static String coder ( String texte )
	{
		String sRet = "";
		char   car;

		for ( int cpt = 0; cpt < texte.length(); cpt++ )
		{
			car = texte.charAt ( cpt );

			if      ( car == '<'  ) sRet += "&lt;";
			else if ( car == '>'  ) sRet += "&gt;";
			else if ( car == '&'  ) sRet += "&amp;";
			else if ( car == '"'  ) sRet += "&quot;";
			else                    sRet += car;
		}

		return sRet;
	}
}
