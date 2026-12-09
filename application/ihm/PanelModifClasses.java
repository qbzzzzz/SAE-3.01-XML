
package application.ihm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

import application.Controleur;
import application.metier.architecture_donnees.*;


public class PanelModifClasses extends JPanel implements ActionListener
{
    /*===== ATTRIBUTS =====*/

    private frameApplication frmAppli;
    private Controleur ctrl;

    private CardLayout cardLayout;
    private JPanel panelCartes;

    // Boutons du menu
    private JButton btnAjouter;
    private JButton btnSupprimer;
    private JButton btnRelier;

    // Formulaire
    private JTextField txtNomClasse;

    private JPanel panelListeAttributs;
    private JPanel panelListeMethodes;

    private ArrayList<LigneAttribut> lstAttributs;
    private ArrayList<LigneMethode> lstMethodes;

    // Classes créées
    private ArrayList<Classe> lstClasses;
    private ArrayList<PanelClasse> lstPanelsClasses;


    /*===== CONSTRUCTEUR =====*/

    public PanelModifClasses(frameApplication frmAppli, Controleur ctrl)
    {
        this.frmAppli = frmAppli;
        this.ctrl = ctrl;

        this.lstAttributs = new ArrayList<>();
        this.lstMethodes = new ArrayList<>();

        this.lstClasses = new ArrayList<>();
        this.lstPanelsClasses = new ArrayList<>();

        this.setLayout(new BorderLayout());

        this.cardLayout = new CardLayout();
        this.panelCartes = new JPanel(this.cardLayout);

        this.panelCartes.add(creerMenu(), "menu");
        this.panelCartes.add(creerFormulaire(), "formulaire");

        this.add(this.panelCartes, BorderLayout.CENTER);

        this.cardLayout.show(this.panelCartes, "menu");
    }


    /*===== MENU PRINCIPAL =====*/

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
        this.btnAjouter.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.btnSupprimer.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.btnRelier.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(titre);
        panel.add(Box.createVerticalStrut(15));

        panel.add(this.btnAjouter);
        panel.add(Box.createVerticalStrut(10));

        panel.add(this.btnSupprimer);
        panel.add(Box.createVerticalStrut(10));

        panel.add(this.btnRelier);

