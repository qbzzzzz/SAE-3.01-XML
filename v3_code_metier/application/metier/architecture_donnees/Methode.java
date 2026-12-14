package application.metier.architecture_donnees;

import application.metier.architecture_donnees.enums.Stereotype;
import application.metier.architecture_donnees.enums.Visibilite;

import java.util.ArrayList;

public class Methode extends MembreExecutable
{
	/*===== ATTRIBUTS =====*/
	private String typeRetour;

	private String multiplicite;

	private final ArrayList<String> lstStereotype;

	private boolean estAbstract;
	private boolean estStatic;
	private boolean estFinal;

	private boolean estAffiche;                      // L3 : option d'affichage V/F
	private final ArrayList<String> lstPropriete;    // autres proprietes


	/*===== CONSTRUCTEURS =====*/
	public Methode()
	{
		this("methode", Visibilite.PUBLIC, new ArrayList<Variable>(), "void", false, false, false);
	}

	public Methode(String nom, Visibilite visibilite, ArrayList<Variable> parametres,
	               String typeRetour, boolean estAbstract, boolean estStatic, boolean estFinal)
	{
		super(nom, visibilite, parametres);

		this.typeRetour   = typeRetour;
		this.multiplicite = "1";

		this.lstStereotype = new ArrayList<String>();

		this.estAbstract  = estAbstract;
		this.estStatic    = estStatic;
		this.estFinal     = estFinal;

		this.estAffiche   = true;
		this.lstPropriete = new ArrayList<String>();
	}


	/*===== GETTERS =====*/
	public String getTypeRetour() { return this.typeRetour;   }
	public String getMultiplicite() { return this.multiplicite; }
	public ArrayList<String> getStereotypes() { return this.lstStereotype; }
	public int getNbStereotypes()              { return this.lstStereotype.size(); }
	public String getStereotype(int indice)    { return this.lstStereotype.get(indice); }

	public boolean possedeStereotype(String stereotype)     { return this.lstStereotype.contains(stereotype); }
	public boolean possedeStereotype(Stereotype stereotype) { return this.possedeStereotype(stereotype.getValeur()); }


	public boolean estAbstract()   { return this.estAbstract; }
	public boolean estAbstraite()  { return this.estAbstract(); }
	public boolean estStatic()     { return this.estStatic; }
	public boolean estFinal()      { return this.estFinal; }

	public boolean estAffiche()    { return this.estAffiche; }

	public ArrayList<String> getProprietes() { return this.lstPropriete; }

	public boolean estPrive()
	{
		return this.getVisibilite() == Visibilite.PRIVATE;
	}


	/*===== SETTERS =====*/
	public void setTypeRetour(String typeRetour)       { this.typeRetour = typeRetour;     }
	public void setMultiplicite(String multiplicite) { this.multiplicite = multiplicite; }

	public void setEstAbstract(boolean estAbstract)   { this.estAbstract = estAbstract; }
	public void setEstAbstraite(boolean estAbstraite) { this.setEstAbstract( estAbstraite ); }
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
	public Methode copier()
	{
		Methode copie = new Methode();

		copie.setNom         ( this.getNom()        );
		copie.setVisibilite  ( this.getVisibilite() );
		copie.setTypeRetour  ( this.getTypeRetour() );
		copie.setMultiplicite( this.multiplicite );

		copie.lstStereotype.addAll( this.lstStereotype );
		copie.setEstAbstract( this.estAbstract );
		copie.setEstStatic( this.estStatic );
		copie.setEstFinal( this.estFinal );
		copie.setEstAffiche( this.estAffiche );
		copie.lstPropriete.addAll( this.lstPropriete );

		this.copierParametres( copie );

		return copie;
	}
}
