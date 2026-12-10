package application.ihm;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;

import application.Controleur;
import application.metier.architecture_donnees.*;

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

        // Zone du diagramme (vide au démarrage)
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

        // Arborescence : on remplace l'ancienne par une nouvelle
        this.remove(this.panelArborescence);
        this.panelArborescence = new PanelArborescence(projet);
        this.add(this.panelArborescence, BorderLayout.EAST);

        this.revalidate();
        this.repaint();
    }
}
