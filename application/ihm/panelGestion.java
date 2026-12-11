package application.ihm;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.*;
import javax.swing.*;

import application.Controleur;


public class panelGestion extends JPanel implements ActionListener
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private JMenuItem itemOuvrir;
	private JMenuItem itemEnregistrer;
	private JMenuItem itemEnregistrerSous;
	private JMenuItem itemExporterPdf;
	private JMenuItem itemAnnuler;
	private JMenuItem itemRetablir;
	private JMenuItem itemAide;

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

		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/
		JMenuBar menuBarre   = new JMenuBar();
		JMenu    menuFichier = new JMenu("Fichier");
		JMenu    menuEdition = new JMenu("Édition");
		JMenu    menuAide    = new JMenu("Aide");

		this.itemOuvrir          = new JMenuItem("Ouvrir");
		this.itemEnregistrer     = new JMenuItem("Enregistrer");
		this.itemEnregistrerSous = new JMenuItem("Enregistrer Sous");
		this.itemExporterPdf     = new JMenuItem("Exporter PDF");
		this.itemAnnuler         = new JMenuItem("Annuler");
		this.itemRetablir        = new JMenuItem("Rétablir");
		this.itemAide            = new JMenuItem("Manuel d'utilisation");

		Font fontMenu = new Font("Arial", Font.BOLD, 16);

		menuFichier              .setFont( fontMenu );
		menuEdition              .setFont( fontMenu );
		menuAide                 .setFont( fontMenu );
		this.itemOuvrir          .setFont( fontMenu );
		this.itemEnregistrer     .setFont( fontMenu );
		this.itemEnregistrerSous .setFont( fontMenu );
		this.itemExporterPdf     .setFont( fontMenu );
		this.itemAnnuler         .setFont( fontMenu );
		this.itemRetablir        .setFont( fontMenu );
		this.itemAide            .setFont( fontMenu );

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		this.setLayout( new BorderLayout() );

		menuFichier.add( this.itemOuvrir          );
		menuFichier.add( this.itemEnregistrer     );
		menuFichier.add( this.itemEnregistrerSous );
		menuFichier.addSeparator();
		menuFichier.add( this.itemExporterPdf     );

		menuEdition.add( this.itemAnnuler  );
		menuEdition.add( this.itemRetablir );

		menuAide.add( this.itemAide );

		menuBarre.add( menuFichier );
		menuBarre.add( menuEdition );
		menuBarre.add( menuAide    );

		this.add( menuBarre, BorderLayout.CENTER );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/
		this.itemOuvrir          .addActionListener( this );
		this.itemEnregistrer     .addActionListener( this );
		this.itemEnregistrerSous .addActionListener( this );
		this.itemExporterPdf     .addActionListener( this );
		this.itemAnnuler         .addActionListener( this );
		this.itemRetablir        .addActionListener( this );
		this.itemAide            .addActionListener( this );
	}

	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	public void actionPerformed(ActionEvent e)
	{
		if ( e.getSource() == this.itemOuvrir )
		{
			// Fenetre de choix du fichier, ouverte dans le dossier des XML
			JFileChooser choix = new JFileChooser("application/xml");

			if ( choix.showOpenDialog(this) == JFileChooser.APPROVE_OPTION )
				this.ctrl.ouvrir( choix.getSelectedFile().getPath() );
		}

		if ( e.getSource() == this.itemEnregistrer     ) { System.out.println("Enregistrer");      }
		if ( e.getSource() == this.itemEnregistrerSous ) { System.out.println("Enregistrer Sous"); }
		if ( e.getSource() == this.itemExporterPdf     ) { System.out.println("Exporter PDF");     }
		if ( e.getSource() == this.itemAnnuler         ) { System.out.println("Annuler");          }
		if ( e.getSource() == this.itemRetablir        ) { System.out.println("Retablir");         }
		if ( e.getSource() == this.itemAide            ) { System.out.println("Aide");             }
	}
}
