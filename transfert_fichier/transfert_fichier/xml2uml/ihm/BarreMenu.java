package xml2uml.ihm;

import xml2uml.Controleur;

import java.awt.event.*;
import javax.swing.*;

/** La barre de menu (comme MaBarreMenu du TP11 de R2.02).
  * @author Equipe SAE 3.01
  */
public class BarreMenu extends JMenuBar implements ActionListener
{
	private Controleur ctrl;
	private JFrame     frameParent;

	private JMenuItem  menuiOuvrir;
	private JMenuItem  menuiEnregistrer;
	private JMenuItem  menuiEnregistrerSous;
	private JMenuItem  menuiExporterPdf;
	private JMenuItem  menuiQuitter;
	private JMenuItem  menuiPlacer;
	private JMenuItem  menuiAide;

	public BarreMenu ( Controleur ctrl, JFrame frameParent )
	{
		JMenu menuFichier, menuDiagramme, menuAide;

		this.ctrl        = ctrl;
		this.frameParent = frameParent;

		/*-------------------------*/
		/* Creation des composants */
		/*-------------------------*/
		menuFichier   = new JMenu ( "Fichier"   );
		menuDiagramme = new JMenu ( "Diagramme" );
		menuAide      = new JMenu ( "Aide"      );

		this.menuiOuvrir          = new JMenuItem ( "Ouvrir"                         );
		this.menuiEnregistrer     = new JMenuItem ( "Enregistrer"                    );
		this.menuiEnregistrerSous = new JMenuItem ( "Enregistrer sous"               );
		this.menuiExporterPdf     = new JMenuItem ( "Exporter en PDF"                );
		this.menuiQuitter         = new JMenuItem ( "Quitter"                        );
		this.menuiPlacer          = new JMenuItem ( "Positionner automatiquement les classes" );
		this.menuiAide            = new JMenuItem ( "Document utilisateur"           );

		// mnemonics et combinaisons clavier usuelles (TP11)
		menuFichier  .setMnemonic ( 'F' );
		menuDiagramme.setMnemonic ( 'D' );
		menuAide     .setMnemonic ( 'A' );

		this.menuiOuvrir         .setAccelerator ( KeyStroke.getKeyStroke ( KeyEvent.VK_O,  InputEvent.CTRL_DOWN_MASK ) );
		this.menuiEnregistrer    .setAccelerator ( KeyStroke.getKeyStroke ( KeyEvent.VK_S,  InputEvent.CTRL_DOWN_MASK ) );
		this.menuiEnregistrerSous.setAccelerator ( KeyStroke.getKeyStroke ( KeyEvent.VK_S,  InputEvent.CTRL_DOWN_MASK + InputEvent.SHIFT_DOWN_MASK ) );
		this.menuiQuitter        .setAccelerator ( KeyStroke.getKeyStroke ( KeyEvent.VK_F4, InputEvent.ALT_DOWN_MASK  ) );

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		menuFichier.add ( this.menuiOuvrir          );
		menuFichier.addSeparator();
		menuFichier.add ( this.menuiEnregistrer     );
		menuFichier.add ( this.menuiEnregistrerSous );
		menuFichier.add ( this.menuiExporterPdf     );
		menuFichier.addSeparator();
		menuFichier.add ( this.menuiQuitter         );

		menuDiagramme.add ( this.menuiPlacer );

		menuAide.add ( this.menuiAide );

		this.add ( menuFichier   );
		this.add ( menuDiagramme );
		this.add ( menuAide      );

		/*-------------------------------*/
		/* Activation des composants     */
		/*-------------------------------*/
		this.menuiOuvrir         .addActionListener ( this );
		this.menuiEnregistrer    .addActionListener ( this );
		this.menuiEnregistrerSous.addActionListener ( this );
		this.menuiExporterPdf    .addActionListener ( this );
		this.menuiQuitter        .addActionListener ( this );
		this.menuiPlacer         .addActionListener ( this );
		this.menuiAide           .addActionListener ( this );
	}

	public void actionPerformed ( ActionEvent e )
	{
		String fichier;

		// L1 : selecteur de fichier
		if ( e.getSource() == this.menuiOuvrir )
		{
			fichier = this.choisirFichier ( true );
			if ( fichier != null ) this.ctrl.ouvrir ( fichier );
		}

		// S1 : fichier d'origine
		if ( e.getSource() == this.menuiEnregistrer )
		{
			this.ctrl.enregistrer();
		}

		// S2 : fenetre de dialogue pour choisir le dossier et le nom
		if ( e.getSource() == this.menuiEnregistrerSous )
		{
			fichier = this.choisirFichier ( false );
			if ( fichier != null ) this.ctrl.enregistrerSous ( fichier );
		}

		// S3
		if ( e.getSource() == this.menuiExporterPdf )
		{
			fichier = this.choisirFichier ( false );
			if ( fichier != null ) this.ctrl.exporterPdf ( fichier );
		}

		if ( e.getSource() == this.menuiQuitter )
		{
			System.exit ( 0 );
		}

		// A4
		if ( e.getSource() == this.menuiPlacer )
		{
			this.ctrl.placerAutomatiquement();
		}

		// D1
		if ( e.getSource() == this.menuiAide )
		{
			new FrameAide();
		}
	}

	/** Ouvre un JFileChooser (TP11) et retourne le chemin choisi, ou null */
	private String choisirFichier ( boolean ouverture )
	{
		JFileChooser fc;
		int          retour;

		fc = new JFileChooser ( System.getProperty ( "user.dir" ) );

		if ( ouverture ) retour = fc.showOpenDialog ( this.frameParent );
		else             retour = fc.showSaveDialog ( this.frameParent );

		if ( retour != JFileChooser.APPROVE_OPTION ) return null;

		return fc.getSelectedFile().getAbsolutePath();
	}
}
