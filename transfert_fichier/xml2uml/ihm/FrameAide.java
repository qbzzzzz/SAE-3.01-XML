package xml2uml.ihm;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import javax.swing.*;

/** D1 : consultation du document utilisateur dans l'application.
  * Le texte du fichier docs/aide.txt est dessine ligne par ligne dans un panel,
  * place dans un JScrollPane.
  * @author Equipe SAE 3.01
  */
public class FrameAide extends JFrame
{
	public static final String FICHIER_AIDE = "docs/aide.txt";

	public FrameAide()
	{
		List<String> lstLignes;
		Scanner      scFic;

		this.setTitle    ( "XML2UML - Document utilisateur" );
		this.setSize     ( 780, 650 );
		this.setLocation ( 120, 80 );

		/*-------------------------*/
		/* Creation des composants */
		/*-------------------------*/
		lstLignes = new ArrayList<String>();
		try
		{
			scFic = new Scanner ( new FileInputStream ( FrameAide.FICHIER_AIDE ), "UTF8" );

			while ( scFic.hasNextLine() )
				lstLignes.add ( scFic.nextLine() );

			scFic.close();
		}
		catch ( Exception e )
		{
			lstLignes.add ( "Fichier introuvable : " + FrameAide.FICHIER_AIDE );
			lstLignes.add ( "Lancez l'application depuis le dossier du projet." );
		}

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		this.add ( new JScrollPane ( new PanelAide ( lstLignes ) ) );

		this.setVisible ( true );
	}

	/*-----------------------------------*/
	/* Panel qui dessine le texte        */
	/*-----------------------------------*/
	private class PanelAide extends JPanel
	{
		private List<String> lstLignes;

		public PanelAide ( List<String> lstLignes )
		{
			this.lstLignes = lstLignes;

			this.setBackground    ( Color.WHITE );
			this.setPreferredSize ( new Dimension ( 740, lstLignes.size() * 17 + 30 ) );
		}

		public void paintComponent ( Graphics g )
		{
			super.paintComponent ( g );

			g.setColor ( Color.BLACK );
			g.setFont  ( new Font ( "Monospaced", Font.PLAIN, 13 ) );

			for ( int cpt = 0; cpt < this.lstLignes.size(); cpt++ )
				g.drawString ( this.lstLignes.get ( cpt ), 15, 25 + cpt * 17 );
		}
	}
}
