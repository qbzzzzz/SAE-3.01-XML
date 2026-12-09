
package application.ihm;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.*;

import application.Controleur;
import application.metier.*;

public class PanelModifClasses extends JPanel implements ActionListener
{
    private frameApplication frmAppli;
    private Controleur ctrl;

    private JButton btnAjouterClasse;
    private JButton btnRelierClasse;
    private JButton btnSupprimerClasse;

    private CardLayout cartes;

    private JTextField txtNomClasse;

    private JPanel panelListeAttributs;
    private JPanel panelListeMethodes;

    private ArrayList<LigneAttribut> lstLignesAttributs;
    private ArrayList<LigneMethode> lstLignesMethodes;

    // Conservation des classes créées
    private ArrayList<Classe> lstClasses;


    public PanelModifClasses(frameApplication frmAppli, Controleur ctrl)
    {
        this.frmAppli = frmAppli;
        this.ctrl = ctrl;

        this.cartes = new CardLayout();
        this.setLayout(this.cartes);

        this.lstLignesAttributs = new ArrayList<LigneAttribut>();
        this.lstLignesMethodes = new ArrayList<LigneMethode>();
        this.lstClasses = new ArrayList<Classe>();

        this.add(creerMenu(), "MENU");
        this.add(creerFormulaire(), "FORMULAIRE");

        this.cartes.show(this, "MENU");
    }


    /*=====================*/
    /*===== MENU OUTILS ===*/
    /*=====================*/

