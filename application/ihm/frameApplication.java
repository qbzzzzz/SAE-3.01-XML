package application.ihm;

import javax.swing.JFrame;
import java.awt.BorderLayout;

import application.Controleur;

public class frameApplication extends JFrame
{
	public frameApplication(Controleur ctrl)
	{
		this.setExtendedState(JFrame.MAXIMIZED_BOTH);
		this.setTitle("Accueil XML");

		this.add(new panelGestion(this, ctrl), BorderLayout.NORTH);
		this.add(new panelOutils(this, ctrl), BorderLayout.WEST);
		this.add(new PanelDiagramme(), BorderLayout.CENTER);

		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		this.setLocationRelativeTo(null); // Centre la fenêtre
		this.setVisible(true);
	}
}
