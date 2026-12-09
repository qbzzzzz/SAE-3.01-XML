package application.ihm;

import application.metier.architecture_donnees.Attribut;
import application.metier.architecture_donnees.Classe;
import application.metier.architecture_donnees.Methode;
import application.metier.architecture_donnees.Projet;
import application.metier.architecture_donnees.Relation;
import java.awt.Dimension;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;

public class PanelArborescence extends JPanel
{
    public PanelArborescence(Projet projet)
    {
        super(new java.awt.BorderLayout());
        this.setPreferredSize(new Dimension(280, 0));
        this.setBorder(BorderFactory.createTitledBorder("Arborescence"));
        this.add(new JScrollPane(creerArborescence(projet)), java.awt.BorderLayout.CENTER);
    }

    private JTree creerArborescence(Projet projet)
    {
        DefaultMutableTreeNode racine = new DefaultMutableTreeNode("Projet");
        ajouterEnfants(racine, projet);
        return new JTree(racine);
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
            return element.toString();
        }
        if (element instanceof Methode)
        {
            Methode methode = (Methode) element;
            String parametres = methode.getParametre();
            String signature = methode.getNom() + "("
                    + (parametres == null ? "" : parametres) + ")";
            return (methode.estPrive() ? "- " : "+ ") + signature;
        }
        if (element instanceof Relation)
        {
            Relation relation = (Relation) element;
            return relation.getNom() + " (" + relation.getType() + ") : "
                    + relation.getClasseDepart().getNom() + " -> " + relation.getClasseArrivee().getNom();
        }
        return String.valueOf(element);
    }
}