    private JPanel creerMenu()
    {
        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));

        this.btnAjouterClasse = new JButton("Ajouter une classe");
        this.btnRelierClasse = new JButton("Relier une classe");
        this.btnSupprimerClasse = new JButton("Supprimer une classe");

        Font fontBtn = new Font("Arial", Font.BOLD, 16);

        this.btnAjouterClasse.setFont(fontBtn);
        this.btnRelierClasse.setFont(fontBtn);
        this.btnSupprimerClasse.setFont(fontBtn);

        panel.add(this.btnAjouterClasse);
        panel.add(this.btnRelierClasse);
        panel.add(this.btnSupprimerClasse);

        this.btnAjouterClasse.addActionListener(this);
        this.btnRelierClasse.addActionListener(this);
        this.btnSupprimerClasse.addActionListener(this);

        return panel;
    }


    /*==========================*/
    /*===== FORMULAIRE =========*/
    /*==========================*/

    private JPanel creerFormulaire()
    {
        JPanel formulaire = new JPanel(new BorderLayout(5, 5));

        // Partie supérieure : nom de la classe
        JPanel panelNom = new JPanel(new GridLayout(2, 1, 5, 5));

        JLabel lblNom = new JLabel("Nom de la classe :");

        this.txtNomClasse = new JTextField();

        panelNom.add(lblNom);
        panelNom.add(this.txtNomClasse);

        // Partie centrale : attributs et méthodes
        JPanel contenu = new JPanel();
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));

        // Attributs
        JPanel sectionAttributs = new JPanel();
        sectionAttributs.setLayout(new BoxLayout(sectionAttributs, BoxLayout.Y_AXIS));

        JLabel lblAttributs = new JLabel("ATTRIBUTS");

        JButton btnAjouterAttribut = new JButton("+ Ajouter un attribut");

        this.panelListeAttributs = new JPanel();
        this.panelListeAttributs.setLayout(new BoxLayout(this.panelListeAttributs, BoxLayout.Y_AXIS));

        btnAjouterAttribut.addActionListener(e -> ajouterLigneAttribut());

        sectionAttributs.add(lblAttributs);
        sectionAttributs.add(btnAjouterAttribut);
        sectionAttributs.add(this.panelListeAttributs);

        // Méthodes
        JPanel sectionMethodes = new JPanel();
        sectionMethodes.setLayout(new BoxLayout(sectionMethodes, BoxLayout.Y_AXIS));

        JLabel lblMethodes = new JLabel("METHODES");

        JButton btnAjouterMethode = new JButton("+ Ajouter une méthode");

        this.panelListeMethodes = new JPanel();
        this.panelListeMethodes.setLayout(new BoxLayout(this.panelListeMethodes, BoxLayout.Y_AXIS));

        btnAjouterMethode.addActionListener(e -> ajouterLigneMethode());

        sectionMethodes.add(lblMethodes);
        sectionMethodes.add(btnAjouterMethode);
        sectionMethodes.add(this.panelListeMethodes);

        contenu.add(sectionAttributs);
        contenu.add(new JSeparator());
        contenu.add(sectionMethodes);

        JScrollPane scroll = new JScrollPane(contenu);

        // Partie inférieure : boutons
        JPanel panelBoutons = new JPanel(new GridLayout(1, 2, 5, 5));

        JButton btnCreer = new JButton("Créer");
        JButton btnRetour = new JButton("Retour");

        btnCreer.addActionListener(e -> creerClasse());
        btnRetour.addActionListener(e -> retourMenu());

        panelBoutons.add(btnCreer);
        panelBoutons.add(btnRetour);

        formulaire.add(panelNom, BorderLayout.NORTH);
        formulaire.add(scroll, BorderLayout.CENTER);
        formulaire.add(panelBoutons, BorderLayout.SOUTH);

        return formulaire;
    }


    /*===========================*/
    /*===== LIGNES ATTRIBUTS ====*/
    /*===========================*/

    private void ajouterLigneAttribut()
    {
        LigneAttribut ligne = new LigneAttribut();

        this.lstLignesAttributs.add(ligne);
        this.panelListeAttributs.add(ligne);

        this.panelListeAttributs.revalidate();
        this.panelListeAttributs.repaint();
    }


    /*===========================*/
    /*===== LIGNES METHODES =====*/
    /*===========================*/

    private void ajouterLigneMethode()
    {
        LigneMethode ligne = new LigneMethode();

        this.lstLignesMethodes.add(ligne);
        this.panelListeMethodes.add(ligne);

        this.panelListeMethodes.revalidate();
        this.panelListeMethodes.repaint();
    }


    /*============================*/
    /*===== CREATION CLASSE ======*/
    /*============================*/

    private void creerClasse()
    {
        String nom = this.txtNomClasse.getText().trim();

        if (nom.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "Veuillez saisir un nom.");
            return;
        }

        // Création de l'objet métier Classe
        Classe classe = new Classe(nom);


        // Création des attributs
        for (LigneAttribut ligne : this.lstLignesAttributs)
        {
            String nomAttribut = ligne.getNom();
            String type = ligne.getType();

            if (nomAttribut.isEmpty() && type.isEmpty())
                continue;

            if (nomAttribut.isEmpty() || type.isEmpty())
            {
                JOptionPane.showMessageDialog(
                    this, "Veuillez compléter les attributs."
                );
                return;
            }

            classe.ajouterAttribut();

            Attribut attribut = classe.getAttributs().get(classe.getAttributs().size() - 1);

            attribut.setNom(nomAttribut);
            attribut.setType(type);
            attribut.setVisibilite(ligne.getVisibilite());
        }


        // Création des méthodes
        for (LigneMethode ligne : this.lstLignesMethodes)
        {
            String nomMethode = ligne.getNom();
            String typeRetour = ligne.getTypeRetour();

            if (nomMethode.isEmpty() && typeRetour.isEmpty())
                continue;

            if (nomMethode.isEmpty() || typeRetour.isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Veuillez compléter les méthodes.");
                return;
            }

            classe.ajouterMethode();

            Methode methode = classe.getMethodes().get(classe.getMethodes().size() - 1);

            methode.setNom(nomMethode);
            methode.setTypeRetour(typeRetour);
            methode.setVisibilite(ligne.getVisibilite());
        }


        // Conservation de l'objet métier
        this.lstClasses.add(classe);

        // Création de son affichage graphique
        PanelClasse panelClasse = new PanelClasse(classe.getNom());


        // Affichage des attributs
        for (Attribut attribut : classe.getAttributs())
        {
            String texte = attribut.getVisibilite().getSymbole()
                         + " " + attribut.getNom()
                         + " : " + attribut.getType();

            panelClasse.ajouterAttribut(texte);
        }


        // Affichage des méthodes
        for (Methode methode : classe.getMethodes())
        {
            String texte = methode.getVisibilite().getSymbole()
                         + " " + methode.getNom()
                         + "() : " + methode.getTypeRetour();

            panelClasse.ajouterMethode(texte);
        }


        // Recherche du diagramme
        PanelDiagramme diagramme = trouverDiagramme(this.frmAppli);

        if (diagramme == null)
        {
            JOptionPane.showMessageDialog(this, "Impossible de trouver le diagramme.");
            this.lstClasses.remove(classe);
            return;
        }


        // Positionnement sous les classes déjà présentes
        int y = 20;

        for (Component composant : diagramme.getComponents())
        {
            y = Math.max(y, composant.getY() + composant.getHeight() + 30);
        }

        // Ajout de la classe au diagramme
        diagramme.ajouterClasse(panelClasse, 20, y);

        // Agrandissement de la zone de dessin si nécessaire
        Dimension taille = diagramme.getPreferredSize();

        diagramme.setPreferredSize(new Dimension(Math.max(taille.width, 1200), 
								   Math.max(taille.height, y + panelClasse.getHeight() + 50)));

        diagramme.revalidate();

        // Retour au menu
        retourMenu();
    }


    /*=================================*/
    /*===== RECHERCHE DU DIAGRAMME ====*/
    /*=================================*/

    private PanelDiagramme trouverDiagramme(Container conteneur)
    {
        if (conteneur instanceof PanelDiagramme)
            return (PanelDiagramme) conteneur;

        for (Component composant : conteneur.getComponents())
        {
            if (composant instanceof Container)
            {
                PanelDiagramme resultat = trouverDiagramme(
                    (Container) composant
                );

                if (resultat != null)
                    return resultat;
            }
        }

        return null;
    }


    /*=====================*/
    /*===== RETOUR MENU ===*/
    /*=====================*/

    private void retourMenu()
    {
        this.cartes.show(this, "MENU");
    }


    /*==========================*/
    /*===== ACTIONS BOUTONS ====*/
    /*==========================*/

    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == this.btnAjouterClasse)
        {
            // Réinitialisation du formulaire
            this.txtNomClasse.setText("");

            this.lstLignesAttributs.clear();
            this.lstLignesMethodes.clear();

            this.panelListeAttributs.removeAll();
            this.panelListeMethodes.removeAll();

            this.cartes.show(this, "FORMULAIRE");
        }

        if (e.getSource() == this.btnRelierClasse)
        {
            System.out.println("Relier une classe");
        }

        if (e.getSource() == this.btnSupprimerClasse)
        {
            System.out.println("Supprimer une classe");
        }
    }


    /*=================================*/
    /*===== LIGNE D'UN ATTRIBUT =======*/
    /*=================================*/

    private class LigneAttribut extends JPanel
    {
        private JComboBox<Visibilite> cbVisibilite;
        private JTextField txtNom;
        private JTextField txtType;

        public LigneAttribut()
        {
            this.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 3));

            this.cbVisibilite = creerComboVisibilite();

            this.txtNom = new JTextField(6);
            this.txtType = new JTextField(6);

            JButton btnSupprimer = new JButton("X");

            this.add(this.cbVisibilite);
            this.add(this.txtNom);
            this.add(new JLabel(":"));
            this.add(this.txtType);
            this.add(btnSupprimer);

            btnSupprimer.addActionListener(e ->
            {
                lstLignesAttributs.remove(this);
                panelListeAttributs.remove(this);

                panelListeAttributs.revalidate();
                panelListeAttributs.repaint();
            });
        }

        public String getNom()
        {
            return this.txtNom.getText().trim();
        }

        public String getType()
        {
            return this.txtType.getText().trim();
        }

        public Visibilite getVisibilite()
        {
            return (Visibilite) this.cbVisibilite.getSelectedItem();
        }
    }


    /*=================================*/
    /*===== LIGNE D'UNE METHODE =======*/
    /*=================================*/

    private class LigneMethode extends JPanel
    {
        private JComboBox<Visibilite> cbVisibilite;
        private JTextField txtNom;
        private JTextField txtTypeRetour;

        public LigneMethode()
        {
            this.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 3));

            this.cbVisibilite = creerComboVisibilite();

            this.txtNom = new JTextField(6);
            this.txtTypeRetour = new JTextField(6);

            JButton btnSupprimer = new JButton("X");

            this.add(this.cbVisibilite);
            this.add(this.txtNom);
            this.add(new JLabel("Retour :"));
            this.add(this.txtTypeRetour);
            this.add(btnSupprimer);

            btnSupprimer.addActionListener(e ->
            {
                lstLignesMethodes.remove(this);
                panelListeMethodes.remove(this);

                panelListeMethodes.revalidate();
                panelListeMethodes.repaint();
            });
        }

        public String getNom()
        {
            return this.txtNom.getText().trim();
        }

        public String getTypeRetour()
        {
            return this.txtTypeRetour.getText().trim();
        }

        public Visibilite getVisibilite()
        {
            return (Visibilite) this.cbVisibilite.getSelectedItem();
        }
    }


    /*==================================*/
    /*===== COMBOBOX VISIBILITE ========*/
    /*==================================*/

    private JComboBox<Visibilite> creerComboVisibilite()
    {
        JComboBox<Visibilite> combo = new JComboBox<Visibilite>(
            Visibilite.values()
        );

        combo.setRenderer(new DefaultListCellRenderer()
        {
            public Component getListCellRendererComponent(
                JList<?> liste,
                Object valeur,
                int index,
                boolean selectionne,
                boolean focus)
            {
                super.getListCellRendererComponent(
                    liste, valeur, index, selectionne, focus
                );

                Visibilite visibilite = (Visibilite) valeur;

                if (visibilite != null)
                {
                    String nom = visibilite.getValeur();

                    if (nom.isEmpty())
                        nom = "package";

                    setText(nom);
                }

                return this;
            }
        });

        combo.setSelectedItem(Visibilite.PRIVATE);

        return combo;
    }
}
