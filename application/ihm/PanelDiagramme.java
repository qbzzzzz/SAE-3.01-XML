
package application.ihm;

import java.awt.Color;
import java.awt.Dimension;
import javax.swing.JPanel;

public class PanelDiagramme extends JPanel
{
    public PanelDiagramme()
    {
        this.setLayout(null);
        this.setBackground(new Color(240, 242, 245));

        // Taille de la zone de dessin
        this.setPreferredSize(new Dimension(1200, 800));

        // Création d'une classe de test
        PanelClasse exemple = new PanelClasse("Personne");

        exemple.ajouterAttribut("- nom : String");
        exemple.ajouterAttribut("- age : int");
        exemple.ajouterAttribut("- adresse : String");

        exemple.ajouterMethode("+ sePresenter() : void");
        exemple.ajouterMethode("+ modifierAge() : void");

        this.ajouterClasse(exemple, 20, 20);

        PanelClasse exemple2 = new PanelClasse("Personne");

        exemple2.ajouterAttribut("- nom : String");
        exemple2.ajouterAttribut("- age : int");
        exemple2.ajouterAttribut("- adresse : String");

        exemple2.ajouterMethode("+ sePresenter() : void");
        exemple2.ajouterMethode("+ modifierAge() : void");

        this.ajouterClasse(exemple2, exemple.getLargeur() + 100, 20);
    }

    // Ajouter une classe au diagramme
    
    public void ajouterClasse(PanelClasse classe, int x, int y)
    {
        Dimension taille = classe.getPreferredSize();

        classe.setBounds(x, y, taille.width, taille.height);

        this.add(classe);

        this.revalidate();
        this.repaint();
    }


    // Déplacer une classe
    public void deplacerClasse(PanelClasse classe, int x, int y)
    {
        if (classe.getParent() != this)
        {
            throw new IllegalArgumentException(
                "Cette classe n'appartient pas au diagramme."
            );
        }

        classe.setLocation(x, y);

        this.repaint();
    }

    // Supprimer une classe
    public void supprimerClasse(PanelClasse classe)
    {
        if (classe.getParent() != this)
        {
            throw new IllegalArgumentException(
                "Cette classe n'appartient pas au diagramme."
            );
        }

        this.remove(classe);

        this.revalidate();
        this.repaint();
    }
}
