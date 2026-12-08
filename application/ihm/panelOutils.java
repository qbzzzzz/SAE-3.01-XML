package application.ihm;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.*;
import javax.swing.*;
import application.Controleur;

public class panelOutils extends JPanel implements ActionListener
{

	private JButton				btnAjouterClasse;
	private JButton				btnRelierClasse;
	private JButton				btnSupprimerClasse;

	private JButton				btnRenommer;
	private JButton				btnAjouterAttribut;
	private JButton 			btnAjouterMethode;

	private JButton				btnAffichageRole;
	private JButton				btnAffichageNom;
	private JButton				btnAffichageAttributs;
	private JButton				btnAffichageMethode;

	private frameApplication 	frmAppli;
	private Controleur			ctrl;

	public panelOutils(frameApplication frmAppli, Controleur ctrl)
    {

		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/
		this.btnAjouterClasse		= new JButton("Ajouter une classe");
		this.btnRelierClasse		= new JButton("Relier une classe");
		this.btnSupprimerClasse		= new JButton("Supprimer une classe");

		this.btnRenommer			= new JButton("Renommer");
		this.btnAjouterAttribut		= new JButton("Ajouter un attribut");
		this.btnAjouterMethode		= new JButton("Ajouter une méthode");

		this.btnAffichageRole		= new JButton("Afficher les rôles");
		this.btnAffichageNom		= new JButton("Afficher les noms");
		this.btnAffichageAttributs	= new JButton("Afficher les attributs");
		this.btnAffichageMethode	= new JButton("Afficher les méthodes");

		Font fontBtn = new Font("Arial", Font.BOLD, 16);
		this.btnAjouterClasse 		.setFont(fontBtn);
		this.btnRelierClasse 		.setFont(fontBtn);
		this.btnSupprimerClasse 	.setFont(fontBtn);

		this.btnRenommer 			.setFont(fontBtn);
		this.btnAjouterAttribut 	.setFont(fontBtn);
		this.btnAjouterMethode		.setFont(fontBtn);

		this.btnAffichageRole		.setFont(fontBtn);
		this.btnAffichageNom		.setFont(fontBtn);
		this.btnAffichageAttributs	.setFont(fontBtn);
		this.btnAffichageMethode	.setFont(fontBtn);


		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		this.setLayout(new GridBagLayout());

		JPanel panelModifClass 		= new JPanel(new GridLayout(3, 1, 10, 10));
		JPanel panelModifPropriete  = new JPanel(new GridLayout(3, 1, 10, 10));
		JPanel panelAffichage		= new JPanel(new GridLayout(4, 1, 10, 10));

		panelModifClass		.setOpaque(false);
		panelModifPropriete	.setOpaque(false);
		panelAffichage		.setOpaque(false);

        panelModifClass.add(this.btnAjouterClasse);
        panelModifClass.add(this.btnRelierClasse);
		panelModifClass.add(this.btnSupprimerClasse);

		panelModifPropriete.add(this.btnRenommer);
		panelModifPropriete.add(this.btnAjouterAttribut);
		panelModifPropriete.add(this.btnAjouterMethode);

		panelAffichage.add(this.btnAffichageRole);
		panelAffichage.add(this.btnAffichageNom);
		panelAffichage.add(this.btnAffichageAttributs);
		panelAffichage.add(this.btnAffichageMethode);

		this.setLayout(new GridLayout(3, 1, 10, 10));

        this.add(panelModifClass);
		this.add(panelModifPropriete);
		this.add(panelAffichage);


		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/
		this.btnAjouterClasse 		.addActionListener(this);
		this.btnRelierClasse 		.addActionListener(this);
		this.btnSupprimerClasse 	.addActionListener(this);

		this.btnRenommer 			.addActionListener(this);
		this.btnAjouterAttribut 	.addActionListener(this);
		this.btnAjouterMethode		.addActionListener(this);

		this.btnAffichageRole		.addActionListener(this);
		this.btnAffichageNom		.addActionListener(this);
		this.btnAffichageAttributs	.addActionListener(this);
		this.btnAffichageMethode	.addActionListener(this);

	}

	public void actionPerformed(ActionEvent e)
    {
		if (e.getSource() == this.btnAjouterClasse)			{System.out.println("Ajouter une classe");}
		if (e.getSource() == this.btnRelierClasse)			{System.out.println("Relier une classe");}
		if (e.getSource() == this.btnSupprimerClasse)		{System.out.println("Supprimer une classe");}

		if (e.getSource() == this.btnRenommer)				{System.out.println("Renommer");}
		if (e.getSource() == this.btnAjouterAttribut)		{System.out.println("Ajouter un attribut");}
		if (e.getSource() == this.btnAjouterMethode)		{System.out.println("Ajouter une methode");}

		if (e.getSource() == this.btnAffichageRole)			{System.out.println("Afficher Role");}
		if (e.getSource() == this.btnAffichageNom)			{System.out.println("Afficher nom");}
		if (e.getSource() == this.btnAffichageAttributs)	{System.out.println("Afficher attribut");}
		if (e.getSource() == this.btnAffichageMethode)		{System.out.println("Afficher methode");}
	}
}
