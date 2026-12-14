package xml2uml.ihm;

import xml2uml.dessin.IDessin;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/** Surface de dessin a l'ecran, dans le Graphics2D du PanelDessin.
  * @author Equipe SAE 3.01
  */
public class DessinEcran implements IDessin
{
	private Graphics2D g2;
	private Font       policeNormale;
	private Font       policeGrasse;

	public DessinEcran ( Graphics2D g2 )
	{
		this.g2 = g2;

		// police a chasse fixe : tous les caracteres ont la meme largeur
		this.policeNormale = new Font ( "Monospaced", Font.PLAIN, 13 );
		this.policeGrasse  = new Font ( "Monospaced", Font.BOLD,  13 );
	}

	public void setCouleur ( Color couleur )
	{
		this.g2.setColor ( couleur );
	}

	public void ligne ( int x1, int y1, int x2, int y2 )
	{
		this.g2.drawLine ( x1, y1, x2, y2 );
	}

	public void polygone ( int[] tabX, int[] tabY, boolean plein )
	{
		if ( plein ) this.g2.fillPolygon ( tabX, tabY, tabX.length );
		else         this.g2.drawPolygon ( tabX, tabY, tabX.length );
	}

	public void texte ( String texte, int x, int y, boolean gras )
	{
		if ( gras ) this.g2.setFont ( this.policeGrasse  );
		else        this.g2.setFont ( this.policeNormale );

		this.g2.drawString ( texte, x, y );
	}
}
