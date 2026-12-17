package application.ihm;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.Font;
import java.awt.FlowLayout;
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

	private final JMenuItem itemManuelUtil;
	private final JMenuItem itemManuelProg;

<<<<<<< HEAD
	private JToggleButton btnLecture;   // active / desactive le mode lecture seule

	private JButton   btnAnnuler;
	private JButton   btnRetablir;
=======
	private final JButton   btnAnnuler;
	private final JButton   btnRetablir;
>>>>>>> 7250bf75d2f5625cb7b715d1c851a2455ecf03c9

	private final FrameApplication frmAppli;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelGestion(FrameApplication frmAppli, PanelZoom panelZoom)
	{
		this.frmAppli = frmAppli;

		/*-------------------------------*/
		/* Configuration du JFileChooser */
		/*-------------------------------*/
		UIManager.put( "FileChooser.openButtonText",          "Ouvrir"                  );
		UIManager.put( "FileChooser.saveButtonText",          "Enregistrer"             );
		UIManager.put( "FileChooser.cancelButtonText",        "Annuler"                 );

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
		UIManager.put( "OptionPane.cancelButtonText",         "Annuler"                 );

		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/
		JMenuBar menuBarre   = new JMenuBar();
		JMenu    menuFichier = new JMenu("Fichier");
		JMenu    menuEdition = new JMenu("Édition");
		JMenu    menuAide    = new JMenu("Aide");

		this.btnLecture  = new JToggleButton("Lecture seule");
		this.btnLecture.setFocusable( false );

		this.btnAnnuler  = new JButton("Annuler");
		this.btnRetablir = new JButton("Rétablir");

		this.btnAnnuler .setToolTipText("Annuler (Ctrl+Z)");
		this.btnRetablir.setToolTipText("Rétablir (Ctrl+Y)");

		// Menu Fichier
		this.itemNouveau         = this.creerItem( "Nouveau",                KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK) );
		this.itemOuvrir          = this.creerItem( "Ouvrir",             	   KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK) );
		this.itemEnregistrer     = this.creerItem( "Enregistrer",            KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK) );
		this.itemEnregistrerSous = this.creerItem( "Enregistrer sous",       KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK) );
		this.itemExporterPdf     = this.creerItem( "Exporter en PDF",        KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK) );
		this.itemQuitter         = this.creerItem( "Quitter",                KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK) );

		// Menu Édition
		this.itemAnnuler         = this.creerItem( "Annuler",                KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK) );
		this.itemRetablir        = this.creerItem( "Rétablir",               KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK) );
		this.itemSupprimer       = this.creerItem( "Supprimer la sélection", KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0) );
		this.itemNouvelleClasse  = this.creerItem( "Ajouter une classe",     KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK) );
		this.itemNouveauLien     = this.creerItem( "Ajouter un lien",        KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK) );
		// Menu Aide
		this.itemManuelUtil      = this.creerItem( "Manuel utilisateur",   	null );
		this.itemManuelProg		 = this.creerItem( "Manuel programmeur", 	null );


		Font fontMenu = new Font("Arial", Font.BOLD, 16);

		menuFichier.setFont( fontMenu );
		menuEdition.setFont( fontMenu );
		menuAide   .setFont( fontMenu );

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		this.setLayout( new BorderLayout() );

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

		menuAide.add( this.itemManuelUtil    );
		menuAide.add( this.itemManuelProg    );

		menuBarre.add( menuFichier );
		menuBarre.add( menuEdition );
		menuBarre.add( menuAide    );

		// Le "ressort" pousse les boutons tout a droite de la barre de menus
		menuBarre.add( Box.createHorizontalGlue() );
		menuBarre.add( this.btnAnnuler  );
		menuBarre.add( this.btnRetablir );

		this.add( menuBarre, BorderLayout.WEST );

		// Annuler / Retablir tout a droite de la barre de menus
		JPanel panelBoutons = new JPanel( new FlowLayout(FlowLayout.RIGHT, 5, 0) );

		panelBoutons.add( this.btnAnnuler  );
		panelBoutons.add( this.btnRetablir );

		this.add( panelBoutons, BorderLayout.EAST );

		// Au centre : bouton lecture seule, puis les reglages de zoom juste a sa droite.
		// Un espace de la largeur du zoom est mis a gauche du bouton : le bouton reste ainsi exactement au centre.
		JPanel panelCentre = new JPanel( new FlowLayout(FlowLayout.CENTER, 0, 0) );
		panelCentre.add( Box.createHorizontalStrut( panelZoom.getPreferredSize().width + 10 ) );
		panelCentre.add( this.btnLecture );
		panelCentre.add( Box.createHorizontalStrut(10) );
		panelCentre.add( panelZoom );
		this.add( panelCentre, BorderLayout.CENTER );

		int largeur = Math.max( menuBarre.getPreferredSize().width, panelBoutons.getPreferredSize().width );
		menuBarre   .setPreferredSize( new Dimension(largeur, menuBarre   .getPreferredSize().height) );
		panelBoutons.setPreferredSize( new Dimension(largeur, panelBoutons.getPreferredSize().height) );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/

		this.btnLecture .addActionListener( this );
		this.btnAnnuler .addActionListener( this );
		this.btnRetablir.addActionListener( this );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	// Cree un element de menu (police, raccourci clavier, ecouteur)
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
		if ( e.getSource() == this.itemNouveau         ) this.frmAppli.nouveau();
		if ( e.getSource() == this.itemOuvrir          ) this.frmAppli.ouvrir();
		if ( e.getSource() == this.itemEnregistrer     ) this.frmAppli.enregistrer();
		if ( e.getSource() == this.itemEnregistrerSous ) this.frmAppli.enregistrerSous();
		if ( e.getSource() == this.itemExporterPdf     ) this.frmAppli.exporterPdf();
		if ( e.getSource() == this.itemQuitter         ) this.frmAppli.quitter();

		if ( e.getSource() == this.itemAnnuler         ) this.frmAppli.annuler();
		if ( e.getSource() == this.itemRetablir        ) this.frmAppli.retablir();
		if ( e.getSource() == this.itemSupprimer       ) this.frmAppli.supprimerSelection();
		if ( e.getSource() == this.itemNouvelleClasse  ) this.frmAppli.nouvelleClasse();

		if ( e.getSource() == this.btnLecture  ) this.frmAppli.setLectureSeule( this.btnLecture.isSelected() );

		if ( e.getSource() == this.btnAnnuler  ) this.frmAppli.annuler();
		if ( e.getSource() == this.btnRetablir ) this.frmAppli.retablir();

		if ( e.getSource() == this.itemNouveauLien )
		{
			int iDepart = -1;
			if ( FrameApplication.CLASSE.equals(this.frmAppli.getTypeSel()) )
				iDepart = this.frmAppli.getISel();

			this.frmAppli.nouveauLien( iDepart );
		}

		if ( e.getSource() == this.itemManuelUtil )
		{
			try
			{
				File fichier = new File("lib/manuel_utilisateur.pdf");
				Desktop.getDesktop().open(fichier);
			}
			catch (IOException ex)
			{
				System.out.println("Impossible d'ouvrir le PDF : " + ex.getMessage());
			}
		}

		if ( e.getSource() == this.itemManuelProg )
		{
			try
			{
				File fichier = new File("lib/manuel_programmeur.pdf");
				Desktop.getDesktop().open(fichier);
			}
			catch (IOException ex)
			{
				System.out.println("Impossible d'ouvrir le PDF : " + ex.getMessage());
			}
		}
	}
}
