package xml2uml.ihm;

import xml2uml.Controleur;
import xml2uml.metier.Attribut;
import xml2uml.metier.Classe;
import xml2uml.metier.Methode;
import xml2uml.metier.TypeLien;
import xml2uml.metier.Verif;
import xml2uml.metier.Visibilite;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.*;
import javax.swing.*;

/** Caracteristiques de la classe selectionnee, dans le Cadre Parametrage :
  *  - M2.1 nom, visibilite, stereotypes, proprietes, position (x, y), L3.3 affichage des compartiments
  *  - M2.2 / A2 attributs et methodes (avec parametres et option d'affichage)
  *  - A3 ajout d'une relation qui part de cette classe
  * Les stereotypes et les proprietes s'ecrivent separes par des virgules : "abstract, leaf"
  * @author Equipe SAE 3.01
  */
public class PanelClasse extends JPanel implements ActionListener
{
	private Controleur          ctrl;
	private Classe              classe;

	// la classe
	private JTextField          txtNom;
	private PanelVisibilite     panelVisClasse;
	private JTextField          txtStereo;
	private JTextField          txtProp;
	private JSpinner            spnX;
	private JSpinner            spnY;
	private JCheckBox           cbVoirAttributs;
	private JCheckBox           cbVoirMethodes;
	private JButton             btnAppliquer;

	// les attributs
	private JTable              tblAttributs;
	private PanelVisibilite     panelVisAtt;
	private JTextField          txtNomAtt;
	private JTextField          txtTypeAtt;
	private JTextField          txtMultAtt;
	private JTextField          txtStereoAtt;
	private JTextField          txtPropAtt;
	private JCheckBox           cbStatiqueAtt;
	private JCheckBox           cbVisibleAtt;
	private JButton             btnModifierAtt;
	private JButton             btnAjouterAtt;

	// les methodes
	private JTable              tblMethodes;
	private PanelVisibilite     panelVisMet;
	private JTextField          txtNomMet;
	private JTextField          txtParamMet;
	private JTextField          txtTypeMet;
	private JTextField          txtMultMet;
	private JTextField          txtStereoMet;
	private JTextField          txtPropMet;
	private JCheckBox           cbStatiqueMet;
	private JCheckBox           cbVisibleMet;
	private JButton             btnModifierMet;
	private JButton             btnAjouterMet;

	// nouvelle relation
	private JComboBox<TypeLien> jcbTypeLien;
	private JComboBox<String>   jcbCible;
	private JButton             btnAjouterLien;

