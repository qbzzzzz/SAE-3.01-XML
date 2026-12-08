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
    private final JPanel panelAttributs;
    private final JPanel panelMethodes;

    public PanelClasse(String nom)
    {
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setBackground(Color.WHITE);
        this.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        JLabel labelNom = new JLabel(nom, SwingConstants.CENTER);
        labelNom.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        labelNom.setAlignmentX(CENTER_ALIGNMENT);
        this.add(labelNom);
        this.add(creerSeparateur());

        this.panelAttributs = creerSection();
        this.panelMethodes = creerSection();
        this.add(this.panelAttributs);
        this.add(creerSeparateur());
        this.add(this.panelMethodes);

        this.setSize(this.getPreferredSize());
    }

    public void ajouterAttribut(String attribut)
    {
        this.panelAttributs.add(new JLabel(attribut));
        actualiser();
    }

    public void ajouterMethode(String methode)
    {
        this.panelMethodes.add(new JLabel(methode));
        actualiser();
    }

    private JPanel creerSection()
    {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBackground(Color.WHITE);
        section.setAlignmentX(LEFT_ALIGNMENT);
        return section;
    }

    private JPanel creerSeparateur()
    {
        JPanel ligne = new JPanel();
        ligne.setBackground(Color.BLACK);
        ligne.setOpaque(true);
        ligne.setMinimumSize(new Dimension(1, 1));
        ligne.setPreferredSize(new Dimension(1, 1));
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return ligne;
    }

    private void actualiser()
    {
        this.setSize(this.getPreferredSize());
        this.revalidate();
        this.repaint();
    }
}
