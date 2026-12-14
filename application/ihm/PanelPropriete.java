
package application.ihm;

import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

import application.Controleur;
import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;


public class PanelPropriete extends JPanel implements ActionListener
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private frameApplication frmAppli;
	private Controleur       ctrl;

	private JButton btnRenommer;
	private JButton btnAjouterAttribut;
	private JButton btnSupprimerAttribut;
	private JButton btnAjouterMethode;
	private JButton btnSupprimerMethode;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelPropriete(frameApplication frmAppli, Controleur ctrl)
	{
		this.frmAppli = frmAppli;
		this.ctrl     = ctrl;

		this.setLayout( new GridLayout(5, 1, 10, 10) );

        this.setLayout(new GridLayout(5, 1, 10, 10));

		this.btnRenommer          = new JButton("Renommer");
		this.btnAjouterAttribut   = new JButton("Ajouter un attribut");
		this.btnSupprimerAttribut = new JButton("Supprimer un attribut");
		this.btnAjouterMethode    = new JButton("Ajouter une méthode");
		this.btnSupprimerMethode  = new JButton("Supprimer une méthode");

		Font fontBtn = new Font("Arial", Font.BOLD, 16);

		this.btnRenommer          .setFont( fontBtn );
		this.btnAjouterAttribut   .setFont( fontBtn );
		this.btnSupprimerAttribut .setFont( fontBtn );
		this.btnAjouterMethode    .setFont( fontBtn );
		this.btnSupprimerMethode  .setFont( fontBtn );

		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/

		this.add( this.btnRenommer          );
		this.add( this.btnAjouterAttribut   );
		this.add( this.btnSupprimerAttribut );
		this.add( this.btnAjouterMethode    );
		this.add( this.btnSupprimerMethode  );

		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/

		this.btnRenommer          .addActionListener( this );
		this.btnAjouterAttribut   .addActionListener( this );
		this.btnSupprimerAttribut .addActionListener( this );
		this.btnAjouterMethode    .addActionListener( this );
		this.btnSupprimerMethode  .addActionListener( this );

		// Aucune classe n'est sélectionnée au démarrage
		this.setVisible( false );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	// Affiche les boutons uniquement si une classe est sélectionnée
	public void majSelection(boolean classeSelectionnee)
	{
		this.setVisible( classeSelectionnee );
	}

	public void actionPerformed(ActionEvent e)
	{
		PanelDiagramme diagramme = this.frmAppli.getDiagramme();
		PanelClasse    panel     = diagramme.getClasseSelectionnee();

		// Sécurité : les boutons sont cachés sans sélection
		if ( panel == null ) return;

		int indice = diagramme.getIndiceClasse( panel );
		if ( indice == -1 ) return;

		boolean modifie = false;

		if ( e.getSource() == this.btnRenommer          ) { modifie = this.renommer         ( indice ); }
		if ( e.getSource() == this.btnAjouterAttribut   ) { modifie = this.ajouterAttribut  ( indice ); }
		if ( e.getSource() == this.btnSupprimerAttribut ) { modifie = this.supprimerAttribut( indice ); }
		if ( e.getSource() == this.btnAjouterMethode    ) { modifie = this.ajouterMethode   ( indice ); }
		if ( e.getSource() == this.btnSupprimerMethode  ) { modifie = this.supprimerMethode ( indice ); }

		// Redessine la classe modifiée dans le diagramme
		if ( modifie ) diagramme.rafraichirClasse( panel );
	}


	/*=================================*/
	/*===== ACTIONS SUR LA CLASSE =====*/
	/*=================================*/

	private boolean renommer(int i)
	{
		String nom = (String) JOptionPane.showInputDialog( this.frmAppli, "Nouveau nom de la classe :", "Renommer",
		                                                   JOptionPane.PLAIN_MESSAGE, null, null, this.ctrl.getNomClasse(i) );

		// Annulation
		if ( nom == null ) return false;

		nom = nom.trim();

		if ( nom.isEmpty() )
		{
			JOptionPane.showMessageDialog( this.frmAppli, "Veuillez saisir un nom de classe." );
			return false;
		}

		// Le nom ne doit pas être celui d'une autre classe
		for ( int c = 0; c < this.ctrl.getNbClasses(); c++ )
		{
			if ( c != i && this.ctrl.getNomClasse(c).equals(nom) )
			{
				JOptionPane.showMessageDialog( this.frmAppli, "Une classe porte déjà ce nom." );
				return false;
			}
		}

		this.ctrl.setNomClasse( i, nom );

		return true;
	}

	private boolean ajouterAttribut(int i)
	{
		JTextField            txtNom  = new JTextField(12);
		JTextField            txtType = new JTextField(12);
		JComboBox<Visibilite> cbVisi  = new JComboBox<>( this.ctrl.getVisibilites() );

		cbVisi.setSelectedItem( Visibilite.PRIVATE );

		JPanel formulaire = new JPanel( new GridLayout(0, 2, 5, 5) );

		formulaire.add( new JLabel("Nom :")        ); formulaire.add( txtNom  );
		formulaire.add( new JLabel("Type :")       ); formulaire.add( txtType );
		formulaire.add( new JLabel("Visibilité :") ); formulaire.add( cbVisi  );

		int reponse = JOptionPane.showConfirmDialog( this.frmAppli, formulaire, "Ajouter un attribut",
		                                             JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE );

		if ( reponse != JOptionPane.OK_OPTION ) return false;

		String nom  = txtNom .getText().trim();
		String type = txtType.getText().trim();

		if ( nom.isEmpty() || type.isEmpty() )
		{
			JOptionPane.showMessageDialog( this.frmAppli, "Veuillez saisir un nom et un type." );
			return false;
		}

		for ( int j = 0; j < this.ctrl.getNbAttributs(i); j++ )
		{
			if ( this.ctrl.getNomAttribut(i, j).equals(nom) )
			{
				JOptionPane.showMessageDialog( this.frmAppli, "Cette classe possède déjà un attribut de ce nom." );
				return false;
			}
		}

		this.ctrl.ajouterAttribut( i );

		int j = this.ctrl.getNbAttributs(i) - 1;

		this.ctrl.setNomAttribut       ( i, j, nom                                );
		this.ctrl.setTypeAttribut      ( i, j, type                               );
		this.ctrl.setVisibiliteAttribut( i, j, (Visibilite) cbVisi.getSelectedItem() );

		return true;
	}

	private boolean supprimerAttribut(int i)
	{
		if ( this.ctrl.getNbAttributs(i) == 0 )
		{
			JOptionPane.showMessageDialog( this.frmAppli, "Cette classe n'a aucun attribut à supprimer." );
			return false;
		}

		JComboBox<String> liste = new JComboBox<>();

		for ( Attribut a : this.ctrl.getProjet().getClasse(i).getAttributs() )
		{
			String symbole = a.getVisibilite() != null ? a.getVisibilite().getSymbole() : "";

			liste.addItem( symbole + " " + a.getNom() + " : " + a.getType() );
		}

		int reponse = JOptionPane.showConfirmDialog( this.frmAppli, liste, "Supprimer quel attribut ?",
		                                             JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE );

		if ( reponse != JOptionPane.OK_OPTION ) return false;

		this.ctrl.supprimerAttribut( i, liste.getSelectedIndex() );

		return true;
	}

	private boolean ajouterMethode(int i)
	{
		JTextField            txtNom  = new JTextField(12);
		JTextField            txtType = new JTextField("void", 12);
		JComboBox<Visibilite> cbVisi  = new JComboBox<>( this.ctrl.getVisibilites() );

		cbVisi.setSelectedItem( Visibilite.PUBLIC );

		JPanel formulaire = new JPanel( new GridLayout(0, 2, 5, 5) );

		formulaire.add( new JLabel("Nom :")         ); formulaire.add( txtNom  );
		formulaire.add( new JLabel("Type retour :") ); formulaire.add( txtType );
		formulaire.add( new JLabel("Visibilité :")  ); formulaire.add( cbVisi  );

		int reponse = JOptionPane.showConfirmDialog( this.frmAppli, formulaire, "Ajouter une méthode",
		                                             JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE );

		if ( reponse != JOptionPane.OK_OPTION ) return false;

		String nom  = txtNom .getText().trim();
		String type = txtType.getText().trim();

		if ( nom.isEmpty() )
		{
			JOptionPane.showMessageDialog( this.frmAppli, "Veuillez saisir un nom de méthode." );
			return false;
		}

		if ( type.isEmpty() ) type = "void";

		this.ctrl.ajouterMethode( i );

		int j = this.ctrl.getNbMethodes(i) - 1;

		this.ctrl.setNomMethode       ( i, j, nom                                   );
		this.ctrl.setTypeRetourMethode( i, j, type                                  );
		this.ctrl.setVisibiliteMethode( i, j, (Visibilite) cbVisi.getSelectedItem() );

		return true;
	}

	private boolean supprimerMethode(int i)
	{
		if ( this.ctrl.getNbMethodes(i) == 0 )
		{
			JOptionPane.showMessageDialog( this.frmAppli, "Cette classe n'a aucune méthode à supprimer." );
			return false;
		}

		JComboBox<String> liste = new JComboBox<>();

		for ( Methode m : this.ctrl.getProjet().getClasse(i).getMethodes() )
		{
			String symbole = m.getVisibilite() != null ? m.getVisibilite().getSymbole() : "";
			String texte   = symbole + " " + m.getNom() + "(" + m.getParametre() + ")";

			if ( m.getTypeRetour() != null && !m.getTypeRetour().equals("void") )
				texte += " : " + m.getTypeRetour();

			liste.addItem( texte );
		}

		int reponse = JOptionPane.showConfirmDialog( this.frmAppli, liste, "Supprimer quelle méthode ?",
		                                             JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE );

		if ( reponse != JOptionPane.OK_OPTION ) return false;

		this.ctrl.supprimerMethode( i, liste.getSelectedIndex() );

		return true;
	}
}
