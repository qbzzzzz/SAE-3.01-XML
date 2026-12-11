package application.metier.architecture_donnees;

public class Attribut
{
	/*===== ATTRIBUTS =====*/
	private Variable   variable;
	private Visibilite visibilite;

	private boolean estStatic;
	private boolean estFinal;


	/*===== CONSTRUCTEURS =====*/
	public Attribut()
	{
		this(new Variable(), Visibilite.PRIVATE, false, false);
	}

	public Attribut(Variable variable, Visibilite visibilite, boolean estStatic, boolean estFinal)
	{
		this.variable   = variable;
		this.visibilite = visibilite;
		this.estStatic  = estStatic;
		this.estFinal   = estFinal;
	}


	/*===== GETTERS =====*/
	public Variable   getVariable()   { return this.variable;           }
	public Visibilite getVisibilite() { return this.visibilite;         }

	public String     getNom()        { return this.variable.getNom();  }
	public String     getType()       { return this.variable.getType(); }

	public boolean    estStatic()     { return this.estStatic;          }
	public boolean    estFinal()      { return this.estFinal;           }
	public boolean estConstante()     { return this.variable instanceof Constante; }


	/*===== SETTERS =====*/
	public void setVariable(Variable variable)       { this.variable   = variable;   }
	public void setVisibilite(Visibilite visibilite) { this.visibilite = visibilite; }

	public void setNom(String nom)                   { this.variable.setNom(nom);    }
	public void setType(String type)                 { this.variable.setType(type);  }

	public void setEstStatic(boolean estStatic)      { this.estStatic = estStatic;   }
	public void setEstFinal(boolean estFinal)        { this.estFinal  = estFinal;    }


	/*===== COPIE =====*/
	public Attribut copier()
	{
		Attribut copie = new Attribut();

		copie.setVariable  ( this.getVariable().copier() );
		copie.setVisibilite( this.getVisibilite()        );
		copie.setEstStatic ( this.estStatic()            );
		copie.setEstFinal  ( this.estFinal()             );

		return copie;
	}
}
