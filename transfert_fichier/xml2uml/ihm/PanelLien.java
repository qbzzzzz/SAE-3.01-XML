package xml2uml.ihm;

import xml2uml.Controleur;
import xml2uml.metier.Lien;
import xml2uml.metier.TypeLien;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.*;
import javax.swing.*;

/** Caracteristiques de la relation selectionnee (M2.3) :
  * nom, type, multiplicite de depart et multiplicite d'arrivee.
  * @author Equipe SAE 3.01
  */
public class PanelLien extends JPanel implements ActionListener
{
	private Controleur     ctrl;
	private Lien           lien;

	private JTextField     txtNom;
	private ButtonGroup    btgType;
	private JRadioButton[] tabRbType;
	private JTextField     txtMultSource;
	private JTextField     txtMultCible;
	private JButton        btnAppliquer;

	public PanelLien ( Controleur ctrl )
	{
		JPanel     panelHaut, panelType, panelBas;
		TypeLien[] tabTypes;

		this.ctrl = ctrl;
		this.lien = ctrl.getLien ( ctrl.getNumLienSel() );

		this.setLayout ( new BorderLayout ( 0, 6 ) );

		/*-------------------------*/
		/* Creation des composants */
		/*-------------------------*/
		panelHaut = new JPanel ( new GridLayout ( 0, 2, 6, 4 ) );
		panelType = new JPanel ( new GridLayout ( 2, 3 ) );
		panelBas  = new JPanel ( new GridLayout ( 0, 2, 6, 4 ) );

		this.txtNom = new JTextField ( this.lien.getNom() );

		// le type : un bouton radio par type de relation
		tabTypes       = TypeLien.values();
		this.btgType   = new ButtonGroup();
		this.tabRbType = new JRadioButton[tabTypes.length];

		for ( int cpt = 0; cpt < tabTypes.length; cpt++ )
		{
			this.tabRbType[cpt] = new JRadioButton ( tabTypes[cpt].getLibelle(), tabTypes[cpt] == this.lien.getType() );
			this.btgType.add ( this.tabRbType[cpt] );
			panelType   .add ( this.tabRbType[cpt] );
		}

		this.txtMultSource = new JTextField ( this.lien.getMultSource() );
		this.txtMultCible  = new JTextField ( this.lien.getMultCible () );
		this.btnAppliquer  = new JButton ( "Appliquer" );

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		panelHaut.add ( PanelClasse.titre ( "Relation" ) );
		panelHaut.add ( new JLabel() );
		panelHaut.add ( new JLabel ( "Classe de depart :"  ) );
		panelHaut.add ( new JLabel ( this.lien.getSource().getNom() ) );
		panelHaut.add ( new JLabel ( "Classe d'arrivee :"  ) );
		panelHaut.add ( new JLabel ( this.lien.getCible ().getNom() ) );
		panelHaut.add ( new JLabel ( "Nom :"               ) );
		panelHaut.add ( this.txtNom                          );
		panelHaut.add ( new JLabel ( "Type :"              ) );
		panelHaut.add ( new JLabel()                         );

		panelBas.add ( new JLabel ( "Multiplicite de depart :"  ) );
		panelBas.add ( this.txtMultSource                         );
		panelBas.add ( new JLabel ( "Multiplicite d'arrivee :" ) );
		panelBas.add ( this.txtMultCible                          );
		panelBas.add ( new JLabel()                               );
		panelBas.add ( this.btnAppliquer                          );

		this.add ( panelHaut, BorderLayout.NORTH  );
		this.add ( panelType, BorderLayout.CENTER );
		this.add ( panelBas,  BorderLayout.SOUTH  );

		/*-------------------------------*/
		/* Activation des composants     */
		/*-------------------------------*/
		this.btnAppliquer.addActionListener ( this );
	}

	public void actionPerformed ( ActionEvent e )
	{
		TypeLien type = null;

		for ( int cpt = 0; cpt < this.tabRbType.length; cpt++ )
			if ( this.tabRbType[cpt].isSelected() )
				type = TypeLien.values()[cpt];

		this.ctrl.majLien ( this.txtNom.getText(), type, this.txtMultSource.getText(), this.txtMultCible.getText() );
	}
}
