package application.ihm;

import javax.swing.JFrame;

import application.Controleur;

public class frameApplication extends JFrame
{
	public frameApplication(Controleur ctrl)
	{
		this.setExtendedState(JFrame.MAXIMIZED_BOTH);
		this.setTitle("Accueil XML");

		this.add(new panelGestion(this, ctrl));

		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		this.setLocationRelativeTo(null); // Centre la fenêtre
		this.setVisible(true);
	}
}
