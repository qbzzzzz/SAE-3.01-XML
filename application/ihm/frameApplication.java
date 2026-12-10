package application.ihm;

import application.Controleur;
import application.metier.architecture_donnees.*;
import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JScrollPane;

public class frameApplication extends JFrame
{
    private Controleur        ctrl;

    private PanelDiagramme    diagramme;
    private PanelArborescence panelArborescence;


    public frameApplication(Controleur ctrl)
    {
        this.ctrl = ctrl;

        this.setTitle("Editeur UML");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Barre supérieure
        this.add(new panelGestion(this, ctrl), BorderLayout.NORTH);

        // Barre latérale
        this.add(new panelOutils(this, ctrl), BorderLayout.WEST);

        // Zone du diagramme
        this.diagramme = new PanelDiagramme();
        this.diagramme.afficherProjet(ctrl.getProjet());

        this.add(new JScrollPane(this.diagramme), BorderLayout.CENTER);

        // Arborescence
        this.panelArborescence = new PanelArborescence(ctrl.getProjet());
        this.add(this.panelArborescence, BorderLayout.EAST);

        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        this.setVisible(true);
    }


    // Appelée après "Ouvrir" : affiche le nouveau projet
    public void majProjet()
    {
        Projet projet = this.ctrl.getProjet();

        // Diagramme
        this.diagramme.afficherProjet(projet);

        // Arborescence : on lui donne le nouveau projet
        this.panelArborescence.setProjet(projet);

        this.revalidate();
        this.repaint();
    }

    // Appelée par le contrôleur après chaque modification du modèle
    public void majArborescence()
    {
        if (this.panelArborescence != null)
        {
            this.panelArborescence.setProjet(this.ctrl.getProjet());
        }
    }
}
