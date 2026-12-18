package application.ihm;

import application.Controleur;
import application.metier.architecture_donnees.*;

import application.metier.architecture_donnees.enums.*;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Frame;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;


/*
 * Fenetre principale.
 *   NORD   : menus (PanelGestion)
 *   OUEST  : boutons du diagramme, proprietes du composant selectionne,
 *            options d'affichage (panelOutils, qui contient PanelFormulaire)
 *   CENTRE : Cadre Graphique (PanelDiagramme)
 *   EST    : arborescence (PanelArborescence)
 *
 * Le Cadre Parametrage, c'est l'arborescence + les proprietes.
 *
 * La fenêtre garde l'élément sélectionné et avertit les panneaux lorsqu'il change,
 * afin de synchroniser les différentes vues.
 */
public class FrameApplication extends JFrame
{


	/*=====================*/
	/*===== CONSTANTES =====*/
	/*=====================*/
	public static final String CLASSE       = "classe";
	public static final String ATTRIBUT     = "attribut";
	public static final String CONSTANTE    = "constante";
	public static final String CONSTRUCTEUR = "constructeur";
	public static final String METHODE      = "methode";
	public static final String RELATION     = "relation";
	public static final String NOUVEAU_LIEN = "nouveau lien";   // formulaire de creation d'un lien


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private final Controleur        ctrl;

	private final PanelOutils       panelOutils;
	private final PanelDiagramme    panelDiagramme;
	private final JScrollPane       scrollDiagramme;
	private final PanelGestion      panelGestion;
	private final PanelArborescence panelArborescence;
	private final PanelFormulaire   panelFormulaire;
	private final JLabel            lblEtat;          // barre d'etat : messages et erreurs
	private final JLabel            lblCompteurs;

	// Composant selectionne : type, indice de classe et indice de membre.
	private String typeSel;
	private int    iSel;
	private int    jSel;

	// Options generales d'affichage.
	private boolean afficherAttributs;
	private boolean afficherMethodes;
	private boolean afficherNomsLiens;
	private boolean afficherMultiplicites;

	private boolean lectureSeule;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public FrameApplication(Controleur ctrl)
	{
		this.ctrl = ctrl;

		this.typeSel = null;
		this.iSel    = -1;
		this.jSel    = -1;

		this.afficherAttributs     = true;
		this.afficherMethodes      = true;
		this.afficherNomsLiens     = true;
		this.afficherMultiplicites = true;

		this.setTitle( "Editeur UML" );
		this.setSize( 1400, 850 );
		this.setLocationRelativeTo( null );

		this.setDefaultCloseOperation( WindowConstants.DO_NOTHING_ON_CLOSE ); // Confirme avant de quitter si le diagramme a change.
		this.addWindowListener( new GestionFermeture() );

		/*===== GAUCHE : diagramme, proprietes, affichage =====*/
		// Le formulaire des proprietes est cree avant le panneau de gauche qui le contient
		this.panelFormulaire = new PanelFormulaire(this, ctrl);
		this.panelOutils     = new PanelOutils(this, this.panelFormulaire);
		this.add( this.panelOutils, BorderLayout.WEST );

		/*===== CENTRE : CADRE GRAPHIQUE =====*/
		this.panelDiagramme  = new PanelDiagramme(this, ctrl);
		this.scrollDiagramme = new JScrollPane(this.panelDiagramme);
		this.scrollDiagramme.getVerticalScrollBar  ().setUnitIncrement( 16 );
		this.scrollDiagramme.getHorizontalScrollBar().setUnitIncrement( 16 );
		this.add( this.scrollDiagramme, BorderLayout.CENTER );

		/*===== BARRE SUPERIEURE =====*/
		this.panelGestion = new PanelGestion(this, new PanelZoom(this.panelDiagramme));
		this.add(this.panelGestion, BorderLayout.NORTH);

		/*===== DROITE : ARBORESCENCE =====*/
		this.panelArborescence = new PanelArborescence(this, ctrl);
		this.add( this.panelArborescence, BorderLayout.EAST );

		/*===== BARRE D'ETAT =====*/
		this.lblEtat = new JLabel(" Pret");
		this.lblEtat.setFont( new Font("Arial", Font.BOLD, 13) );
		this.lblEtat.setBorder( BorderFactory.createEmptyBorder(4, 4, 4, 4) );
		this.lblCompteurs = new JLabel();
		JPanel barreEtat = new JPanel( new BorderLayout() );
		barreEtat.add( this.lblEtat, BorderLayout.CENTER );
		barreEtat.add( this.lblCompteurs, BorderLayout.EAST );
		this.add( barreEtat, BorderLayout.SOUTH );

		/*===== AFFICHAGE =====*/
		this.majProjet();
		this.setExtendedState( Frame.MAXIMIZED_BOTH );
		this.setVisible( true );
	}


