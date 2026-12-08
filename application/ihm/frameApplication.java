
package application.ihm;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.util.ArrayList;

import application.Controleur;
import application.metier.Attribut;
import application.metier.Classe;
import application.metier.Methode;
import application.metier.Projet;
import application.metier.Relation;
import application.metier.Variable;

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

        this.add(new PanelArborescence(creerProjetExemple()), BorderLayout.EAST);

        // Affichage en plein écran
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);

        this.setVisible(true);
    }

    private Projet creerProjetExemple()
    {
        Projet projet = new Projet("Exemple");

        Classe personne = new Classe(new ArrayList<>(), new ArrayList<>(), "Personne");
        personne.ajouterAttribut(new Attribut(new Variable("nom", "String"), "private"));
        personne.ajouterMethode(new Methode("getNom", false));

        Classe etudiant = new Classe(new ArrayList<>(), new ArrayList<>(), "Etudiant");
        etudiant.ajouterAttribut(new Attribut(new Variable("numero", "int"), "private"));
        etudiant.ajouterMethode(new Methode("s'inscrire", false));

        projet.ajouterClasse(personne);
        projet.ajouterClasse(etudiant);
        projet.ajouterRelation(new Relation("inscription", "association", "Etudiant", "Cours"));
        return projet;
    }
}
