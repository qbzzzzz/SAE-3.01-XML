package application.ihm;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.event.*;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import javax.swing.*;


/*
 * Barre de menus : Fichier, Edition, Affichage, Aide.
 * Les actions sont faites par la fenetre (FrameApplication), qui passe par le controleur.
 */
public class PanelGestion extends JPanel implements ActionListener
{
	private static final String TEXTE_ANNULER = "Annuler";
	private static final String TEXTE_LECTURE = "Lecture";
	private static final String TEXTE_EDITION = "Édition";


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private final JMenuItem itemNouveau;
	private final JMenuItem itemOuvrir;
	private final JMenuItem itemEnregistrer;
	private final JMenuItem itemEnregistrerSous;
	private final JMenuItem itemExporterPdf;
	private final JMenuItem itemQuitter;

	private final JMenuItem itemAnnuler;
	private final JMenuItem itemRetablir;
	private final JMenuItem itemSupprimer;
	private final JMenuItem itemNouvelleClasse;
	private final JMenuItem itemNouveauLien;
	private final JRadioButtonMenuItem itemVueLecture;
	private final JRadioButtonMenuItem itemVueEdition;

	private final JMenuItem itemManuelUtil;
	private final JMenuItem itemManuelProg;

	private final JToggleButton btnLecture;
	private final JToggleButton btnEdition;

	private final JButton btnAnnuler;
	private final JButton btnRetablir;

