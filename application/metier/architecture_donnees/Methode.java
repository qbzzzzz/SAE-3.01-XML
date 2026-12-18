package application.metier.architecture_donnees;

import application.metier.architecture_donnees.enums.Visibilite;

import java.util.ArrayList;
import java.util.List;

public class Methode extends MembreExecutable
{


	/*===== ATTRIBUTS =====*/
	private String typeRetour;

	private String multiplicite;

	private final ArrayList<String> lstStereotype;

	private boolean estAbstract;
	private boolean estStatic;
	private boolean estFinal;

	private boolean estAffiche;                      // Affichage dans le diagramme
	private final ArrayList<String> lstPropriete;    // Proprietes supplementaires


	/*===== CONSTRUCTEURS =====*/
	public Methode()
	{
		this("methode", Visibilite.PUBLIC, new ArrayList<Variable>(), "void", false, false, false);
	}

	public Methode(String nom, Visibilite visibilite, List<Variable> parametres,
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
	public List<String> getStereotypes() { return this.lstStereotype; }


	public boolean estAbstract()   { return this.estAbstract; }
	public boolean estStatic()     { return this.estStatic; }
	public boolean estFinal()      { return this.estFinal; }

	public boolean estAffiche()    { return this.estAffiche; }

	public List<String> getProprietes() { return this.lstPropriete; }


	/*===== SETTERS =====*/
	public void setTypeRetour(String typeRetour)       { this.typeRetour = typeRetour;     }
	public void setMultiplicite(String multiplicite) { this.multiplicite = multiplicite; }

	public void setEstAbstract(boolean estAbstract)   { this.estAbstract = estAbstract; }
	public void setEstStatic(boolean estStatic)       { this.estStatic = estStatic; }
	public void setEstFinal(boolean estFinal)         { this.estFinal = estFinal; }
	public void setEstAffiche(boolean estAffiche)     { this.estAffiche = estAffiche; }


	/*===== AJOUTS =====*/
	public void ajouterStereotype(String stereotype)     { this.lstStereotype.add( stereotype ); }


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