	public PanelClasse ( Controleur ctrl )
	{
		JPanel      panelProprietes, panelMembres, panelAttributs, panelMethodes, panelLien;
		JPanel      panelFormAtt, panelFormMet, panelFormLien;
		JScrollPane spAttributs, spMethodes;
		GereSouris  gereSouris;

		this.ctrl   = ctrl;
		this.classe = ctrl.getClasse ( ctrl.getNumClasseSel() );

		this.setLayout ( new BorderLayout ( 0, 12 ) );

		/*-------------------------*/
		/* Creation des composants */
		/*-------------------------*/

		// la classe
		panelProprietes = new JPanel ( new GridLayout ( 0, 2, 6, 4 ) );

		this.txtNom          = new JTextField ( this.classe.getNom() );
		this.panelVisClasse  = new PanelVisibilite();
		this.panelVisClasse.setVisibilite ( this.classe.getVisibilite() );
		this.txtStereo       = new JTextField ( Verif.ecrireListe ( this.classe.getStereotypes() ) );
		this.txtProp         = new JTextField ( Verif.ecrireListe ( this.classe.getProprietes () ) );
		this.spnX            = new JSpinner   ( new SpinnerNumberModel ( this.classe.getX(), 0, 100000, 10 ) );
		this.spnY            = new JSpinner   ( new SpinnerNumberModel ( this.classe.getY(), 0, 100000, 10 ) );
		this.cbVoirAttributs = new JCheckBox  ( "afficher les attributs", this.classe.getVoirAttributs() );
		this.cbVoirMethodes  = new JCheckBox  ( "afficher les methodes",  this.classe.getVoirMethodes () );
		this.btnAppliquer    = new JButton    ( "Appliquer" );

		// les attributs
		this.tblAttributs = new JTable ( new AttributModel ( this.classe ) );
		this.tblAttributs.setSelectionMode ( ListSelectionModel.SINGLE_SELECTION );
		spAttributs = new JScrollPane ( this.tblAttributs );
		spAttributs.setPreferredSize ( new Dimension ( 430, 110 ) );

		panelFormAtt = new JPanel ( new GridLayout ( 0, 2, 6, 4 ) );

		this.panelVisAtt    = new PanelVisibilite();
		this.txtNomAtt      = new JTextField();
		this.txtTypeAtt     = new JTextField();
		this.txtMultAtt     = new JTextField ( "1" );
		this.txtStereoAtt   = new JTextField();
		this.txtPropAtt     = new JTextField();
		this.cbStatiqueAtt  = new JCheckBox ( "statique (static)" );
		this.cbVisibleAtt   = new JCheckBox ( "visible", true );
		this.btnModifierAtt = new JButton   ( "Modifier l'attribut" );
		this.btnAjouterAtt  = new JButton   ( "Ajouter l'attribut"  );

		// les methodes
		this.tblMethodes = new JTable ( new MethodeModel ( this.classe ) );
		this.tblMethodes.setSelectionMode ( ListSelectionModel.SINGLE_SELECTION );
		spMethodes = new JScrollPane ( this.tblMethodes );
		spMethodes.setPreferredSize ( new Dimension ( 430, 110 ) );

		panelFormMet = new JPanel ( new GridLayout ( 0, 2, 6, 4 ) );

		this.panelVisMet    = new PanelVisibilite();
		this.txtNomMet      = new JTextField();
		this.txtParamMet    = new JTextField();
		this.txtTypeMet     = new JTextField ( "void" );
		this.txtMultMet     = new JTextField ( "1" );
		this.txtStereoMet   = new JTextField();
		this.txtPropMet     = new JTextField();
		this.cbStatiqueMet  = new JCheckBox ( "statique (static)" );
		this.cbVisibleMet   = new JCheckBox ( "visible", true );
		this.btnModifierMet = new JButton   ( "Modifier la methode" );
		this.btnAjouterMet  = new JButton   ( "Ajouter la methode"  );

		// valeurs par defaut de la DTD
		this.panelVisAtt.setVisibilite ( Visibilite.PRIVE  );
		this.panelVisMet.setVisibilite ( Visibilite.PUBLIC );

		// nouvelle relation
		panelFormLien = new JPanel ( new GridLayout ( 0, 2, 6, 4 ) );

		this.jcbTypeLien    = new JComboBox<TypeLien> ( TypeLien.values() );
		this.jcbCible       = new JComboBox<String>   ( this.ctrl.getNomsClasses() );
		this.btnAjouterLien = new JButton ( "Ajouter la relation" );

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		panelProprietes.add ( PanelClasse.titre ( "Classe " + this.classe.getNom() ) );
		panelProprietes.add ( new JLabel()                     );
		panelProprietes.add ( new JLabel ( "Nom :"           ) );
		panelProprietes.add ( this.txtNom                      );
		panelProprietes.add ( new JLabel ( "Stereotypes :"   ) );
		panelProprietes.add ( this.txtStereo                   );
		panelProprietes.add ( new JLabel ( "Proprietes :"    ) );
		panelProprietes.add ( this.txtProp                     );
		panelProprietes.add ( new JLabel ( "Position x :"    ) );
		panelProprietes.add ( this.spnX                        );
		panelProprietes.add ( new JLabel ( "Position y :"    ) );
		panelProprietes.add ( this.spnY                        );
		panelProprietes.add ( this.cbVoirAttributs             );
		panelProprietes.add ( this.cbVoirMethodes              );
		panelProprietes.add ( new JLabel ( "Visibilite :"    ) );
		panelProprietes.add ( new JLabel()                     );

		panelFormAtt.add ( new JLabel ( "Nom :"          ) );
		panelFormAtt.add ( this.txtNomAtt                  );
		panelFormAtt.add ( new JLabel ( "Type :"         ) );
		panelFormAtt.add ( this.txtTypeAtt                 );
		panelFormAtt.add ( new JLabel ( "Multiplicite :" ) );
		panelFormAtt.add ( this.txtMultAtt                 );
		panelFormAtt.add ( new JLabel ( "Stereotypes :"  ) );
		panelFormAtt.add ( this.txtStereoAtt               );
		panelFormAtt.add ( new JLabel ( "Proprietes :"   ) );
		panelFormAtt.add ( this.txtPropAtt                 );
		panelFormAtt.add ( this.cbStatiqueAtt              );
		panelFormAtt.add ( this.cbVisibleAtt               );
		panelFormAtt.add ( this.btnModifierAtt             );
		panelFormAtt.add ( this.btnAjouterAtt              );

		panelFormMet.add ( new JLabel ( "Nom :"          ) );
		panelFormMet.add ( this.txtNomMet                  );
		panelFormMet.add ( new JLabel ( "Parametres :"   ) );
		panelFormMet.add ( this.txtParamMet                );
		panelFormMet.add ( new JLabel ( "Type retour :"  ) );
		panelFormMet.add ( this.txtTypeMet                 );
		panelFormMet.add ( new JLabel ( "Multiplicite :" ) );
		panelFormMet.add ( this.txtMultMet                 );
		panelFormMet.add ( new JLabel ( "Stereotypes :"  ) );
		panelFormMet.add ( this.txtStereoMet               );
		panelFormMet.add ( new JLabel ( "Proprietes :"   ) );
		panelFormMet.add ( this.txtPropMet                 );
		panelFormMet.add ( this.cbStatiqueMet              );
		panelFormMet.add ( this.cbVisibleMet               );
		panelFormMet.add ( this.btnModifierMet             );
		panelFormMet.add ( this.btnAjouterMet              );

		panelFormLien.add ( new JLabel ( "Type :"             ) );
		panelFormLien.add ( this.jcbTypeLien                    );
		panelFormLien.add ( new JLabel ( "Classe d'arrivee :" ) );
		panelFormLien.add ( this.jcbCible                       );
		panelFormLien.add ( new JLabel()                        );
		panelFormLien.add ( this.btnAjouterLien                 );

		panelAttributs = new JPanel ( new BorderLayout ( 0, 4 ) );
		panelAttributs.add ( PanelClasse.titre ( "Attributs" ),                      BorderLayout.NORTH  );
		panelAttributs.add ( spAttributs,                                            BorderLayout.CENTER );
		panelAttributs.add ( PanelClasse.empiler ( this.panelVisAtt, panelFormAtt ), BorderLayout.SOUTH  );

		panelMethodes = new JPanel ( new BorderLayout ( 0, 4 ) );
		panelMethodes.add ( PanelClasse.titre ( "Methodes" ),                        BorderLayout.NORTH  );
		panelMethodes.add ( spMethodes,                                              BorderLayout.CENTER );
		panelMethodes.add ( PanelClasse.empiler ( this.panelVisMet, panelFormMet ),  BorderLayout.SOUTH  );

		panelMembres = new JPanel ( new BorderLayout ( 0, 12 ) );
		panelMembres.add ( panelAttributs, BorderLayout.NORTH  );
		panelMembres.add ( panelMethodes,  BorderLayout.CENTER );

		panelLien = new JPanel ( new BorderLayout ( 0, 4 ) );
		panelLien.add ( PanelClasse.titre ( "Nouvelle relation depuis " + this.classe.getNom() ), BorderLayout.NORTH  );
		panelLien.add ( panelFormLien,                                                          BorderLayout.CENTER );

		this.add ( PanelClasse.empiler ( panelProprietes,
		           PanelClasse.empiler ( this.panelVisClasse, PanelClasse.boutonADroite ( this.btnAppliquer ) ) ),
		           BorderLayout.NORTH );
		this.add ( panelMembres, BorderLayout.CENTER );
		this.add ( panelLien,    BorderLayout.SOUTH  );

		// L5 : le membre selectionne dans le Cadre Graphique est selectionne ici aussi
		if ( this.ctrl.getNumAttSel() != -1 )
		{
			this.tblAttributs.setRowSelectionInterval ( this.ctrl.getNumAttSel(), this.ctrl.getNumAttSel() );
			this.remplirAttribut ( this.ctrl.getNumAttSel() );
		}

		if ( this.ctrl.getNumMetSel() != -1 )
		{
			this.tblMethodes.setRowSelectionInterval ( this.ctrl.getNumMetSel(), this.ctrl.getNumMetSel() );
			this.remplirMethode ( this.ctrl.getNumMetSel() );
		}

		/*-------------------------------*/
		/* Activation des composants     */
		/*-------------------------------*/
		this.btnAppliquer  .addActionListener ( this );
		this.btnModifierAtt.addActionListener ( this );
		this.btnAjouterAtt .addActionListener ( this );
		this.btnModifierMet.addActionListener ( this );
		this.btnAjouterMet .addActionListener ( this );
		this.btnAjouterLien.addActionListener ( this );

		gereSouris = new GereSouris();
		this.tblAttributs.addMouseListener ( gereSouris );
		this.tblMethodes .addMouseListener ( gereSouris );
	}