	private final FrameApplication frmAppli;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelGestion(FrameApplication frmAppli, PanelZoom panelZoom)
	{
		this.frmAppli = frmAppli;

		/*===== CONFIGURATION DU SELECTEUR DE FICHIERS =====*/
		UIManager.put( "FileChooser.openButtonText",          "Ouvrir"                  );
		UIManager.put( "FileChooser.saveButtonText",          "Enregistrer"             );
		UIManager.put( "FileChooser.cancelButtonText",        PanelGestion.TEXTE_ANNULER );

		UIManager.put( "FileChooser.openDialogTitleText",     "Ouvrir un fichier"       );
		UIManager.put( "FileChooser.saveDialogTitleText",     "Enregistrer un fichier"  );

		UIManager.put( "FileChooser.lookInLabelText",         "Rechercher dans :"       );
		UIManager.put( "FileChooser.saveInLabelText",         "Enregistrer dans :"      );
		UIManager.put( "FileChooser.fileNameLabelText",       "Nom du fichier :"        );
		UIManager.put( "FileChooser.filesOfTypeLabelText",    "Type de fichiers :"      );
		UIManager.put( "FileChooser.acceptAllFileFilterText", "Tous les fichiers"       );

		UIManager.put( "FileChooser.fileNameHeaderText",      "Nom"                     );
		UIManager.put( "FileChooser.fileSizeHeaderText",      "Taille"                  );
		UIManager.put( "FileChooser.fileTypeHeaderText",      "Type"                    );
		UIManager.put( "FileChooser.fileDateHeaderText",      "Date de modification"    );

		UIManager.put( "OptionPane.yesButtonText",            "Oui"                     );
		UIManager.put( "OptionPane.noButtonText",             "Non"                     );
		UIManager.put( "OptionPane.cancelButtonText",         PanelGestion.TEXTE_ANNULER );

		/*===== CREATION DES COMPOSANTS =====*/
		JMenuBar menuBarre   = new JMenuBar();
		JMenu    menuFichier = new JMenu("Fichier");
		JMenu    menuEdition = new JMenu(PanelGestion.TEXTE_EDITION);
		JMenu    menuVue     = new JMenu("Vue");
		JMenu    menuAide    = new JMenu("Aide");

		this.btnLecture = new JToggleButton(PanelGestion.TEXTE_LECTURE);
		this.btnEdition = new JToggleButton(PanelGestion.TEXTE_EDITION);
		ButtonGroup groupeMode = new ButtonGroup();
		groupeMode.add(this.btnLecture);
		groupeMode.add(this.btnEdition);
		this.btnEdition.setSelected(true);
		this.btnLecture.setFocusable(false);
		this.btnEdition.setFocusable(false);
		this.btnLecture.setMargin(new Insets(4, 10, 4, 10));
		this.btnEdition.setMargin(new Insets(4, 10, 4, 10));

		this.btnAnnuler  = new JButton("↶");
		this.btnRetablir = new JButton("↷");

		this.btnAnnuler .setToolTipText("Annuler (Ctrl+Z)");
		this.btnRetablir.setToolTipText("Rétablir (Ctrl+Y)");
		this.btnAnnuler.getAccessibleContext().setAccessibleName(PanelGestion.TEXTE_ANNULER);
		this.btnRetablir.getAccessibleContext().setAccessibleName("Rétablir");
		this.btnAnnuler.setFont(new Font("Dialog", Font.PLAIN, 15));
		this.btnRetablir.setFont(new Font("Dialog", Font.PLAIN, 15));
		this.btnAnnuler.setMargin(new Insets(1, 6, 1, 6));
		this.btnRetablir.setMargin(new Insets(1, 6, 1, 6));
		this.btnAnnuler.setFocusable(false);
		this.btnRetablir.setFocusable(false);
		this.btnAnnuler.setFocusPainted(false);
		this.btnRetablir.setFocusPainted(false);

		/*===== MENU FICHIER =====*/
		this.itemNouveau         = this.creerItem( "Nouveau",                KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK) );
		this.itemOuvrir          = this.creerItem( "Ouvrir",             	   KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK) );
		this.itemEnregistrer     = this.creerItem( "Enregistrer",            KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK) );
		this.itemEnregistrerSous = this.creerItem( "Enregistrer sous",       KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK) );
		this.itemExporterPdf     = this.creerItem( "Exporter en PDF",        KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK) );
		this.itemQuitter         = this.creerItem( "Quitter",                KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK) );

		/*===== MENU EDITION =====*/
		this.itemAnnuler         = this.creerItem( PanelGestion.TEXTE_ANNULER, KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK) );
		this.itemRetablir        = this.creerItem( "Rétablir",               KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK) );
		this.itemSupprimer       = this.creerItem( "Supprimer la sélection", KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0) );
		this.itemNouvelleClasse  = this.creerItem( "Ajouter une classe",     KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK) );
		this.itemNouveauLien     = this.creerItem( "Ajouter un lien",        KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK) );

		this.itemVueLecture = new JRadioButtonMenuItem(PanelGestion.TEXTE_LECTURE);
		this.itemVueEdition = new JRadioButtonMenuItem(PanelGestion.TEXTE_EDITION, true);
		ButtonGroup groupeVue = new ButtonGroup();
		groupeVue.add(this.itemVueLecture);
		groupeVue.add(this.itemVueEdition);
		this.itemVueLecture.addActionListener(this);
		this.itemVueEdition.addActionListener(this);

		/*===== MENU AIDE =====*/
		this.itemManuelUtil      = this.creerItem( "Manuel utilisateur",   	null );
		this.itemManuelProg		 = this.creerItem( "Manuel programmeur", 	null );


		Font fontMenu = new Font("Arial", Font.BOLD, 16);

		menuFichier.setFont( fontMenu );
		menuEdition.setFont( fontMenu );
		menuVue    .setFont( fontMenu );
		menuAide   .setFont( fontMenu );

		/*===== POSITIONNEMENT DES COMPOSANTS =====*/
		this.setLayout(new BorderLayout());

		menuFichier.add( this.itemNouveau         );
		menuFichier.add( this.itemOuvrir          );
		menuFichier.addSeparator();
		menuFichier.add( this.itemEnregistrer     );
		menuFichier.add( this.itemEnregistrerSous );
		menuFichier.addSeparator();
		menuFichier.add( this.itemExporterPdf     );
		menuFichier.addSeparator();
		menuFichier.add( this.itemQuitter         );

		menuEdition.add( this.itemAnnuler        );
		menuEdition.add( this.itemRetablir       );
		menuEdition.addSeparator();
		menuEdition.add( this.itemNouvelleClasse );
		menuEdition.add( this.itemNouveauLien    );
		menuEdition.add( this.itemSupprimer      );

		menuVue.add(this.itemVueLecture);
		menuVue.add(this.itemVueEdition);

		menuAide.add( this.itemManuelUtil    );
		menuAide.add( this.itemManuelProg    );

		menuBarre.add( menuFichier );
		menuBarre.add( menuEdition );
		menuBarre.add( menuVue     );
		menuBarre.add( menuAide    );

		this.add( menuBarre, BorderLayout.WEST );

		/*===== ZOOM ET HISTORIQUE =====*/
		JPanel panelBoutons = new JPanel( new FlowLayout(FlowLayout.RIGHT, 5, 0) );
		panelBoutons.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

		panelBoutons.add( this.btnAnnuler  );
		panelBoutons.add( this.btnRetablir );
		panelBoutons.add(Box.createHorizontalStrut(20));
		panelBoutons.add(panelZoom);

		this.add( panelBoutons, BorderLayout.EAST );

		/*===== MODES DE VUE =====*/
		JPanel panelCentre = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
		panelCentre.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
		panelCentre.add(this.btnLecture);
		panelCentre.add(this.btnEdition);
		this.add( panelCentre, BorderLayout.CENTER );

		int largeur = Math.max( menuBarre.getPreferredSize().width, panelBoutons.getPreferredSize().width );
		menuBarre   .setPreferredSize( new Dimension(largeur, menuBarre   .getPreferredSize().height) );
		panelBoutons.setPreferredSize( new Dimension(largeur, panelBoutons.getPreferredSize().height) );

		/*===== ACTIVATION DES COMPOSANTS =====*/
		this.btnLecture .addActionListener( this );
		this.btnEdition .addActionListener( this );
		this.btnAnnuler .addActionListener( this );
		this.btnRetablir.addActionListener( this );
	}

	public void actualiserMode(boolean lectureSeule)
	{
		this.btnLecture.setSelected(lectureSeule);
		this.btnEdition.setSelected(!lectureSeule);
		this.itemVueLecture.setSelected(lectureSeule);
		this.itemVueEdition.setSelected(!lectureSeule);
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/
	private JMenuItem creerItem(String texte, KeyStroke raccourci)
	{
		JMenuItem item = new JMenuItem(texte);

		item.setFont( new Font("Arial", Font.PLAIN, 15) );

		if ( raccourci != null )
			item.setAccelerator( raccourci );

		item.addActionListener( this );

		return item;
	}

	public void actionPerformed(ActionEvent e)
	{
		Object source = e.getSource();

		if ( this.traiterActionFichier(source) ) return;
		if ( this.traiterActionEdition(source) ) return;

		if ( source == this.itemNouveauLien )
		{
			int iDepart = -1;
			if ( FrameApplication.CLASSE.equals(this.frmAppli.getTypeSel()) )
				iDepart = this.frmAppli.getISel();

			this.frmAppli.nouveauLien( iDepart );
			return;
		}

		if ( source == this.itemManuelUtil )
			this.ouvrirManuel("lib/manuel_utilisateur.pdf");
		else if ( source == this.itemManuelProg )
			this.ouvrirManuel("lib/manuel_programmeur.pdf");
	}

	private boolean traiterActionFichier(Object source)
	{
		if ( source == this.itemNouveau )
			this.frmAppli.nouveau();
		else if ( source == this.itemOuvrir          )
			this.frmAppli.ouvrir();
		else if ( source == this.itemEnregistrer     )
			this.frmAppli.enregistrer();
		else if ( source == this.itemEnregistrerSous )
			this.frmAppli.enregistrerSous();
		else if ( source == this.itemExporterPdf     )
			this.frmAppli.exporterPdf();
		else if ( source == this.itemQuitter         )
			this.frmAppli.quitter();
		else
			return false;

		return true;
	}

	private boolean traiterActionEdition(Object source)
	{
		if ( source == this.itemAnnuler || source == this.btnAnnuler )
			this.frmAppli.annuler();
		else if ( source == this.itemRetablir || source == this.btnRetablir )
			this.frmAppli.retablir();
		else if ( source == this.itemSupprimer      )
			this.frmAppli.supprimerSelection();
		else if ( source == this.itemNouvelleClasse )
			this.frmAppli.nouvelleClasse();
		else if (source == this.btnLecture)
			this.frmAppli.setLectureSeule(true);
		else if (source == this.btnEdition)
			this.frmAppli.setLectureSeule(false);
		else if (source == this.itemVueLecture)
			this.frmAppli.setLectureSeule(true);
		else if (source == this.itemVueEdition)
			this.frmAppli.setLectureSeule(false);
		else
			return false;

		return true;
	}

	private void ouvrirManuel(String chemin)
	{
		try
		{
			Desktop.getDesktop().open( new File(chemin) );
		}
		catch (IOException ex)
		{
			this.frmAppli.afficherErreur("Impossible d'ouvrir le PDF : " + ex.getMessage());
		}
	}
}
