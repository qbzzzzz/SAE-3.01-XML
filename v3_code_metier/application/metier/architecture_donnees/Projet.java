package application.metier.architecture_donnees;

import java.util.ArrayList;
import java.util.Objects;

public class Projet
{
	/*===== ATTRIBUTS =====*/	
	private       String              nom;
	private final ArrayList<Classe>   lstClasse;
	private final ArrayList<Relation> lstRelation;


	/*===== CONSTRUCTEURS =====*/
	public Projet()
	{
		this("Projet");
	}

	public Projet(String nom)
	{
		this.nom         = nom;
		this.lstClasse   = new ArrayList<Classe>();
		this.lstRelation = new ArrayList<Relation>();
	}

	public Projet(String nom, ArrayList<Classe> lstClasse, ArrayList<Relation> lstRelation)
	{
		this(nom);
		this.lstClasse.addAll( lstClasse );
		this.lstRelation.addAll( lstRelation );
	}


	/*===== GETTERS =====*/
	public String              getNom()           { return this.nom;                }
	public int                 getNbClasses()     { return this.lstClasse.size();   }
	public int                 getNbRelations()   { return this.lstRelation.size(); }
	public Classe              getClasse(int i)   { return this.lstClasse.get(i);   }
	public Relation            getRelation(int i) { return this.lstRelation.get(i); }
	public ArrayList<Classe>   getClasses()       { return this.lstClasse;          }
	public ArrayList<Relation> getRelations()     { return this.lstRelation;        }

	public Classe getClasse(String nom)
	{
		for (Classe classe : this.lstClasse)
			if (classe.getNom().equals(nom))
				return classe;
		return null;
	}

	public Relation getRelation(String nom)
	{
		for (Relation relation : this.lstRelation)
			if (Objects.equals(relation.getNom(), nom))
				return relation;
		return null;
	}


	/*===== SETTERS =====*/
	public void setNom(String nom) { this.nom = nom; }


	/*===== AJOUTS =====*/
	public void ajouterClasse(Classe classe)       { this.lstClasse.add( classe );     }
	public void ajouterRelation(Relation relation) { this.lstRelation.add( relation ); }


	/*===== SUPPRESSIONS =====*/
	public void supprimerRelation(Relation relation) { this.lstRelation.remove( relation ); }

	public void supprimerClasse(Classe classe)
	{
		if (this.lstClasse.remove( classe ))
		{
			this.lstRelation.removeIf( r -> r.getClasseDepart()  == classe ||
			                                r.getClasseArrivee() == classe    );

			// Les liens dont elle etait la classe-association n'en ont plus
			for ( Relation relation : this.lstRelation )
				if ( relation.getClasseAssociation() == classe )
					relation.setClasseAssociation( null );
		}
	}


	/*===== A4 : POSITIONNEMENT AUTOMATIQUE =====*/
	// Range les classes sur une grille (environ autant de colonnes que de lignes).
	// La taille d'une classe est estimee a partir de son nombre de lignes de texte.
	public void positionnerAutomatiquement()
	{
		int nbClasses = this.lstClasse.size();
		if ( nbClasses == 0 ) return;

		int nbColonnes = (int) Math.ceil( Math.sqrt(nbClasses) );

		// Largeur d'une case : la classe la plus large + une marge
		int largeurCase = 0;
		for ( Classe classe : this.lstClasse )
			largeurCase = Math.max( largeurCase, Projet.estimerLargeur(classe) );
		largeurCase = largeurCase + 80;

		int y          = 20;
		int hauteurMax = 0;

		for ( int i = 0; i < nbClasses; i++ )
		{
			Classe classe  = this.lstClasse.get(i);
			int    colonne = i % nbColonnes;

			// Nouvelle ligne de la grille
			if ( colonne == 0 && i > 0 )
			{
				y          = y + hauteurMax + 80;
				hauteurMax = 0;
			}

			classe.setPosX( 20 + colonne * largeurCase );
			classe.setPosY( y );

			hauteurMax = Math.max( hauteurMax, Projet.estimerHauteur(classe) );
		}
	}

	// Place les classes qui n'ont pas de position (-1) sous les classes deja placees
	public void placerClassesSansPosition()
	{
		int yBas = 20;

		for ( Classe classe : this.lstClasse )
			if ( classe.getPosX() >= 0 && classe.getPosY() >= 0 )
				yBas = Math.max( yBas, classe.getPosY() + Projet.estimerHauteur(classe) + 60 );

		int x          = 20;
		int hauteurMax = 0;

		for ( Classe classe : this.lstClasse )
		{
			if ( classe.getPosX() < 0 || classe.getPosY() < 0 )
			{
				classe.setPosX( x );
				classe.setPosY( yBas );

				x          = x + Projet.estimerLargeur(classe) + 60;
				hauteurMax = Math.max( hauteurMax, Projet.estimerHauteur(classe) );

				// 4 classes par ligne
				if ( x > 1200 )
				{
					x          = 20;
					yBas       = yBas + hauteurMax + 60;
					hauteurMax = 0;
				}
			}
		}
	}

	// Hauteur approximative d'une classe en pixels
	public static int estimerHauteur(Classe classe)
	{
		int nbLignes = classe.getAttributs().size()     + classe.getConstantesEnum().size() +
		               classe.getMethodes().size()      + classe.getConstructeurs().size();

		return 60 + nbLignes * 16;
	}

	// Largeur approximative d'une classe en pixels (environ 7 pixels par caractere)
	public static int estimerLargeur(Classe classe)
	{
		int nbCar = classe.getNom().length() + 4;

		for ( Attribut attribut : classe.getAttributs() )
			nbCar = Math.max( nbCar, attribut.getNom().length() + attribut.getType().length() + 6 );

		for ( Methode methode : classe.getMethodes() )
			nbCar = Math.max( nbCar, methode.getNom().length() + methode.getParametre().length()
			                         + methode.getTypeRetour().length() + 8 );

		return Math.max( 120, nbCar * 7 + 20 );
	}


	/*===== COPIE =====*/
	public Projet copier()
	{
		ArrayList<Classe>   lstClasseCopie   = new ArrayList<Classe>();
		ArrayList<Relation> lstRelationCopie = new ArrayList<Relation>();

		for ( Classe classe : this.lstClasse )
			lstClasseCopie.add( classe.copier() );

		for ( Relation relation : this.lstRelation )
		{
			int indiceDepart  = this.lstClasse.indexOf( relation.getClasseDepart() );
			int indiceArrivee = this.lstClasse.indexOf( relation.getClasseArrivee() );

			Classe depart  = indiceDepart  == -1 ? null : lstClasseCopie.get(indiceDepart);
			Classe arrivee = indiceArrivee == -1 ? null : lstClasseCopie.get(indiceArrivee);

			Relation copie = relation.copier(depart, arrivee);

			int indiceAssociation = this.lstClasse.indexOf( relation.getClasseAssociation() );
			if ( indiceAssociation != -1 )
				copie.setClasseAssociation( lstClasseCopie.get(indiceAssociation) );

			lstRelationCopie.add( copie );
		}

		return new Projet(this.nom, lstClasseCopie, lstRelationCopie);
	}
}