	/** Place deux panels l'un sous l'autre */
	private static JPanel empiler ( JPanel panelHaut, JPanel panelBas )
	{
		JPanel panel = new JPanel ( new BorderLayout ( 0, 4 ) );

		panel.add ( panelHaut, BorderLayout.NORTH  );
		panel.add ( panelBas,  BorderLayout.CENTER );

		return panel;
	}

	/** Un bouton dans la colonne de droite d'une grille a 2 colonnes */
	private static JPanel boutonADroite ( JButton btn )
	{
		JPanel panel = new JPanel ( new GridLayout ( 1, 2, 6, 4 ) );

		panel.add ( new JLabel() );
		panel.add ( btn );

		return panel;
	}

	/** Label en gras pour les titres */
	static JLabel titre ( String texte )
	{
		JLabel lbl = new JLabel ( texte );
		lbl.setFont ( new Font ( "SansSerif", Font.BOLD, 13 ) );
		return lbl;
	}

	/** Remplit le formulaire avec l'attribut choisi */
	private void remplirAttribut ( int numAtt )
	{
		Attribut att = this.classe.getAttribut ( numAtt );

		this.panelVisAtt  .setVisibilite ( att.getVisibilite() );
		this.txtNomAtt    .setText       ( att.getNom() );
		this.txtTypeAtt   .setText       ( att.getType() );
		this.txtMultAtt   .setText       ( att.getMultiplicite() );
		this.txtStereoAtt .setText       ( Verif.ecrireListe ( att.getStereotypes() ) );
		this.txtPropAtt   .setText       ( Verif.ecrireListe ( att.getProprietes () ) );
		this.cbStatiqueAtt.setSelected   ( att.estStatique() );
		this.cbVisibleAtt .setSelected   ( att.estVisible () );
	}

