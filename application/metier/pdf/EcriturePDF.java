package application.metier.pdf;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;


/*
 * Écrit un PDF d'une page contenant la capture du diagramme au format JPEG,
 * sans utiliser de bibliothèque externe.
 *
 * Un PDF est une suite d'"objets" numerotes :
 *   1 : le catalogue      2 : la liste des pages      3 : la page
 *   4 : l'image (JPEG)    5 : le contenu de la page (dessine l'image)
 * A la fin, une table (xref) donne la position en octets de chaque objet.
 */
public class EcriturePDF
{


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private final ByteArrayOutputStream contenu;
	private final ArrayList<Integer>    lstPositions;   // position de chaque objet dans le fichier


	/*========================*/
	/*===== CONSTRUCTEUR =====*/
	/*========================*/
	public EcriturePDF()
	{
		this.contenu      = new ByteArrayOutputStream();
		this.lstPositions = new ArrayList<Integer>();
	}


	/*===================*/
	/*===== ECRIRE =====*/
	/*===================*/
	// jpeg            : les octets de l'image
	// largeurImage... : la taille de l'image en pixels
	// largeurPage...  : la taille de la page en points (1 point = 1/72 de pouce)
	// Retourne null si tout va bien, sinon le message d'erreur
	public String ecrire(byte[] jpeg, int largeurImage, int hauteurImage,
	                     int largeurPage, int hauteurPage, String fichier)
	{
		if (jpeg == null || jpeg.length == 0) return "L'image JPEG est vide";
		if (largeurImage <= 0 || hauteurImage <= 0 || largeurPage <= 0 || hauteurPage <= 0)
			return "Les dimensions du PDF doivent etre positives";
		if (fichier == null || fichier.trim().isEmpty()) return "Le chemin du fichier est obligatoire";

		this.contenu.reset();
		this.lstPositions.clear();

		this.ecrireTexte("%PDF-1.4\n");

		// 1 : catalogue
		this.debutObjet();
		this.ecrireTexte("<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

		// 2 : liste des pages
		this.debutObjet();
		this.ecrireTexte("<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

		// 3 : la page
		this.debutObjet();
		this.ecrireTexte("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + largeurPage + " " + hauteurPage + "]"
		                 + " /Resources << /XObject << /Im1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n");

		// 4 : l'image JPEG (DCTDecode = format JPEG)
		this.debutObjet();
		this.ecrireTexte("<< /Type /XObject /Subtype /Image /Width " + largeurImage + " /Height " + hauteurImage
		                 + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length "
		                 + jpeg.length + " >>\nstream\n");
		this.contenu.write(jpeg, 0, jpeg.length);
		this.ecrireTexte("\nendstream\nendobj\n");

		// 5 : contenu de la page : on etire l'image sur toute la page
		String dessin = "q " + largeurPage + " 0 0 " + hauteurPage + " 0 0 cm /Im1 Do Q";

		this.debutObjet();
		this.ecrireTexte("<< /Length " + dessin.length() + " >>\nstream\n" + dessin + "\nendstream\nendobj\n");

		// Table des positions
		int positionXref = this.contenu.size();

		this.ecrireTexte("xref\n0 " + (this.lstPositions.size() + 1) + "\n");
		this.ecrireTexte("0000000000 65535 f \n");

		for ( int position : this.lstPositions )
			this.ecrireTexte( String.format(Locale.ROOT, "%010d 00000 n %n", position) );

		this.ecrireTexte("trailer\n<< /Size " + (this.lstPositions.size() + 1) + " /Root 1 0 R >>\n");
		this.ecrireTexte("startxref\n" + positionXref + "\n%%EOF\n");

		// Ecriture du fichier
		try (FileOutputStream sortie = new FileOutputStream(fichier))
		{
			sortie.write( this.contenu.toByteArray() );
			return null;
		}
		catch (IOException e)
		{
			return "Ecriture impossible : " + e.getMessage();
		}
	}


	/*============================*/
	/*===== METHODES PRIVEES =====*/
	/*============================*/
	// Note la position du nouvel objet et ecrit son en-tete "n 0 obj"
	private void debutObjet()
	{
		this.lstPositions.add( this.contenu.size() );
		this.ecrireTexte( this.lstPositions.size() + " 0 obj\n" );
	}

	private void ecrireTexte(String texte)
	{
		byte[] octets = texte.getBytes(StandardCharsets.US_ASCII);
		this.contenu.write(octets, 0, octets.length);
	}
}
