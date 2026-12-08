package application.ihm;

import java.awt.Color;
import javax.swing.JPanel;

public class PanelDiagramme extends JPanel
{
    public PanelDiagramme()
    {
        this.setLayout(null);
        this.setBackground(new Color(240, 242, 245));

        PanelClasse exemple = new PanelClasse("Personne");
        exemple.ajouterAttribut("- nom : String");
        exemple.ajouterAttribut("- age : int");
        exemple.ajouterMethode("+ sePresenter()");
        this.ajouterClasse(exemple, 20, 20);
    }

    public void ajouterClasse(PanelClasse classe, int x, int y)
    {
        classe.setLocation(x, y);
        this.add(classe);
        this.revalidate();
        this.repaint();
    }

    public void deplacerClasse(PanelClasse classe, int x, int y)
    {
        if (classe.getParent() != this)
        {
            throw new IllegalArgumentException("Cette classe n'appartient pas au diagramme.");
        }
        classe.setLocation(x, y);
        this.repaint();
    }

    public void supprimerClasse(PanelClasse classe)
    {
        if (classe.getParent() != this)
        {
            throw new IllegalArgumentException("Cette classe n'appartient pas au diagramme.");
        }
        this.remove(classe);
        this.revalidate();
        this.repaint();
    }
}
