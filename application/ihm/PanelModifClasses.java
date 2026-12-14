
package application.ihm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

import application.Controleur;
import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;


public class PanelModifClasses extends JPanel implements ActionListener
{
    /*=====================*/
    /*===== ATTRIBUTS =====*/
    /*=====================*/

    private frameApplication frmAppli;
    private Controleur ctrl;

    private CardLayout cardLayout;
    private JPanel panelCartes;

    private JButton btnAjouter;
    private JButton btnSupprimer;
    private JButton btnRelier;

    private JTextField txtNomClasse;

    private JPanel panelListeAttributs;
    private JPanel panelListeMethodes;

    private ArrayList<LigneAttribut> lstAttributs;
    private ArrayList<LigneMethode> lstMethodes;


    /*========================*/
    /*===== CONSTRUCTEUR =====*/
    /*========================*/

    public PanelModifClasses(frameApplication frmAppli, Controleur ctrl)
    {
        this.frmAppli = frmAppli;
        this.ctrl = ctrl;

        this.lstAttributs = new ArrayList<>();
        this.lstMethodes = new ArrayList<>();

        this.setLayout(new BorderLayout());

        this.cardLayout = new CardLayout();
        this.panelCartes = new JPanel(this.cardLayout);

        this.panelCartes.add(this.creerMenu(), "menu");
        this.panelCartes.add(this.creerFormulaire(), "formulaire");

        this.add(this.panelCartes, BorderLayout.CENTER);

        this.cardLayout.show(this.panelCartes, "menu");
    }


    /*==========================*/
    /*===== MENU PRINCIPAL =====*/
    /*==========================*/

    private JPanel creerMenu()
    {
        JPanel panel = new JPanel();

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titre = new JLabel("Modification des classes");

        this.btnAjouter = new JButton("Ajouter une classe");
        this.btnSupprimer = new JButton("Supprimer une classe");
        this.btnRelier = new JButton("Relier des classes");

        this.btnAjouter.addActionListener(this);
        this.btnSupprimer.addActionListener(this);
        this.btnRelier.addActionListener(this);

        titre.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Même hauteur que les boutons de modification des propriétés
        Dimension tailleBouton = new Dimension(200, 48);

        this.configurerBouton(this.btnAjouter, tailleBouton);
        this.configurerBouton(this.btnSupprimer, tailleBouton);
        this.configurerBouton(this.btnRelier, tailleBouton);

        panel.add(titre);
        panel.add(Box.createVerticalStrut(15));

        panel.add(this.btnAjouter);
        panel.add(Box.createVerticalStrut(8));

        panel.add(this.btnSupprimer);
        panel.add(Box.createVerticalStrut(8));

        panel.add(this.btnRelier);

        return panel;
    }


    /*================================*/
    /*===== CONFIGURER UN BOUTON =====*/
    /*================================*/

    private void configurerBouton(JButton bouton, Dimension taille)
    {
        bouton.setAlignmentX(Component.CENTER_ALIGNMENT);

        bouton.setPreferredSize(taille);
        bouton.setMinimumSize(taille);

        // Permet au bouton de prendre toute la largeur disponible
        bouton.setMaximumSize(new Dimension(Integer.MAX_VALUE, taille.height));
    }


    /*===================================*/
    /*===== FORMULAIRE DE CREATION ======*/
    /*===================================*/

    private JPanel creerFormulaire()
    {
        JPanel contenu = new JPanel();

        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titre = new JLabel("Créer une classe");

        this.txtNomClasse = new JTextField(15);

        // Zone des attributs
        JLabel titreAttributs = new JLabel("Attributs");

        this.panelListeAttributs = new JPanel();
        this.panelListeAttributs.setLayout(
            new BoxLayout(this.panelListeAttributs, BoxLayout.Y_AXIS)
        );

        JButton btnAjouterAttribut = new JButton("Ajouter un attribut");
        btnAjouterAttribut.addActionListener(e -> this.ajouterLigneAttribut());

        // Zone des méthodes
        JLabel titreMethodes = new JLabel("Méthodes");

        this.panelListeMethodes = new JPanel();
        this.panelListeMethodes.setLayout(
            new BoxLayout(this.panelListeMethodes, BoxLayout.Y_AXIS)
        );

        JButton btnAjouterMethode = new JButton("Ajouter une méthode");
        btnAjouterMethode.addActionListener(e -> this.ajouterLigneMethode());

        // Boutons du formulaire
        JButton btnCreer = new JButton("Créer la classe");
        JButton btnRetour = new JButton("Retour");

        btnCreer.addActionListener(e -> this.creerClasse());
        btnRetour.addActionListener(e -> this.retourMenu());

        contenu.add(titre);
        contenu.add(Box.createVerticalStrut(10));

        contenu.add(new JLabel("Nom de la classe :"));
        contenu.add(this.txtNomClasse);

        contenu.add(Box.createVerticalStrut(15));

        contenu.add(titreAttributs);
        contenu.add(this.panelListeAttributs);
        contenu.add(btnAjouterAttribut);

        contenu.add(Box.createVerticalStrut(15));

        contenu.add(titreMethodes);
        contenu.add(this.panelListeMethodes);
        contenu.add(btnAjouterMethode);

        contenu.add(Box.createVerticalStrut(15));

        contenu.add(btnCreer);
        contenu.add(btnRetour);

        JScrollPane scroll = new JScrollPane(contenu);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }


