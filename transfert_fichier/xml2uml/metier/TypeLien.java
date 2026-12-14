package xml2uml.metier;

/** Les types de relation de la DTD (attribut type_relation).
  * @author Equipe SAE 3.01
  */
public enum TypeLien
{
	ASSOCIATION    ( "association"    ),
	HERITAGE       ( "heritage"       ),
	IMPLEMENTATION ( "implementation" ),
	AGREGATION     ( "agregation"     ),
	COMPOSITION    ( "composition"    ),
	DEPENDANCE     ( "dependance"     );

	private String libelle;

	TypeLien ( String libelle )
	{
		this.libelle = libelle;
	}

	public String getLibelle() { return this.libelle; }

	public String toString()   { return this.libelle; }

	/** Retourne le type qui porte ce libelle, ou null */
	public static TypeLien valueOfLibelle ( String libelle )
	{
		for ( TypeLien type : TypeLien.values() )
			if ( type.libelle.equals ( libelle ) )
				return type;

		return null;
	}
}
