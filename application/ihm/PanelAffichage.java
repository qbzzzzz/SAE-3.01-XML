package application.ihm;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.*;
import javax.swing.*;
import application.Controleur;

public class PanelAffichage extends JPanel implements ActionListener
{
    private JButton				btnAffichageRole;
	private JButton				btnAffichageNom;
	private JButton				btnAffichageAttributs;
	private JButton				btnAffichageMethode;


    public PanelAffichage(frameApplication frmAppli, Controleur ctrl)
    {
        this.setLayout(new GridLayout(3, 1, 10, 10));

        /*-------------------------*/
		/* Création des composants */
		/*-------------------------*/
        
		this.btnAffichageRole		= new JButton("Afficher les rôles");
		this.btnAffichageNom		= new JButton("Afficher les noms");
		this.btnAffichageAttributs	= new JButton("Afficher les attributs");
		this.btnAffichageMethode	= new JButton("Afficher les méthodes");

        Font fontBtn = new Font("Arial", Font.BOLD, 16);
		this.btnAffichageRole		.setFont(fontBtn);
		this.btnAffichageNom		.setFont(fontBtn);
		this.btnAffichageAttributs	.setFont(fontBtn);
		this.btnAffichageMethode	.setFont(fontBtn);

        /*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/

        this.add(this.btnAffichageRole);
        this.add(this.btnAffichageNom);
		this.add(this.btnAffichageAttributs);
		this.add(this.btnAffichageMethode);

        /*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/

		this.btnAffichageRole		.addActionListener(this);
		this.btnAffichageNom		.addActionListener(this);
		this.btnAffichageAttributs	.addActionListener(this);
		this.btnAffichageMethode	.addActionListener(this);
	}

    public void actionPerformed(ActionEvent e)
    {
		if (e.getSource() == this.btnAffichageRole)			{System.out.println("Afficher Role");}
		if (e.getSource() == this.btnAffichageNom)			{System.out.println("Afficher nom");}
		if (e.getSource() == this.btnAffichageAttributs)	{System.out.println("Afficher attribut");}
		if (e.getSource() == this.btnAffichageMethode)		{System.out.println("Afficher methode");}
	}
}