import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Objects;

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


	/*========================*/
	/*===== CONSTRUCTEUR =====*/
	/*========================*/
	public Classe(String nom)
	{
		this(nom, Visibilite.PUBLIC, Declaration.CLASS, false, false, false);
	}

	public Classe(String nom, Visibilite visibilite, Declaration declaration,
		boolean estAbstraite, boolean estStatic, boolean estFinal)
	{
		this.nom         = nom;
		this.visibilite  = visibilite;
		this.declaration = declaration;
		
		this.estAbstraite = estAbstraite;
		this.estStatic    = estStatic;
		this.estFinal     = estFinal;
		
		this.lstConstructeur  = new ArrayList<>();
		this.lstAttribut      = new ArrayList<>();
		this.lstMethode       = new ArrayList<>();
		this.lstConstanteEnum = new ArrayList<>();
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

	public List<Constructeur> getConstructeurs() {
		return Collections.unmodifiableList(this.lstConstructeur);
	}
	public List<Attribut> getAttributs() {
		return Collections.unmodifiableList(this.lstAttribut);
	}
	public List<Methode> getMethodes() {
		return Collections.unmodifiableList(this.lstMethode);
	}
	public List<ConstanteEnum> getConstantesEnum() {
		return Collections.unmodifiableList(this.lstConstanteEnum);
	}


	/*===================*/
	/*===== SETTERS =====*/
	/*===================*/
	public void setNom(String nom)                      { this.nom         = nom;         }
	public void setVisibilite(Visibilite visibilite)    { this.visibilite  = visibilite;  }
	public void setDeclaration(Declaration declaration) { this.declaration = declaration; }

	public void setEstAbstraite(boolean estAbstraite) { this.estAbstraite = estAbstraite; }
	public void setEstStatic(boolean estStatic)       { this.estStatic    = estStatic;    }
	public void setEstFinal(boolean estFinal)         { this.estFinal     = estFinal;     }


	/*==================*/
	/*===== AJOUTS =====*/
	/*==================*/
	public void ajouterConstructeur()  { this.lstConstructeur.add( new Constructeur() );   }
	public void ajouterAttribut()      { this.lstAttribut.add( new Attribut() );           }
	public void ajouterMethode()       { this.lstMethode.add( new Methode() );             }
	public void ajouterConstanteEnum() { this.lstConstanteEnum.add( new ConstanteEnum() ); }


	/*========================*/
	/*===== SUPPRESSIONS =====*/
	/*========================*/
	public void supprimerConstructeur(List<Variable> parametres)
	{
		this.lstConstructeur.removeIf( c -> memesParametres(c.getParametres(), parametres) );
	}

	public void supprimerAttribut(String nom)
	{
		this.lstAttribut.removeIf( a -> a.getNom().equals(nom) );
	}

	public void supprimerMethode(String nom, List<Variable> parametres)
	{
		this.lstMethode.removeIf( m -> m.getNom().equals(nom) && memesParametres(m.getParametres(), parametres) );
	}

	public void supprimerConstanteEnum(String nom)
	{
		this.lstConstanteEnum.removeIf( c -> c.getNom().equals(nom) );
	}


	/*=============================*/
	/*===== METHODES PRIVEES =====*/
	/*=============================*/
	private boolean memesParametres(List<Variable> p1, List<Variable> p2)
	{
		if (p1.size() != p2.size())
			return false;
		
		for (int i = 0; i < p1.size(); i++)
			if (!Objects.equals(p1.get(i).getType(), p2.get(i).getType()))
				return false;
		
		return true;
	}
}
