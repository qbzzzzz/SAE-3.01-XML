
package application.ihm;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;

import application.Controleur;
import application.metier.Attribut;
import application.metier.Classe;
import application.metier.Methode;
import application.metier.Projet;
import application.metier.Relation;
import application.metier.Visibilite;
import application.metier.TypeRelation;

public class frameApplication extends JFrame
{
    public frameApplication(Controleur ctrl)
    {
        this.setTitle("Editeur UML");

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Barre supérieure
        this.add(new panelGestion(this, ctrl), BorderLayout.NORTH);

        // Barre latérale
        this.add(new panelOutils(this, ctrl), BorderLayout.WEST);

        // Zone du diagramme
        PanelDiagramme diagramme = new PanelDiagramme();

        this.add(new JScrollPane(diagramme), BorderLayout.CENTER);

        // Arborescence
        this.add(new PanelArborescence(creerProjetExemple()), BorderLayout.EAST);

        // Affichage en plein écran
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);

        this.setVisible(true);
    }

    private Projet creerProjetExemple()
    {
        Projet projet = new Projet("Exemple");

        // Création de la classe Personne
        Classe personne = new Classe("Personne");

        personne.ajouterAttribut();

        Attribut attribut1 = personne.getAttributs().get(0);
        attribut1.setNom("nom");
        attribut1.setType("String");
        attribut1.setVisibilite(Visibilite.PRIVATE);

        personne.ajouterMethode();

        Methode methode1 = personne.getMethodes().get(0);
        methode1.setNom("getNom");
        methode1.setTypeRetour("String");
        methode1.setVisibilite(Visibilite.PUBLIC);


        // Création de la classe Etudiant
        Classe etudiant = new Classe("Etudiant");

        etudiant.ajouterAttribut();

        Attribut attribut2 = etudiant.getAttributs().get(0);
        attribut2.setNom("numero");
        attribut2.setType("int");
        attribut2.setVisibilite(Visibilite.PRIVATE);

        etudiant.ajouterMethode();

        Methode methode2 = etudiant.getMethodes().get(0);
        methode2.setNom("sinscrire");
        methode2.setTypeRetour("void");
        methode2.setVisibilite(Visibilite.PUBLIC);


        // Ajout des classes au projet
        projet.ajouterClasse(personne);
        projet.ajouterClasse(etudiant);

        // Création d'une relation entre les deux classes
        Relation relation = new Relation(
            "inscription",
            TypeRelation.ASSOCIATION,
            etudiant,
            personne
        );

        projet.ajouterRelation(relation);

        return projet;
    }
}
