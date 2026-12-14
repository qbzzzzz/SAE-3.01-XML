
package application.ihm;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

import application.Controleur;
import application.metier.architecture_donnees.enums.*;


public class PanelPropriete extends JPanel implements ActionListener
{
    private JButton btnRenommer;
    private JButton btnAjouterAttribut;
    private JButton btnSupprimerAttribut;
    private JButton btnAjouterMethode;
    private JButton btnSupprimerMethode;

    private frameApplication frmAppli;
    private Controleur ctrl;


    /*========================*/
    /*===== CONSTRUCTEUR =====*/
    /*========================*/

    public PanelPropriete(frameApplication frmAppli, Controleur ctrl)
    {
        this.frmAppli = frmAppli;
        this.ctrl = ctrl;

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JLabel titre = new JLabel("Propriétés de la classe");

        titre.setFont(new Font("Arial", Font.BOLD, 16));
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);

        this.btnRenommer = new JButton("Renommer la classe");
        this.btnAjouterAttribut = new JButton("Ajouter un attribut");
        this.btnSupprimerAttribut = new JButton("Supprimer un attribut");
        this.btnAjouterMethode = new JButton("Ajouter une méthode");
        this.btnSupprimerMethode = new JButton("Supprimer une méthode");

        Font police = new Font("Arial", Font.BOLD, 13);

        this.btnRenommer.setFont(police);
        this.btnAjouterAttribut.setFont(police);
        this.btnSupprimerAttribut.setFont(police);
        this.btnAjouterMethode.setFont(police);
        this.btnSupprimerMethode.setFont(police);

        Dimension taille = new Dimension(200, 38);

        this.configurerBouton(this.btnRenommer, taille);
        this.configurerBouton(this.btnAjouterAttribut, taille);
        this.configurerBouton(this.btnSupprimerAttribut, taille);
        this.configurerBouton(this.btnAjouterMethode, taille);
        this.configurerBouton(this.btnSupprimerMethode, taille);

        this.add(titre);
        this.add(Box.createVerticalStrut(10));

        this.add(this.btnRenommer);
        this.add(Box.createVerticalStrut(5));

        this.add(this.btnAjouterAttribut);
        this.add(Box.createVerticalStrut(5));

        this.add(this.btnSupprimerAttribut);
        this.add(Box.createVerticalStrut(5));

        this.add(this.btnAjouterMethode);
        this.add(Box.createVerticalStrut(5));

        this.add(this.btnSupprimerMethode);

