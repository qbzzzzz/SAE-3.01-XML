package application.metier.architecture_donnees;

import java.util.ArrayList;

public class Methode extends MembreExecutable
{
	/*===== ATTRIBUTS =====*/
	private String typeRetour;

	private boolean estAbstraite;
	private boolean estStatic;
	private boolean estFinal;


	/*===== CONSTRUCTEURS =====*/
	public Methode()
	{
		this("methode", Visibilite.PUBLIC, new ArrayList<Variable>(), "void", false, false, false);
	}

	public Methode(String nom, Visibilite visibilite, ArrayList<Variable> parametres,
	               String typeRetour, boolean estAbstraite, boolean estStatic, boolean estFinal)
	{
		super(nom, visibilite, parametres);

		this.typeRetour   = typeRetour;
		this.estAbstraite = estAbstraite;
		this.estStatic    = estStatic;
		this.estFinal     = estFinal;
	}


	/*===== GETTERS =====*/
	public String getTypeRetour() { return this.typeRetour;   }
	public boolean estAbstraite() { return this.estAbstraite; }
	public boolean estStatic()    { return this.estStatic;    }
	public boolean estFinal()     { return this.estFinal;     }

	public boolean estPrive()
	{
		return this.getVisibilite() == Visibilite.PRIVATE;
	}


	/*===== SETTERS =====*/
	public void setTypeRetour(String typeRetour)       { this.typeRetour = typeRetour;     }
	public void setEstAbstraite(boolean estAbstraite)  { this.estAbstraite = estAbstraite; }
	public void setEstStatic(boolean estStatic)        { this.estStatic = estStatic;       }
	public void setEstFinal(boolean estFinal)          { this.estFinal = estFinal;         }


	/*===== COPIE =====*/
	public Methode copier()
	{
		Methode copie = new Methode();

		copie.setNom         ( this.getNom()        );
		copie.setVisibilite  ( this.getVisibilite() );
		copie.setTypeRetour  ( this.getTypeRetour() );
		copie.setEstAbstraite( this.estAbstraite()  );
		copie.setEstStatic   ( this.estStatic()     );
		copie.setEstFinal    ( this.estFinal()      );

		this.copierParametres( copie );

		return copie;
	}
}