    /*=========================================*/
    /*===== AJOUTER UNE LIGNE D'ATTRIBUT ======*/
    /*=========================================*/

    private void ajouterLigneAttribut()
    {
        LigneAttribut ligne = new LigneAttribut();

        this.lstAttributs.add(ligne);
        this.panelListeAttributs.add(ligne.panel);

        this.panelListeAttributs.revalidate();
        this.panelListeAttributs.repaint();
    }


    /*========================================*/
    /*===== AJOUTER UNE LIGNE DE METHODE =====*/
    /*========================================*/

    private void ajouterLigneMethode()
    {
        LigneMethode ligne = new LigneMethode();

        this.lstMethodes.add(ligne);
        this.panelListeMethodes.add(ligne.panel);

        this.panelListeMethodes.revalidate();
        this.panelListeMethodes.repaint();
    }


    /*============================*/
    /*===== CREER UNE CLASSE =====*/
    /*============================*/

    private void creerClasse()
    {
        String nom = this.txtNomClasse.getText().trim();

        if (nom.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "Veuillez saisir un nom de classe.");
            return;
        }

        // Vérifier que le nom n'est pas déjà utilisé
        for (int c = 0; c < this.ctrl.getNbClasses(); c++)
        {
            if (this.ctrl.getNomClasse(c).equals(nom))
            {
                JOptionPane.showMessageDialog(this, "Une classe porte déjà ce nom.");
                return;
            }
        }

        PanelDiagramme diagramme = this.trouverDiagramme();

        if (diagramme == null)
            return;

        // Créer la classe
        this.ctrl.ajouterClasse();

        int i = this.ctrl.getNbClasses() - 1;
        this.ctrl.setNomClasse(i, nom);

        // Ajouter les attributs
        for (LigneAttribut ligne : this.lstAttributs)
        {
            String nomAttribut = ligne.txtNom.getText().trim();
            String typeAttribut = ligne.txtType.getText().trim();

            if (!nomAttribut.isEmpty() && !typeAttribut.isEmpty())
            {
                this.ctrl.ajouterAttribut(i);

                int j = this.ctrl.getNbAttributs(i) - 1;

                this.ctrl.setNomAttribut(i, j, nomAttribut);
                this.ctrl.setTypeAttribut(i, j, typeAttribut);

                this.ctrl.setVisibiliteAttribut(
                    i,
                    j,
                    (Visibilite) ligne.comboVisibilite.getSelectedItem()
                );
            }
        }

        // Ajouter les méthodes
        for (LigneMethode ligne : this.lstMethodes)
        {
            String nomMethode = ligne.txtNom.getText().trim();
            String typeRetour = ligne.txtType.getText().trim();

            if (!nomMethode.isEmpty())
            {
                if (typeRetour.isEmpty())
                    typeRetour = "void";

                this.ctrl.ajouterMethode(i);

                int j = this.ctrl.getNbMethodes(i) - 1;

                this.ctrl.setNomMethode(i, j, nomMethode);
                this.ctrl.setTypeRetourMethode(i, j, typeRetour);

                this.ctrl.setVisibiliteMethode(
                    i,
                    j,
                    (Visibilite) ligne.comboVisibilite.getSelectedItem()
                );
            }
        }

        // Afficher la classe dans le diagramme
        Classe classe = this.ctrl.getProjet().getClasse(i);

        int x = 50 + (i % 3) * 250;
        int y = 50 + (i / 3) * 250;

        PanelClasse panelClasse = diagramme.ajouterClasseDuProjet(classe, x, y);

        // Sélectionner automatiquement la nouvelle classe
        diagramme.selectionnerClasse(panelClasse);

