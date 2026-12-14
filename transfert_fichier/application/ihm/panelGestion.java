package application.ihm;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.*;
import javax.swing.*;

import application.Controleur;


/*
 * Barre de menus : Fichier, Edition, Affichage, Aide.
 * Les actions sont faites par la fenetre (frameApplication), qui passe par le controleur.
 */
public class panelGestion extends JPanel implements ActionListener
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private JMenuItem itemNouveau;
	private JMenuItem itemOuvrir;
	private JMenuItem itemEnregistrer;
	private JMenuItem itemEnregistrerSous;
	private JMenuItem itemExporterPdf;
	private JMenuItem itemQuitter;

	private JMenuItem itemAnnuler;
	private JMenuItem itemRetablir;
	private JMenuItem itemSupprimer;
	private JMenuItem itemNouvelleClasse;
	private JMenuItem itemNouveauLien;
	private JMenuItem itemPositionner;

	private JMenuItem itemAide;
	private JMenuItem itemAPropos;

	private frameApplication frmAppli;
	private Controleur       ctrl;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public panelGestion(frameApplication frmAppli, Controleur ctrl)
	{
		this.frmAppli = frmAppli;
		this.ctrl     = ctrl;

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

		this.itemNouveau         = this.creerItem( "Nouveau",                    KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK) );
		this.itemOuvrir          = this.creerItem( "Ouvrir...",                  KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK) );
		this.itemEnregistrer     = this.creerItem( "Enregistrer",                KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK) );
		this.itemEnregistrerSous = this.creerItem( "Enregistrer sous...",        KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK) );
		this.itemExporterPdf     = this.creerItem( "Exporter en PDF...",         KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK) );
		this.itemQuitter         = this.creerItem( "Quitter",                    KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK) );

		this.itemAnnuler         = this.creerItem( "Annuler",                    KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK) );
		this.itemRetablir        = this.creerItem( "Rétablir",                   KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK) );
		this.itemSupprimer       = this.creerItem( "Supprimer la sélection",     KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0) );
		this.itemNouvelleClasse  = this.creerItem( "Ajouter une classe...",      null );
		this.itemNouveauLien     = this.creerItem( "Ajouter un lien...",         null );
		this.itemPositionner     = this.creerItem( "Positionner automatiquement", null );

		this.itemAide            = this.creerItem( "Manuel d'utilisation",       KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0) );
		this.itemAPropos         = this.creerItem( "À propos",                   null );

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
		menuEdition.addSeparator();
		menuEdition.add( this.itemPositionner    );

		menuAide.add( this.itemAide    );
		menuAide.add( this.itemAPropos );

		menuBarre.add( menuFichier );
		menuBarre.add( menuEdition );
		menuBarre.add( menuAide    );

		this.add( menuBarre, BorderLayout.CENTER );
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
		if ( e.getSource() == this.itemNouvelleClasse  ) this.frmAppli.nouvelleClasse( -1, -1 );
		if ( e.getSource() == this.itemPositionner     ) this.ctrl.positionnerAutomatiquement();

		if ( e.getSource() == this.itemNouveauLien )
		{
			int iDepart = -1;
			if ( frameApplication.CLASSE.equals(this.frmAppli.getTypeSel()) )
				iDepart = this.frmAppli.getISel();

			this.frmAppli.nouveauLien( iDepart );
		}

		if ( e.getSource() == this.itemAide )
			new FrameAide();

		if ( e.getSource() == this.itemAPropos )
			JOptionPane.showMessageDialog( this.frmAppli,
			    "Editeur UML - SAE 3.01\nGenerateur de diagrammes de classes UML a partir d'un fichier XML\nIUT du Havre - BUT Informatique",
			    "À propos", JOptionPane.INFORMATION_MESSAGE );
	}
}
