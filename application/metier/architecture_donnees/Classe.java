package application.metier.architecture_donnees;

import java.util.ArrayList;

public class Classe
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private String      nom;
	private Visibilite  visibilite;
	private Declaration declaration;

	private boolean estAbstraite;
	private boolean estStatic;
	private boolean estFinal;

	private final ArrayList<Constructeur>  lstConstructeur;
	private final ArrayList<Attribut>      lstAttribut;
	private final ArrayList<Methode>       lstMethode;
	private final ArrayList<ConstanteEnum> lstConstanteEnum;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public Classe()
	{
		this("Classe");
	}

	public Classe(String nom)
	{
		this(nom, Visibilite.PUBLIC, Declaration.CLASS, false, false, false);
	}

	public Classe(String nom, Visibilite visibilite, Declaration declaration,
	              boolean estAbstraite, boolean estStatic, boolean estFinal)
	{
		this.nom          = nom;
		this.visibilite   = visibilite;
		this.declaration  = declaration;

		this.estAbstraite = estAbstraite;
		this.estStatic    = estStatic;
		this.estFinal     = estFinal;

		this.lstConstructeur  = new ArrayList<Constructeur>();
		this.lstAttribut      = new ArrayList<Attribut>();
		this.lstMethode       = new ArrayList<Methode>();
		this.lstConstanteEnum = new ArrayList<ConstanteEnum>();
	}

	public Classe(String nom, Visibilite visibilite, Declaration declaration,
	              boolean estAbstraite, boolean estStatic, boolean estFinal,
	              ArrayList<Constructeur> lstConstructeur, ArrayList<Attribut> lstAttribut,
	              ArrayList<Methode> lstMethode, ArrayList<ConstanteEnum> lstConstanteEnum)
	{
		this(nom, visibilite, declaration, estAbstraite, estStatic, estFinal);
		
		this.lstConstructeur.addAll( lstConstructeur );
		this.lstAttribut.addAll( lstAttribut );
		this.lstMethode.addAll( lstMethode );
		this.lstConstanteEnum.addAll( lstConstanteEnum );
	}


	/*===================*/
	/*===== GETTERS =====*/
	/*===================*/
	public String getNom()              { return this.nom;         }
	public Visibilite getVisibilite()   { return this.visibilite;  }
	public Declaration getDeclaration() { return this.declaration; }

	public boolean estAbstraite() { return this.estAbstraite; }
	public boolean estStatic()    { return this.estStatic;    }
	public boolean estFinal()     { return this.estFinal;     }

	public ArrayList<Constructeur> getConstructeurs()
	{
		return this.lstConstructeur;
	}

	public ArrayList<Attribut> getAttributs()
	{
		return this.lstAttribut;
	}

	public ArrayList<Methode> getMethodes()
	{
		return this.lstMethode;
	}

	public ArrayList<ConstanteEnum> getConstantesEnum()
	{
		return this.lstConstanteEnum;
	}


	/*===================*/
	/*===== SETTERS =====*/
	/*===================*/
	public void setNom(String nom)
	{
		this.nom = nom;

		for (Constructeur constructeur : this.lstConstructeur)
			constructeur.setNom( nom );
	}

	public void setVisibilite(Visibilite visibilite)    { this.visibilite  = visibilite;  }
	public void setDeclaration(Declaration declaration) { this.declaration = declaration; }

	public void setEstAbstraite(boolean estAbstraite) { this.estAbstraite = estAbstraite; }
	public void setEstStatic(boolean estStatic)       { this.estStatic    = estStatic;    }
	public void setEstFinal(boolean estFinal)         { this.estFinal     = estFinal;     }


	/*==================*/
	/*===== AJOUTS =====*/
	/*==================*/
	public void ajouterConstructeur()
	{
		Constructeur constructeur = new Constructeur();
		constructeur.setNom( this.nom );
		this.lstConstructeur.add( constructeur );
	}

	public void ajouterAttribut()      { this.lstAttribut.add( new Attribut() );           }
	public void ajouterMethode()       { this.lstMethode.add( new Methode() );             }
	public void ajouterConstanteEnum() { this.lstConstanteEnum.add( new ConstanteEnum() ); }


	/*========================*/
	/*===== SUPPRESSIONS =====*/
	/*========================*/
	public void supprimerConstructeur(ArrayList<Variable> parametres)
	{
		this.lstConstructeur.removeIf( c -> memesParametres(c.getParametres(), parametres) );
	}

	public void supprimerAttribut(String nom)
	{
		this.lstAttribut.removeIf( a -> a.getNom().equals(nom) );
	}

	public void supprimerMethode(String nom, ArrayList<Variable> parametres)
	{
		this.lstMethode.removeIf( m -> m.getNom().equals(nom) && memesParametres(m.getParametres(), parametres) );
	}

	public void supprimerConstanteEnum(String nom)
	{
		this.lstConstanteEnum.removeIf( c -> c.getNom().equals(nom) );
	}

	/*=================*/
	/*===== COPIE =====*/
	/*=================*/
	public Classe copier()
	{
		Classe copie = new Classe(this.nom);

		copie.setVisibilite( this.visibilite );
		copie.setDeclaration( this.declaration );
		copie.setEstAbstraite( this.estAbstraite );
		copie.setEstStatic( this.estStatic );
		copie.setEstFinal( this.estFinal );

		for ( Attribut attribut : this.lstAttribut )
			copie.lstAttribut.add( attribut.copier() );

		for ( Methode methode : this.lstMethode )
			copie.lstMethode.add( methode.copier() );

		for ( Constructeur constructeur : this.lstConstructeur )
			copie.lstConstructeur.add( constructeur.copier() );

		for ( ConstanteEnum constante : this.lstConstanteEnum )
			copie.lstConstanteEnum.add( constante.copier() );

		return copie;
	}


	/*============================*/
	/*===== METHODES PRIVEES =====*/
	/*============================*/
	private boolean memesParametres(ArrayList<Variable> p1, ArrayList<Variable> p2)
	{
		if (p1.size() != p2.size())
			return false;
		
		for (int i = 0; i < p1.size(); i++)
			if (!p1.get(i).getType().equals(p2.get(i).getType()))
				return false;
		
		return true;
	}
}
