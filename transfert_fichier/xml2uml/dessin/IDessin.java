package xml2uml.dessin;

import java.awt.Color;

/** Ce que doit savoir faire une surface de dessin.
  * Le Traceur dessine le diagramme sur un IDessin sans savoir si c'est
  * l'ecran (DessinEcran) ou un fichier PDF (DessinPdf).
  * @author Equipe SAE 3.01
  */
public interface IDessin
{
	void setCouleur ( Color couleur );

	void ligne     ( int x1, int y1, int x2, int y2 );
	void polygone  ( int[] tabX, int[] tabY, boolean plein );

	/** Ecrit le texte ; (x, y) est le point en bas a gauche du texte */
	void texte     ( String texte, int x, int y, boolean gras );
}
