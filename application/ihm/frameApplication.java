package application.ihm;

import application.Controleur;
import application.metier.architecture_donnees.*;
import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JScrollPane;


public class frameApplication extends JFrame
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/	

	private Controleur        ctrl;

	private PanelDiagramme    diagramme;
	private PanelArborescence panelArborescence;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/

	public frameApplication(Controleur ctrl)
	{
		this.ctrl = ctrl;

		this.setTitle( "Editeur UML" );
		this.setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );

		/*===== BARRE SUPERIEURE =====*/
		this.add( new panelGestion(this, ctrl), BorderLayout.NORTH );

		/*===== BARRE LATERALE =====*/
		this.add( new panelOutils(this, ctrl), BorderLayout.WEST );

		/*===== DIAGRAMME =====*/
		this.diagramme = new PanelDiagramme();
		this.diagramme.afficherProjet( ctrl.getProjet() );

		this.add( new JScrollPane(this.diagramme), BorderLayout.CENTER );

		/*===== ARBORESCENCE =====*/
		this.panelArborescence = new PanelArborescence(ctrl.getProjet());

		this.add( this.panelArborescence, BorderLayout.EAST );

		/*===== AFFICHAGE =====*/
		this.setExtendedState( JFrame.MAXIMIZED_BOTH );
		this.setVisible( true );
	}


	/*===================*/
	/*===== GETTERS =====*/
	/*===================*/

	public PanelDiagramme getDiagramme() { return this.diagramme; }


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	// Appelée après "Ouvrir" : affiche le nouveau projet
	public void majProjet()
	{
		Projet projet = this.ctrl.getProjet();

		this.diagramme        .afficherProjet( projet );
		this.panelArborescence.setProjet     ( projet );

		this.revalidate();
		this.repaint();
	}

	// Appelée par le contrôleur après chaque modification du modèle
	public void majArborescence()
	{
		if ( this.panelArborescence != null )
		{
			this.panelArborescence.setProjet( this.ctrl.getProjet() );
		}
	}
}
