package application.metier.architecture_donnees;

import application.metier.architecture_donnees.enums.Stereotype;
import application.metier.architecture_donnees.enums.Visibilite;

import java.util.ArrayList;

public class Attribut
{
	/*===== ATTRIBUTS =====*/
	private Variable   variable;
	private Visibilite visibilite;

	private String multiplicite;

	private final ArrayList<String> lstStereotype;

	private boolean estStatic;
	private boolean estFinal;

	private boolean estAffiche;                      // L3 : option d'affichage V/F
	private final ArrayList<String> lstPropriete;    // autres proprietes ({ordered}, {read only}, ...)


	/*===== CONSTRUCTEURS =====*/
	public Attribut()
	{
		this(new Variable(), Visibilite.PRIVATE, false, false);
	}

	public Attribut(Variable variable, Visibilite visibilite, boolean estStatic, boolean estFinal)
	{
		this.variable   = variable;
		this.visibilite = visibilite;
		this.multiplicite = "1";

		this.lstStereotype = new ArrayList<String>();

		this.estStatic    = estStatic;
		this.estFinal     = estFinal;

		this.estAffiche   = true;
		this.lstPropriete = new ArrayList<String>();
	}


	/*===== GETTERS =====*/
	public Variable   getVariable()   { return this.variable;           }
	public Visibilite getVisibilite() { return this.visibilite;         }

	public String     getNom()        { return this.variable.getNom();  }
	public String     getType()       { return this.variable.getType(); }

	public String getMultiplicite() { return this.multiplicite; }
	public ArrayList<String> getStereotypes() { return this.lstStereotype; }
	public int getNbStereotypes()              { return this.lstStereotype.size(); }
	public String getStereotype(int indice)    { return this.lstStereotype.get(indice); }

	public boolean possedeStereotype(String stereotype)     { return this.lstStereotype.contains(stereotype); }
	public boolean possedeStereotype(Stereotype stereotype) { return this.possedeStereotype(stereotype.getValeur()); }


	public boolean estStatic()     { return this.estStatic; }
	public boolean estFinal()      { return this.estFinal; }
	public boolean estConstante()     { return this.variable instanceof Constante; }
	public boolean estAffiche()       { return this.estAffiche; }

	public ArrayList<String> getProprietes() { return this.lstPropriete; }


	/*===== SETTERS =====*/
	public void setVariable(Variable variable)       { this.variable   = variable;   }
	public void setVisibilite(Visibilite visibilite) { this.visibilite = visibilite; }

	public void setNom(String nom)                   { this.variable.setNom(nom);    }
	public void setType(String type)                 { this.variable.setType(type);  }

	public void setMultiplicite(String multiplicite) { this.multiplicite = multiplicite; }

	public void setEstStatic(boolean estStatic)       { this.estStatic = estStatic; }
	public void setEstFinal(boolean estFinal)         { this.estFinal = estFinal; }
	public void setEstAffiche(boolean estAffiche)     { this.estAffiche = estAffiche; }


	public void setStereotype(int indice, String stereotype) { this.lstStereotype.set( indice, stereotype ); }

	/*===== AJOUTS =====*/
	public void ajouterStereotype(String stereotype)     { this.lstStereotype.add( stereotype ); }
	public void ajouterStereotype(Stereotype stereotype) { this.ajouterStereotype( stereotype.getValeur() ); }


	/*===== SUPPRESSIONS =====*/
	public void supprimerStereotype(int indice)            { this.lstStereotype.remove( indice ); }
	public void supprimerStereotype(String stereotype)     { this.lstStereotype.remove( stereotype ); }
	public void supprimerStereotype(Stereotype stereotype) { this.supprimerStereotype( stereotype.getValeur() ); }


	/*===== COPIE =====*/
	public Attribut copier()
	{
		Attribut copie = new Attribut();

		copie.setVariable  ( this.getVariable().copier() );
		copie.setVisibilite( this.getVisibilite()        );
		copie.setMultiplicite( this.multiplicite );

		copie.lstStereotype.addAll( this.lstStereotype );
		copie.setEstStatic( this.estStatic );
		copie.setEstFinal( this.estFinal );
		copie.setEstAffiche( this.estAffiche );
		copie.lstPropriete.addAll( this.lstPropriete );

		return copie;
	}
}
