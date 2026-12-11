package application.ihm;

import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.SwingUtilities;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Point;
import java.awt.Graphics;

import application.metier.architecture_donnees.*;

public class PanelDiagramme extends JPanel
{
    private PanelClasse classeSelectionnee;

    private int decalageX;
    private int decalageY;

    private MouseAdapter souris;
    private Projet projet;

    public PanelDiagramme()
    {
        this.setLayout(null);
        this.setBackground(new Color(240, 242, 245));
        this.setPreferredSize(new Dimension(1200, 800));

        this.classeSelectionnee = null;

        this.souris = new MouseAdapter()
        {
            public void mousePressed(MouseEvent e)
            {
                PanelClasse classe = trouverPanelClasse(e.getComponent());
                if (classe == null)
                    return;

                selectionnerClasse(classe);

                // Position de la souris dans le repere du diagramme
                Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), PanelDiagramme.this);

                decalageX = p.x - classe.getX();
                decalageY = p.y - classe.getY();
            }

            public void mouseDragged(MouseEvent e)
            {
                PanelClasse classe = trouverPanelClasse(e.getComponent());
                if (classe == null)
                    return;

                Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), PanelDiagramme.this);

                int x = p.x - decalageX;
                int y = p.y - decalageY;

                // On ne sort pas du diagramme par le haut ou la gauche
                if (x < 0) x = 0;
                if (y < 0) y = 0;

                deplacerClasse(classe, x, y);
                agrandirSiBesoin(classe);
            }
        };
    }

    // Afficher toutes les classes d'un projet (3 par ligne)
    public void afficherProjet(Projet projet)
    {
        // On vide le diagramme
        this.removeAll();
        this.classeSelectionnee = null;

        this.projet = projet;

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
        panel.setClasse(c);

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

    private void ajouterEcouteurClic(Component composant)
    {
        composant.addMouseListener(this.souris);
        composant.addMouseMotionListener(this.souris);

        if (composant instanceof Container)
        {
            Container conteneur = (Container) composant;

            for (Component enfant : conteneur.getComponents())
                ajouterEcouteurClic(enfant);
        }
    }

    // Remonte les parents jusqu'au PanelClasse (null si on n'en trouve pas)
    private PanelClasse trouverPanelClasse(Component composant)
    {
        Component element = composant;

        while (element != null && !(element instanceof PanelClasse))
            element = element.getParent();

        return (PanelClasse) element;
    }

    // Agrandit la zone si une classe s'approche du bord droit ou du bas
    private void agrandirSiBesoin(PanelClasse classe)
    {
        int largeur = this.getPreferredSize().width;
        int hauteur = this.getPreferredSize().height;

        if (classe.getX() + classe.getWidth() + 50 > largeur)
            largeur = classe.getX() + classe.getWidth() + 50;

        if (classe.getY() + classe.getHeight() + 50 > hauteur)
            hauteur = classe.getY() + classe.getHeight() + 50;

        this.setPreferredSize(new Dimension(largeur, hauteur));
        this.revalidate();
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

    // Retrouve la case affichée d'une classe du métier (null si absente)
    private PanelClasse trouverPanel(Classe classe)
    {
        for (Component composant : this.getComponents())
        {
            if (composant instanceof PanelClasse)
            {
                PanelClasse panel = (PanelClasse) composant;

                if (panel.getClasse() == classe)
                    return panel;
            }
        }

        return null;
    }

    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        if (this.projet == null)
        {
            return;
        }

        g.setColor(Color.DARK_GRAY);

        for (Relation r : this.projet.getRelations())
        {
            PanelClasse depart  = this.trouverPanel(r.getClasseDepart());
            PanelClasse arrivee = this.trouverPanel(r.getClasseArrivee());

            if (depart == null || arrivee == null)
                continue;

            int x1 = depart.getX()  + depart.getWidth()   / 2;
            int y1 = depart.getY()  + depart.getHeight()  / 2;
            int x2 = arrivee.getX() + arrivee.getWidth()  / 2;
            int y2 = arrivee.getY() + arrivee.getHeight() / 2;

            g.drawLine(x1, y1, x2, y2);
        }
    }
}
