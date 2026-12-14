package xml2uml.metier;

/** Les quatre visibilites UML.
  * Dans le fichier XML on peut ecrire le symbole (+ - # ~) ou le mot (public, private, protected, package).
  * @author Equipe SAE 3.01
  */
public enum Visibilite
{
	PUBLIC    ( "+", "public"    ),
	PRIVE     ( "-", "private"   ),
	PROTEGE   ( "#", "protected" ),
	PAQUETAGE ( "~", "package"   );

	private String symbole;
	private String libelle;

	Visibilite ( String symbole, String libelle )
	{
		this.symbole = symbole;
		this.libelle = libelle;
	}

	public String getSymbole() { return this.symbole; }
	public String getLibelle() { return this.libelle; }

	public String toString()   { return this.libelle; }

	/** Retourne la visibilite ecrite avec son symbole ou son mot, ou null */
	public static Visibilite lire ( String texte )
	{
		for ( Visibilite vis : Visibilite.values() )
			if ( vis.symbole.equals ( texte ) || vis.libelle.equals ( texte ) )
				return vis;

		return null;
	}
}
