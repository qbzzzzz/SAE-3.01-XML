package application.ihm;

import application.Controleur;
import application.metier.architecture_donnees.*;

import application.metier.architecture_donnees.enums.*;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;

import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;


/*
 * Fenetre principale.
 *   NORD   : menus (panelGestion)
 *   OUEST  : outils et options d'affichage (panelOutils)
 *   CENTRE : Cadre Graphique (PanelDiagramme)
 *   EST    : Cadre Parametrage (arborescence + formulaire)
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


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private Controleur        ctrl;

	private panelOutils       panelOutils;
	private PanelDiagramme    panelDiagramme;
	private JScrollPane       scrollDiagramme;
	private PanelArborescence panelArborescence;
	private PanelFormulaire   panelFormulaire;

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

		/*===== BARRE SUPERIEURE =====*/
		this.add( new panelGestion(this, ctrl), BorderLayout.NORTH );

		/*===== BARRE LATERALE =====*/
		this.panelOutils = new panelOutils(this, ctrl);
		this.add( this.panelOutils, BorderLayout.WEST );

		/*===== CADRE GRAPHIQUE =====*/
		this.panelDiagramme  = new PanelDiagramme(this, ctrl);
		this.scrollDiagramme = new JScrollPane(this.panelDiagramme);
		this.scrollDiagramme.getVerticalScrollBar  ().setUnitIncrement( 16 );
		this.scrollDiagramme.getHorizontalScrollBar().setUnitIncrement( 16 );

		/*===== CADRE PARAMETRAGE =====*/
		this.panelArborescence = new PanelArborescence(this, ctrl);
		this.panelFormulaire   = new PanelFormulaire  (this, ctrl);

		JScrollPane scrollFormulaire = new JScrollPane(this.panelFormulaire,
		                                               JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
		                                               JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrollFormulaire.getVerticalScrollBar().setUnitIncrement( 16 );

		JSplitPane cadreParametrage = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
		                                             this.panelArborescence, scrollFormulaire);
		cadreParametrage.setDividerLocation( 300 );
		cadreParametrage.setPreferredSize( new Dimension(340, 0) );
		cadreParametrage.setMinimumSize  ( new Dimension(250, 0) );

		// Le diagramme prend toute la place restante
		JSplitPane separation = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
		                                       this.scrollDiagramme, cadreParametrage);
		separation.setResizeWeight( 1.0 );

		this.add( separation, BorderLayout.CENTER );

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
	public void afficherErreur(String message)
	{
		JOptionPane.showMessageDialog( this, message, "Erreur", JOptionPane.ERROR_MESSAGE );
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

		if ( erreur != null )
			this.afficherErreur( erreur );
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
		else                  JOptionPane.showMessageDialog( this, "Diagramme exporte dans " + fichier );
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

		if ( new File(fichier).exists() )
		{
			int reponse = JOptionPane.showConfirmDialog( this, "Le fichier existe deja. Le remplacer ?",
			                                             "Confirmation", JOptionPane.YES_NO_OPTION );
			if ( reponse != JOptionPane.YES_OPTION ) return null;
		}

		return fichier;
	}

	/*============================================*/
	/*===== ACTIONS COMMUNES (menus, boutons) =====*/
	/*============================================*/

	// A1 : nouvelle classe. x, y : position voulue (-1 : au milieu de la partie visible)
	public void nouvelleClasse(int x, int y)
	{
		String nom = JOptionPane.showInputDialog( this, "Nom de la nouvelle classe :",
		                                          "Ajouter une classe", JOptionPane.QUESTION_MESSAGE );
		if ( nom == null ) return;

		if ( x < 0 || y < 0 )
		{
			Rectangle visible = this.scrollDiagramme.getViewport().getViewRect();
			x = visible.x + visible.width  / 2 - 60;
			y = visible.y + visible.height / 2 - 40;
		}

		String erreur = this.ctrl.creerClasse( nom.trim(), Math.max(0, x), Math.max(0, y) );

		if ( erreur != null ) this.afficherErreur( erreur );
		else                  this.selectionner( CLASSE, this.ctrl.getNbClasses() - 1, -1 );
	}

	// A2 : nouvel attribut dans la classe i
	public void nouvelAttribut(int i)
	{
		JTextField             txtNom     = new JTextField(12);
		JTextField             txtType    = new JTextField("int", 12);
		JComboBox<Visibilite>  cbVisibilite = new JComboBox<Visibilite>(Visibilite.values());
		cbVisibilite.setSelectedItem( Visibilite.PRIVATE );

		Object[] message = { "Nom :", txtNom, "Type :", txtType, "Visibilite :", cbVisibilite };

		int reponse = JOptionPane.showConfirmDialog( this, message, "Ajouter un attribut",
		                                             JOptionPane.OK_CANCEL_OPTION );
		if ( reponse != JOptionPane.OK_OPTION ) return;

		Classe classe = this.ctrl.getProjet().getClasse(i);
		boolean estEnum = classe.getDeclaration() == Declaration.ENUM;

		String erreur = this.ctrl.creerAttribut( i, txtNom.getText().trim(), txtType.getText().trim(),
		                                         (Visibilite) cbVisibilite.getSelectedItem() );

		if ( erreur != null ) this.afficherErreur( erreur );
		else if ( estEnum )   this.selectionner( CONSTANTE, i, classe.getConstantesEnum().size() - 1 );
		else                  this.selectionner( ATTRIBUT,  i, classe.getAttributs().size()      - 1 );
	}

	// A2 : nouvelle methode dans la classe i
	public void nouvelleMethode(int i)
	{
		JTextField            txtNom        = new JTextField(12);
		JTextField            txtType       = new JTextField("void", 12);
		JTextField            txtParametres = new JTextField(12);
		JComboBox<Visibilite> cbVisibilite  = new JComboBox<Visibilite>(Visibilite.values());

		Object[] message = { "Nom :", txtNom, "Type de retour :", txtType,
		                     "Parametres (ex : a : int, b : String) :", txtParametres,
		                     "Visibilite :", cbVisibilite };

		int reponse = JOptionPane.showConfirmDialog( this, message, "Ajouter une methode",
		                                             JOptionPane.OK_CANCEL_OPTION );
		if ( reponse != JOptionPane.OK_OPTION ) return;

		Classe classe = this.ctrl.getProjet().getClasse(i);
		String nom    = txtNom.getText().trim();

		String erreur = this.ctrl.creerMethode( i, nom, txtType.getText().trim(),
		                                        (Visibilite) cbVisibilite.getSelectedItem(),
		                                        txtParametres.getText().trim() );

		if ( erreur != null )                  this.afficherErreur( erreur );
		else if ( nom.equals(classe.getNom()) ) this.selectionner( CONSTRUCTEUR, i, classe.getConstructeurs().size() - 1 );
		else                                    this.selectionner( METHODE,      i, classe.getMethodes().size()      - 1 );
	}

	// A3 : nouveau lien. iDepart : classe de depart proposee (-1 si aucune)
	public void nouveauLien(int iDepart)
	{
		Projet projet = this.ctrl.getProjet();

		if ( projet.getNbClasses() == 0 )
		{
			this.afficherErreur( "Il faut au moins une classe pour creer un lien" );
			return;
		}

		String[] tabNoms = new String[projet.getNbClasses()];
		for ( int cpt = 0; cpt < tabNoms.length; cpt++ )
			tabNoms[cpt] = projet.getClasse(cpt).getNom();

		JTextField              txtNom         = new JTextField(12);
		JComboBox<TypeRelation> cbType         = new JComboBox<TypeRelation>(TypeRelation.values());
		JComboBox<String>       cbDepart       = new JComboBox<String>(tabNoms);
		JComboBox<String>       cbArrivee      = new JComboBox<String>(tabNoms);
		JTextField              txtMultDepart  = new JTextField(6);
		JTextField              txtMultArrivee = new JTextField(6);

		if ( iDepart >= 0 ) cbDepart.setSelectedIndex( iDepart );

		Object[] message = { "Type :", cbType, "Nom (facultatif) :", txtNom,
		                     "Classe de depart :", cbDepart, "Classe d'arrivee :", cbArrivee,
		                     "Multiplicite de depart (ex : 1, 0..*) :", txtMultDepart,
		                     "Multiplicite d'arrivee :", txtMultArrivee };

		int reponse = JOptionPane.showConfirmDialog( this, message, "Ajouter un lien",
		                                             JOptionPane.OK_CANCEL_OPTION );
		if ( reponse != JOptionPane.OK_OPTION ) return;

		String erreur = this.ctrl.creerRelation( txtNom.getText().trim(),
		                                         (TypeRelation) cbType.getSelectedItem(),
		                                         cbDepart.getSelectedIndex(), cbArrivee.getSelectedIndex(),
		                                         txtMultDepart.getText().trim(), txtMultArrivee.getText().trim() );

		if ( erreur != null ) this.afficherErreur( erreur );
		else                  this.selectionner( RELATION, projet.getNbRelations() - 1, -1 );
	}

	// Supprime le composant selectionne (apres confirmation)
	public void supprimerSelection()
	{
		if ( this.typeSel == null )
		{
			this.afficherErreur( "Selectionnez d'abord un composant" );
			return;
		}

		int reponse = JOptionPane.showConfirmDialog( this, "Supprimer le composant selectionne ?",
		                                             "Confirmation", JOptionPane.YES_NO_OPTION );
		if ( reponse != JOptionPane.YES_OPTION ) return;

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
