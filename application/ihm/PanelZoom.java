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


// Barre de zoom du diagramme avec boutons, curseur et pourcentage.
public class PanelZoom extends JPanel implements ActionListener, ChangeListener, PropertyChangeListener
{


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private final PanelDiagramme diagramme;

	private final JButton btnMoins;
	private final JButton btnPlus;
	private final JSlider sliderZoom;
	private final JLabel  lblZoom;

	private boolean majEnCours;   // vrai quand c'est le programme (et pas l'utilisateur) qui bouge le curseur


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelZoom(PanelDiagramme diagramme)
	{
		this.diagramme  = diagramme;
		this.majEnCours = false;

		this.setLayout( new FlowLayout(FlowLayout.RIGHT, 4, 0) );

		/*===== CREATION DES COMPOSANTS =====*/
		Font police = new Font("Arial", Font.BOLD, 13);

		this.btnMoins = new JButton("-");
		this.btnPlus  = new JButton("+");

		this.btnMoins.setFont( police.deriveFont(14f) );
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

		/*===== POSITIONNEMENT DES COMPOSANTS =====*/
		this.add( this.btnMoins   );
		this.add( this.sliderZoom );
		this.add( this.btnPlus    );
		this.add( this.lblZoom    );

		/*===== ACTIVATION DES COMPOSANTS =====*/
		this.btnMoins  .addActionListener( this );
		this.btnPlus   .addActionListener( this );
		this.sliderZoom.addChangeListener( this );

		diagramme.addPropertyChangeListener( "zoom", this );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/
	public void actionPerformed(ActionEvent e)
	{
		if ( e.getSource() == this.btnMoins ) this.diagramme.setZoom( this.diagramme.getZoom() - PanelDiagramme.ZOOM_PAS );
		if ( e.getSource() == this.btnPlus  ) this.diagramme.setZoom( this.diagramme.getZoom() + PanelDiagramme.ZOOM_PAS );
	}

	// Ignore les changements du curseur provoqués par la synchronisation avec le diagramme.
	public void stateChanged(ChangeEvent e)
	{
		if ( this.majEnCours ) return;

		this.diagramme.setZoom( this.sliderZoom.getValue() / 100.0 );
	}

	// Synchronise la barre avec le niveau de zoom actuel.
	public void propertyChange(PropertyChangeEvent e)
	{
		int pourcent = (int) Math.round( this.diagramme.getZoom() * 100 );

		this.majEnCours = true;
		this.sliderZoom.setValue( pourcent );
		this.majEnCours = false;

		this.lblZoom.setText( pourcent + " %" );
	}
}