        this.reinitialiserFormulaire();
        this.retourMenu();
    }


    /*=======================================*/
    /*===== REINITIALISER LE FORMULAIRE =====*/
    /*=======================================*/

    private void reinitialiserFormulaire()
    {
        this.txtNomClasse.setText("");

        this.lstAttributs.clear();
        this.lstMethodes.clear();

        this.panelListeAttributs.removeAll();
        this.panelListeMethodes.removeAll();

        this.panelListeAttributs.revalidate();
        this.panelListeMethodes.revalidate();

        this.panelListeAttributs.repaint();
        this.panelListeMethodes.repaint();
    }


    /*============================================*/
    /*===== SUPPRIMER LA CLASSE SELECTIONNEE =====*/
    /*============================================*/

    private void supprimerClasseSelectionnee()
    {
        PanelDiagramme diagramme = this.trouverDiagramme();

        if (diagramme == null)
            return;

        PanelClasse panel = diagramme.getClasseSelectionnee();

        // Rien ne se passe si aucune classe n'est sélectionnée
        if (panel == null)
            return;

        int indice = diagramme.getIndiceClasse(panel);

        if (indice == -1)
            return;

        // Supprimer l'affichage
        diagramme.supprimerClasse(panel);

        // Supprimer la classe du modèle
        this.ctrl.supprimerClasse(indice);
    }


    /*============================================*/
    /*===== RELIER DES CLASSES ===================*/
    /*============================================*/

    private void relierClasses()
    {
        TypeRelation[] types = this.ctrl.getTypesRelations();

        JTextField txtNomRelation = new JTextField();
        JComboBox<TypeRelation> cbTypes = new JComboBox<>(types);

        cbTypes.setSelectedItem(TypeRelation.ASSOCIATION);

        Object[] message = {
            "Nom de la relation :", txtNomRelation,
            "Type de relation :", cbTypes
        };

        int option = JOptionPane.showConfirmDialog(
            this,
            message,
            "Relier des classes",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (option != JOptionPane.OK_OPTION)
            return;

        String nomRelation = txtNomRelation.getText().trim();
        TypeRelation type = (TypeRelation) cbTypes.getSelectedItem();

        if (type == null)
            return;

        PanelDiagramme diagramme = this.trouverDiagramme();

        if (diagramme == null)
            return;

        diagramme.activerModeRelier(nomRelation, type, this.ctrl);
    }


    /*==========================*/
    /*===== RETOUR AU MENU =====*/
    /*==========================*/

    private void retourMenu()
    {
        this.cardLayout.show(this.panelCartes, "menu");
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


    /*===============================*/
    /*===== GESTION DES BOUTONS =====*/
    /*===============================*/

    @Override
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == this.btnAjouter)
        {
            this.cardLayout.show(this.panelCartes, "formulaire");
        }
        else if (e.getSource() == this.btnSupprimer)
        {
            this.supprimerClasseSelectionnee();
        }
        else if (e.getSource() == this.btnRelier)
        {
            this.relierClasses();
        }
    }


    /*============================================*/
    /*===== CLASSE INTERNE : LIGNE ATTRIBUT =====*/
    /*============================================*/

    private class LigneAttribut
    {
        JPanel panel;

        JTextField txtNom;
        JTextField txtType;

        JComboBox<Visibilite> comboVisibilite;

        LigneAttribut()
        {
            this.panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

            this.txtNom = new JTextField(6);
            this.txtType = new JTextField(6);

            this.comboVisibilite = new JComboBox<>(Visibilite.values());

            JButton btnSupprimer = new JButton("X");

            this.panel.add(this.txtNom);
            this.panel.add(this.txtType);
            this.panel.add(this.comboVisibilite);
            this.panel.add(btnSupprimer);

            btnSupprimer.addActionListener(e ->
            {
                PanelModifClasses.this.lstAttributs.remove(this);
                PanelModifClasses.this.panelListeAttributs.remove(this.panel);

                PanelModifClasses.this.panelListeAttributs.revalidate();
                PanelModifClasses.this.panelListeAttributs.repaint();
            });
        }
    }


    /*===========================================*/
    /*===== CLASSE INTERNE : LIGNE METHODE ======*/
    /*===========================================*/

    private class LigneMethode
    {
        JPanel panel;

        JTextField txtNom;
        JTextField txtType;

        JComboBox<Visibilite> comboVisibilite;

        LigneMethode()
        {
            this.panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

            this.txtNom = new JTextField(6);
            this.txtType = new JTextField(6);

            this.comboVisibilite = new JComboBox<>(Visibilite.values());

            JButton btnSupprimer = new JButton("X");

            this.panel.add(this.txtNom);
            this.panel.add(this.txtType);
            this.panel.add(this.comboVisibilite);
            this.panel.add(btnSupprimer);

            btnSupprimer.addActionListener(e ->
            {
                PanelModifClasses.this.lstMethodes.remove(this);
                PanelModifClasses.this.panelListeMethodes.remove(this.panel);

                PanelModifClasses.this.panelListeMethodes.revalidate();
                PanelModifClasses.this.panelListeMethodes.repaint();
            });
        }
    }
}
