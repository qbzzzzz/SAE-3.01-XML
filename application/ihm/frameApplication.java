package application.ihm;

import application.Controleur;
import application.metier.architecture_donnees.*;

import application.metier.architecture_donnees.enums.*;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Point;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.filechooser.FileNameExtensionFilter;


/*
 * Fenetre principale.
 *   NORD   : menus (panelGestion)
 *   OUEST  : boutons du diagramme, proprietes du composant selectionne,
 *            options d'affichage (panelOutils, qui contient PanelFormulaire)
 *   CENTRE : Cadre Graphique (PanelDiagramme)
 *   EST    : arborescence (PanelArborescence)
 *
 * Le Cadre Parametrage, c'est l'arborescence + les proprietes.
 *
 * La fenetre garde le composant selectionne (M1) et previent tous les panneaux
 * quand il change : c'est ce qui synchronise les deux cadres (L5).
 */
public class frameApplication extends JFrame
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
	private Controleur        ctrl;

	private panelOutils       panelOutils;
	private PanelDiagramme    panelDiagramme;
	private JScrollPane       scrollDiagramme;
	private PanelArborescence panelArborescence;
	private PanelFormulaire   panelFormulaire;
	private JLabel            lblEtat;          // barre d'etat : messages et erreurs

	// Selection (M1) : type de composant + indice de la classe (i) + indice du membre (j)
	private String typeSel;
	private int    iSel;
	private int    jSel;

	// L3 : options d'affichage generales (cases a cocher du panneau de gauche)
	private boolean afficherAttributs;
	private boolean afficherMethodes;
	private boolean afficherNomsLiens;
	private boolean afficherMultiplicites;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public frameApplication(Controleur ctrl)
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

		// On demande confirmation avant de quitter s'il y a des modifications
		this.setDefaultCloseOperation( JFrame.DO_NOTHING_ON_CLOSE );
		this.addWindowListener( new GestionFermeture() );

		/*===== GAUCHE : diagramme, proprietes, affichage =====*/
		// Le formulaire des proprietes est cree avant le panneau de gauche qui le contient
		this.panelFormulaire = new PanelFormulaire(this, ctrl);
		this.panelOutils     = new panelOutils(this, ctrl, this.panelFormulaire);
		this.add( this.panelOutils, BorderLayout.WEST );

		/*===== CENTRE : CADRE GRAPHIQUE =====*/
		this.panelDiagramme  = new PanelDiagramme(this, ctrl);
		this.scrollDiagramme = new JScrollPane(this.panelDiagramme);
		this.scrollDiagramme.getVerticalScrollBar  ().setUnitIncrement( 16 );
		this.scrollDiagramme.getHorizontalScrollBar().setUnitIncrement( 16 );
		this.add( this.scrollDiagramme, BorderLayout.CENTER );

		/*===== BARRE SUPERIEURE =====*/
		// Creee apres le diagramme : la barre de zoom (a gauche du bouton Annuler) en a besoin
		this.add( new panelGestion(this, ctrl, new PanelZoom(this.panelDiagramme)), BorderLayout.NORTH );

		/*===== DROITE : ARBORESCENCE =====*/
		this.panelArborescence = new PanelArborescence(this, ctrl);
		this.panelArborescence.setPreferredSize( new Dimension(300, 0) );
		this.add( this.panelArborescence, BorderLayout.EAST );

		/*===== BARRE D'ETAT =====*/
		this.lblEtat = new JLabel(" Pret");
		this.lblEtat.setFont( new Font("Arial", Font.BOLD, 13) );
		this.lblEtat.setBorder( BorderFactory.createEmptyBorder(4, 4, 4, 4) );
		this.add( this.lblEtat, BorderLayout.SOUTH );

		/*===== AFFICHAGE =====*/
		this.majProjet();
		this.setExtendedState( JFrame.MAXIMIZED_BOTH );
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

	public PanelDiagramme getPanelDiagramme() { return this.panelDiagramme;  }
	public JScrollPane    getScrollDiagramme(){ return this.scrollDiagramme; }


	/*============================*/
	/*===== L3 : AFFICHAGE =====*/
	/*============================*/
	public void setOptionsAffichage(boolean attributs, boolean methodes, boolean nomsLiens, boolean multiplicites)
	{
		this.afficherAttributs     = attributs;
		this.afficherMethodes      = methodes;
		this.afficherNomsLiens     = nomsLiens;
		this.afficherMultiplicites = multiplicites;

		this.panelDiagramme.majProjet();
	}


	/*=================================*/
	/*===== M1 / L5 : SELECTION =====*/
	/*=================================*/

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
	}

	public void deselectionner()
	{
		this.selectionner( null, -1, -1 );
	}


	/*=========================*/
	/*===== MISE A JOUR =====*/
	/*=========================*/

	// Appelee par le controleur apres chaque modification du modele
	public void majProjet()
	{
		// La selection n'existe peut-etre plus (suppression, annulation...)
		if ( !this.selectionValide() )
		{
			this.typeSel = null;
			this.iSel    = -1;
			this.jSel    = -1;
		}

		this.panelDiagramme   .majProjet();
		this.panelArborescence.majProjet();
		this.panelFormulaire  .majFormulaire();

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

	/*=======================================*/
	/*===== FICHIERS (L1, S1, S2, S3) =====*/
	/*=======================================*/

	public void nouveau()
	{
		if ( this.confirmerAbandon() )
			this.ctrl.nouveau();
	}

	// L1 : selecteur de fichier puis lecture
	public void ouvrir()
	{
		if ( !this.confirmerAbandon() ) return;

		JFileChooser choix = this.creerSelecteur( "xml", "Fichiers XML (*.xml)" );

		if ( choix.showOpenDialog(this) != JFileChooser.APPROVE_OPTION ) return;

		String erreur = this.ctrl.ouvrir( choix.getSelectedFile().getPath() );

		if ( erreur != null ) this.afficherErreur( erreur );
		else                  this.afficherMessage( "Fichier ouvert : " + choix.getSelectedFile().getPath() );
	}

	// S1 : retourne vrai si le diagramme a bien ete enregistre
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

	// S2 : choix d'un dossier et d'un nom de fichier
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

	// S3 : capture du Cadre Graphique puis ecriture du PDF
	public void exporterPdf()
	{
		String fichier = this.choisirFichierSauvegarde( "pdf", "Fichiers PDF (*.pdf)" );
		if ( fichier == null ) return;

		// On enleve la selection pour qu'elle n'apparaisse pas dans le PDF
		String type = this.typeSel;
		int    i    = this.iSel;
		int    j    = this.jSel;
		this.deselectionner();

		String erreur = this.panelDiagramme.exporterPdf( fichier );

		this.selectionner( type, i, j );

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

		if ( !fichier.toLowerCase().endsWith("." + extension) )
			fichier = fichier + "." + extension;

		return fichier;
	}

	/*============================================*/
	/*===== ACTIONS COMMUNES (menus, boutons) =====*/
	/*============================================*/
	// Aucune fenetre de saisie : le composant est cree avec des valeurs par defaut,
	// il est selectionne, et on le modifie dans le Cadre Parametrage.

	// A1 : nouvelle classe au milieu de la partie visible du diagramme
	public void nouvelleClasse()
	{
		Rectangle visible = this.scrollDiagramme.getViewport().getViewRect();

		int x = Math.max( 0, visible.x + visible.width  / 2 - 60 );
		int y = Math.max( 0, visible.y + visible.height / 2 - 40 );

		Point libre = this.panelDiagramme.trouverPlaceLibre( x, y );

		this.ctrl.creerClasse( libre.x, libre.y );
		this.selectionner( CLASSE, this.ctrl.getNbClasses() - 1, -1 );
		this.panelFormulaire.preparerSaisieNom();
		this.afficherMessage( "Classe ajoutee : tapez son nom puis Entree" );
	}

	// A2 : nouvel attribut dans la classe i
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

	// A2 : nouvelle methode dans la classe i
	public void nouvelleMethode(int i)
	{
		Classe classe = this.ctrl.getProjet().getClasse(i);

		this.ctrl.creerMethode( i );
		this.selectionner( METHODE, i, classe.getMethodes().size() - 1 );
		this.panelFormulaire.preparerSaisieNom();
	}

	// A3 : affiche le formulaire de creation d'un lien dans le Cadre Parametrage.
	// iDepart : classe de depart proposee (-1 si aucune)
	public void nouveauLien(int iDepart)
	{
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


	/*=======================================*/
	/*===== CLASSE INTERNE : FERMETURE =====*/
	/*=======================================*/
	private class GestionFermeture extends WindowAdapter
	{
		public void windowClosing(WindowEvent e)
		{
			frameApplication.this.quitter();
		}
	}
}
