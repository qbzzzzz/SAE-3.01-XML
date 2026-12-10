package application.ihm;

import application.metier.architecture_donnees.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

public class PanelArborescence extends JPanel
{
    private Projet projet;
    private JTree  arbre;

    public PanelArborescence(Projet projet)
    {
        super(new BorderLayout());
        this.projet = projet;

        this.setPreferredSize(new Dimension(280, 0));
        this.setBorder(BorderFactory.createTitledBorder("Arborescence"));

        this.arbre = new JTree(construireRacine());
        this.deplierTout();

        this.add(new JScrollPane(this.arbre), BorderLayout.CENTER);
    }


    /*===== MISE A JOUR =====*/

    // A appeler apres chaque modification du projet
    public void rafraichir()
    {
        DefaultTreeModel modele = (DefaultTreeModel) this.arbre.getModel();

        modele.setRoot(construireRacine());
        modele.reload();

        this.deplierTout();
    }

    public void setProjet(Projet projet)
    {
        this.projet = projet;
        this.rafraichir();
    }

    private void deplierTout()
    {
        // Le nombre de lignes grandit a mesure que les noeuds s'ouvrent
        for (int i = 0; i < this.arbre.getRowCount(); i++)
        {
            this.arbre.expandRow(i);
        }
    }


    /*===== CONSTRUCTION DE L'ARBRE =====*/

    private DefaultMutableTreeNode construireRacine()
    {
        DefaultMutableTreeNode racine = new DefaultMutableTreeNode("Projet");
        ajouterEnfants(racine, this.projet);
        return racine;
    }

    private void ajouterEnfants(DefaultMutableTreeNode parent, Object element)
    {
        if (element instanceof Projet)
        {
            Projet projet = (Projet) element;
            ajouterCategorie(parent, "Classes", projet.getClasses());
            ajouterCategorie(parent, "Relations", projet.getRelations());
        }
        else if (element instanceof Classe)
        {
            Classe classe = (Classe) element;
            ajouterCategorie(parent, "Attributs", classe.getAttributs());
            ajouterCategorie(parent, "Méthodes", classe.getMethodes());
        }
        else if (element instanceof List<?>)
        {
            for (Object enfant : (List<?>) element)
            {
                DefaultMutableTreeNode noeud = new DefaultMutableTreeNode(libelle(enfant));
                parent.add(noeud);
                ajouterEnfants(noeud, enfant);
            }
        }
    }

    private void ajouterCategorie(DefaultMutableTreeNode parent, String nom, List<?> elements)
    {
        DefaultMutableTreeNode categorie = new DefaultMutableTreeNode(nom);
        parent.add(categorie);
        ajouterEnfants(categorie, elements);
    }

    private String libelle(Object element)
    {
        if (element instanceof Classe)
        {
            return ((Classe) element).getNom();
        }
        if (element instanceof Attribut)
        {
            Attribut attribut = (Attribut) element;
            return attribut.getVisibilite().getSymbole() + " "
                 + attribut.getNom() + " : " + attribut.getType();
        }
        if (element instanceof Methode)
        {
            Methode methode = (Methode) element;
            String parametres = methode.getParametre();

            String texte = methode.getVisibilite().getSymbole() + " "
                         + methode.getNom() + "(" + (parametres == null ? "" : parametres) + ")";

            if (methode.getTypeRetour() != null && !methode.getTypeRetour().equals("void"))
                texte = texte + " : " + methode.getTypeRetour();

            return texte;
        }
        if (element instanceof Relation)
        {
            Relation relation = (Relation) element;

            String depart  = relation.getClasseDepart()  == null ? "?" : relation.getClasseDepart().getNom();
            String arrivee = relation.getClasseArrivee() == null ? "?" : relation.getClasseArrivee().getNom();

            return relation.getNom() + " (" + relation.getType() + ") : " + depart + " -> " + arrivee;
        }
        return String.valueOf(element);
    }
}
