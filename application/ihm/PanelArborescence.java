package application.ihm;

import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;


public class PanelArborescence extends JPanel
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/

	private Projet projet;
	private JTree  arbre;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/

	public PanelArborescence(Projet projet)
	{
		super(new BorderLayout());

		this.projet = projet;

		this.setPreferredSize( new Dimension(280, 0) );
		this.setBorder( BorderFactory.createTitledBorder("Arborescence") );

		this.arbre = new JTree(this.construireRacine());
		this.deplierDossiers();

		this.add( new JScrollPane(this.arbre), BorderLayout.CENTER );
	}


	/*========================*/
	/*===== MISE A JOUR =====*/
	/*========================*/

	// A appeler apres chaque modification du projet
	public void rafraichir()
	{
		DefaultTreeModel modele = (DefaultTreeModel) this.arbre.getModel();

		modele.setRoot( this.construireRacine() );
		modele.reload();

		this.deplierDossiers();
	}

	public void setProjet(Projet projet)
	{
		this.projet = projet;
		this.rafraichir();
	}

	// Deplier uniquement les dossiers principaux
	private void deplierDossiers()
	{
		this.arbre.expandRow( 0 );

		DefaultMutableTreeNode racine = (DefaultMutableTreeNode) this.arbre.getModel().getRoot();

		for ( int i = 0; i < racine.getChildCount(); i++ )
			this.arbre.expandPath( new TreePath(new Object[]{racine, racine.getChildAt(i)}) );
	}


	/*===================================*/
	/*===== CONSTRUCTION DE L'ARBRE =====*/
	/*===================================*/
	private DefaultMutableTreeNode construireRacine()
	{
		DefaultMutableTreeNode racine = new DefaultMutableTreeNode("Projet");
		this.ajouterEnfants( racine, this.projet );

		return racine;
	}

	private void ajouterEnfants(DefaultMutableTreeNode parent, Object element)
	{
		if ( element instanceof Projet )
		{
			Projet projet = (Projet) element;

			this.ajouterCategorie( parent, "Classes",   projet.getClasses()   );
			this.ajouterCategorie( parent, "Relations", projet.getRelations() );
		}
		else if ( element instanceof Classe )
		{
			Classe classe = (Classe) element;

			this.ajouterCategorie( parent, "Attributs",     classe.getAttributs()     );
			this.ajouterCategorie( parent, "Constructeurs", classe.getConstructeurs() );
			this.ajouterCategorie( parent, "Méthodes",      classe.getMethodes()      );

			if ( classe.getDeclaration() == Declaration.ENUM )
				this.ajouterCategorie( parent, "Constantes", classe.getConstantesEnum() );
		}
		else if ( element instanceof List<?> )
		{
			for ( Object enfant : (List<?>) element )
			{
				DefaultMutableTreeNode noeud = new DefaultMutableTreeNode(this.libelle(enfant));

				parent.add( noeud );
				this.ajouterEnfants( noeud, enfant );
			}
		}
	}

	private void ajouterCategorie(DefaultMutableTreeNode parent, String nom, List<?> elements)
	{
		DefaultMutableTreeNode categorie = new DefaultMutableTreeNode(nom);

		parent.add( categorie );

		this.ajouterEnfants( categorie, elements );
	}

	private String libelle(Object element)
	{
		if ( element instanceof Classe )
			return ((Classe) element).getNom();

		if ( element instanceof Attribut )
		{
			Attribut attribut = (Attribut) element;
			String   symbole  = attribut.getVisibilite() != null ? attribut.getVisibilite().getSymbole() : "";

			return symbole + " " + attribut.getNom() + " : " + attribut.getType();
		}

		if ( element instanceof Constructeur )
		{
			Constructeur constructeur = (Constructeur) element;
			String parametres = "";

			for ( Variable v : constructeur.getParametres() )
			{
				if ( !parametres.isEmpty() ) parametres += ", ";
				parametres += v.getNom() + " : " + v.getType();
			}

			String symbole = constructeur.getVisibilite() != null ? constructeur.getVisibilite().getSymbole() : "";

			return symbole + " " + constructeur.getNom() + "(" + parametres + ")";
		}

		if ( element instanceof Methode )
		{
			Methode methode    = (Methode) element;
			String  parametres = methode.getParametre();
			String  symbole    = methode.getVisibilite() != null ? methode.getVisibilite().getSymbole() : "";

			String texte = symbole + " " + methode.getNom() + "(" + (parametres == null ? "" : parametres) + ")";

			if ( methode.getTypeRetour() != null && !methode.getTypeRetour().equals("void") )
				texte += " : " + methode.getTypeRetour();

			return texte;
		}

		if ( element instanceof ConstanteEnum )
			return ((ConstanteEnum) element).getNom();

		if ( element instanceof Relation )
		{
			Relation relation = (Relation) element;

			String depart  = relation.getClasseDepart()  == null ? "?" : relation.getClasseDepart().getNom();
			String arrivee = relation.getClasseArrivee() == null ? "?" : relation.getClasseArrivee().getNom();

			return relation.getNom() + " (" + relation.getType() + ") : " + depart + " -> " + arrivee;
		}

		return String.valueOf(element);
	}
}