	/*===================*/
	/*===== GETTERS =====*/
	/*===================*/
	public String getTypeSel() { return this.typeSel; }
	public int    getISel()    { return this.iSel;    }
	public int    getJSel()    { return this.jSel;    }

	public boolean getAfficherAttributs()     { return this.afficherAttributs;     }
	public boolean getAfficherMethodes()      { return this.afficherMethodes;      }
	public boolean getAfficherNomsLiens()     { return this.afficherNomsLiens;     }
	public boolean getAfficherMultiplicites() { return this.afficherMultiplicites; }

	public boolean isLectureSeule() { return this.lectureSeule; }

	// active / désactive le mode lecture seule
	public void setLectureSeule(boolean lectureSeule)
	{
		this.ctrl.changerVue(lectureSeule);
	}

	public void appliquerModeLecture(boolean lectureSeule)
	{
		this.lectureSeule = lectureSeule;
		this.bloquer( this.panelOutils.getPanelCommun(), lectureSeule );
		this.panelGestion.actualiserMode(lectureSeule);
	}

	// Bloque (ou debloque) tout un panneau (s'occupe du fond aussi)
	private void bloquer(Container conteneur, boolean bloque)
	{
		Color fond = bloque ? new Color(205, 205, 205) : null;

		for ( Component comp : conteneur.getComponents() )
		{
			comp.setEnabled   ( !bloque );
			comp.setBackground( fond    );

			if ( comp instanceof JTextField )
				((JTextField) comp).setEditable( !bloque );

			if ( comp instanceof Container )
				this.bloquer( (Container) comp, bloque );
		}

		conteneur.setBackground( fond );
	}

	public void setOptionsAffichage(boolean attributs, boolean methodes, boolean nomsLiens, boolean multiplicites)
	{
		this.afficherAttributs     = attributs;
		this.afficherMethodes      = methodes;
		this.afficherNomsLiens     = nomsLiens;
		this.afficherMultiplicites = multiplicites;

		this.panelDiagramme.majProjet();
	}

	// Appelee par le Cadre Graphique ou par le Cadre Parametrage
	public void selectionner(String type, int i, int j)
	{
		this.afficherMessage( "" );

		this.typeSel = type;
		this.iSel    = i;
		this.jSel    = j;

		this.panelDiagramme   .majSelection();
		this.panelArborescence.majSelection();
		this.panelFormulaire  .majFormulaire();
		this.bloquer( this.panelOutils.getPanelCommun(), this.lectureSeule );
	}

	public void deselectionner()
	{
		this.selectionner( null, -1, -1 );
	}

	// appelee par le controleur apres chaque modification du modele
	public void majProjet()
	{
		if ( !this.selectionValide() )
		{
			this.typeSel = null;
			this.iSel    = -1;
			this.jSel    = -1;
		}

		this.panelDiagramme   .majProjet();
		this.panelArborescence.majProjet();
		this.panelFormulaire  .majFormulaire();
		this.bloquer( this.panelOutils.getPanelCommun(), this.lectureSeule );
		this.lblCompteurs.setText("Classes : " + this.ctrl.getNbClasses() +
		                          " | Relations : " + this.ctrl.getNbRelations());

		// Titre : nom du fichier, et * si le diagramme n'est pas enregistre
		String titre = "Editeur UML - ";

		if ( this.ctrl.getFichier() == null ) titre += "Nouveau diagramme";
		else                                  titre += new File(this.ctrl.getFichier()).getName();

		if ( this.ctrl.estModifie() ) titre += " *";

		this.setTitle( titre );
	}

