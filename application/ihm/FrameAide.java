package application.ihm;

import java.awt.BorderLayout;
import java.net.URL;

import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;


/*
 * D1 : le document utilisateur, consultable dans l'application (menu Aide).
 * Le texte est la page HTML aide/manuel.html (rangee a cote des classes de l'IHM).
 */
public class FrameAide extends JFrame implements HyperlinkListener
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private JEditorPane page;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public FrameAide()
	{
		this.setTitle( "Manuel d'utilisation" );
		this.setSize( 850, 750 );
		this.setLocationRelativeTo( null );

		this.page = new JEditorPane();
		this.page.setEditable( false );
		this.page.addHyperlinkListener( this );

		try
		{
			URL adresse = FrameAide.class.getResource("aide/manuel.html");
			this.page.setPage( adresse );
		}
		catch (Exception e)
		{
			this.page.setContentType( "text/html" );
			this.page.setText( "<html><body><h2>Manuel introuvable</h2>"
			                   + "<p>Consultez le fichier doc/Manuel_utilisateur.pdf</p></body></html>" );
		}

		this.add( new JScrollPane(this.page), BorderLayout.CENTER );
		this.setVisible( true );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	// Les liens du sommaire (#ancre) fonctionnent dans la fenetre
	public void hyperlinkUpdate(HyperlinkEvent e)
	{
		if ( e.getEventType() == HyperlinkEvent.EventType.ACTIVATED && e.getDescription().startsWith("#") )
			this.page.scrollToReference( e.getDescription().substring(1) );
	}
}
