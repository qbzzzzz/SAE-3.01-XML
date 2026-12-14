package application;

import application.metier.architecture_donnees.enums.*;
import application.metier.architecture_donnees.*;
import application.metier.actions_realisees.*;
import application.metier.xml.*;

import application.ihm.frameApplication;

import application.metier.Verification;
import application.metier.pdf.EcriturePDF;

import java.util.ArrayList;


public class Controleur
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/

	private Projet           projet;
	private frameApplication ihm;
	private final Actions    actions;

	private String           fichier;      // fichier XML ouvert (null si nouveau diagramme)
	private boolean          estModifie;   // vrai s'il y a des modifications non enregistrees


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/

	public Controleur()
	{
		this.projet     = new Projet("Nouveau diagramme");
		this.actions    = new Actions();
		this.fichier    = null;
		this.estModifie = false;

		this.enregistrerAction();

		this.ihm     = new frameApplication(this);
	}


	/*==================*/
	/*===== PROJET =====*/
	/*==================*/

	/*===== GETTERS =====*/
	public boolean estProjetCharge() { return this.projet != null;  }
	public String  getNomProjet()    { return this.projet.getNom(); }

	public int     getNbClasses()   { return this.projet == null ? 0 : this.projet.getClasses().size();   }
	public int     getNbRelations() { return this.projet == null ? 0 : this.projet.getRelations().size(); }


	/*===== SETTERS =====*/
	public void setProjet(Projet projet)
	{
		this.projet = projet;
		this.notifier();
	}

	public void setNomProjet(String nom)
	{
		this.projet.setNom( nom );
		this.notifier();
	}


	/*===================*/
	/*===== CLASSES =====*/
	/*===================*/

	/*===== GETTERS =====*/
	public String      getNomClasse(int i)         { return this.getClasse(i).getNom();         }
	public Visibilite  getVisibiliteClasse(int i)  { return this.getClasse(i).getVisibilite();  }
	public Declaration getDeclarationClasse(int i) { return this.getClasse(i).getDeclaration(); }

	public boolean     estClasseAbstract(int i) { return this.getClasse(i).estAbstract(); }
	public boolean     estClasseAbstraite(int i) { return this.getClasse(i).estAbstract(); }
	public boolean     estClasseStatic(int i)    { return this.getClasse(i).estStatic();    }
	public boolean     estClasseFinal(int i)     { return this.getClasse(i).estFinal();     }

	public int         getNbAttributs(int i)      { return this.getClasse(i).getAttributs().size();      }
	public int         getNbMethodes(int i)       { return this.getClasse(i).getMethodes().size();       }
	public int         getNbConstructeurs(int i)  { return this.getClasse(i).getConstructeurs().size();  }
	public int         getNbConstantesEnum(int i) { return this.getClasse(i).getConstantesEnum().size(); }


	public int               getPosXClasse(int i)                              { return this.getClasse(i).getPosX(); }
	public int               getPosYClasse(int i)                              { return this.getClasse(i).getPosY(); }
	public ArrayList<String> getStereotypesClasse(int i)                       { return new ArrayList<String>( this.getClasse(i).getStereotypes() ); }
	public int               getNbStereotypesClasse(int i)                     { return this.getClasse(i).getNbStereotypes(); }
	public String            getStereotypeClasse(int i, int j)                 { return this.getClasse(i).getStereotype(j); }
	public boolean           possedeStereotypeClasse(int i, String stereotype) { return this.getClasse(i).possedeStereotype(stereotype); }


	/*===== SETTERS =====*/
	public void setNomClasse(int i, String nom)
	{
		this.getClasse(i).setNom( nom );
		this.notifier();
	}

	public void setVisibiliteClasse(int i, Visibilite visibilite)
	{
		this.getClasse(i).setVisibilite( visibilite );
		this.notifier();
	}

	public void setDeclarationClasse(int i, Declaration declaration)
	{
		this.getClasse(i).setDeclaration( declaration );
		this.notifier();
	}

	public void setClasseAbstract(int i, boolean estAbstract)
	{
		this.getClasse(i).setEstAbstract( estAbstract );
		this.notifier();
	}

	public void setClasseAbstraite(int i, boolean estAbstraite)
	{
		this.setClasseAbstract( i, estAbstraite );
	}

	public void setClasseStatic(int i, boolean estStatic)
	{
		this.getClasse(i).setEstStatic( estStatic );
		this.notifier();
	}

	public void setClasseFinal(int i, boolean estFinal)
	{
		this.getClasse(i).setEstFinal( estFinal );
		this.notifier();
	}


	public void setPosXClasse(int i, int posX)
	{
		this.getClasse(i).setPosX( posX );
		this.notifier();
	}

	public void setPosYClasse(int i, int posY)
	{
		this.getClasse(i).setPosY( posY );
		this.notifier();
	}

	public void setPositionClasse(int i, int posX, int posY)
	{
		this.getClasse(i).setPosX( posX );
		this.getClasse(i).setPosY( posY );
		this.notifier();
	}

	public void setStereotypeClasse(int i, int j, String stereotype)
	{
		this.getClasse(i).setStereotype( j, stereotype );
		this.notifier();
	}


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterClasse()
	{
		this.projet.ajouterClasse( new Classe("Classe") );
		this.notifier();
	}

	public void supprimerClasse(int i)
	{
		this.projet.supprimerClasse( this.getClasse(i) );
		this.enregistrerAction();
		this.notifier();
	}

	public void ajouterStereotypeClasse(int i, String stereotype)
	{
		this.getClasse(i).ajouterStereotype( stereotype );
		this.notifier();
	}

	public void supprimerStereotypeClasse(int i, int j)
	{
		this.getClasse(i).supprimerStereotype( j );
		this.notifier();
	}


	/*=====================*/
	/*===== RELATIONS =====*/
	/*=====================*/

	/*===== GETTERS =====*/
	public String       getNomRelation(int i)  { return this.getRelation(i).getNom();  }
	public TypeRelation getTypeRelation(int i) { return this.getRelation(i).getType(); }

	public int getClasseDepartRelation(int i)
	{
		return this.projet.getClasses().indexOf( this.getRelation(i).getClasseDepart() );
	}

	public int getClasseArriveeRelation(int i)
	{
		return this.projet.getClasses().indexOf( this.getRelation(i).getClasseArrivee() );
	}


	public String getMultipliciteDepartRelation(int i)  { return this.getRelation(i).getMultipliciteDepart(); }
	public String getMultipliciteArriveeRelation(int i) { return this.getRelation(i).getMultipliciteArrivee(); }


	/*===== SETTERS =====*/
	public void setNomRelation(int i, String nom)
	{
		this.getRelation(i).setNom( nom );
		this.notifier();
	}

	public void setTypeRelation(int i, TypeRelation type)
	{
		this.getRelation(i).setType( type );
		this.notifier();
	}

	public void setClasseDepartRelation(int i, int indiceClasse)
	{
		this.getRelation(i).setClasseDepart( this.getClasse(indiceClasse) );
		this.notifier();
	}

	public void setClasseArriveeRelation(int i, int indiceClasse)
	{
		this.getRelation(i).setClasseArrivee( this.getClasse(indiceClasse) );
		this.notifier();
	}


	public void setMultipliciteDepartRelation(int i, String multiplicite)
	{
		this.getRelation(i).setMultipliciteDepart( multiplicite );
		this.notifier();
	}

	public void setMultipliciteArriveeRelation(int i, String multiplicite)
	{
		this.getRelation(i).setMultipliciteArrivee( multiplicite );
		this.notifier();
	}


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterRelation()
	{
		this.projet.ajouterRelation( new Relation() );
		this.notifier();
	}

	public void supprimerRelation(int i)
	{
		this.projet.supprimerRelation( this.getRelation(i) );
		this.enregistrerAction();
		this.notifier();
	}


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/

	/*===== GETTERS =====*/
	public String     getNomAttribut(int i, int j)        { return this.getAttribut(i, j).getNom();        }
	public String     getTypeAttribut(int i, int j)       { return this.getAttribut(i, j).getType();       }
	public Visibilite getVisibiliteAttribut(int i, int j) { return this.getAttribut(i, j).getVisibilite(); }

	public boolean    estAttributStatic(int i, int j)    { return this.getAttribut(i, j).estStatic();    }
	public boolean    estAttributFinal(int i, int j)     { return this.getAttribut(i, j).estFinal();     }
	public boolean    estAttributConstante(int i, int j) { return this.getAttribut(i, j).estConstante(); }


	public String            getMultipliciteAttribut(int i, int j)                      { return this.getAttribut(i, j).getMultiplicite(); }
	public ArrayList<String> getStereotypesAttribut(int i, int j)                       { return new ArrayList<String>( this.getAttribut(i, j).getStereotypes() ); }
	public int               getNbStereotypesAttribut(int i, int j)                     { return this.getAttribut(i, j).getNbStereotypes(); }
	public String            getStereotypeAttribut(int i, int j, int k)                 { return this.getAttribut(i, j).getStereotype(k); }
	public boolean           possedeStereotypeAttribut(int i, int j, String stereotype) { return this.getAttribut(i, j).possedeStereotype(stereotype); }


	/*===== SETTERS =====*/
	public void setNomAttribut(int i, int j, String nom)
	{
		this.getAttribut(i, j).setNom( nom );
		this.notifier();
	}

	public void setTypeAttribut(int i, int j, String type)
	{
		this.getAttribut(i, j).setType( type );
		this.notifier();
	}

	public void setVisibiliteAttribut(int i, int j, Visibilite visibilite)
	{
		this.getAttribut(i, j).setVisibilite( visibilite );
		this.notifier();
	}

	public void setAttributStatic(int i, int j, boolean estStatic)
	{
		this.getAttribut(i, j).setEstStatic( estStatic );
		this.notifier();
	}

	public void setAttributFinal(int i, int j, boolean estFinal)
	{
		this.getAttribut(i, j).setEstFinal( estFinal );
		this.notifier();
	}


	public void setMultipliciteAttribut(int i, int j, String multiplicite)
	{
		this.getAttribut(i, j).setMultiplicite( multiplicite );
		this.notifier();
	}

	public void setStereotypeAttribut(int i, int j, int k, String stereotype)
	{
		this.getAttribut(i, j).setStereotype( k, stereotype );
		this.notifier();
	}


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterAttribut(int i)
	{
		this.getClasse(i).ajouterAttribut();
		this.notifier();
	}

	public void supprimerAttribut(int i, int j)
	{
		this.getClasse(i).getAttributs().remove( j );
		this.enregistrerAction();
		this.notifier();
	}

	public void ajouterStereotypeAttribut(int i, int j, String stereotype)
	{
		this.getAttribut(i, j).ajouterStereotype( stereotype );
		this.notifier();
	}

	public void supprimerStereotypeAttribut(int i, int j, int k)
	{
		this.getAttribut(i, j).supprimerStereotype( k );
		this.notifier();
	}


	/*======================*/
	/*===== CONSTANTES =====*/
	/*======================*/

	/*===== GETTERS =====*/
	public String getValeurConstante(int i, int j)
	{
		Variable variable = this.getAttribut(i, j).getVariable();

		if (variable instanceof Constante)
			return ((Constante) variable).getValeur();
		return "";
	}


	/*===== SETTERS =====*/
	public void setValeurConstante(int i, int j, String valeur)
	{
		Variable variable = this.getAttribut(i, j).getVariable();

		if (variable instanceof Constante)
		{
			((Constante) variable).setValeur( valeur );
			this.notifier();
		}
	}

	public void setAttributConstante(int i, int j, boolean estConstante)
	{
		Attribut attribut = this.getAttribut(i, j);
		Variable variable = attribut.getVariable();

		if (estConstante && !attribut.estConstante())
		{
			attribut.setVariable( new Constante(variable.getNom(), variable.getType(), "") );
			attribut.setEstFinal( true );
			this.notifier();
		}
		else if (!estConstante && attribut.estConstante())
		{
			attribut.setVariable( new Variable(variable.getNom(), variable.getType()) );
			this.notifier();
		}
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	/*===== GETTERS =====*/
	public String     getNomMethode(int i, int j)        { return this.getMethode(i, j).getNom();        }
	public String     getTypeRetourMethode(int i, int j) { return this.getMethode(i, j).getTypeRetour(); }
	public Visibilite getVisibiliteMethode(int i, int j) { return this.getMethode(i, j).getVisibilite(); }

	public boolean    estMethodeAbstract(int i, int j) { return this.getMethode(i, j).estAbstract(); }
	public boolean    estMethodeAbstraite(int i, int j) { return this.getMethode(i, j).estAbstract(); }
	public boolean    estMethodeStatic(int i, int j)    { return this.getMethode(i, j).estStatic();    }
	public boolean    estMethodeFinal(int i, int j)     { return this.getMethode(i, j).estFinal();     }

	public int        getNbParametresMethode(int i, int j) { return this.getMethode(i, j).getParametres().size(); }


	public String            getMultipliciteMethode(int i, int j)                      { return this.getMethode(i, j).getMultiplicite(); }
	public ArrayList<String> getStereotypesMethode(int i, int j)                       { return new ArrayList<String>( this.getMethode(i, j).getStereotypes() ); }
	public int               getNbStereotypesMethode(int i, int j)                     { return this.getMethode(i, j).getNbStereotypes(); }
	public String            getStereotypeMethode(int i, int j, int k)                 { return this.getMethode(i, j).getStereotype(k); }
	public boolean           possedeStereotypeMethode(int i, int j, String stereotype) { return this.getMethode(i, j).possedeStereotype(stereotype); }


	/*===== SETTERS =====*/
	public void setNomMethode(int i, int j, String nom)
	{
		this.getMethode(i, j).setNom( nom );
		this.notifier();
	}

	public void setTypeRetourMethode(int i, int j, String typeRetour)
	{
		this.getMethode(i, j).setTypeRetour( typeRetour );
		this.notifier();
	}

	public void setVisibiliteMethode(int i, int j, Visibilite visibilite)
	{
		this.getMethode(i, j).setVisibilite( visibilite );
		this.notifier();
	}

	public void setMethodeAbstract(int i, int j, boolean estAbstract)
	{
		this.getMethode(i, j).setEstAbstract( estAbstract );
		this.notifier();
	}

	public void setMethodeAbstraite(int i, int j, boolean estAbstraite)
	{
		this.setMethodeAbstract( i, j, estAbstraite );
	}

	public void setMethodeStatic(int i, int j, boolean estStatic)
	{
		this.getMethode(i, j).setEstStatic( estStatic );
		this.notifier();
	}

	public void setMethodeFinal(int i, int j, boolean estFinal)
	{
		this.getMethode(i, j).setEstFinal( estFinal );
		this.notifier();
	}


	public void setMultipliciteMethode(int i, int j, String multiplicite)
	{
		this.getMethode(i, j).setMultiplicite( multiplicite );
		this.notifier();
	}

	public void setStereotypeMethode(int i, int j, int k, String stereotype)
	{
		this.getMethode(i, j).setStereotype( k, stereotype );
		this.notifier();
	}


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterMethode(int i)
	{
		this.getClasse(i).ajouterMethode();
		this.notifier();
	}

	public void supprimerMethode(int i, int j)
	{
		this.getClasse(i).getMethodes().remove( j );
		this.enregistrerAction();
		this.notifier();
	}

	public void ajouterStereotypeMethode(int i, int j, String stereotype)
	{
		this.getMethode(i, j).ajouterStereotype( stereotype );
		this.notifier();
	}

	public void supprimerStereotypeMethode(int i, int j, int k)
	{
		this.getMethode(i, j).supprimerStereotype( k );
		this.notifier();
	}


	/*=================================*/
	/*===== PARAMETRES DE METHODE =====*/
	/*=================================*/

	/*===== GETTERS =====*/
	public String getNomParametreMethode(int i, int j, int k)  { return this.getParametreMethode(i, j, k).getNom();  }
	public String getTypeParametreMethode(int i, int j, int k) { return this.getParametreMethode(i, j, k).getType(); }


	/*===== SETTERS =====*/
	public void setNomParametreMethode(int i, int j, int k, String nom)
	{
		this.getParametreMethode(i, j, k).setNom( nom );
		this.notifier();
	}

	public void setTypeParametreMethode(int i, int j, int k, String type)
	{
		this.getParametreMethode(i, j, k).setType( type );
		this.notifier();
	}


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterParametreMethode(int i, int j)
	{
		this.getMethode(i, j).ajouterParametre();
		this.notifier();
	}

	public void supprimerParametreMethode(int i, int j, int k)
	{
		this.getMethode(i, j).supprimerParametre( k );
		this.notifier();
	}


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/

	/*===== GETTERS =====*/
	public String     getNomConstructeur(int i, int j)        { return this.getConstructeur(i, j).getNom();        }
	public Visibilite getVisibiliteConstructeur(int i, int j) { return this.getConstructeur(i, j).getVisibilite(); }

	public int        getNbParametresConstructeur(int i, int j) { return this.getConstructeur(i, j).getParametres().size(); }


	/*===== SETTERS =====*/
	public void setVisibiliteConstructeur(int i, int j, Visibilite visibilite)
	{
		this.getConstructeur(i, j).setVisibilite( visibilite );
		this.notifier();
	}


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterConstructeur(int i)
	{
		this.getClasse(i).ajouterConstructeur();
		this.notifier();
	}

	public void supprimerConstructeur(int i, int j)
	{
		this.getClasse(i).getConstructeurs().remove( j );
		this.enregistrerAction();
		this.notifier();
	}


	/*======================================*/
	/*===== PARAMETRES DE CONSTRUCTEUR =====*/
	/*======================================*/

	/*===== GETTERS =====*/
	public String getNomParametreConstructeur(int i, int j, int k)  { return this.getParametreConstructeur(i, j, k).getNom();  }
	public String getTypeParametreConstructeur(int i, int j, int k) { return this.getParametreConstructeur(i, j, k).getType(); }


	/*===== SETTERS =====*/
	public void setNomParametreConstructeur(int i, int j, int k, String nom)
	{
		this.getParametreConstructeur(i, j, k).setNom( nom );
		this.notifier();
	}

	public void setTypeParametreConstructeur(int i, int j, int k, String type)
	{
		this.getParametreConstructeur(i, j, k).setType( type );
		this.notifier();
	}


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterParametreConstructeur(int i, int j)
	{
		this.getConstructeur(i, j).ajouterParametre();
		this.notifier();
	}

	public void supprimerParametreConstructeur(int i, int j, int k)
	{
		this.getConstructeur(i, j).supprimerParametre( k );
		this.notifier();
	}


	/*===========================*/
	/*===== CONSTANTES ENUM =====*/
	/*===========================*/

	/*===== GETTERS =====*/
	public String getNomConstanteEnum(int i, int j) { return this.getConstanteEnum(i, j).getNom(); }

	public int    getNbValeursConstanteEnum(int i, int j)     { return this.getConstanteEnum(i, j).getLstString().size(); }
	public String getValeurConstanteEnum(int i, int j, int k) { return this.getConstanteEnum(i, j).getLstString().get(k); }

	public ArrayList<String> getValeursConstanteEnum(int i, int j)
	{
		return new ArrayList<String>( this.getConstanteEnum(i, j).getLstString() );
	}


	/*===== SETTERS =====*/
	public void setNomConstanteEnum(int i, int j, String nom)
	{
		this.getConstanteEnum(i, j).setNom( nom );
		this.notifier();
	}

	public void setValeurConstanteEnum(int i, int j, int k, String valeur)
	{
		this.getConstanteEnum(i, j).getLstString().set( k, valeur );
		this.notifier();
	}


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterConstanteEnum(int i)
	{
		this.getClasse(i).ajouterConstanteEnum();
		this.notifier();
	}

	public void supprimerConstanteEnum(int i, int j)
	{
		this.getClasse(i).getConstantesEnum().remove( j );
		this.enregistrerAction();
		this.notifier();
	}

	public void ajouterValeurConstanteEnum(int i, int j)
	{
		this.getConstanteEnum(i, j).ajouterString( "" );
		this.notifier();
	}

	public void supprimerValeurConstanteEnum(int i, int j, int k)
	{
		this.getConstanteEnum(i, j).supprimerEnum( k );
		this.notifier();
	}


	/*========================*/
	/*===== ENUMERATIONS =====*/
	/*========================*/

	/*===== GETTERS =====*/
	public Visibilite[]   getVisibilites()    { return Visibilite.values();   }
	public Declaration[]  getDeclarations()   { return Declaration.values();  }
	public TypeRelation[] getTypesRelations() { return TypeRelation.values(); }

	public String getSymboleVisibilite(Visibilite visibilite)   { return visibilite.getSymbole(); }
	public String getValeurVisibilite(Visibilite visibilite)    { return visibilite.getValeur();  }
	public String getValeurDeclaration(Declaration declaration) { return declaration.getValeur(); }
	public String getValeurTypeRelation(TypeRelation type)      { return type.getValeur();        }

	public Stereotype[] getStereotypes() { return Stereotype.values(); }
	public String getValeurStereotype(Stereotype stereotype) { return stereotype.getValeur(); }


	/*============================*/
	/*===== METHODES PRIVEES =====*/
	/*============================*/

	private Classe        getClasse(int i)   { return this.projet.getClasse(i);   }
	private Relation      getRelation(int i) { return this.projet.getRelation(i); }

	private Attribut      getAttribut(int i, int j)      { return this.getClasse(i).getAttributs().get(j);      }
	private Methode       getMethode(int i, int j)       { return this.getClasse(i).getMethodes().get(j);       }
	private Constructeur  getConstructeur(int i, int j)  { return this.getClasse(i).getConstructeurs().get(j);  }
	private ConstanteEnum getConstanteEnum(int i, int j) { return this.getClasse(i).getConstantesEnum().get(j); }

	private Variable      getParametreMethode(int i, int j, int k)      { return this.getMethode(i, j).getParametres().get(k);      }
	private Variable      getParametreConstructeur(int i, int j, int k) { return this.getConstructeur(i, j).getParametres().get(k); }

	// Previent l'IHM que le modele a change (l'IHM est null pendant sa propre creation)
	private void notifier()
	{
		if (this.ihm != null)
			this.ihm.majProjet();
	}


	/*=====================================*/
	/*===== FICHIERS (L1, S1, S2, S3) =====*/
	/*=====================================*/

	public Projet  getProjet()   { return this.projet;     }
	public String  getFichier()  { return this.fichier;    }
	public boolean estModifie()  { return this.estModifie; }

	// Nouveau diagramme vide
	public void nouveau()
	{
		this.projet     = new Projet("Nouveau diagramme");
		this.fichier    = null;

		this.viderHistorique();
		this.enregistrerAction();
		this.estModifie = false;

		this.ihm.majProjet();
	}

	// L1 : appelee par "Ouvrir". Retourne null si tout va bien, sinon le message d'erreur
	public String ouvrir(String fichier)
	{
		LectureXML lecture = new LectureXML(fichier);

		if ( lecture.getErreur() != null )
			return lecture.getErreur();

		this.projet  = new Projet(fichier, lecture.getClasses(), lecture.getRelations());
		this.fichier = fichier;

		// Les classes sans position_x / position_y sont placees sous les autres
		this.projet.placerClassesSansPosition();

		this.viderHistorique();
		this.enregistrerAction();
		this.estModifie = false;

		this.ihm.majProjet();
		return null;
	}

	// S1 : enregistrer dans le fichier d'origine
	public String enregistrer()
	{
		if ( this.fichier == null )
			return "Aucun fichier : utilisez \"Enregistrer sous\"";

		return this.enregistrerSous( this.fichier );
	}

	// S2 : enregistrer dans un nouveau fichier
	public String enregistrerSous(String fichier)
	{
		String erreur = EcritureXML.ecrire(this.projet, fichier);

		if ( erreur == null )
		{
			this.fichier    = fichier;
			this.estModifie = false;
			this.projet.setNom( fichier );
			this.ihm.majProjet();
		}

		return erreur;
	}

	// S3 : l'IHM fournit la capture JPEG du diagramme, le metier ecrit le PDF
	public String exporterPdf(byte[] jpeg, int largeurImage, int hauteurImage,
	                          int largeurPage, int hauteurPage, String fichier)
	{
		EcriturePDF pdf = new EcriturePDF();

		return pdf.ecrire(jpeg, largeurImage, hauteurImage, largeurPage, hauteurPage, fichier);
	}


	/*====================================*/
	/*===== M2 / A4 : POSITIONNEMENT =====*/
	/*====================================*/

	// Pendant le glisser-deposer : on change seulement la position (pas de rafraichissement)
	public void deplacerClasse(int i, int x, int y)
	{
		this.getClasse(i).setPosX( x );
		this.getClasse(i).setPosY( y );
	}

	// Quand on relache la souris : on garde le deplacement dans l'historique
	public void finDeplacement()
	{
		this.enregistrerAction();
		this.notifier();
	}

	// A4 : disposition automatique sur une grille
	public void positionnerAutomatiquement()
	{
		this.projet.positionnerAutomatiquement();

		this.enregistrerAction();
		this.notifier();
	}


	/*==================================================*/
	/*===== A1 / M4 : CREER ET MODIFIER UNE CLASSE =====*/
	/*==================================================*/

	// Retourne null si la classe a ete creee, sinon le message d'erreur
	public String creerClasse(String nom, int x, int y)
	{
		String erreur = Verification.verifierClasse(this.projet, nom, null);
		if ( erreur != null ) return erreur;

		Classe classe = new Classe(nom);
		classe.setPosX( x );
		classe.setPosY( y );

		this.projet.ajouterClasse( classe );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	// A1 sans fenetre de saisie : la classe recoit un nom libre (Classe1, Classe2...)
	// et l'utilisateur la renomme ensuite dans le Cadre Parametrage
	public void creerClasse(int x, int y)
	{
		int numero = 1;
		while ( this.projet.getClasse("Classe" + numero) != null )
			numero++;

		this.creerClasse( "Classe" + numero, x, y );
	}

	// stereotypes : texte saisi, separe par des virgules (ex : "interface")
	public String modifierClasse(int i, String nom, Visibilite visibilite, String stereotypes,
	                             boolean estAbstract, boolean estFinal, boolean estStatic,
	                             boolean afficherAttributs, boolean afficherMethodes,
	                             int posX, int posY)
	{
		Classe classe = this.getClasse(i);

		String erreur = Verification.verifierClasse(this.projet, nom, classe);
		if ( erreur != null ) return erreur;

		if ( posX < 0 || posY < 0 ) return "La position doit etre positive";

		classe.setNom( nom );
		classe.setVisibilite( visibilite );
		classe.setEstAbstract( estAbstract );
		classe.setEstFinal( estFinal );
		classe.setEstStatic( estStatic );
		classe.setAfficherAttributs( afficherAttributs );
		classe.setAfficherMethodes( afficherMethodes );
		classe.setPosX( posX );
		classe.setPosY( posY );

		// On remplace la liste des stereotypes
		while ( classe.getNbStereotypes() > 0 )
			classe.supprimerStereotype( 0 );

		for ( String stereotype : stereotypes.split(",") )
			if ( !stereotype.trim().isEmpty() )
				classe.ajouterStereotype( stereotype.trim() );

		this.enregistrerAction();
		this.notifier();
		return null;
	}


	/*===================================================*/
	/*===== A2 / M4 : CREER ET MODIFIER UN ATTRIBUT =====*/
	/*===================================================*/

	public String creerAttribut(int i, String nom, String type, Visibilite visibilite)
	{
		Classe classe = this.getClasse(i);

		// Dans une enumeration, on ajoute une constante (seul le nom compte)
		if ( classe.getDeclaration() == Declaration.ENUM )
		{
			if ( !Verification.estIdentifiant(nom) ) return "Le nom de la constante n'est pas valide";

			classe.getConstantesEnum().add( new ConstanteEnum(nom) );
		}
		else
		{
			String erreur = Verification.verifierAttribut(classe, nom, type, "1", null);
			if ( erreur != null ) return erreur;

			classe.getAttributs().add( new Attribut(new Variable(nom, type), visibilite, false, false) );
		}

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	// A2 sans fenetre de saisie : attribut1 : int (ou CONSTANTE1 dans une enumeration).
	public void creerAttribut(int i)
	{
		Classe classe = this.getClasse(i);
		int    numero = 1;

		if ( classe.getDeclaration() == Declaration.ENUM )
		{
			while ( this.nomConstanteUtilise(classe, "CONSTANTE" + numero) ) numero++;
			this.creerAttribut( i, "CONSTANTE" + numero, "", Visibilite.PUBLIC );
		}
		else
		{
			while ( this.nomAttributUtilise(classe, "attribut" + numero) ) numero++;
			this.creerAttribut( i, "attribut" + numero, "int", Visibilite.PRIVATE );
		}
	}

	private boolean nomAttributUtilise(Classe classe, String nom)
	{
		for ( Attribut attribut : classe.getAttributs() )
			if ( attribut.getNom().equals(nom) ) return true;
		return false;
	}

	private boolean nomConstanteUtilise(Classe classe, String nom)
	{
		for ( ConstanteEnum constante : classe.getConstantesEnum() )
			if ( constante.getNom().equals(nom) ) return true;
		return false;
	}

	public String modifierAttribut(int i, int j, String nom, String type, Visibilite visibilite,
	                               String multiplicite, boolean estStatic, boolean estFinal, boolean estAffiche)
	{
		Classe   classe   = this.getClasse(i);
		Attribut attribut = this.getAttribut(i, j);

		String erreur = Verification.verifierAttribut(classe, nom, type, multiplicite, attribut);
		if ( erreur != null ) return erreur;

		if ( multiplicite.isEmpty() ) multiplicite = "1";

		attribut.setNom( nom );
		attribut.setType( type );
		attribut.setVisibilite( visibilite );
		attribut.setMultiplicite( multiplicite );
		attribut.setEstStatic( estStatic );
		attribut.setEstFinal( estFinal );
		attribut.setEstAffiche( estAffiche );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	public String modifierConstanteEnum(int i, int j, String nom)
	{
		if ( !Verification.estIdentifiant(nom) ) return "Le nom de la constante n'est pas valide";

		this.getConstanteEnum(i, j).setNom( nom );

		this.enregistrerAction();
		this.notifier();
		return null;
	}


	/*===================================================*/
	/*===== A2 / M4 : CREER ET MODIFIER UNE METHODE =====*/
	/*===================================================*/

	// parametres : texte "a : int, b : String"
	public String creerMethode(int i, String nom, String typeRetour, Visibilite visibilite, String parametres)
	{
		String erreur = Verification.verifierMethode(nom, typeRetour, parametres);
		if ( erreur != null ) return erreur;

		Classe classe = this.getClasse(i);

		// Une methode qui porte le nom de la classe est un constructeur
		if ( nom.equals(classe.getNom()) )
			classe.getConstructeurs().add( new Constructeur(nom, visibilite, Controleur.lireParametres(parametres)) );
		else
			classe.getMethodes().add( new Methode(nom, visibilite, Controleur.lireParametres(parametres),
			                                      typeRetour, false, false, false) );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	// A2 sans fenetre de saisie : methode1()
	public void creerMethode(int i)
	{
		Classe classe = this.getClasse(i);
		int    numero = 1;

		boolean utilise = true;
		while ( utilise )
		{
			utilise = false;
			for ( Methode methode : classe.getMethodes() )
				if ( methode.getNom().equals("methode" + numero) ) utilise = true;

			if ( utilise ) numero++;
		}

		this.creerMethode( i, "methode" + numero, "void", Visibilite.PUBLIC, "" );
	}

	public String modifierMethode(int i, int j, String nom, String typeRetour, Visibilite visibilite,
	                              String parametres, boolean estStatic, boolean estAbstract,
	                              boolean estFinal, boolean estAffiche)
	{
		String erreur = Verification.verifierMethode(nom, typeRetour, parametres);
		if ( erreur != null ) return erreur;

		Methode methode = this.getMethode(i, j);

		methode.setNom( nom );
		methode.setTypeRetour( typeRetour );
		methode.setVisibilite( visibilite );
		methode.setEstStatic( estStatic );
		methode.setEstAbstract( estAbstract );
		methode.setEstFinal( estFinal );
		methode.setEstAffiche( estAffiche );

		// On remplace les parametres
		while ( methode.getParametres().size() > 0 )
			methode.supprimerParametre( 0 );

		for ( Variable parametre : Controleur.lireParametres(parametres) )
			methode.ajouterParametre( parametre );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	public String modifierConstructeur(int i, int j, Visibilite visibilite, String parametres)
	{
		String erreur = Verification.verifierParametres(parametres);
		if ( erreur != null ) return erreur;

		Constructeur constructeur = this.getConstructeur(i, j);

		constructeur.setVisibilite( visibilite );

		while ( constructeur.getParametres().size() > 0 )
			constructeur.supprimerParametre( 0 );

		for ( Variable parametre : Controleur.lireParametres(parametres) )
			constructeur.ajouterParametre( parametre );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	// "a : int, b : String"  ->  liste de Variable
	public static ArrayList<Variable> lireParametres(String texte)
	{
		ArrayList<Variable> parametres = new ArrayList<Variable>();

		if ( texte == null || texte.trim().isEmpty() ) return parametres;

		for ( String parametre : texte.split(",") )
		{
			String[] morceaux = parametre.split(":");

			String type = "";
			if ( morceaux.length > 1 ) type = morceaux[1].trim();

			parametres.add( new Variable(morceaux[0].trim(), type) );
		}

		return parametres;
	}

	// liste de Variable  ->  "a : int, b : String"
	public static String texteParametres(ArrayList<Variable> parametres)
	{
		String texte = "";

		for ( int i = 0; i < parametres.size(); i++ )
		{
			if ( i > 0 ) texte += ", ";
			texte += parametres.get(i).getNom() + " : " + parametres.get(i).getType();
		}

		return texte;
	}


	/*===============================================*/
	/*===== A3 / M4 : CREER ET MODIFIER UN LIEN =====*/
	/*===============================================*/

	// iAssociation : indice de la classe-association (-1 : aucune)
	public String creerRelation(String nom, TypeRelation type, int iDepart, int iArrivee,
	                            String multDepart, String multArrivee, boolean versArrivee,
	                            String roleDepart, String roleArrivee, int iAssociation)
	{
		Relation relation = new Relation(nom, type, null, null);

		String erreur = this.remplirRelation( relation, true, nom, type, iDepart, iArrivee, multDepart, multArrivee,
		                                      versArrivee, roleDepart, roleArrivee, iAssociation );
		if ( erreur != null ) return erreur;

		this.projet.ajouterRelation( relation );

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	public String modifierRelation(int i, String nom, TypeRelation type, int iDepart, int iArrivee,
	                               String multDepart, String multArrivee, boolean versArrivee,
	                               String roleDepart, String roleArrivee, int iAssociation)
	{
		String erreur = this.remplirRelation( this.getRelation(i), false, nom, type, iDepart, iArrivee, multDepart,
		                                      multArrivee, versArrivee, roleDepart, roleArrivee, iAssociation );
		if ( erreur != null ) return erreur;

		this.enregistrerAction();
		this.notifier();
		return null;
	}

	// Verifie les valeurs puis les met dans la relation (rien n'est change en cas d'erreur)
	private String remplirRelation(Relation relation, boolean estNouvelle, String nom, TypeRelation type,
	                               int iDepart, int iArrivee, String multDepart, String multArrivee,
	                               boolean versArrivee, String roleDepart, String roleArrivee, int iAssociation)
	{
		Classe depart      = iDepart      < 0 ? null : this.getClasse(iDepart);
		Classe arrivee     = iArrivee     < 0 ? null : this.getClasse(iArrivee);
		Classe association = iAssociation < 0 ? null : this.getClasse(iAssociation);

		Relation relationModifiee = estNouvelle ? null : relation;

		String erreur = Verification.verifierRelation(this.projet, type, depart, arrivee, multDepart, multArrivee,
		                                              roleDepart, roleArrivee, association, relationModifiee);
		if ( erreur != null ) return erreur;

		relation.setNom( nom );
		relation.setType( type );
		relation.setClasseDepart( depart );
		relation.setClasseArrivee( arrivee );
		relation.setMultipliciteDepart ( multDepart  );
		relation.setMultipliciteArrivee( multArrivee );
		relation.setVersArrivee( versArrivee );
		relation.setRoleDepart ( roleDepart  );
		relation.setRoleArrivee( roleArrivee );
		relation.setClasseAssociation( association );

		return null;
	}

	// M4 : changer le sens d'un lien (on echange depart et arrivee)
	public void inverserRelation(int i)
	{
		Relation relation = this.getRelation(i);

		Classe depart     = relation.getClasseDepart();
		String multDepart = relation.getMultipliciteDepart();

		relation.setClasseDepart( relation.getClasseArrivee() );
		relation.setMultipliciteDepart( relation.getMultipliciteArrivee() );
		relation.setClasseArrivee( depart );
		relation.setMultipliciteArrivee( multDepart );

		String roleDepart = relation.getRoleDepart();
		relation.setRoleDepart ( relation.getRoleArrivee() );
		relation.setRoleArrivee( roleDepart );

		this.enregistrerAction();
		this.notifier();
	}


	/*======================*/
	/*===== HISTORIQUE =====*/
	/*======================*/

	/*===== GETTERS =====*/
	public boolean peutAnnuler()  { return this.actions.peutAnnuler();  }
	public boolean peutRetablir() { return this.actions.peutRetablir(); }


	/*===== METHODES =====*/
	public void enregistrerAction()
	{
		this.actions.ajouterAction( new Action(this.projet) );

		if ( this.actions.getNbActions() > 1 ) this.estModifie = true;
	}
	public void viderHistorique()   { this.actions.vider();                                  }

	public void annuler()
	{
		Action act = this.actions.annuler();

		if ( act != null )
		{
			this.projet     = act.getProjet();
			this.estModifie = true;
			this.ihm.majProjet();
		}
	}

	public void retablir()
	{
		Action act = this.actions.retablir();

		if ( act != null )
		{
			this.projet     = act.getProjet();
			this.estModifie = true;
			this.ihm.majProjet();
		}
	}


	/*================*/
	/*===== MAIN =====*/
	/*================*/

	public static void main(String[] a)
	{
		new Controleur();
	}
}
