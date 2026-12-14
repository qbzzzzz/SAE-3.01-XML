package xml2uml.dessin;

import java.awt.Color;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.Locale;

/** S3 : surface de dessin qui produit un fichier PDF contenant tout le diagramme.
  *
  * Un PDF est un fichier texte organise en "objets". Le dessin de la page est
  * une suite d'instructions (m = aller a, l = ligne, S = tracer, f = remplir,
  * Tj = ecrire un texte). On construit ces instructions dans une chaine,
  * puis on ecrit le fichier avec un PrintWriter.
  *
  * Dans un PDF l'origine (0, 0) est en BAS a gauche : yPdf = hauteur - y.
  *
  * @author Equipe SAE 3.01
  */
public class DessinPdf implements IDessin
{
	// taille choisie pour qu'un caractere Courier fasse Classe.LARG_CAR (8) de large : 8 / 0.6
	private static final String TAILLE_POLICE = "13.33";

	private int    largeur;
	private int    hauteur;
	private String contenu;   // les instructions de dessin de la page

	public DessinPdf ( int largeur, int hauteur )
	{
		this.largeur = largeur;
		this.hauteur = hauteur;
		this.contenu = "1 w\n";

		if ( this.largeur < 200 ) this.largeur = 200;
		if ( this.hauteur < 200 ) this.hauteur = 200;
	}

	/*-------------------------------------*/
	/* Methodes de l'interface IDessin     */
	/*-------------------------------------*/
	public void setCouleur ( Color couleur )
	{
		String rvb = String.format ( Locale.US, "%.3f %.3f %.3f", couleur.getRed  () / 255.0,
		                                                          couleur.getGreen() / 255.0,
		                                                          couleur.getBlue () / 255.0 );

		// RG : couleur des traits, rg : couleur de remplissage et du texte
		this.contenu += rvb + " RG " + rvb + " rg\n";
	}

	public void ligne ( int x1, int y1, int x2, int y2 )
	{
		this.contenu += x1 + " " + ( this.hauteur - y1 ) + " m " +
		                x2 + " " + ( this.hauteur - y2 ) + " l S\n";
	}

	public void polygone ( int[] tabX, int[] tabY, boolean plein )
	{
		this.contenu += tabX[0] + " " + ( this.hauteur - tabY[0] ) + " m ";

		for ( int cpt = 1; cpt < tabX.length; cpt++ )
			this.contenu += tabX[cpt] + " " + ( this.hauteur - tabY[cpt] ) + " l ";

		if ( plein ) this.contenu += "h f\n";
		else         this.contenu += "h S\n";
	}

	public void texte ( String texte, int x, int y, boolean gras )
	{
		String police = "/F1";

		if ( gras ) police = "/F2";

		this.contenu += "BT " + police + " " + DessinPdf.TAILLE_POLICE + " Tf " +
		                x + " " + ( this.hauteur - y ) + " Td (" + DessinPdf.proteger ( texte ) + ") Tj ET\n";
	}

	/*-------------------------------------*/
	/* Ecriture du fichier                 */
	/*-------------------------------------*/

	/** Ecrit le fichier PDF. Retourne true si tout s'est bien passe. */
	public boolean enregistrer ( String nomFichier )
	{
		String   pdf, debutXref;
		String[] tabObjet;
		int[]    tabPosition;

		// les 6 objets du fichier
		tabObjet = new String[] {
			"<< /Type /Catalog /Pages 2 0 R >>",

			"<< /Type /Pages /Kids [3 0 R] /Count 1 >>",

			"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + this.largeur + " " + this.hauteur + "]" +
			" /Contents 4 0 R /Resources << /Font << /F1 5 0 R /F2 6 0 R >> >> >>",

			"<< /Length " + this.contenu.length() + " >>\nstream\n" + this.contenu + "endstream",

			"<< /Type /Font /Subtype /Type1 /BaseFont /Courier      /Encoding /WinAnsiEncoding >>",
			"<< /Type /Font /Subtype /Type1 /BaseFont /Courier-Bold /Encoding /WinAnsiEncoding >>"
		};

		// on ecrit les objets en notant la position (en octets) du debut de chacun
		pdf         = "%PDF-1.4\n";
		tabPosition = new int[tabObjet.length];

		for ( int cpt = 0; cpt < tabObjet.length; cpt++ )
		{
			tabPosition[cpt] = pdf.length();
			pdf += ( cpt + 1 ) + " 0 obj\n" + tabObjet[cpt] + "\nendobj\n";
		}

		// la table des positions (xref) : chaque ligne fait exactement 20 caracteres
		debutXref = "" + pdf.length();

		pdf += "xref\n0 " + ( tabObjet.length + 1 ) + "\n";
		pdf += "0000000000 65535 f \n";

		for ( int cpt = 0; cpt < tabObjet.length; cpt++ )
			pdf += String.format ( "%010d", tabPosition[cpt] ) + " 00000 n \n";

		pdf += "trailer\n<< /Size " + ( tabObjet.length + 1 ) + " /Root 1 0 R >>\n";
		pdf += "startxref\n" + debutXref + "\n%%EOF\n";

		// en ISO-8859-1 chaque caractere occupe un octet : les positions sont justes
		try
		{
			PrintWriter pw = new PrintWriter ( new OutputStreamWriter ( new FileOutputStream ( nomFichier ), "ISO-8859-1" ) );
			pw.print ( pdf );
			pw.close ();

			return true;
		}
		catch ( Exception e )
		{
			e.printStackTrace();
			return false;
		}
	}

	/** Protege les caracteres \ ( ) d'un texte PDF ; remplace ceux hors ISO-8859-1 par ? */
	private static String proteger ( String texte )
	{
		String sRet = "";
		char   car;

		for ( int cpt = 0; cpt < texte.length(); cpt++ )
		{
			car = texte.charAt ( cpt );

			if      ( car == '\\' || car == '(' || car == ')' ) sRet += "\\" + car;
			else if ( car > 255 )                               sRet += "?";
			else                                                sRet += car;
		}

		return sRet;
	}
}
