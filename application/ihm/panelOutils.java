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
	private frameApplication 	frmAppli;
	private Controleur			ctrl;

	public panelOutils(frameApplication frmAppli, Controleur ctrl)
    {

		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/



		Font fontBtn = new Font("Arial", Font.BOLD, 16);


		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		this.setLayout(new GridBagLayout());

		PanelModifClasses panelModifClass 		= new PanelModifClasses(this.frmAppli, this.ctrl);
		PanelPropriete panelModifPropriete  = new PanelPropriete(this.frmAppli, this.ctrl);
		PanelAffichage panelAffichage		= new PanelAffichage(this.frmAppli, this.ctrl);

		panelModifClass		.setOpaque(false);
		panelModifPropriete	.setOpaque(false);
		panelAffichage		.setOpaque(false);


		this.setLayout(new GridLayout(3, 1, 10, 10));

        this.add(panelModifClass);
		this.add(panelModifPropriete);
		this.add(panelAffichage);


		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/

	}

	public void actionPerformed(ActionEvent e)
    {
		
	}
}