	/** Remplit le formulaire avec la methode choisie */
	private void remplirMethode ( int numMet )
	{
		Methode met = this.classe.getMethode ( numMet );

		this.panelVisMet  .setVisibilite ( met.getVisibilite() );
		this.txtNomMet    .setText       ( met.getNom() );
		this.txtParamMet  .setText       ( met.getParametres() );
		this.txtTypeMet   .setText       ( met.getType() );
		this.txtMultMet   .setText       ( met.getMultiplicite() );
		this.txtStereoMet .setText       ( Verif.ecrireListe ( met.getStereotypes() ) );
		this.txtPropMet   .setText       ( Verif.ecrireListe ( met.getProprietes () ) );
		this.cbStatiqueMet.setSelected   ( met.estStatique() );
		this.cbVisibleMet .setSelected   ( met.estVisible () );
	}

	/** L5 : la classe est deplacee a la souris, on met a jour x et y */
	public void majPosition()
	{
		this.spnX.setValue ( this.classe.getX() );
		this.spnY.setValue ( this.classe.getY() );
	}

	public void actionPerformed ( ActionEvent e )
	{
		if ( e.getSource() == this.btnAppliquer )
			this.ctrl.majClasse ( this.txtNom.getText(), this.panelVisClasse.getVisibilite(),
			                      this.txtStereo.getText(), this.txtProp.getText(),
			                      (Integer) this.spnX.getValue(), (Integer) this.spnY.getValue(),
			                      this.cbVoirAttributs.isSelected(), this.cbVoirMethodes.isSelected() );

		if ( e.getSource() == this.btnModifierAtt )
			this.ctrl.majAttribut ( this.panelVisAtt.getVisibilite(), this.txtNomAtt.getText(), this.txtTypeAtt.getText(),
			                        this.txtMultAtt.getText(), this.txtStereoAtt.getText(), this.txtPropAtt.getText(),
			                        this.cbStatiqueAtt.isSelected(), this.cbVisibleAtt.isSelected() );

		if ( e.getSource() == this.btnAjouterAtt )
			this.ctrl.ajouterAttribut ( this.panelVisAtt.getVisibilite(), this.txtNomAtt.getText(), this.txtTypeAtt.getText(),
			                            this.txtMultAtt.getText(), this.txtStereoAtt.getText(), this.txtPropAtt.getText(),
			                            this.cbStatiqueAtt.isSelected(), this.cbVisibleAtt.isSelected() );

		if ( e.getSource() == this.btnModifierMet )
			this.ctrl.majMethode ( this.panelVisMet.getVisibilite(), this.txtNomMet.getText(), this.txtParamMet.getText(),
			                       this.txtTypeMet.getText(), this.txtMultMet.getText(), this.txtStereoMet.getText(),
			                       this.txtPropMet.getText(), this.cbStatiqueMet.isSelected(), this.cbVisibleMet.isSelected() );

		if ( e.getSource() == this.btnAjouterMet )
			this.ctrl.ajouterMethode ( this.panelVisMet.getVisibilite(), this.txtNomMet.getText(), this.txtParamMet.getText(),
			                           this.txtTypeMet.getText(), this.txtMultMet.getText(), this.txtStereoMet.getText(),
			                           this.txtPropMet.getText(), this.cbStatiqueMet.isSelected(), this.cbVisibleMet.isSelected() );

		if ( e.getSource() == this.btnAjouterLien )
			this.ctrl.ajouterLien ( (TypeLien) this.jcbTypeLien.getSelectedItem(), this.jcbCible.getSelectedIndex() );
	}

	/*-------------------------------------------------*/
	/* Clic dans un tableau : L5, le membre choisi est */
	/* aussi selectionne dans le Cadre Graphique       */
	/*-------------------------------------------------*/
	private class GereSouris extends MouseAdapter
	{
		public void mouseReleased ( MouseEvent e )
		{
			int numLigne;

			if ( e.getSource() == PanelClasse.this.tblAttributs )
			{
				numLigne = PanelClasse.this.tblAttributs.getSelectedRow();

				if ( numLigne != -1 )
				{
					PanelClasse.this.tblMethodes.clearSelection();
					PanelClasse.this.remplirAttribut ( numLigne );
					PanelClasse.this.ctrl.selectionnerAttribut ( numLigne );
				}
			}

			if ( e.getSource() == PanelClasse.this.tblMethodes )
			{
				numLigne = PanelClasse.this.tblMethodes.getSelectedRow();

				if ( numLigne != -1 )
				{
					PanelClasse.this.tblAttributs.clearSelection();
					PanelClasse.this.remplirMethode ( numLigne );
					PanelClasse.this.ctrl.selectionnerMethode ( numLigne );
				}
			}
		}
	}
}
