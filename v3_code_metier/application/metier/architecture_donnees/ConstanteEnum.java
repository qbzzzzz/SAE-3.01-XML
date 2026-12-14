package application.metier.architecture_donnees;

import java.util.ArrayList;
import java.util.List;

public class ConstanteEnum
{
	/*===== ATTRIBUTS =====*/
	private       String            nom;
	private final ArrayList<String> lstString;


	/*===== CONSTRUCTEURS =====*/
	public ConstanteEnum()
	{
		this("CONSTANTE");
	}

	public ConstanteEnum(String nom)
	{
		this.nom       = nom;
		this.lstString = new ArrayList<String>();
	}

	public ConstanteEnum(String nom, ArrayList<String> lstString)
	{
		this(nom);
		this.lstString.addAll( lstString );
	}


	/*===== GETTERS =====*/
	public String            getNom()       { return this.nom;       }
	public ArrayList<String> getLstString() { return this.lstString; }


	/*===== SETTERS =====*/
	public void setNom(String nom) { this.nom = nom; }


	/*===== AJOUTS =====*/
	public void ajouterString(String valeur)
	{
		if ( valeur == null )
			return;
		this.lstString.add( valeur );
	}


	/*===== COPIE =====*/
	public ConstanteEnum copier()
	{
		ConstanteEnum copie = new ConstanteEnum();

		copie.setNom( this.getNom() );

		for ( String valeur : this.getLstString() )
			copie.ajouterString( valeur );

		return copie;
	}


	/*===== SUPPRESSIONS =====*/
	public void supprimerEnum(int indice) { this.lstString.remove( indice ); }
}
