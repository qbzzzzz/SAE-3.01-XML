
package application.ihm;

import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PanelDiagramme extends JPanel
{
    private PanelClasse classeSelectionnee;

    public PanelDiagramme()
    {
        this.setLayout(null);
        this.setBackground(new Color(240, 242, 245));
        this.setPreferredSize(new Dimension(1200, 800));

        this.classeSelectionnee = null;
    }

    // Ajouter une classe
    public void ajouterClasse(PanelClasse classe, int x, int y)
    {
        Dimension taille = classe.getPreferredSize();

        classe.setBounds(x, y, taille.width, taille.height);

        classe.putClientProperty("bordureInitiale", classe.getBorder());

        // Ajouter d'abord la classe au diagramme
        this.add(classe);

        // Installer ensuite les écouteurs
        ajouterEcouteurClic(classe);

        this.revalidate();
        this.repaint();
    }

    // Installer les écouteurs sur tous les composants
    private void ajouterEcouteurClic(Component composant)
    {
        composant.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mousePressed(MouseEvent e)
            {
                Component element = e.getComponent();

                while (element != null && !(element instanceof PanelClasse))
                {
                    element = element.getParent();
                }

                if (element instanceof PanelClasse)
                {
                    System.out.println("Clic sur une classe détecté !");
                    selectionnerClasse((PanelClasse) element);
                }
            }
        });

        if (composant instanceof Container)
        {
            Container conteneur = (Container) composant;

            for (Component enfant : conteneur.getComponents())
            {
                ajouterEcouteurClic(enfant);
            }
        }
    }

    // Sélectionner une classe
    public void selectionnerClasse(PanelClasse classe)
    {
        if (this.classeSelectionnee != null)
        {
            Border ancienneBordure = (Border)
                this.classeSelectionnee.getClientProperty("bordureInitiale");

            this.classeSelectionnee.setBorder(ancienneBordure);
        }

        this.classeSelectionnee = classe;

        if (classe != null)
        {
            classe.setBorder(new LineBorder(Color.BLUE, 3));

            System.out.println("Classe sélectionnée : " + classe.getClass().getSimpleName());
        }

        this.repaint();
    }

    // Récupérer la classe sélectionnée
    public PanelClasse getClasseSelectionnee()
    {
        return this.classeSelectionnee;
    }

    // Déplacer une classe
    public void deplacerClasse(PanelClasse classe, int x, int y)
    {
        if (classe.getParent() == this)
        {
            classe.setLocation(x, y);
            this.revalidate();
            this.repaint();
        }
    }

    // Supprimer une classe
    public void supprimerClasse(PanelClasse classe)
    {
        if (classe == this.classeSelectionnee)
        {
            this.classeSelectionnee = null;
        }

        if (classe.getParent() == this)
        {
            this.remove(classe);
            this.revalidate();
            this.repaint();
        }
    }
}