        return panel;
    }


    /*===== FORMULAIRE DE CREATION =====*/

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

        btnAjouterAttribut.addActionListener(e -> ajouterLigneAttribut());

        // Zone des méthodes
        JLabel titreMethodes = new JLabel("Méthodes");

        this.panelListeMethodes = new JPanel();
        this.panelListeMethodes.setLayout(
            new BoxLayout(this.panelListeMethodes, BoxLayout.Y_AXIS)
        );

        JButton btnAjouterMethode = new JButton("Ajouter une méthode");

        btnAjouterMethode.addActionListener(e -> ajouterLigneMethode());

        // Boutons du formulaire
        JButton btnCreer = new JButton("Créer la classe");
        JButton btnRetour = new JButton("Retour");

        btnCreer.addActionListener(e -> creerClasse());
        btnRetour.addActionListener(e -> retourMenu());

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


    /*===== AJOUTER UNE LIGNE D'ATTRIBUT =====*/

    private void ajouterLigneAttribut()
    {
        LigneAttribut ligne = new LigneAttribut();

        this.lstAttributs.add(ligne);
        this.panelListeAttributs.add(ligne.panel);

        this.panelListeAttributs.revalidate();
        this.panelListeAttributs.repaint();
    }


    /*===== AJOUTER UNE LIGNE DE METHODE =====*/

    private void ajouterLigneMethode()
    {
        LigneMethode ligne = new LigneMethode();

        this.lstMethodes.add(ligne);
        this.panelListeMethodes.add(ligne.panel);

        this.panelListeMethodes.revalidate();
        this.panelListeMethodes.repaint();
    }


    /*===== CREER UNE CLASSE =====*/

    private void creerClasse()
    {
        String nom = this.txtNomClasse.getText().trim();

        if (nom.isEmpty())
        {
            JOptionPane.showMessageDialog(this,
                "Veuillez saisir un nom de classe.");

            return;
        }

        // Vérifier que le nom n'est pas déjà utilisé
        for (Classe c : this.lstClasses)
        {
            if (c.getNom().equals(nom))
            {
                JOptionPane.showMessageDialog(this,
                    "Une classe porte déjà ce nom.");

                return;
            }
        }

        // Créer l'objet Classe
        Classe classe = new Classe(nom);

        // Ajouter les attributs
        for (LigneAttribut ligne : this.lstAttributs)
        {
            String nomAttribut = ligne.txtNom.getText().trim();
            String typeAttribut = ligne.txtType.getText().trim();

            if (!nomAttribut.isEmpty() && !typeAttribut.isEmpty())
            {
                classe.ajouterAttribut();

                Attribut attribut = classe.getAttributs().get(
                    classe.getAttributs().size() - 1
                );

                attribut.setNom(nomAttribut);
                attribut.setType(typeAttribut);

                attribut.setVisibilite(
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
                classe.ajouterMethode();

                Methode methode = classe.getMethodes().get(
                    classe.getMethodes().size() - 1
                );

                methode.setNom(nomMethode);

                if (typeRetour.isEmpty())
                {
                    typeRetour = "void";
                }

                methode.setTypeRetour(typeRetour);

                methode.setVisibilite(
                    (Visibilite) ligne.comboVisibilite.getSelectedItem()
                );
            }
        }

        // Créer l'affichage graphique de la classe
        PanelClasse panelClasse = new PanelClasse(classe.getNom());

        // Afficher les attributs
        for (Attribut attribut : classe.getAttributs())
        {
            String texte = attribut.getVisibilite().getSymbole()
                + " " + attribut.getNom()
                + " : " + attribut.getType();

            panelClasse.ajouterAttribut(texte);
        }

        // Afficher les méthodes
        for (Methode methode : classe.getMethodes())
        {
            String texte = methode.getVisibilite().getSymbole()
                + " " + methode.getNom()
                + "(" + methode.getParametre() + ")"
                + " : " + methode.getTypeRetour();

            panelClasse.ajouterMethode(texte);
        }

        // Enregistrer la classe
        this.lstClasses.add(classe);
        this.lstPanelsClasses.add(panelClasse);

        // Ajouter la classe au diagramme
        PanelDiagramme diagramme = trouverDiagramme();

        if (diagramme == null)
        {
            JOptionPane.showMessageDialog(this,
                "Impossible de trouver le diagramme.");

            this.lstClasses.remove(classe);
            this.lstPanelsClasses.remove(panelClasse);

            return;
        }

        int numero = this.lstClasses.size() - 1;

        int x = 50 + (numero % 3) * 250;
        int y = 50 + (numero / 3) * 250;

        diagramme.ajouterClasse(panelClasse, x, y);

        // Sélectionner automatiquement la nouvelle classe
        diagramme.selectionnerClasse(panelClasse);

        JOptionPane.showMessageDialog(this,
            "Classe créée avec succès !");

        reinitialiserFormulaire();
        retourMenu();
    }


    /*===== REINITIALISER LE FORMULAIRE =====*/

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


    /*===== SUPPRIMER LA CLASSE SELECTIONNEE =====*/

    private void supprimerClasseSelectionnee()
    {
        PanelDiagramme diagramme = trouverDiagramme();

        if (diagramme == null)
        {
            JOptionPane.showMessageDialog(this,
                "Impossible de trouver le diagramme.");

            return;
        }

        PanelClasse panel = diagramme.getClasseSelectionnee();

        if (panel == null)
        {
            JOptionPane.showMessageDialog(this,
                "Veuillez d'abord cliquer sur une classe.");

            return;
        }

        int reponse = JOptionPane.showConfirmDialog(
            this,
            "Voulez-vous vraiment supprimer cette classe ?",
            "Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (reponse != JOptionPane.YES_OPTION)
        {
            return;
        }

        // Retrouver la classe dans les listes
        int indice = this.lstPanelsClasses.indexOf(panel);

        // Supprimer l'affichage dans le diagramme
        diagramme.supprimerClasse(panel);

        // Supprimer également l'objet métier s'il est dans nos listes
        if (indice != -1)
        {
            this.lstPanelsClasses.remove(indice);
            this.lstClasses.remove(indice);
        }

        JOptionPane.showMessageDialog(this,
            "Classe supprimée !");
    }


    /*===== RETOUR AU MENU =====*/

    private void retourMenu()
    {
        this.cardLayout.show(this.panelCartes, "menu");
    }


    /*===== TROUVER LE DIAGRAMME =====*/

    private PanelDiagramme trouverDiagramme()
    {
        if (this.frmAppli == null)
        {
            return null;
        }

        return chercherDiagramme(this.frmAppli.getContentPane());
    }


    private PanelDiagramme chercherDiagramme(Container conteneur)
    {
        for (Component composant : conteneur.getComponents())
        {
            if (composant instanceof PanelDiagramme)
            {
                return (PanelDiagramme) composant;
            }

            if (composant instanceof Container)
            {
                PanelDiagramme resultat = chercherDiagramme(
                    (Container) composant
                );

                if (resultat != null)
                {
                    return resultat;
                }
            }
        }

        return null;
    }


    /*===== GESTION DES BOUTONS =====*/

    @Override
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == this.btnAjouter)
        {
            this.cardLayout.show(this.panelCartes, "formulaire");
        }

        else if (e.getSource() == this.btnSupprimer)
        {
            supprimerClasseSelectionnee();
        }

        else if (e.getSource() == this.btnRelier)
        {
            JOptionPane.showMessageDialog(this,
                "La fonctionnalité de liaison sera ajoutée prochainement.");
        }
    }


    /*===== CLASSE INTERNE : LIGNE ATTRIBUT =====*/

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

            this.comboVisibilite = new JComboBox<>(
                Visibilite.values()
            );

            JButton btnSupprimer = new JButton("X");

            this.panel.add(this.txtNom);
            this.panel.add(this.txtType);
            this.panel.add(this.comboVisibilite);
            this.panel.add(btnSupprimer);

            btnSupprimer.addActionListener(e ->
            {
                lstAttributs.remove(this);
                panelListeAttributs.remove(this.panel);

                panelListeAttributs.revalidate();
                panelListeAttributs.repaint();
            });
        }
    }


    /*===== CLASSE INTERNE : LIGNE METHODE =====*/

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

            this.comboVisibilite = new JComboBox<>(
                Visibilite.values()
            );

            JButton btnSupprimer = new JButton("X");

            this.panel.add(this.txtNom);
            this.panel.add(this.txtType);
            this.panel.add(this.comboVisibilite);
            this.panel.add(btnSupprimer);

            btnSupprimer.addActionListener(e ->
            {
                lstMethodes.remove(this);
                panelListeMethodes.remove(this.panel);

                panelListeMethodes.revalidate();
                panelListeMethodes.repaint();
            });
        }
    }
}