	// Verifie que les indices selectionnes existent encore dans le projet
	private boolean selectionValide()
	{
		if ( this.typeSel == null ) return true;

		Projet projet = this.ctrl.getProjet();

		if ( this.typeSel.equals(NOUVEAU_LIEN) )
			return this.iSel < projet.getNbClasses();

		if ( this.typeSel.equals(RELATION) )
			return this.iSel >= 0 && this.iSel < projet.getNbRelations();

		if ( this.iSel < 0 || this.iSel >= projet.getNbClasses() ) return false;

		Classe classe = projet.getClasse( this.iSel );

		if ( this.typeSel.equals(ATTRIBUT)     ) return this.jSel >= 0 && this.jSel < classe.getAttributs().size();
		if ( this.typeSel.equals(CONSTANTE)    ) return this.jSel >= 0 && this.jSel < classe.getConstantesEnum().size();
		if ( this.typeSel.equals(CONSTRUCTEUR) ) return this.jSel >= 0 && this.jSel < classe.getConstructeurs().size();
		if ( this.typeSel.equals(METHODE)      ) return this.jSel >= 0 && this.jSel < classe.getMethodes().size();

		return true;
	}


	/*==================*/
	/*===== OUTILS =====*/
	/*==================*/
	// Les messages s'affichent dans la barre d'etat en bas de la fenetre (pas de fenetre popup)
	public void afficherErreur(String message)
	{
		this.lblEtat.setForeground( Color.RED );
		this.lblEtat.setText( " " + message );
	}

	public void afficherMessage(String message)
	{
		this.lblEtat.setForeground( Color.BLACK );
		this.lblEtat.setText( " " + message );
	}

	// Vrai si on peut abandonner le diagramme courant (enregistre, ou l'utilisateur accepte)
	public boolean confirmerAbandon()
	{
		if ( !this.ctrl.estModifie() ) return true;

		int reponse = JOptionPane.showConfirmDialog( this,
		                  "Le diagramme a ete modifie. Voulez-vous l'enregistrer ?",
		                  "Modifications non enregistrees",
		                  JOptionPane.YES_NO_CANCEL_OPTION );

		if ( reponse == JOptionPane.CANCEL_OPTION || reponse == JOptionPane.CLOSED_OPTION ) return false;
		if ( reponse == JOptionPane.NO_OPTION ) return true;

		// OUI : on enregistre
		return this.enregistrer();
	}

	public void nouveau()
	{
		if ( this.confirmerAbandon() )
			this.ctrl.nouveau();
	}

	public void ouvrir()
	{
		if ( !this.confirmerAbandon() ) return;

		JFileChooser choix = this.creerSelecteur( "xml", "Fichiers XML (*.xml)" );

		if ( choix.showOpenDialog(this) != JFileChooser.APPROVE_OPTION ) return;

		String erreur = this.ctrl.ouvrir( choix.getSelectedFile().getPath() );

		if ( erreur != null ) this.afficherErreur( erreur );
		else                  this.afficherMessage( "Fichier ouvert : " + choix.getSelectedFile().getPath() );
	}

	public boolean enregistrer()
	{
		if ( this.ctrl.getFichier() == null )
			return this.enregistrerSous();

		String erreur = this.ctrl.enregistrer();

		if ( erreur != null )
		{
			this.afficherErreur( erreur );
			return false;
		}

		this.afficherMessage( "Diagramme enregistre dans " + this.ctrl.getFichier() );
		return true;
	}

	public boolean enregistrerSous()
	{
		String fichier = this.choisirFichierSauvegarde( "xml", "Fichiers XML (*.xml)" );
		if ( fichier == null ) return false;

		String erreur = this.ctrl.enregistrerSous( fichier );

		if ( erreur != null )
		{
			this.afficherErreur( erreur );
			return false;
		}

		this.afficherMessage( "Diagramme enregistre dans " + fichier );
		return true;
	}

	public void exporterPdf()
	{
		String fichier = this.choisirFichierSauvegarde( "pdf", "Fichiers PDF (*.pdf)" );
		if ( fichier == null ) return;

		// On enleve la selection pour qu'elle n'apparaisse pas dans le PDF
		String type = this.typeSel;
		int    i    = this.iSel;
		int    j    = this.jSel;
		this.deselectionner();

		String erreur;
		try
		{
			erreur = this.panelDiagramme.exporterPdf(fichier);
		}
		finally
		{
			this.selectionner(type, i, j);
		}

		if ( erreur != null ) this.afficherErreur( erreur );
		else                  this.afficherMessage( "Diagramme exporte dans " + fichier );
	}

	// Selecteur qui ne montre que les fichiers d'une extension
	private JFileChooser creerSelecteur(String extension, String description)
	{
		// Dossier de depart : celui du fichier ouvert, sinon le dossier des exemples
		String dossier = ".";
		if ( new File("application/xml").isDirectory() )
			dossier = "application/xml";
		if ( this.ctrl.getFichier() != null )
			dossier = new File(this.ctrl.getFichier()).getParent();

		JFileChooser choix = new JFileChooser(dossier);
		choix.setFileFilter( new FileNameExtensionFilter(description, extension) );

		return choix;
	}

