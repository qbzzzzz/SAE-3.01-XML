
package application.ihm;

<<<<<<< HEAD
=======
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d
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


<<<<<<< HEAD
	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelPropriete(frameApplication frmAppli, Controleur ctrl)
	{
		this.frmAppli = frmAppli;
		this.ctrl     = ctrl;

		this.setLayout( new GridLayout(5, 1, 10, 10) );
=======
    /*========================*/
    /*===== CONSTRUCTEUR =====*/
    /*========================*/

    public PanelPropriete(frameApplication frmAppli, Controleur ctrl)
    {
        this.frmAppli = frmAppli;
        this.ctrl = ctrl;
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JLabel titre = new JLabel("Propriétés de la classe");

        titre.setFont(new Font("Arial", Font.BOLD, 16));
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);

<<<<<<< HEAD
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
=======
        this.btnRenommer = new JButton("Renommer la classe");
        this.btnAjouterAttribut = new JButton("Ajouter un attribut");
        this.btnSupprimerAttribut = new JButton("Supprimer un attribut");
        this.btnAjouterMethode = new JButton("Ajouter une méthode");
        this.btnSupprimerMethode = new JButton("Supprimer une méthode");

        Font police = new Font("Arial", Font.BOLD, 13);

        this.btnRenommer.setFont(police);
        this.btnAjouterAttribut.setFont(police);
        this.btnSupprimerAttribut.setFont(police);
        this.btnAjouterMethode.setFont(police);
        this.btnSupprimerMethode.setFont(police);

        Dimension taille = new Dimension(200, 38);

        this.configurerBouton(this.btnRenommer, taille);
        this.configurerBouton(this.btnAjouterAttribut, taille);
        this.configurerBouton(this.btnSupprimerAttribut, taille);
        this.configurerBouton(this.btnAjouterMethode, taille);
        this.configurerBouton(this.btnSupprimerMethode, taille);

        this.add(titre);
        this.add(Box.createVerticalStrut(10));

        this.add(this.btnRenommer);
        this.add(Box.createVerticalStrut(5));

        this.add(this.btnAjouterAttribut);
        this.add(Box.createVerticalStrut(5));

        this.add(this.btnSupprimerAttribut);
        this.add(Box.createVerticalStrut(5));

        this.add(this.btnAjouterMethode);
        this.add(Box.createVerticalStrut(5));

        this.add(this.btnSupprimerMethode);

        this.btnRenommer.addActionListener(this);
        this.btnAjouterAttribut.addActionListener(this);
        this.btnSupprimerAttribut.addActionListener(this);
        this.btnAjouterMethode.addActionListener(this);
        this.btnSupprimerMethode.addActionListener(this);
    }


    /*================================*/
    /*===== CONFIGURER LES BOUTONS ====*/
    /*================================*/

    private void configurerBouton(JButton bouton, Dimension taille)
    {
        bouton.setAlignmentX(Component.CENTER_ALIGNMENT);
        bouton.setPreferredSize(taille);
        bouton.setMinimumSize(taille);

        bouton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, taille.height)
        );
    }


    /*================================*/
    /*===== TROUVER LE DIAGRAMME =====*/
    /*================================*/

    private PanelDiagramme trouverDiagramme()
    {
        if (this.frmAppli == null)
            return null;

        return this.chercherDiagramme(this.frmAppli.getContentPane());
    }


    private PanelDiagramme chercherDiagramme(Container conteneur)
    {
        for (Component composant : conteneur.getComponents())
        {
            if (composant instanceof PanelDiagramme)
                return (PanelDiagramme) composant;

            if (composant instanceof Container)
            {
                PanelDiagramme resultat =
                    this.chercherDiagramme((Container) composant);

                if (resultat != null)
                    return resultat;
            }
        }

        return null;
    }


    /*================================*/
    /*===== RECUPERER LA SELECTION ====*/
    /*================================*/

    private PanelClasse getPanelSelectionne(PanelDiagramme diagramme)
    {
        if (diagramme == null)
            return null;

        return diagramme.getClasseSelectionnee();
    }


    /*================================*/
    /*===== RENOMMER LA CLASSE ========*/
    /*================================*/

    private void renommerClasse()
    {
        PanelDiagramme diagramme = this.trouverDiagramme();

        PanelClasse panel = this.getPanelSelectionne(diagramme);

        if (panel == null)
            return;

        int indice = diagramme.getIndiceClasse(panel);

        if (indice == -1)
            return;

        String nom = JOptionPane.showInputDialog(
            this,
            "Nouveau nom :",
            panel.getClasse().getNom()
        );

        if (nom == null || nom.trim().isEmpty())
            return;

        this.ctrl.setNomClasse(indice, nom.trim());

        diagramme.actualiserClasse(panel);
    }


    /*================================*/
    /*===== AJOUTER UN ATTRIBUT =======*/
    /*================================*/

    private void ajouterAttribut()
    {
        PanelDiagramme diagramme = this.trouverDiagramme();

        PanelClasse panel = this.getPanelSelectionne(diagramme);

        if (panel == null)
            return;

        int indice = diagramme.getIndiceClasse(panel);

        if (indice == -1)
            return;

        JTextField nom = new JTextField();
        JTextField type = new JTextField();

        JComboBox<Visibilite> visibilite =
            new JComboBox<>(Visibilite.values());

        JPanel formulaire = new JPanel(new GridLayout(3, 2, 5, 5));

        formulaire.add(new JLabel("Nom :"));
        formulaire.add(nom);

        formulaire.add(new JLabel("Type :"));
        formulaire.add(type);

        formulaire.add(new JLabel("Visibilité :"));
        formulaire.add(visibilite);

        int choix = JOptionPane.showConfirmDialog(
            this,
            formulaire,
            "Ajouter un attribut",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choix != JOptionPane.OK_OPTION)
            return;

        if (nom.getText().trim().isEmpty() ||
            type.getText().trim().isEmpty())
            return;

        this.ctrl.ajouterAttribut(indice);

        int nouvelIndice = this.ctrl.getNbAttributs(indice) - 1;

        this.ctrl.setNomAttribut(
            indice, nouvelIndice, nom.getText().trim()
        );

        this.ctrl.setTypeAttribut(
            indice, nouvelIndice, type.getText().trim()
        );

        this.ctrl.setVisibiliteAttribut(
            indice,
            nouvelIndice,
            (Visibilite) visibilite.getSelectedItem()
        );

        diagramme.actualiserClasse(panel);
    }
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

	public void actionPerformed(ActionEvent e)
	{
		PanelDiagramme diagramme = this.frmAppli.getDiagramme();
		PanelClasse    panel     = diagramme.getClasseSelectionnee();

<<<<<<< HEAD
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
=======
    /*================================*/
    /*===== SUPPRIMER UN ATTRIBUT =====*/
    /*================================*/

    private void supprimerAttribut()
    {
        PanelDiagramme diagramme = this.trouverDiagramme();

        PanelClasse panel = this.getPanelSelectionne(diagramme);

        if (panel == null)
            return;

        int indice = diagramme.getIndiceClasse(panel);

        if (indice == -1)
            return;

        int nbAttributs = this.ctrl.getNbAttributs(indice);

        if (nbAttributs == 0)
            return;

        String[] attributs = new String[nbAttributs];

        for (int i = 0; i < nbAttributs; i++)
        {
            attributs[i] =
                this.ctrl.getNomAttribut(indice, i)
                + " : "
                + this.ctrl.getTypeAttribut(indice, i);
        }

        JComboBox<String> liste = new JComboBox<>(attributs);

        int choix = JOptionPane.showConfirmDialog(
            this,
            liste,
            "Supprimer un attribut",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choix != JOptionPane.OK_OPTION)
            return;

        int indiceAttribut = liste.getSelectedIndex();

        if (indiceAttribut == -1)
            return;

        this.ctrl.supprimerAttribut(indice, indiceAttribut);

        diagramme.actualiserClasse(panel);
    }
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

	private boolean ajouterAttribut(int i)
	{
		JTextField            txtNom  = new JTextField(12);
		JTextField            txtType = new JTextField(12);
		JComboBox<Visibilite> cbVisi  = new JComboBox<>( this.ctrl.getVisibilites() );

<<<<<<< HEAD
		cbVisi.setSelectedItem( Visibilite.PRIVATE );
=======
    /*================================*/
    /*===== AJOUTER UNE METHODE =======*/
    /*================================*/

    private void ajouterMethode()
    {
        PanelDiagramme diagramme = this.trouverDiagramme();

        PanelClasse panel = this.getPanelSelectionne(diagramme);

        if (panel == null)
            return;

        int indice = diagramme.getIndiceClasse(panel);

        if (indice == -1)
            return;

        JTextField nom = new JTextField();
        JTextField typeRetour = new JTextField();

        JComboBox<Visibilite> visibilite =
            new JComboBox<>(Visibilite.values());
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

		JPanel formulaire = new JPanel( new GridLayout(0, 2, 5, 5) );

		formulaire.add( new JLabel("Nom :")        ); formulaire.add( txtNom  );
		formulaire.add( new JLabel("Type :")       ); formulaire.add( txtType );
		formulaire.add( new JLabel("Visibilité :") ); formulaire.add( cbVisi  );

		int reponse = JOptionPane.showConfirmDialog( this.frmAppli, formulaire, "Ajouter un attribut",
		                                             JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE );

		if ( reponse != JOptionPane.OK_OPTION ) return false;

		String nom  = txtNom .getText().trim();
		String type = txtType.getText().trim();

<<<<<<< HEAD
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
=======
        if (choix != JOptionPane.OK_OPTION)
            return;

        if (nom.getText().trim().isEmpty())
            return;

        String retour = typeRetour.getText().trim();

        if (retour.isEmpty())
            retour = "void";

        this.ctrl.ajouterMethode(indice);

        int nouvelIndice = this.ctrl.getNbMethodes(indice) - 1;

        this.ctrl.setNomMethode(
            indice, nouvelIndice, nom.getText().trim()
        );

        this.ctrl.setTypeRetourMethode(
            indice, nouvelIndice, retour
        );

        this.ctrl.setVisibiliteMethode(
            indice,
            nouvelIndice,
            (Visibilite) visibilite.getSelectedItem()
        );

        diagramme.actualiserClasse(panel);
    }
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

	private boolean supprimerAttribut(int i)
	{
		if ( this.ctrl.getNbAttributs(i) == 0 )
		{
			JOptionPane.showMessageDialog( this.frmAppli, "Cette classe n'a aucun attribut à supprimer." );
			return false;
		}

		JComboBox<String> liste = new JComboBox<>();

<<<<<<< HEAD
		for ( Attribut a : this.ctrl.getProjet().getClasse(i).getAttributs() )
		{
			String symbole = a.getVisibilite() != null ? a.getVisibilite().getSymbole() : "";

			liste.addItem( symbole + " " + a.getNom() + " : " + a.getType() );
		}

		int reponse = JOptionPane.showConfirmDialog( this.frmAppli, liste, "Supprimer quel attribut ?",
		                                             JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE );

		if ( reponse != JOptionPane.OK_OPTION ) return false;

		this.ctrl.supprimerAttribut( i, liste.getSelectedIndex() );
=======
    private void supprimerMethode()
    {
        PanelDiagramme diagramme = this.trouverDiagramme();

        PanelClasse panel = this.getPanelSelectionne(diagramme);

        if (panel == null)
            return;

        int indice = diagramme.getIndiceClasse(panel);

        if (indice == -1)
            return;

        int nbMethodes = this.ctrl.getNbMethodes(indice);

        if (nbMethodes == 0)
            return;
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

		return true;
	}

<<<<<<< HEAD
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
=======
        for (int i = 0; i < nbMethodes; i++)
        {
            methodes[i] =
                this.ctrl.getNomMethode(indice, i)
                + " : "
                + this.ctrl.getTypeRetourMethode(indice, i);
        }

        JComboBox<String> liste = new JComboBox<>(methodes);

        int choix = JOptionPane.showConfirmDialog(
            this,
            liste,
            "Supprimer une méthode",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choix != JOptionPane.OK_OPTION)
            return;

        int indiceMethode = liste.getSelectedIndex();

        if (indiceMethode == -1)
            return;

        this.ctrl.supprimerMethode(indice, indiceMethode);

        diagramme.actualiserClasse(panel);
    }
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

		String nom  = txtNom .getText().trim();
		String type = txtType.getText().trim();

		if ( nom.isEmpty() )
		{
			JOptionPane.showMessageDialog( this.frmAppli, "Veuillez saisir un nom de méthode." );
			return false;
		}

<<<<<<< HEAD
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
=======
    @Override
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == this.btnRenommer)
            this.renommerClasse();

        else if (e.getSource() == this.btnAjouterAttribut)
            this.ajouterAttribut();

        else if (e.getSource() == this.btnSupprimerAttribut)
            this.supprimerAttribut();

        else if (e.getSource() == this.btnAjouterMethode)
            this.ajouterMethode();

        else if (e.getSource() == this.btnSupprimerMethode)
            this.supprimerMethode();
    }
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d
}
