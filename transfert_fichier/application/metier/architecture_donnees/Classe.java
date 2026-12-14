package application.metier.architecture_donnees;

import application.metier.architecture_donnees.enums.Declaration;
import application.metier.architecture_donnees.enums.Stereotype;
import application.metier.architecture_donnees.enums.Visibilite;

import java.util.ArrayList;

public class Classe
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private String      nom;
	private Visibilite  visibilite;
	private int         posX;
	private int         posY;

	private final ArrayList<String> lstStereotype;

	private boolean estAbstract;
	private boolean estStatic;
	private boolean estFinal;

	private boolean afficherAttributs;               // L3.3 : compartiment des attributs visible
	private boolean afficherMethodes;                // L3.3 : compartiment des methodes visible
	private final ArrayList<String> lstPropriete;    // autres proprietes de la classe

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
	              boolean estAbstract, boolean estStatic, boolean estFinal)
	{
		this.nom          = nom;
		this.visibilite   = visibilite;
		this.posX         = -1;
		this.posY         = -1;

		this.lstStereotype = new ArrayList<String>();

		this.setDeclaration( declaration );
		this.estAbstract  = estAbstract;
		this.estStatic    = estStatic;
		this.estFinal     = estFinal;

		this.afficherAttributs = true;
		this.afficherMethodes  = true;
		this.lstPropriete      = new ArrayList<String>();

		this.lstConstructeur  = new ArrayList<Constructeur>();
		this.lstAttribut      = new ArrayList<Attribut>();
		this.lstMethode       = new ArrayList<Methode>();
		this.lstConstanteEnum = new ArrayList<ConstanteEnum>();
	}

	public Classe(String nom, Visibilite visibilite, Declaration declaration,
	              boolean estAbstract, boolean estStatic, boolean estFinal,
	              ArrayList<Constructeur> lstConstructeur, ArrayList<Attribut> lstAttribut,
	              ArrayList<Methode> lstMethode, ArrayList<ConstanteEnum> lstConstanteEnum)
	{
		this(nom, visibilite, declaration, estAbstract, estStatic, estFinal);
		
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
	public int getPosX()               { return this.posX;       }
	public int getPosY()               { return this.posY;       }

	public ArrayList<String> getStereotypes() { return this.lstStereotype; }
	public int getNbStereotypes()              { return this.lstStereotype.size(); }
	public String getStereotype(int indice)    { return this.lstStereotype.get(indice); }

	public boolean possedeStereotype(String stereotype)     { return this.lstStereotype.contains(stereotype); }
	public boolean possedeStereotype(Stereotype stereotype) { return this.possedeStereotype(stereotype.getValeur()); }


	// Compatibilite avec le controleur et l'IHM existants.
	public Declaration getDeclaration()
	{
		if ( this.lstStereotype.contains(Stereotype.INTERFACE.getValeur()) )
			return Declaration.INTERFACE;
		if ( this.lstStereotype.contains(Stereotype.ENUM.getValeur()) ||
		     this.lstStereotype.contains("enumeration") )
			return Declaration.ENUM;

		return Declaration.CLASS;
	}

	public boolean estAbstract()   { return this.estAbstract; }
	public boolean estAbstraite()  { return this.estAbstract(); }
	public boolean estStatic()     { return this.estStatic; }
	public boolean estFinal()      { return this.estFinal; }

	public boolean getAfficherAttributs() { return this.afficherAttributs; }
	public boolean getAfficherMethodes()  { return this.afficherMethodes;  }

	public ArrayList<String> getProprietes() { return this.lstPropriete; }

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
	public void setPosX(int posX)                      { this.posX = posX; }
	public void setPosY(int posY)                      { this.posY = posY; }

	public void setDeclaration(Declaration declaration)
	{
		this.lstStereotype.removeIf( s -> Stereotype.CLASS.getValeur().equals(s)     ||
		                                 Stereotype.INTERFACE.getValeur().equals(s) ||
		                                 Stereotype.ENUM.getValeur().equals(s)      || "enumeration".equals(s) );

		if ( declaration == Declaration.INTERFACE )
			this.ajouterStereotype( Stereotype.INTERFACE );
		if ( declaration == Declaration.ENUM      )
			this.ajouterStereotype( Stereotype.ENUM      );
	}

	public void setEstAbstract(boolean estAbstract)   { this.estAbstract = estAbstract; }
	public void setEstAbstraite(boolean estAbstraite) { this.setEstAbstract( estAbstraite ); }
	public void setEstStatic(boolean estStatic)       { this.estStatic = estStatic; }
	public void setEstFinal(boolean estFinal)         { this.estFinal = estFinal; }

	public void setAfficherAttributs(boolean afficher) { this.afficherAttributs = afficher; }
	public void setAfficherMethodes(boolean afficher)  { this.afficherMethodes  = afficher; }


	public void setStereotype(int indice, String stereotype) { this.lstStereotype.set( indice, stereotype ); }

	/*==================*/
	/*===== AJOUTS =====*/
	/*==================*/
	public void ajouterStereotype(String stereotype)     { this.lstStereotype.add( stereotype ); }
	public void ajouterStereotype(Stereotype stereotype) { this.ajouterStereotype( stereotype.getValeur() ); }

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
	public void supprimerStereotype(int indice)            { this.lstStereotype.remove( indice ); }
	public void supprimerStereotype(String stereotype)     { this.lstStereotype.remove( stereotype ); }
	public void supprimerStereotype(Stereotype stereotype) { this.supprimerStereotype( stereotype.getValeur() ); }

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
		copie.setPosX( this.posX );
		copie.setPosY( this.posY );

		copie.lstStereotype.addAll( this.lstStereotype );
		copie.setEstAbstract( this.estAbstract );
		copie.setEstStatic( this.estStatic );
		copie.setEstFinal( this.estFinal );
		copie.setAfficherAttributs( this.afficherAttributs );
		copie.setAfficherMethodes( this.afficherMethodes );
		copie.lstPropriete.addAll( this.lstPropriete );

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
