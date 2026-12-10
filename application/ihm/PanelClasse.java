
package application.ihm;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PanelClasse extends JPanel
{
    private final JPanel panelNom;
    private final JPanel panelAttributs;
    private final JPanel panelMethodes;

    private int largeur;

    public PanelClasse(String nom)
    {
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setBackground(Color.WHITE);
        this.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // Nom de la classe
        this.panelNom = new JPanel();
        this.panelNom.setBackground(new Color(235, 236, 242));
        this.panelNom.setAlignmentX(LEFT_ALIGNMENT);
        this.panelNom.setBorder(
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );

        JLabel labelNom = new JLabel(nom, SwingConstants.CENTER);
        labelNom.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));

        this.panelNom.add(labelNom);

        this.add(this.panelNom);
        this.add(creerSeparateur());

        // Attributs
        this.panelAttributs = creerSection();
        this.add(this.panelAttributs);

        this.add(creerSeparateur());

        // Méthodes
        this.panelMethodes = creerSection();
        this.add(this.panelMethodes);

        actualiser();
    }

    public void ajouterAttribut(String attribut)
    {
        this.panelAttributs.add(creerTexte(attribut));
        actualiser();
    }

    public void ajouterMethode(String methode)
    {
        this.panelMethodes.add(creerTexte(methode));
        actualiser();
    }

    private JPanel creerSection()
    {
        JPanel section = new JPanel();

        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBackground(Color.WHITE);
        section.setAlignmentX(LEFT_ALIGNMENT);

        section.setBorder(
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );

        return section;
    }

    private JLabel creerTexte(String texte)
    {
        JLabel label = new JLabel(texte);

        label.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        label.setForeground(new Color(80, 80, 80));

        return label;
    }

    private JPanel creerSeparateur()
    {
        JPanel ligne = new JPanel();

        ligne.setBackground(Color.LIGHT_GRAY);
        ligne.setAlignmentX(LEFT_ALIGNMENT);
        ligne.setPreferredSize(new Dimension(1, 1));
        ligne.setMinimumSize(new Dimension(1, 1));
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        return ligne;
    }

    private void actualiser()
    {
        // Récupération des dimensions des trois parties
        Dimension nom = this.panelNom.getPreferredSize();
        Dimension attributs = this.panelAttributs.getPreferredSize();
        Dimension methodes = this.panelMethodes.getPreferredSize();

        // Calcul de la largeur nécessaire
        this.largeur = Math.max(nom.width, attributs.width);
        this.largeur = Math.max(this.largeur, methodes.width);

        // Calcul de la hauteur totale
        int hauteur = nom.height
                    + attributs.height
                    + methodes.height
                    + 2;

        // Ajout de la bordure
        this.largeur += 2;
        hauteur += 2;

        // Application de la nouvelle taille
        Dimension taille = new Dimension(largeur, hauteur);

        this.setPreferredSize(taille);
        this.setSize(taille);

        this.revalidate();
        this.repaint();

        if (this.getParent() != null)
        {
            this.getParent().revalidate();
            this.getParent().repaint();
        }
    }

    public int getLargeur()
    {
        return this.largeur;
    }

    public int getHauteur()
    {
        return this.getPreferredSize().height;
    }

    public String getNom()
    {
        return panelNom.getComponent(0) instanceof JLabel ? ((JLabel) panelNom.getComponent(0)).getText() : "";
    }
}
