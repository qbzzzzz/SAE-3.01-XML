package application.ihm;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.event.*;
import javax.swing.*;

import application.Controleur;


/*
 * Barre de menus : Fichier, Edition, Affichage, Aide.
 * Les actions sont faites par la fenetre (FrameApplication), qui passe par le controleur.
 */
public class PanelGestion extends JPanel implements ActionListener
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

	private JButton   btnAnnuler;
	private JButton   btnRetablir;

	private FrameApplication frmAppli;
	private Controleur       ctrl;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelGestion(FrameApplication frmAppli, Controleur ctrl, PanelZoom panelZoom)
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

		this.btnAnnuler  = new JButton("Annuler");
		this.btnRetablir = new JButton("Rétablir");

		this.itemNouveau         = this.creerItem( "Nouveau",                    	null );
		this.itemOuvrir          = this.creerItem( "Ouvrir...",                  	null );
		this.itemEnregistrer     = this.creerItem( "Enregistrer",                	null );
		this.itemEnregistrerSous = this.creerItem( "Enregistrer sous...",        	null );
		this.itemExporterPdf     = this.creerItem( "Exporter en PDF...",         	null );
		this.itemQuitter         = this.creerItem( "Quitter",                    	null );

		this.itemAnnuler         = this.creerItem( "Annuler",                    	null );
		this.itemRetablir        = this.creerItem( "Rétablir",                   	null );
		this.itemSupprimer       = this.creerItem( "Supprimer la sélection",     	null );
		this.itemNouvelleClasse  = this.creerItem( "Ajouter une classe",         	null );
		this.itemNouveauLien     = this.creerItem( "Ajouter un lien",            	null );
		this.itemPositionner     = this.creerItem( "Positionner automatiquement", null );

		this.itemAide            = this.creerItem( "Manuel d'utilisation",       	null );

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

		menuBarre.add( menuFichier );
		menuBarre.add( menuEdition );
		menuBarre.add( menuAide    );

		// Le "ressort" pousse les boutons tout a droite de la barre de menus
		menuBarre.add( Box.createHorizontalGlue() );
		menuBarre.add( this.btnAnnuler  );
		menuBarre.add( this.btnRetablir );

		this.add( menuBarre, BorderLayout.CENTER );

		// Zoom, puis boutons Annuler / Retablir a droite de la barre de menus
		JPanel panelBoutons = new JPanel( new FlowLayout(FlowLayout.RIGHT, 5, 0) );

		panelBoutons.add( panelZoom );
		panelBoutons.add( Box.createHorizontalStrut(10) );
		panelBoutons.add( this.btnAnnuler  );
		panelBoutons.add( this.btnRetablir );

		this.add( panelBoutons, BorderLayout.EAST );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/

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
		if ( e.getSource() == this.itemPositionner     ) this.ctrl.positionnerAutomatiquement();

		if ( e.getSource() == this.btnAnnuler  ) this.frmAppli.annuler();
		if ( e.getSource() == this.btnRetablir ) this.frmAppli.retablir();

		if ( e.getSource() == this.itemNouveauLien )
		{
			int iDepart = -1;
			if ( FrameApplication.CLASSE.equals(this.frmAppli.getTypeSel()) )
				iDepart = this.frmAppli.getISel();

			this.frmAppli.nouveauLien( iDepart );
		}

		if ( e.getSource() == this.itemAide )
			new FrameAide();
	}
}
