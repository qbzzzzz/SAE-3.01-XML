
package application.ihm;

import java.awt.Component;
import java.awt.Container;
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


    public PanelPropriete(frameApplication frmAppli, Controleur ctrl)
    {
        this.frmAppli = frmAppli;
        this.ctrl = ctrl;

        this.setLayout(new GridLayout(5, 1, 10, 10));

        this.btnRenommer = new JButton("Renommer la classe");
        this.btnAjouterAttribut = new JButton("Ajouter un attribut");
        this.btnSupprimerAttribut = new JButton("Supprimer un attribut");
        this.btnAjouterMethode = new JButton("Ajouter une méthode");
        this.btnSupprimerMethode = new JButton("Supprimer une méthode");

        Font police = new Font("Arial", Font.BOLD, 16);

        this.btnRenommer.setFont(police);
        this.btnAjouterAttribut.setFont(police);
        this.btnSupprimerAttribut.setFont(police);
        this.btnAjouterMethode.setFont(police);
        this.btnSupprimerMethode.setFont(police);

        this.add(this.btnRenommer);
        this.add(this.btnAjouterAttribut);
        this.add(this.btnSupprimerAttribut);
        this.add(this.btnAjouterMethode);
        this.add(this.btnSupprimerMethode);

        this.btnRenommer.addActionListener(this);
        this.btnAjouterAttribut.addActionListener(this);
        this.btnSupprimerAttribut.addActionListener(this);
        this.btnAjouterMethode.addActionListener(this);
        this.btnSupprimerMethode.addActionListener(this);
    }


    /*================================*/
    /*===== RECUPERER LE DIAGRAMME ====*/
    /*================================*/

    private PanelDiagramme trouverDiagramme(Container conteneur)
    {
        for (Component composant : conteneur.getComponents())
        {
            if (composant instanceof PanelDiagramme)
                return (PanelDiagramme) composant;

            if (composant instanceof Container)
            {
                PanelDiagramme resultat =
                    this.trouverDiagramme((Container) composant);

                if (resultat != null)
                    return resultat;
            }
        }

        return null;
    }


    /*================================*/
    /*===== RENOMMER LA CLASSE ========*/
    /*================================*/

    private void renommerClasse()
    {
        PanelDiagramme diagramme =
            this.trouverDiagramme(this.frmAppli.getContentPane());

        if (diagramme == null || diagramme.getClasseSelectionnee() == null)
        {
            JOptionPane.showMessageDialog(this, "Aucune classe sélectionnée.");
            return;
        }

        PanelClasse panel = diagramme.getClasseSelectionnee();
        int indice = diagramme.getIndiceClasse(panel);

        String nom = JOptionPane.showInputDialog(
            this,
            "Nouveau nom de la classe :",
            panel.getClasse().getNom()
        );

        if (nom != null && !nom.trim().isEmpty())
        {
            this.ctrl.setNomClasse(indice, nom.trim());
            diagramme.actualiserClasse(panel);
        }
    }


    /*================================*/
    /*===== AJOUTER UN ATTRIBUT =======*/
    /*================================*/

    private void ajouterAttribut()
    {
        PanelDiagramme diagramme =
            this.trouverDiagramme(this.frmAppli.getContentPane());

        if (diagramme == null || diagramme.getClasseSelectionnee() == null)
        {
            JOptionPane.showMessageDialog(this, "Aucune classe sélectionnée.");
            return;
        }

        PanelClasse panel = diagramme.getClasseSelectionnee();
        int indice = diagramme.getIndiceClasse(panel);

        JTextField nom = new JTextField();
        JTextField type = new JTextField();

        JComboBox<Visibilite> visibilite =
            new JComboBox<Visibilite>(Visibilite.values());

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

        if (choix == JOptionPane.OK_OPTION)
        {
            if (nom.getText().trim().isEmpty() ||
                type.getText().trim().isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs.");
                return;
            }

            this.ctrl.ajouterAttribut(indice);

            int nouvelIndice = this.ctrl.getNbAttributs(indice) - 1;

            this.ctrl.setNomAttribut(indice, nouvelIndice, nom.getText().trim());
            this.ctrl.setTypeAttribut(indice, nouvelIndice, type.getText().trim());
            this.ctrl.setVisibiliteAttribut(
                indice,
                nouvelIndice,
                (Visibilite) visibilite.getSelectedItem()
            );

            diagramme.actualiserClasse(panel);
        }
    }


    /*================================*/
    /*===== SUPPRIMER UN ATTRIBUT =====*/
    /*================================*/

    private void supprimerAttribut()
    {
        PanelDiagramme diagramme =
            this.trouverDiagramme(this.frmAppli.getContentPane());

        if (diagramme == null || diagramme.getClasseSelectionnee() == null)
        {
            JOptionPane.showMessageDialog(this, "Aucune classe sélectionnée.");
            return;
        }

        PanelClasse panel = diagramme.getClasseSelectionnee();
        int indice = diagramme.getIndiceClasse(panel);

        int nbAttributs = this.ctrl.getNbAttributs(indice);

        if (nbAttributs == 0)
        {
            JOptionPane.showMessageDialog(this, "Cette classe ne possède aucun attribut.");
            return;
        }

        String[] attributs = new String[nbAttributs];

        for (int i = 0; i < nbAttributs; i++)
        {
            attributs[i] = this.ctrl.getNomAttribut(indice, i)
                + " : "
                + this.ctrl.getTypeAttribut(indice, i);
        }

        JComboBox<String> liste = new JComboBox<String>(attributs);

        int choix = JOptionPane.showConfirmDialog(
            this,
            liste,
            "Choisir l'attribut à supprimer",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choix == JOptionPane.OK_OPTION)
        {
            int indiceAttribut = liste.getSelectedIndex();

            this.ctrl.supprimerAttribut(indice, indiceAttribut);

            diagramme.actualiserClasse(panel);
        }
    }


    /*================================*/
    /*===== AJOUTER UNE METHODE =======*/
    /*================================*/

    private void ajouterMethode()
    {
        PanelDiagramme diagramme =
            this.trouverDiagramme(this.frmAppli.getContentPane());

        if (diagramme == null || diagramme.getClasseSelectionnee() == null)
        {
            JOptionPane.showMessageDialog(this, "Aucune classe sélectionnée.");
            return;
        }

        PanelClasse panel = diagramme.getClasseSelectionnee();
        int indice = diagramme.getIndiceClasse(panel);

        JTextField nom = new JTextField();
        JTextField typeRetour = new JTextField();

        JComboBox<Visibilite> visibilite =
            new JComboBox<Visibilite>(Visibilite.values());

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

        if (choix == JOptionPane.OK_OPTION)
        {
            if (nom.getText().trim().isEmpty() ||
                typeRetour.getText().trim().isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs.");
                return;
            }

            this.ctrl.ajouterMethode(indice);

            int nouvelIndice = this.ctrl.getNbMethodes(indice) - 1;

            this.ctrl.setNomMethode(indice, nouvelIndice, nom.getText().trim());
            this.ctrl.setTypeRetourMethode(
                indice,
                nouvelIndice,
                typeRetour.getText().trim()
            );

            this.ctrl.setVisibiliteMethode(
                indice,
                nouvelIndice,
                (Visibilite) visibilite.getSelectedItem()
            );

            diagramme.actualiserClasse(panel);
        }
    }


    /*================================*/
    /*===== SUPPRIMER UNE METHODE =====*/
    /*================================*/

    private void supprimerMethode()
    {
        PanelDiagramme diagramme =
            this.trouverDiagramme(this.frmAppli.getContentPane());

        if (diagramme == null || diagramme.getClasseSelectionnee() == null)
        {
            JOptionPane.showMessageDialog(this, "Aucune classe sélectionnée.");
            return;
        }

        PanelClasse panel = diagramme.getClasseSelectionnee();
        int indice = diagramme.getIndiceClasse(panel);

        int nbMethodes = this.ctrl.getNbMethodes(indice);

        if (nbMethodes == 0)
        {
            JOptionPane.showMessageDialog(this, "Cette classe ne possède aucune méthode.");
            return;
        }

        String[] methodes = new String[nbMethodes];

        for (int i = 0; i < nbMethodes; i++)
        {
            methodes[i] = this.ctrl.getNomMethode(indice, i)
                + " : "
                + this.ctrl.getTypeRetourMethode(indice, i);
        }

        JComboBox<String> liste = new JComboBox<String>(methodes);

        int choix = JOptionPane.showConfirmDialog(
            this,
            liste,
            "Choisir la méthode à supprimer",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choix == JOptionPane.OK_OPTION)
        {
            int indiceMethode = liste.getSelectedIndex();

            this.ctrl.supprimerMethode(indice, indiceMethode);

            diagramme.actualiserClasse(panel);
        }
    }


    /*================================*/
    /*===== GESTION DES BOUTONS =======*/
    /*================================*/

    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == this.btnRenommer)
            this.renommerClasse();

        if (e.getSource() == this.btnAjouterAttribut)
            this.ajouterAttribut();

        if (e.getSource() == this.btnSupprimerAttribut)
            this.supprimerAttribut();

        if (e.getSource() == this.btnAjouterMethode)
            this.ajouterMethode();

        if (e.getSource() == this.btnSupprimerMethode)
            this.supprimerMethode();
    }
}
