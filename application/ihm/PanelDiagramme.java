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

import application.metier.architecture_donnees.*;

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

    // Afficher toutes les classes d'un projet (3 par ligne)
    public void afficherProjet(Projet projet)
    {
        // On vide le diagramme
        this.removeAll();
        this.classeSelectionnee = null;

        int x = 20;
        int y = 20;
        int hauteurMax = 0;
        int nb = 0;

        for (Classe c : projet.getClasses())
        {
            PanelClasse panel = this.creerPanelClasse(c);

            this.ajouterClasse(panel, x, y);

            x = x + panel.getLargeur() + 120;
            if (panel.getHeight() > hauteurMax)
                hauteurMax = panel.getHeight();

            nb++;
            if (nb % 3 == 0)
            {
                x = 20;
                y = y + hauteurMax + 80;
                hauteurMax = 0;
            }
        }

        this.revalidate();
        this.repaint();
    }

    // Transforme une Classe du metier en PanelClasse
    private PanelClasse creerPanelClasse(Classe c)
    {
        String titre = c.getNom();

        if (c.getDeclaration() == Declaration.INTERFACE) titre = "<<interface>> " + titre;
        if (c.getDeclaration() == Declaration.ENUM)      titre = "<<enumeration>> " + titre;
        if (c.estAbstraite())                            titre = titre + " {abstract}";

        PanelClasse panel = new PanelClasse(titre);

        for (ConstanteEnum ce : c.getConstantesEnum())
            panel.ajouterAttribut(ce.getNom());

        for (Attribut a : c.getAttributs())
        {
            String texte = a.getVisibilite().getSymbole() + " " + a.getNom() + " : " + a.getType();

            if (a.estStatic()) texte = texte + " {static}";
            if (a.estFinal())  texte = texte + " {frozen}";

            panel.ajouterAttribut(texte);
        }

        for (Methode m : c.getMethodes())
        {
            String texte = m.getVisibilite().getSymbole() + " " + m.getNom() + "(" + m.getParametre() + ")";

            if (!m.getTypeRetour().equals("void")) texte = texte + " : " + m.getTypeRetour();
            if (m.estStatic())                     texte = texte + " {static}";
            if (m.estAbstraite())                  texte = texte + " {abstract}";

            panel.ajouterMethode(texte);
        }

        return panel;
    }

    // Affiche UNE classe deja presente dans le projet (sans redessiner tout le diagramme)
    public PanelClasse ajouterClasseDuProjet(Classe classe, int x, int y)
    {
        PanelClasse panel = this.creerPanelClasse(classe);

        this.ajouterClasse(panel, x, y);

        return panel;
    }

    // Indice d'un panneau parmi les classes affichees
    // (meme ordre que projet.getClasses() : les panneaux sont ajoutes dans l'ordre du projet)
    public int getIndiceClasse(PanelClasse classe)
    {
        int indice = 0;

        for (Component composant : this.getComponents())
        {
            if (composant instanceof PanelClasse)
            {
                if (composant == classe)
                {
                    return indice;
                }

                indice++;
            }
        }

        return -1;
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

            System.out.println("Classe sélectionnée : " + classe.getNom());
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
