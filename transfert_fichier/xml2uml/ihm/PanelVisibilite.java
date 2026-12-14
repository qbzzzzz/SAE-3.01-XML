package xml2uml.ihm;

import xml2uml.metier.Visibilite;

import java.awt.GridLayout;
import javax.swing.*;

/** Quatre boutons radio pour choisir la visibilite d'un membre (M4).
  * @author Equipe SAE 3.01
  */
public class PanelVisibilite extends JPanel
{
	private ButtonGroup    btgVisibilite;
	private JRadioButton[] tabRb;

	public PanelVisibilite()
	{
		Visibilite[] tabVis = Visibilite.values();

		this.setLayout ( new GridLayout ( 1, tabVis.length ) );

		this.btgVisibilite = new ButtonGroup();
		this.tabRb         = new JRadioButton[tabVis.length];

		// un bouton par visibilite : + public, - prive, # protege, ~ paquetage
		for ( int cpt = 0; cpt < tabVis.length; cpt++ )
		{
			this.tabRb[cpt] = new JRadioButton ( tabVis[cpt].getSymbole() + " " + tabVis[cpt].getLibelle() );
			this.btgVisibilite.add ( this.tabRb[cpt] );
			this.add ( this.tabRb[cpt] );
		}
	}

	/** Retourne la visibilite cochee, ou null si aucun bouton n'est coche */
	public Visibilite getVisibilite()
	{
		for ( int cpt = 0; cpt < this.tabRb.length; cpt++ )
			if ( this.tabRb[cpt].isSelected() )
				return Visibilite.values()[cpt];

		return null;
	}

	public void setVisibilite ( Visibilite vis )
	{
		this.tabRb[vis.ordinal()].setSelected ( true );
	}
}