	// Retourne le chemin choisi (avec l'extension), ou null si on annule
	private String choisirFichierSauvegarde(String extension, String description)
	{
		JFileChooser choix = this.creerSelecteur( extension, description );

		if ( choix.showSaveDialog(this) != JFileChooser.APPROVE_OPTION ) return null;

		String fichier = choix.getSelectedFile().getPath();

		if ( !fichier.toLowerCase(Locale.ROOT).endsWith("." + extension) )
			fichier = fichier + "." + extension;

		return fichier;
	}

	public void nouvelleClasse()
	{
		if ( this.lectureSeule ) return;
		Rectangle visible = this.scrollDiagramme.getViewport().getViewRect();

		int x = Math.max( 0, visible.x + visible.width  / 2 - 60 );
		int y = Math.max( 0, visible.y + visible.height / 2 - 40 );

		Point libre = this.panelDiagramme.trouverPlaceLibre( x, y );

		this.ctrl.creerClasse( libre.x, libre.y );
		this.selectionner( CLASSE, this.ctrl.getNbClasses() - 1, -1 );
		this.panelFormulaire.preparerSaisieNom();
		this.afficherMessage( "Classe ajoutee : tapez son nom puis Entree" );
	}

	public void nouvelAttribut(int i)
	{
		Classe classe = this.ctrl.getProjet().getClasse(i);

		this.ctrl.creerAttribut( i );

		if ( classe.getDeclaration() == Declaration.ENUM )
			this.selectionner( CONSTANTE, i, classe.getConstantesEnum().size() - 1 );
		else
			this.selectionner( ATTRIBUT,  i, classe.getAttributs().size()      - 1 );

		this.panelFormulaire.preparerSaisieNom();
	}

	public void nouvelleMethode(int i)
	{
		Classe classe = this.ctrl.getProjet().getClasse(i);

		this.ctrl.creerMethode( i );
		this.selectionner( METHODE, i, classe.getMethodes().size() - 1 );
		this.panelFormulaire.preparerSaisieNom();
	}

	public void nouveauLien(int iDepart)
	{
		if ( this.lectureSeule ) return;
		if ( this.ctrl.getNbClasses() == 0 )
		{
			this.afficherErreur( "Il faut au moins une classe pour creer un lien" );
			return;
		}

		this.selectionner( NOUVEAU_LIEN, iDepart, -1 );
	}

	// Supprime le composant selectionne (Annuler permet de revenir en arriere)
	public void supprimerSelection()
	{
		if ( this.lectureSeule ) return;
		if ( this.typeSel == null || this.typeSel.equals(NOUVEAU_LIEN) )
		{
			this.afficherErreur( "Selectionnez d'abord un composant" );
			return;
		}

		String type = this.typeSel;
		int    i    = this.iSel;
		int    j    = this.jSel;

		// Apres la suppression on selectionne la classe (ou rien)
		if ( type.equals(CLASSE) || type.equals(RELATION) ) this.deselectionner();
		else                                                this.selectionner( CLASSE, i, -1 );

		if ( type.equals(CLASSE)       ) this.ctrl.supprimerClasse( i );
		if ( type.equals(RELATION)     ) this.ctrl.supprimerRelation( i );
		if ( type.equals(ATTRIBUT)     ) this.ctrl.supprimerAttribut( i, j );
		if ( type.equals(CONSTANTE)    ) this.ctrl.supprimerConstanteEnum( i, j );
		if ( type.equals(CONSTRUCTEUR) ) this.ctrl.supprimerConstructeur( i, j );
		if ( type.equals(METHODE)      ) this.ctrl.supprimerMethode( i, j );

		this.afficherMessage( "Supprime (Ctrl+Z pour annuler)" );
	}

	public void annuler()
	{
		if ( this.ctrl.peutAnnuler() ) this.ctrl.annuler();
	}

	public void retablir()
	{
		if ( this.ctrl.peutRetablir() ) this.ctrl.retablir();
	}

	public void quitter()
	{
		if ( this.confirmerAbandon() )
			System.exit( 0 );
	}

	private class GestionFermeture extends WindowAdapter
	{
		public void windowClosing(WindowEvent e)
		{
			FrameApplication.this.quitter();
		}
	}
}
