package xml2uml.metier;

import java.util.ArrayList;
import java.util.List;

/** Classe mere des attributs et des methodes.
  * Un membre a une visibilite, un nom, un type, une multiplicite,
  * des stereotypes et des proprietes (static, frozen, abstract...).
  *
  * Deux proprietes sont gerees a part :
  *  - static : membre statique (souligne dans le diagramme)
  *  - cache  : membre masque (L3), il n'apparait pas dans le diagramme
  *
  * Les modificateurs sont en visibilite paquetage : l'IHM doit passer par le Controleur.
  * @author Equipe SAE 3.01
  */
public abstract class Membre
{
	protected Visibilite   visibilite;
	protected String       nom;
	protected String       type;
	protected String       multiplicite;
	protected List<String> lstStereotypes;
	protected List<String> lstProprietes;   // les autres proprietes (frozen, abstract, ordered...)
	protected boolean      statique;
	protected boolean      visible;

	public Membre ( Visibilite visibilite, String nom, String type, String multiplicite )
	{
		this.visibilite     = visibilite;
		this.nom            = nom;
		this.type           = type;
		this.multiplicite   = multiplicite;
		this.lstStereotypes = new ArrayList<String>();
		this.lstProprietes  = new ArrayList<String>();
		this.statique       = false;
		this.visible        = true;
	}

	/*-------------------------------*/
	/* Accesseurs                    */
	/*-------------------------------*/
	public Visibilite   getVisibilite  () { return this.visibilite;     }
	public String       getNom         () { return this.nom;            }
	public String       getType        () { return this.type;           }
	public String       getMultiplicite() { return this.multiplicite;   }
	public List<String> getStereotypes () { return this.lstStereotypes; }
	public List<String> getProprietes  () { return this.lstProprietes;  }
	public boolean      estStatique    () { return this.statique;       }
	public boolean      estVisible     () { return this.visible;        }

	/*-------------------------------*/
	/* Modificateurs (paquetage)     */
	/*-------------------------------*/
	void setVisibilite   ( Visibilite visibilite     ) { this.visibilite     = visibilite;    }
	void setNom          ( String nom                ) { this.nom            = nom;           }
	void setType         ( String type               ) { this.type           = type;          }
	void setMultiplicite ( String multiplicite       ) { this.multiplicite   = multiplicite;  }
	void setStereotypes  ( List<String> lstStereo    ) { this.lstStereotypes = lstStereo;     }
	void setProprietes   ( List<String> lstProp      ) { this.lstProprietes  = lstProp;       }
	void setStatique     ( boolean statique          ) { this.statique       = statique;      }
	void setVisible      ( boolean visible           ) { this.visible        = visible;       }

	/** Ajoute une propriete lue dans le fichier XML */
	void ajouterPropriete ( String propriete )
	{
		if      ( propriete.equals ( "static" ) ) this.statique = true;
		else if ( propriete.equals ( "cache"  ) ) this.visible  = false;
		else                                      this.lstProprietes.add ( propriete );
	}

	void ajouterStereotype ( String stereotype )
	{
		this.lstStereotypes.add ( stereotype );
	}

	/*-------------------------------*/
	/* Texte affiche                 */
	/*-------------------------------*/

	/** Les stereotypes ecrits devant le membre : "«id» " */
	protected String getTexteStereotypes()
	{
		String sRet = "";

		for ( String stereo : this.lstStereotypes )
			sRet += "«" + stereo + "» ";

		return sRet;
	}

	/** Ce qui est ecrit apres le type : la multiplicite (sauf 1) et les proprietes : " [0..*] {ordered}" */
	protected String getTexteFin()
	{
		String sRet = "";

		if ( ! this.multiplicite.equals ( "" ) && ! this.multiplicite.equals ( "1" ) )
			sRet += " [" + this.multiplicite + "]";

		if ( this.lstProprietes.size() > 0 )
			sRet += " {" + Verif.ecrireListe ( this.lstProprietes ) + "}";

		return sRet;
	}

	public abstract String getTexteUml();

	public String toString()
	{
		return this.getTexteUml();
	}
}