        this.btnRenommer.addActionListener(this);
        this.btnAjouterAttribut.addActionListener(this);
        this.btnSupprimerAttribut.addActionListener(this);
        this.btnAjouterMethode.addActionListener(this);
        this.btnSupprimerMethode.addActionListener(this);
    }


    /*================================*/
    /*===== CONFIGURER LES BOUTONS ====*/
    /*================================*/

    private void configurerBouton(JButton bouton, Dimension taille)
    {
        bouton.setAlignmentX(Component.CENTER_ALIGNMENT);
        bouton.setPreferredSize(taille);
        bouton.setMinimumSize(taille);

        bouton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, taille.height)
        );
    }


    /*================================*/
    /*===== TROUVER LE DIAGRAMME =====*/
    /*================================*/

    private PanelDiagramme trouverDiagramme()
    {
        if (this.frmAppli == null)
            return null;

        return this.chercherDiagramme(this.frmAppli.getContentPane());
    }


    private PanelDiagramme chercherDiagramme(Container conteneur)
    {
        for (Component composant : conteneur.getComponents())
        {
            if (composant instanceof PanelDiagramme)
                return (PanelDiagramme) composant;

            if (composant instanceof Container)
            {
                PanelDiagramme resultat =
                    this.chercherDiagramme((Container) composant);

                if (resultat != null)
                    return resultat;
            }
        }

        return null;
    }


    /*================================*/
    /*===== RECUPERER LA SELECTION ====*/
    /*================================*/

    private PanelClasse getPanelSelectionne(PanelDiagramme diagramme)
    {
        if (diagramme == null)
            return null;

        return diagramme.getClasseSelectionnee();
    }


    /*================================*/
    /*===== RENOMMER LA CLASSE ========*/
    /*================================*/

    private void renommerClasse()
    {
        PanelDiagramme diagramme = this.trouverDiagramme();

        PanelClasse panel = this.getPanelSelectionne(diagramme);

        if (panel == null)
            return;

        int indice = diagramme.getIndiceClasse(panel);

        if (indice == -1)
            return;

        String nom = JOptionPane.showInputDialog(
            this,
            "Nouveau nom :",
            panel.getClasse().getNom()
        );

        if (nom == null || nom.trim().isEmpty())
            return;

        this.ctrl.setNomClasse(indice, nom.trim());

        diagramme.actualiserClasse(panel);
    }


    /*================================*/
    /*===== AJOUTER UN ATTRIBUT =======*/
    /*================================*/

    private void ajouterAttribut()
    {
        PanelDiagramme diagramme = this.trouverDiagramme();

        PanelClasse panel = this.getPanelSelectionne(diagramme);

        if (panel == null)
            return;

        int indice = diagramme.getIndiceClasse(panel);

        if (indice == -1)
            return;

        JTextField nom = new JTextField();
        JTextField type = new JTextField();

        JComboBox<Visibilite> visibilite =
            new JComboBox<>(Visibilite.values());

        JPanel formulaire = new JPanel(new GridLayout(3, 2, 5, 5));

        formulaire.add(new JLabel("Nom :"));
        formulaire.add(nom);

        formulaire.add(new JLabel("Type :"));
        formulaire.add(type);

        formulaire.add(new JLabel("Visibilité :"));
        formulaire.add(visibilite);

        int choix = JOptionPane.showConfirmDialog(
            this,
            formulaire,
            "Ajouter un attribut",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choix != JOptionPane.OK_OPTION)
            return;

        if (nom.getText().trim().isEmpty() ||
            type.getText().trim().isEmpty())
            return;

        this.ctrl.ajouterAttribut(indice);

        int nouvelIndice = this.ctrl.getNbAttributs(indice) - 1;

        this.ctrl.setNomAttribut(
            indice, nouvelIndice, nom.getText().trim()
        );

        this.ctrl.setTypeAttribut(
            indice, nouvelIndice, type.getText().trim()
        );

        this.ctrl.setVisibiliteAttribut(
            indice,
            nouvelIndice,
            (Visibilite) visibilite.getSelectedItem()
        );

        diagramme.actualiserClasse(panel);
    }


    /*================================*/
    /*===== SUPPRIMER UN ATTRIBUT =====*/
    /*================================*/

    private void supprimerAttribut()
    {
        PanelDiagramme diagramme = this.trouverDiagramme();

        PanelClasse panel = this.getPanelSelectionne(diagramme);

        if (panel == null)
            return;

        int indice = diagramme.getIndiceClasse(panel);

        if (indice == -1)
            return;

        int nbAttributs = this.ctrl.getNbAttributs(indice);

        if (nbAttributs == 0)
            return;

        String[] attributs = new String[nbAttributs];

        for (int i = 0; i < nbAttributs; i++)
        {
            attributs[i] =
                this.ctrl.getNomAttribut(indice, i)
                + " : "
                + this.ctrl.getTypeAttribut(indice, i);
        }

        JComboBox<String> liste = new JComboBox<>(attributs);

        int choix = JOptionPane.showConfirmDialog(
            this,
            liste,
            "Supprimer un attribut",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choix != JOptionPane.OK_OPTION)
            return;

        int indiceAttribut = liste.getSelectedIndex();

        if (indiceAttribut == -1)
            return;

        this.ctrl.supprimerAttribut(indice, indiceAttribut);

        diagramme.actualiserClasse(panel);
    }


    /*================================*/
    /*===== AJOUTER UNE METHODE =======*/
    /*================================*/

    private void ajouterMethode()
    {
        PanelDiagramme diagramme = this.trouverDiagramme();

        PanelClasse panel = this.getPanelSelectionne(diagramme);

        if (panel == null)
            return;

        int indice = diagramme.getIndiceClasse(panel);

        if (indice == -1)
            return;

        JTextField nom = new JTextField();
        JTextField typeRetour = new JTextField();

        JComboBox<Visibilite> visibilite =
            new JComboBox<>(Visibilite.values());

        JPanel formulaire = new JPanel(new GridLayout(3, 2, 5, 5));

        formulaire.add(new JLabel("Nom :"));
        formulaire.add(nom);

        formulaire.add(new JLabel("Type de retour :"));
        formulaire.add(typeRetour);

        formulaire.add(new JLabel("Visibilité :"));
        formulaire.add(visibilite);

        int choix = JOptionPane.showConfirmDialog(
            this,
            formulaire,
            "Ajouter une méthode",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choix != JOptionPane.OK_OPTION)
            return;

        if (nom.getText().trim().isEmpty())
            return;

        String retour = typeRetour.getText().trim();

        if (retour.isEmpty())
            retour = "void";

        this.ctrl.ajouterMethode(indice);

        int nouvelIndice = this.ctrl.getNbMethodes(indice) - 1;

        this.ctrl.setNomMethode(
            indice, nouvelIndice, nom.getText().trim()
        );

        this.ctrl.setTypeRetourMethode(
            indice, nouvelIndice, retour
        );

        this.ctrl.setVisibiliteMethode(
            indice,
            nouvelIndice,
            (Visibilite) visibilite.getSelectedItem()
        );

        diagramme.actualiserClasse(panel);
    }


    /*================================*/
    /*===== SUPPRIMER UNE METHODE =====*/
    /*================================*/

    private void supprimerMethode()
    {
        PanelDiagramme diagramme = this.trouverDiagramme();

        PanelClasse panel = this.getPanelSelectionne(diagramme);

        if (panel == null)
            return;

        int indice = diagramme.getIndiceClasse(panel);

        if (indice == -1)
            return;

        int nbMethodes = this.ctrl.getNbMethodes(indice);

        if (nbMethodes == 0)
            return;

        String[] methodes = new String[nbMethodes];

        for (int i = 0; i < nbMethodes; i++)
        {
            methodes[i] =
                this.ctrl.getNomMethode(indice, i)
                + " : "
                + this.ctrl.getTypeRetourMethode(indice, i);
        }

        JComboBox<String> liste = new JComboBox<>(methodes);

        int choix = JOptionPane.showConfirmDialog(
            this,
            liste,
            "Supprimer une méthode",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choix != JOptionPane.OK_OPTION)
            return;

        int indiceMethode = liste.getSelectedIndex();

        if (indiceMethode == -1)
            return;

        this.ctrl.supprimerMethode(indice, indiceMethode);

        diagramme.actualiserClasse(panel);
    }


    /*================================*/
    /*===== GESTION DES BOUTONS =======*/
    /*================================*/

    @Override
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == this.btnRenommer)
            this.renommerClasse();

        else if (e.getSource() == this.btnAjouterAttribut)
            this.ajouterAttribut();

        else if (e.getSource() == this.btnSupprimerAttribut)
            this.supprimerAttribut();

        else if (e.getSource() == this.btnAjouterMethode)
            this.ajouterMethode();

        else if (e.getSource() == this.btnSupprimerMethode)
            this.supprimerMethode();
    }
}
