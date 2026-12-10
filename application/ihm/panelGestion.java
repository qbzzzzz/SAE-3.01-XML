package application.ihm;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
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
		this.frmAppli = frmAppli;
		this.ctrl     = ctrl;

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

		JPanel panelFichiers = new JPanel(new GridLayout(1, 4, 10, 10));
        panelFichiers.setOpaque(false);
		JPanel panelActions  = new JPanel(new GridLayout(1, 2, 10, 10));
		panelActions.setOpaque(false);

        panelFichiers.add(this.btnOuvrir);
        panelFichiers.add(this.btnEnregistrer);
		panelFichiers.add(this.btnEnregistrerSous);
		panelFichiers.add(this.btnExporterPdf);
		panelActions.add(this.btnAnnuler);
		panelActions.add(this.btnRetablir);

        this.add(panelFichiers);
		this.add(panelActions);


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
		if (e.getSource() == this.btnOuvrir)
		{
			// Fenetre de choix du fichier, ouverte dans le dossier des XML
			JFileChooser choix = new JFileChooser("application/xml");

			if (choix.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
				this.ctrl.ouvrir(choix.getSelectedFile().getPath());
		}
		if (e.getSource() == this.btnEnregistrer)		{System.out.println("Enregistrer");}
		if (e.getSource() == this.btnEnregistrerSous)	{System.out.println("Enregistrer Sous");}
		if (e.getSource() == this.btnExporterPdf)		{System.out.println("Exporter PDF");}
		if (e.getSource() == this.btnAnnuler)			{System.out.println("Annuler");}
		if (e.getSource() == this.btnRetablir)			{System.out.println("Retablir");}
	}
}
