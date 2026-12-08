package application.ihm;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.*;
import javax.swing.*;
import application.Controleur;

public class PanelModifClasses extends JPanel implements ActionListener
{
    private JButton				btnAjouterClasse;
	private JButton				btnRelierClasse;
	private JButton				btnSupprimerClasse;

    public PanelModifClasses(frameApplication frmAppli, Controleur ctrl)
    {
        this.setLayout(new GridLayout(3, 1, 10, 10));
        
        /*-------------------------*/
		/* Création des composants */
		/*-------------------------*/

        this.btnAjouterClasse		= new JButton("Ajouter une classe");
		this.btnRelierClasse		= new JButton("Relier une classe");
		this.btnSupprimerClasse		= new JButton("Supprimer une classe");

        Font fontBtn = new Font("Arial", Font.BOLD, 16);
		this.btnAjouterClasse 		.setFont(fontBtn);
		this.btnRelierClasse 		.setFont(fontBtn);
		this.btnSupprimerClasse 	.setFont(fontBtn);

        /*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/

		this.add(this.btnAjouterClasse);
        this.add(this.btnRelierClasse);
		this.add(this.btnSupprimerClasse);

        /*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/

        this.btnAjouterClasse 		.addActionListener(this);
		this.btnRelierClasse 		.addActionListener(this);
		this.btnSupprimerClasse 	.addActionListener(this);
	}

    public void actionPerformed(ActionEvent e)
    {
		if (e.getSource() == this.btnAjouterClasse)			{System.out.println("Ajouter une classe");}
		if (e.getSource() == this.btnRelierClasse)			{System.out.println("Relier une classe");}
		if (e.getSource() == this.btnSupprimerClasse)		{System.out.println("Supprimer une classe");}
	}
}