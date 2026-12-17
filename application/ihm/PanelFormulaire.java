package application.ihm;

import application.Controleur;
import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;


/*
 * Cadre Parametrage, panneau "Proprietes" (a gauche) : les caracteristiques du composant selectionne (L4)
 * et leur modification (M4).
 *
 * Sans selection, aucune caracteristique n'est affichee.
 * Le bouton "Valider" (ou la touche Entree dans une zone de texte) envoie les
 * nouvelles valeurs au controleur, qui verifie qu'elles sont valides.
 */
public class PanelFormulaire extends JPanel implements ActionListener
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private FrameApplication frmAppli;
	private Controleur       ctrl;

	private JPanel panelChamps;     // libelles + zones de saisie (2 colonnes)
	private JPanel panelCases;      // cases a cocher
	private JPanel panelBoutons;

	// Zones de saisie (seules celles du formulaire affiche sont utilisees)
	private JTextField              txtNom;
	private JTextField              txtType;
	private JTextField              txtMultiplicite;
	private JTextField              txtParametres;
	private JTextField              txtStereotypes;
	private JTextField              txtMultDepart;
	private JTextField              txtMultArrivee;
	private JComboBox<Visibilite>   cbVisibilite;
	private JComboBox<TypeRelation> cbTypeRelation;
	private JComboBox<String>       cbDepart;
	private JComboBox<String>       cbArrivee;
	private JComboBox<String>       cbAssociation;
	private JTextField              txtRoleDepart;
	private JTextField              txtRoleArrivee;
	private JCheckBox               chkVersArrivee;
	private JSpinner                spnX;
	private JSpinner                spnY;

	private JCheckBox chkAbstract;
	private JCheckBox chkStatic;
	private JCheckBox chkFinal;
	private JCheckBox chkAffiche;
	private JCheckBox chkAfficherAttributs;
	private JCheckBox chkAfficherMethodes;

	// Boutons
	private JButton btnValider;
	private JButton btnSupprimer;
	private JButton btnAjouterAttribut;
	private JButton btnAjouterMethode;
	private JButton btnNouveauLien;
	private JButton btnInverser;
	private JButton btnNouvelleClasse;
	private JButton btnCreerLien;
	private JButton btnAnnulerLien;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelFormulaire(FrameApplication frmAppli, Controleur ctrl)
	{
		this.frmAppli = frmAppli;
		this.ctrl     = ctrl;

		this.setLayout( new BorderLayout() );
		this.setBorder( BorderFactory.createEmptyBorder(8, 8, 8, 8) );

		/*----- Boutons (crees une seule fois) -----*/
		this.btnValider         = this.creerBouton( "Valider les modifications"  );
		this.btnSupprimer       = this.creerBouton( "Supprimer"                  );
		this.btnAjouterAttribut = this.creerBouton( "Ajouter un attribut"     );
		this.btnAjouterMethode  = this.creerBouton( "Ajouter une méthode"     );
		this.btnNouveauLien     = this.creerBouton( "Ajouter un lien"         );
		this.btnInverser        = this.creerBouton( "Inverser le sens du lien"   );
		this.btnNouvelleClasse  = this.creerBouton( "Ajouter une classe"         );
		this.btnCreerLien       = this.creerBouton( "Créer le lien"              );
		this.btnAnnulerLien     = this.creerBouton( "Annuler"                    );
	}


	/*=========================*/
	/*===== MISE A JOUR =====*/
	/*=========================*/

	// Reconstruit le formulaire selon le composant selectionne
	public void majFormulaire()
	{
		this.removeAll();

		this.panelChamps  = new JPanel(new GridLayout(0, 1, 2, 2));   // libelle, puis zone de saisie
		this.panelCases   = new JPanel(new GridLayout(0, 1, 2, 2));
		this.panelBoutons = new JPanel(new GridLayout(0, 1, 6, 6));

		String type = this.frmAppli.getTypeSel();
		int    i    = this.frmAppli.getISel();
		int    j    = this.frmAppli.getJSel();

		String titre;

		if      ( type == null                                  ) titre = this.formulaireVide();
		else if ( type.equals(FrameApplication.CLASSE)          ) titre = this.formulaireClasse      ( i );
		else if ( type.equals(FrameApplication.ATTRIBUT)        ) titre = this.formulaireAttribut    ( i, j );
		else if ( type.equals(FrameApplication.CONSTANTE)       ) titre = this.formulaireConstante   ( i, j );
		else if ( type.equals(FrameApplication.METHODE)         ) titre = this.formulaireMethode     ( i, j );
		else if ( type.equals(FrameApplication.CONSTRUCTEUR)    ) titre = this.formulaireConstructeur( i, j );
		else if ( type.equals(FrameApplication.NOUVEAU_LIEN)    ) titre = this.formulaireNouveauLien ( i );
		else                                                      titre = this.formulaireRelation    ( i );

		JLabel lblTitre = new JLabel(titre);
		lblTitre.setFont( new Font("Arial", Font.BOLD, 15) );
		lblTitre.setBorder( BorderFactory.createEmptyBorder(0, 0, 10, 0) );

		// Tout est empile en haut du panneau
		JPanel pile = new JPanel();
		pile.setLayout( new BoxLayout(pile, BoxLayout.Y_AXIS) );

		this.ajouterDansPile( pile, lblTitre          );
		this.ajouterDansPile( pile, this.panelChamps  );
		this.ajouterDansPile( pile, Box.createVerticalStrut(8) );
		this.ajouterDansPile( pile, this.panelCases   );
		this.ajouterDansPile( pile, Box.createVerticalStrut(12) );
		this.ajouterDansPile( pile, this.panelBoutons );

		this.add( pile, BorderLayout.NORTH );

		this.revalidate();
		this.repaint();
	}


	// Apres un ajout : le curseur est dans la zone du nom, le texte est selectionne
	// (il suffit de taper le nouveau nom puis Entree)
	public void preparerSaisieNom()
	{
		if ( this.txtNom == null ) return;

		this.txtNom.selectAll();
		this.txtNom.requestFocusInWindow();
	}


	/*=======================*/
	/*===== FORMULAIRES =====*/
	/*=======================*/

	// Aucune selection : aucune caracteristique (L4), seulement les boutons d'ajout
	private String formulaireVide()
	{
		this.panelChamps.add( new JLabel("Cliquez sur une classe, un membre") );
		this.panelChamps.add( new JLabel("ou un lien pour le modifier.") );
		this.panelChamps.add( new JLabel(" ") );

		return "Aucun composant sélectionné";
	}

	// M2.1 : caracteristiques d'une classe
	private String formulaireClasse(int i)
	{
		Classe classe = this.ctrl.getProjet().getClasse(i);

		this.txtNom         = this.ajouterChamp( "Nom :", classe.getNom() );
		this.cbVisibilite   = this.ajouterVisibilite( classe.getVisibilite() );
		this.txtStereotypes = this.ajouterChamp(
			"Stéréotypes (class/interface/enumeration : au plus un) :",
			String.join(", ", classe.getStereotypes()) );

		this.spnX = new JSpinner(new SpinnerNumberModel(Math.max(0, classe.getPosX()), 0, 100000, 10));
		this.spnY = new JSpinner(new SpinnerNumberModel(Math.max(0, classe.getPosY()), 0, 100000, 10));
		this.panelChamps.add( new JLabel("Position x :") );
		this.panelChamps.add( this.spnX );
		this.panelChamps.add( new JLabel("Position y :") );
		this.panelChamps.add( this.spnY );

		this.chkAbstract          = this.ajouterCase( "Abstraite {abstract}",         classe.estAbstract() );
		this.chkFinal             = this.ajouterCase( "Sans sous-classe {leaf}",      classe.estFinal()    );
		this.chkStatic            = this.ajouterCase( "Statique {static}",            classe.estStatic()   );
		this.chkAfficherAttributs = this.ajouterCase( "Afficher le compartiment des attributs", classe.getAfficherAttributs() );
		this.chkAfficherMethodes  = this.ajouterCase( "Afficher le compartiment des méthodes",  classe.getAfficherMethodes()  );

		this.panelBoutons.add( this.btnValider         );
		this.panelBoutons.add( this.btnAjouterAttribut );
		this.panelBoutons.add( this.btnAjouterMethode  );
		this.panelBoutons.add( this.btnNouveauLien     );
		this.panelBoutons.add( this.btnSupprimer       );

		return "Classe " + classe.getNom();
	}

	// M2.2 : caracteristiques d'un attribut
	private String formulaireAttribut(int i, int j)
	{
		Classe classe = this.ctrl.getProjet().getClasse(i);
		Attribut attribut = classe.getAttributs().get(j);

		this.txtNom          = this.ajouterChamp( "Nom :",          attribut.getNom()          );
		this.txtType         = this.ajouterChamp( "Type :",         attribut.getType()         );
		this.cbVisibilite    = this.ajouterVisibilite( attribut.getVisibilite() );
		this.txtMultiplicite = this.ajouterChamp( "Multiplicité :", attribut.getMultiplicite() );

		this.chkStatic  = this.ajouterCase( "Attribut de classe {static}", attribut.estStatic()  );
		this.chkFinal   = this.ajouterCase( "Constant {frozen}",           attribut.estFinal()   );
		this.chkAffiche = this.ajouterCase( "Affiché dans le diagramme",   attribut.estAffiche() );

		if ( classe.getDeclaration() == Declaration.INTERFACE )
		{
			this.cbVisibilite.setSelectedItem( Visibilite.PUBLIC );
			this.cbVisibilite.setEnabled( false );
			this.chkStatic.setSelected( true );
			this.chkStatic.setEnabled( false );
			this.chkFinal.setSelected( true );
			this.chkFinal.setEnabled( false );
		}

		this.panelBoutons.add( this.btnValider   );
		this.panelBoutons.add( this.btnSupprimer );

		return "Attribut " + attribut.getNom();
	}

	// Constante d'une enumeration : seulement son nom
	private String formulaireConstante(int i, int j)
	{
		ConstanteEnum constante = this.ctrl.getProjet().getClasse(i).getConstantesEnum().get(j);

		this.txtNom = this.ajouterChamp( "Nom :", constante.getNom() );

		this.panelBoutons.add( this.btnValider   );
		this.panelBoutons.add( this.btnSupprimer );

		return "Constante " + constante.getNom();
	}

	// M2.2 : caracteristiques d'une methode (avec ses parametres)
	private String formulaireMethode(int i, int j)
	{
		Classe classe = this.ctrl.getProjet().getClasse(i);
		Methode methode = classe.getMethodes().get(j);

		this.txtNom        = this.ajouterChamp( "Nom :",            methode.getNom()        );
		this.txtType       = this.ajouterChamp( "Type de retour :", methode.getTypeRetour() );
		this.cbVisibilite  = this.ajouterVisibilite( methode.getVisibilite() );
		this.txtParametres = this.ajouterChamp( "Paramètres (a : int, b : String) :",
		                                        Controleur.texteParametres(methode.getParametres()) );

		this.chkStatic   = this.ajouterCase( "Méthode de classe {static}", methode.estStatic()   );
		this.chkAbstract = this.ajouterCase( "Abstraite {abstract}",       methode.estAbstract() );
		this.chkFinal    = this.ajouterCase( "Non redéfinissable {leaf}",  methode.estFinal()    );
		this.chkAffiche  = this.ajouterCase( "Affichée dans le diagramme", methode.estAffiche()  );

		if ( classe.getDeclaration() == Declaration.INTERFACE )
		{
			this.cbVisibilite.setSelectedItem( Visibilite.PUBLIC );
			this.cbVisibilite.setEnabled( false );
		}

		this.panelBoutons.add( this.btnValider   );
		this.panelBoutons.add( this.btnSupprimer );

		return "Méthode " + methode.getNom();
	}

	private String formulaireConstructeur(int i, int j)
	{
		Constructeur constructeur = this.ctrl.getProjet().getClasse(i).getConstructeurs().get(j);

		this.cbVisibilite  = this.ajouterVisibilite( constructeur.getVisibilite() );
		this.txtParametres = this.ajouterChamp( "Paramètres (a : int, b : String) :",
		                                        Controleur.texteParametres(constructeur.getParametres()) );

		this.panelBoutons.add( this.btnValider   );
		this.panelBoutons.add( this.btnSupprimer );

		return "Constructeur " + constructeur.getNom();
	}

	// M2.3 : caracteristiques d'un lien (type, sens, multiplicites, roles, classe-association)
	private String formulaireRelation(int i)
	{
		Projet   projet   = this.ctrl.getProjet();
		Relation relation = projet.getRelation(i);

		this.ajouterChampsLien( relation.getType(), relation.getNom(),
		                        projet.getClasses().indexOf(relation.getClasseDepart()),
		                        relation.getMultipliciteDepart(), relation.getRoleDepart(),
		                        projet.getClasses().indexOf(relation.getClasseArrivee()),
		                        relation.getMultipliciteArrivee(), relation.getRoleArrivee(),
		                        relation.estVersArrivee(),
		                        projet.getClasses().indexOf(relation.getClasseAssociation()) );

		this.panelBoutons.add( this.btnValider   );
		this.panelBoutons.add( this.btnInverser  );
		this.panelBoutons.add( this.btnSupprimer );

		return "Lien " + relation.getType().getValeur();
	}

	// A3 : formulaire vide pour creer un lien (iDepart : classe de depart proposee)
	private String formulaireNouveauLien(int iDepart)
	{
		this.ajouterChampsLien( TypeRelation.ASSOCIATION, "", Math.max(0, iDepart), "", "",
		                        Math.max(0, iDepart), "", "", false, -1 );

		this.panelBoutons.add( this.btnCreerLien   );
		this.panelBoutons.add( this.btnAnnulerLien );

		return "Nouveau lien";
	}

	// Les champs d'un lien (communs a la modification et a la creation)
	private void ajouterChampsLien(TypeRelation type, String nom,
	                               int iDepart,  String multDepart,  String roleDepart,
	                               int iArrivee, String multArrivee, String roleArrivee,
	                               boolean versArrivee, int iAssociation)
	{
		Projet projet = this.ctrl.getProjet();

		String[] tabNoms = new String[projet.getNbClasses()];
		for ( int cpt = 0; cpt < tabNoms.length; cpt++ )
			tabNoms[cpt] = projet.getClasse(cpt).getNom();

		// Pour la classe-association, le premier choix est "(aucune)"
		String[] tabAssociation = new String[tabNoms.length + 1];
		tabAssociation[0] = "(aucune)";
		for ( int cpt = 0; cpt < tabNoms.length; cpt++ )
			tabAssociation[cpt + 1] = tabNoms[cpt];

		this.cbTypeRelation = new JComboBox<TypeRelation>(TypeRelation.values());
		this.cbTypeRelation.setSelectedItem( type );
		this.panelChamps.add( new JLabel("Type :") );
		this.panelChamps.add( this.cbTypeRelation  );

		this.txtNom = this.ajouterChamp( "Nom :", PanelFormulaire.texte(nom) );

		this.cbDepart = new JComboBox<String>(tabNoms);
		this.cbDepart.setSelectedIndex( iDepart );
		this.panelChamps.add( new JLabel("Classe de départ :") );
		this.panelChamps.add( this.cbDepart );
		this.txtMultDepart  = this.ajouterChamp( "Multiplicité de départ :", PanelFormulaire.texte(multDepart) );
		this.txtRoleDepart  = this.ajouterChamp( "Rôle de départ :",         PanelFormulaire.texte(roleDepart) );

		this.cbArrivee = new JComboBox<String>(tabNoms);
		this.cbArrivee.setSelectedIndex( iArrivee );
		this.panelChamps.add( new JLabel("Classe d'arrivée :") );
		this.panelChamps.add( this.cbArrivee );
		this.txtMultArrivee = this.ajouterChamp( "Multiplicité d'arrivée :", PanelFormulaire.texte(multArrivee) );
		this.txtRoleArrivee = this.ajouterChamp( "Rôle d'arrivée :",         PanelFormulaire.texte(roleArrivee) );

		this.cbAssociation = new JComboBox<String>(tabAssociation);
		this.cbAssociation.setSelectedIndex( iAssociation + 1 );
		this.panelChamps.add( new JLabel("Classe-association :") );
		this.panelChamps.add( this.cbAssociation );

		this.chkVersArrivee = this.ajouterCase( "Navigable seulement vers l'arrivée (flèche)", versArrivee );
	}

	// null -> ""
	private static String texte(String valeur)
	{
		if ( valeur == null ) return "";
		return valeur;
	}


	/*====================================*/
	/*===== M4 : VALIDER LA SAISIE =====*/
	/*====================================*/
	private void valider()
	{
		String type = this.frmAppli.getTypeSel();
		int    i    = this.frmAppli.getISel();
		int    j    = this.frmAppli.getJSel();

		if ( type == null ) return;

		String erreur = null;

		// On lit toutes les valeurs AVANT d'appeler le controleur
		// (le formulaire est reconstruit apres chaque modification)
		if ( type.equals(FrameApplication.CLASSE) )
		{
			erreur = this.ctrl.modifierClasse( i, this.txtNom.getText().trim(),
			                                   (Visibilite) this.cbVisibilite.getSelectedItem(),
			                                   this.txtStereotypes.getText(),
			                                   this.chkAbstract.isSelected(), this.chkFinal.isSelected(),
			                                   this.chkStatic.isSelected(),
			                                   this.chkAfficherAttributs.isSelected(), this.chkAfficherMethodes.isSelected(),
			                                   (Integer) this.spnX.getValue(), (Integer) this.spnY.getValue() );
		}

		if ( type.equals(FrameApplication.ATTRIBUT) )
		{
			erreur = this.ctrl.modifierAttribut( i, j, this.txtNom.getText().trim(), this.txtType.getText().trim(),
			                                     (Visibilite) this.cbVisibilite.getSelectedItem(),
			                                     this.txtMultiplicite.getText().trim(),
			                                     this.chkStatic.isSelected(), this.chkFinal.isSelected(),
			                                     this.chkAffiche.isSelected() );
		}

		if ( type.equals(FrameApplication.CONSTANTE) )
			erreur = this.ctrl.modifierConstanteEnum( i, j, this.txtNom.getText().trim() );

		if ( type.equals(FrameApplication.METHODE) )
		{
			erreur = this.ctrl.modifierMethode( i, j, this.txtNom.getText().trim(), this.txtType.getText().trim(),
			                                    (Visibilite) this.cbVisibilite.getSelectedItem(),
			                                    this.txtParametres.getText().trim(),
			                                    this.chkStatic.isSelected(), this.chkAbstract.isSelected(),
			                                    this.chkFinal.isSelected(), this.chkAffiche.isSelected() );
		}

		if ( type.equals(FrameApplication.CONSTRUCTEUR) )
		{
			erreur = this.ctrl.modifierConstructeur( i, j, (Visibilite) this.cbVisibilite.getSelectedItem(),
			                                         this.txtParametres.getText().trim() );
		}

		if ( type.equals(FrameApplication.RELATION) )
		{
			erreur = this.ctrl.modifierRelation( i, this.txtNom.getText().trim(),
			                                     (TypeRelation) this.cbTypeRelation.getSelectedItem(),
			                                     this.cbDepart.getSelectedIndex(), this.cbArrivee.getSelectedIndex(),
			                                     this.txtMultDepart.getText().trim(), this.txtMultArrivee.getText().trim(),
			                                     this.chkVersArrivee.isSelected(),
			                                     this.txtRoleDepart.getText().trim(), this.txtRoleArrivee.getText().trim(),
			                                     this.cbAssociation.getSelectedIndex() - 1 );
		}

		// A3 : creation du lien, puis on le selectionne
		if ( type.equals(FrameApplication.NOUVEAU_LIEN) )
		{
			erreur = this.ctrl.creerRelation( this.txtNom.getText().trim(),
			                                  (TypeRelation) this.cbTypeRelation.getSelectedItem(),
			                                  this.cbDepart.getSelectedIndex(), this.cbArrivee.getSelectedIndex(),
			                                  this.txtMultDepart.getText().trim(), this.txtMultArrivee.getText().trim(),
			                                  this.chkVersArrivee.isSelected(),
			                                  this.txtRoleDepart.getText().trim(), this.txtRoleArrivee.getText().trim(),
			                                  this.cbAssociation.getSelectedIndex() - 1 );

			if ( erreur == null )
				this.frmAppli.selectionner( FrameApplication.RELATION, this.ctrl.getNbRelations() - 1, -1 );
		}

		if ( erreur != null ) this.frmAppli.afficherErreur( erreur );
		else                  this.frmAppli.afficherMessage( "Modifications enregistrées" );
	}


	/*=====================*/
	/*===== BOUTONS =====*/
	/*=====================*/
	public void actionPerformed(ActionEvent e)
	{
		int i = this.frmAppli.getISel();

		// Touche Entree dans une zone de texte = Valider
		if ( e.getSource() == this.btnValider || e.getSource() == this.btnCreerLien ||
		     e.getSource() instanceof JTextField )
			this.valider();

		if ( e.getSource() == this.btnAnnulerLien ) this.frmAppli.deselectionner();

		if ( e.getSource() == this.btnSupprimer       ) this.frmAppli.supprimerSelection();
		if ( e.getSource() == this.btnAjouterAttribut ) this.frmAppli.nouvelAttribut( i );
		if ( e.getSource() == this.btnAjouterMethode  ) this.frmAppli.nouvelleMethode( i );
		if ( e.getSource() == this.btnInverser        ) this.ctrl.inverserRelation( i );
		if ( e.getSource() == this.btnNouvelleClasse  ) this.frmAppli.nouvelleClasse();

		if ( e.getSource() == this.btnNouveauLien )
		{
			if ( FrameApplication.CLASSE.equals(this.frmAppli.getTypeSel()) ) this.frmAppli.nouveauLien( i );
			else                                                              this.frmAppli.nouveauLien( -1 );
		}
	}


	/*============================*/
	/*===== METHODES PRIVEES =====*/
	/*============================*/
	private JButton creerBouton(String texte)
	{
		JButton bouton = new JButton(texte);
		bouton.addActionListener( this );
		return bouton;
	}

	// Ajoute une ligne "libelle | zone de texte" et retourne la zone de texte
	private JTextField ajouterChamp(String libelle, String valeur)
	{
		JTextField txt = new JTextField(valeur, 12);
		txt.addActionListener( this );

		this.panelChamps.add( new JLabel(libelle) );
		this.panelChamps.add( txt );

		return txt;
	}

	private JComboBox<Visibilite> ajouterVisibilite(Visibilite valeur)
	{
		JComboBox<Visibilite> cb = new JComboBox<Visibilite>(Visibilite.values());
		cb.setSelectedItem( valeur );

		this.panelChamps.add( new JLabel("Visibilité :") );
		this.panelChamps.add( cb );

		return cb;
	}

	private JCheckBox ajouterCase(String libelle, boolean valeur)
	{
		JCheckBox chk = new JCheckBox(libelle, valeur);
		this.panelCases.add( chk );
		return chk;
	}

	private void ajouterDansPile(JPanel pile, Component composant)
	{
		if ( composant instanceof JComponent )
			((JComponent) composant).setAlignmentX( Component.LEFT_ALIGNMENT );

		pile.add( composant );
	}
}
