
package application.ihm;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;

import application.Controleur;

public class frameApplication extends JFrame
{
    public frameApplication(Controleur ctrl)
    {
        this.setTitle("Editeur UML");

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Barre supérieure
        this.add(new panelGestion(this, ctrl), BorderLayout.NORTH);

        // Barre latérale
        this.add(new panelOutils(this, ctrl), BorderLayout.WEST);

        // Zone du diagramme
        PanelDiagramme diagramme = new PanelDiagramme();

        this.add(new JScrollPane(diagramme), BorderLayout.CENTER);

        // Affichage en plein écran
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);

        this.setVisible(true);
    }
}
