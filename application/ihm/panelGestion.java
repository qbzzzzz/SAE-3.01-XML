package application.ihm;

import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.*;
import javax.swing.*;
import application.Controleur;

public class panelGestion extends JPanel implements ActionListener
{

	private JButton				btnOuvrir;
	private JButton				btnEnregistrer;
	private JButton				btnEnregistrerSous;
	private JButton				btnExporterPdf;
	private JButton				btnAnnuler;
	private JButton				btnRetablir;

	private frameApplication 	frmAppli;
	private Controleur			ctrl;

	public panelGestion(frameApplication frmAppli, Controleur ctrl)
    {

		this.setPreferredSize(new Dimension(800, 600));


		/*-------------------------*/
		/* Création des composants */
		/*-------------------------*/
		this.btnOuvrir			= new JButton("Ouvrir");
		this.btnEnregistrer		= new JButton("Enregistrer");
		this.btnEnregistrerSous	= new JButton("Enregistrer Sous");
		this.btnExporterPdf		= new JButton("Exporter PDF");
		this.btnAnnuler			= new JButton("Annuler");
		this.btnRetablir		= new JButton("Rétablir");

		Font fontBtn = new Font("Arial", Font.BOLD, 16);
		this.btnOuvrir 			.setFont(fontBtn);
		this.btnEnregistrer 	.setFont(fontBtn);
		this.btnEnregistrerSous .setFont(fontBtn);
		this.btnExporterPdf 	.setFont(fontBtn);
		this.btnAnnuler 		.setFont(fontBtn);
		this.btnRetablir 		.setFont(fontBtn);


		/*-------------------------------*/
		/* Positionnement des composants */
		/*-------------------------------*/
		this.setLayout(new GridBagLayout());

		JPanel panelBoutons = new JPanel(new GridLayout(1, 6, 10, 10));
        panelBoutons.setOpaque(false);

        panelBoutons.add(this.btnOuvrir);
        panelBoutons.add(this.btnEnregistrer);
		panelBoutons.add(this.btnEnregistrerSous);
		panelBoutons.add(this.btnExporterPdf);
		panelBoutons.add(this.btnAnnuler);
		panelBoutons.add(this.btnRetablir);

        this.add(panelBoutons);


		/*---------------------------*/
		/* Activation des composants */
		/*---------------------------*/
		this.btnOuvrir 			.addActionListener(this);
		this.btnEnregistrer 	.addActionListener(this);
		this.btnEnregistrerSous .addActionListener(this);
		this.btnExporterPdf 	.addActionListener(this);
		this.btnAnnuler 		.addActionListener(this);
		this.btnRetablir 		.addActionListener(this);

	}

	public void actionPerformed(ActionEvent e)
    {
		if (e.getSource() == this.btnOuvrir)			{System.out.println("Ouvrir");}
		if (e.getSource() == this.btnEnregistrer)		{System.out.println("Enregistrer");}
		if (e.getSource() == this.btnEnregistrerSous)	{System.out.println("Enregistrer Sous");}
		if (e.getSource() == this.btnExporterPdf)		{System.out.println("Exporter PDF");}
		if (e.getSource() == this.btnAnnuler)			{System.out.println("Annuler");}
		if (e.getSource() == this.btnRetablir)			{System.out.println("Retablir");}
	}
}
