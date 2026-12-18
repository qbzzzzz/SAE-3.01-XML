package application.ihm;

import application.Controleur;
import application.metier.architecture_donnees.*;

import java.awt.*;
import java.awt.event.*;

import java.util.*;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.tree.*;

public class PanelArborescence extends JPanel implements TreeSelectionListener, ActionListener
{


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private final FrameApplication frmAppli;
	private final Controleur       ctrl;

	private final JButton          boutonCacher; 
	private final Dimension        dimBouton;

	private final JScrollPane      scrollArbre;
	private final JTree            arbre;
	private final DefaultTreeModel modele;

	// Vrai pendant que l'on change l'arbre par programme (on ignore alors ses evenements)
	private boolean majEnCours;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelArborescence(FrameApplication frmAppli, Controleur ctrl)
	{
		super(new BorderLayout());
		this.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(184, 207, 229)));

		this.frmAppli   = frmAppli;
		this.ctrl       = ctrl;
		this.majEnCours = false;

		this.boutonCacher = new JButton("<");
		this.dimBouton    = new Dimension(20, 0);

		this.boutonCacher.setPreferredSize(dimBouton);
		this.boutonCacher.setMargin(new Insets(0, 0, 0, 0));
		this.boutonCacher.setFocusPainted(false);

		this.modele = new DefaultTreeModel(new DefaultMutableTreeNode("Diagramme"));
		this.arbre  = new JTree(this.modele);
		this.arbre.getSelectionModel().setSelectionMode( TreeSelectionModel.SINGLE_TREE_SELECTION );
		this.arbre.addTreeSelectionListener( this );

		this.scrollArbre = new JScrollPane(this.arbre);
		this.scrollArbre.setPreferredSize(new Dimension(300, 0));
		this.scrollArbre.setBorder( BorderFactory.createTitledBorder( BorderFactory.createMatteBorder( 1, 0, 1, 1, new Color(184, 207, 229) ), "Arborescence" ) );

		this.add( this.boutonCacher, BorderLayout.WEST );
		this.add( this.scrollArbre, BorderLayout.CENTER );

		this.boutonCacher.addActionListener( this );
	}


	/*=======================*/
	/*===== MISE A JOUR =====*/
	/*=======================*/
	// Reconstruit l'arbre a partir du modele
	public void majProjet()
	{
		this.majEnCours = true;

		this.modele.setRoot( this.construireRacine() );
		this.modele.reload();

		// Les dossiers "Classes" et "Liens" sont deplies
		this.arbre.expandRow( 0 );
		this.arbre.expandRow( 2 );
		this.arbre.expandRow( 1 );

		this.majEnCours = false;

		this.majSelection();
	}

	public void majSelection()
	{
		this.majEnCours = true;

		DefaultMutableTreeNode noeud = this.chercherNoeud( this.frmAppli.getTypeSel(),
		                                                   this.frmAppli.getISel(),
		                                                   this.frmAppli.getJSel() );
		if ( noeud == null )
		{
			this.arbre.clearSelection();
		}
		else
		{
			TreePath chemin = new TreePath(noeud.getPath());

			this.arbre.setSelectionPath( chemin );
			this.arbre.expandPath( chemin );        // deroule le detail du composant
			// On fait defiler jusqu'au noeud, en restant colle a gauche
			Rectangle zone = this.arbre.getPathBounds( chemin );
			if ( zone != null )
				this.arbre.scrollRectToVisible( new Rectangle(0, zone.y, 1, zone.height) );
		}

		this.majEnCours = false;
	}

	public void valueChanged(TreeSelectionEvent e)
	{
		if ( this.majEnCours ) return;

		TreePath chemin = this.arbre.getSelectionPath();
		if ( chemin == null ) return;

		DefaultMutableTreeNode noeud = (DefaultMutableTreeNode) chemin.getLastPathComponent();

		if ( noeud.getUserObject() instanceof Noeud )
		{
			Noeud info = (Noeud) noeud.getUserObject();
			this.frmAppli.selectionner( info.type, info.i, info.j );
		}
	}


	/*===================================*/
	/*===== CONSTRUCTION DE L'ARBRE =====*/
	/*===================================*/
	private DefaultMutableTreeNode construireRacine()
	{
		Projet projet = this.ctrl.getProjet();

		DefaultMutableTreeNode racine  = new DefaultMutableTreeNode("Diagramme");
		DefaultMutableTreeNode classes = new DefaultMutableTreeNode("Classes (" + projet.getNbClasses() + ")");
		DefaultMutableTreeNode liens   = new DefaultMutableTreeNode("Liens ("   + projet.getNbRelations() + ")");

		racine.add( classes );
		racine.add( liens   );

		for ( int i = 0; i < projet.getNbClasses(); i++ )
		{
			Classe classe = projet.getClasse(i);

			DefaultMutableTreeNode nClasse = this.creerNoeud( classe.getNom(), FrameApplication.CLASSE, i, -1 );
			classes.add( nClasse );

			for ( int j = 0; j < classe.getConstantesEnum().size(); j++ )
				nClasse.add( this.creerNoeud( classe.getConstantesEnum().get(j).getNom(), FrameApplication.CONSTANTE, i, j ) );

			for ( int j = 0; j < classe.getAttributs().size(); j++ )
				nClasse.add( this.creerNoeud( PanelClasse.texteAttribut(classe.getAttributs().get(j)), FrameApplication.ATTRIBUT, i, j ) );

			for ( int j = 0; j < classe.getConstructeurs().size(); j++ )
				nClasse.add( this.creerNoeud( PanelClasse.texteConstructeur(classe.getConstructeurs().get(j)), FrameApplication.CONSTRUCTEUR, i, j ) );

			for ( int j = 0; j < classe.getMethodes().size(); j++ )
				nClasse.add( this.creerNoeud( PanelClasse.texteMethode(classe.getMethodes().get(j)), FrameApplication.METHODE, i, j ) );
		}

		for ( int i = 0; i < projet.getNbRelations(); i++ )
		{
			Relation relation = projet.getRelation(i);

			String texte = relation.getType().getValeur() + " : " + relation.getClasseDepart().getNom()
			               + " -> " + relation.getClasseArrivee().getNom();

			if ( relation.getNom() != null && !relation.getNom().isEmpty() )
				texte = relation.getNom() + " (" + texte + ")";

			liens.add( this.creerNoeud( texte, FrameApplication.RELATION, i, -1 ) );
		}

		return racine;
	}

	private DefaultMutableTreeNode creerNoeud(String libelle, String type, int i, int j)
	{
		return new DefaultMutableTreeNode( new Noeud(libelle, type, i, j) );
	}

	// Cherche le noeud qui correspond a un composant (null si aucun)
	private DefaultMutableTreeNode chercherNoeud(String type, int i, int j)
	{
		if ( type == null ) return null;

		DefaultMutableTreeNode racine = (DefaultMutableTreeNode) this.modele.getRoot();
		Enumeration<?>         liste  = racine.depthFirstEnumeration();

		while ( liste.hasMoreElements() )
		{
			DefaultMutableTreeNode noeud = (DefaultMutableTreeNode) liste.nextElement();

			if ( noeud.getUserObject() instanceof Noeud )
			{
				Noeud info = (Noeud) noeud.getUserObject();

				if ( info.type.equals(type) && info.i == i && info.j == j )
					return noeud;
			}
		}

		return null;
	}


	/*=====================================*/
	/*===== CLASSE INTERNE : UN NOEUD =====*/
	/*=====================================*/
	// Ce que contient un noeud de l'arbre : son texte et le composant qu'il represente
	private class Noeud
	{
		String libelle;
		String type;
		int    i;
		int    j;

		Noeud(String libelle, String type, int i, int j)
		{
			this.libelle = libelle;
			this.type    = type;
			this.i       = i;
			this.j       = j;
		}

		// Texte affiche par le JTree
		public String toString() { return this.libelle; }
	}

	public void actionPerformed(ActionEvent e)
	{
		boolean estVisible = !this.scrollArbre.isVisible();
		this.scrollArbre.setVisible(estVisible);

		if (estVisible)
			this.boutonCacher.setText("<");
		else
			this.boutonCacher.setText(">");
	}
}
