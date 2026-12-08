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
		this.nom       = "";
		this.lstString = new ArrayList<>();
	}

	public ConstanteEnum(String nom, ArrayList<String> lstString)
	{
		this.nom       = nom;
		this.lstString = lstString;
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


	/*===== SUPPRESSIONS =====*/
	public void supprimerEnum(int indice) { this.lstString.remove( indice ); }
}
