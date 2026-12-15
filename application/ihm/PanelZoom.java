package application.ihm;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;


//mini barre de zoom pour le diagramme : boutons + et -, curseur, affichage du pourcentage
public class PanelZoom extends JPanel implements ActionListener, ChangeListener, PropertyChangeListener
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private PanelDiagramme diagramme;

	private JButton btnMoins;
	private JButton btnPlus;
	private JSlider sliderZoom;
	private JLabel  lblZoom;

	private boolean majEnCours;   // vrai quand c'est le programme (et pas l'utilisateur) qui bouge le curseur


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelZoom(PanelDiagramme diagramme)
	{
		this.diagramme  = diagramme;
		this.majEnCours = false;

		this.setLayout( new FlowLayout(FlowLayout.RIGHT, 4, 0) );

		/*-------------------------*/
		/* Creation des composants */
		/*-------------------------*/
		Font police = new Font("Arial", Font.BOLD, 13);

		this.btnMoins = new JButton("-");
		this.btnPlus  = new JButton("+");

		this.btnMoins.setFont( police );
		this.btnPlus .setFont( police );

		this.btnMoins.setMargin( new Insets(0, 6, 0, 6) );
		this.btnPlus .setMargin( new Insets(0, 6, 0, 6) );

		this.btnMoins.setFocusable( false );
		this.btnPlus .setFocusable( false );

		this.btnMoins.setToolTipText( "Dezoomer" );
		this.btnPlus .setToolTipText( "Zoomer"   );

		// Le curseur va de 30 % a 300 %
		int min = (int) Math.round( PanelDiagramme.ZOOM_MIN * 100 );
		int max = (int) Math.round( PanelDiagramme.ZOOM_MAX * 100 );
		int val = (int) Math.round( diagramme.getZoom()     * 100 );

		this.sliderZoom = new JSlider( min, max, val );
		this.sliderZoom.setPreferredSize( new Dimension(130, 22) );
		this.sliderZoom.setFocusable( false );

		this.lblZoom = new JLabel( val + " %", SwingConstants.RIGHT );
		this.lblZoom.setFont( police );
		this.lblZoom.setPreferredSize( new Dimension(50, 22) );

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		this.add( this.btnMoins   );
		this.add( this.sliderZoom );
		this.add( this.btnPlus    );
		this.add( this.lblZoom    );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/
		this.btnMoins  .addActionListener( this );
		this.btnPlus   .addActionListener( this );
		this.sliderZoom.addChangeListener( this );

		diagramme.addPropertyChangeListener( "zoom", this );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	// Boutons - et +
	public void actionPerformed(ActionEvent e)
	{
		if ( e.getSource() == this.btnMoins ) this.diagramme.setZoom( this.diagramme.getZoom() - PanelDiagramme.ZOOM_PAS );
		if ( e.getSource() == this.btnPlus  ) this.diagramme.setZoom( this.diagramme.getZoom() + PanelDiagramme.ZOOM_PAS );
	}

	// Curseur deplace par l'utilisateur
	public void stateChanged(ChangeEvent e)
	{
		if ( this.majEnCours ) return;

		this.diagramme.setZoom( this.sliderZoom.getValue() / 100.0 );
	}

	// Le zoom du diagramme a change (molette, boutons, curseur) : on met la barre a jour
	public void propertyChange(PropertyChangeEvent e)
	{
		int pourcent = (int) Math.round( this.diagramme.getZoom() * 100 );

		this.majEnCours = true;
		this.sliderZoom.setValue( pourcent );
		this.majEnCours = false;

		this.lblZoom.setText( pourcent + " %" );
	}
}
