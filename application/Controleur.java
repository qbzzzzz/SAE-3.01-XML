package application;

import application.metier.architecture_donnees.*;
import application.metier.actions_realisees.*;
import application.metier.xml.*;

import application.ihm.frameApplication;

import java.util.ArrayList;


public class Controleur
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/

	private Projet           projet;
	private frameApplication ihm;
	private final Actions    actions;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/

	public Controleur()
	{
		this.projet  = new Projet();
		this.ihm     = new frameApplication(this);
		this.actions = new Actions();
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
	public void setProjet(Projet projet) { this.projet = projet;      }
	public void setNomProjet(String nom) { this.projet.setNom( nom ); }


	/*===================*/
	/*===== CLASSES =====*/
	/*===================*/

	/*===== GETTERS =====*/
	public String      getNomClasse(int i)         { return this.getClasse(i).getNom();         }
	public Visibilite  getVisibiliteClasse(int i)  { return this.getClasse(i).getVisibilite();  }
	public Declaration getDeclarationClasse(int i) { return this.getClasse(i).getDeclaration(); }

	public boolean     estClasseAbstraite(int i) { return this.getClasse(i).estAbstraite(); }
	public boolean     estClasseStatic(int i)    { return this.getClasse(i).estStatic();    }
	public boolean     estClasseFinal(int i)     { return this.getClasse(i).estFinal();     }

	public int         getNbAttributs(int i)      { return this.getClasse(i).getAttributs().size();      }
	public int         getNbMethodes(int i)       { return this.getClasse(i).getMethodes().size();       }
	public int         getNbConstructeurs(int i)  { return this.getClasse(i).getConstructeurs().size();  }
	public int         getNbConstantesEnum(int i) { return this.getClasse(i).getConstantesEnum().size(); }


	/*===== SETTERS =====*/
	public void setNomClasse(int i, String nom)                      { this.getClasse(i).setNom( nom );                 }
	public void setVisibiliteClasse(int i, Visibilite visibilite)    { this.getClasse(i).setVisibilite( visibilite );   }
	public void setDeclarationClasse(int i, Declaration declaration) { this.getClasse(i).setDeclaration( declaration ); }

	public void setClasseAbstraite(int i, boolean estAbstraite) { this.getClasse(i).setEstAbstraite( estAbstraite ); }
	public void setClasseStatic(int i, boolean estStatic)       { this.getClasse(i).setEstStatic( estStatic );       }
	public void setClasseFinal(int i, boolean estFinal)         { this.getClasse(i).setEstFinal( estFinal );         }


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterClasse()        { this.projet.ajouterClasse( new Classe("Classe") ); }
	public void supprimerClasse(int i) { this.projet.supprimerClasse( this.getClasse(i) );  }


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


	/*===== SETTERS =====*/
	public void setNomRelation(int i, String nom)         { this.getRelation(i).setNom( nom );   }
	public void setTypeRelation(int i, TypeRelation type) { this.getRelation(i).setType( type ); }

	public void setClasseDepartRelation(int i, int indiceClasse)
	{
		this.getRelation(i).setClasseDepart( this.getClasse(indiceClasse) );
	}

	public void setClasseArriveeRelation(int i, int indiceClasse)
	{
		this.getRelation(i).setClasseArrivee( this.getClasse(indiceClasse) );
	}


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterRelation()        { this.projet.ajouterRelation( new Relation() );        }
	public void supprimerRelation(int i) { this.projet.supprimerRelation( this.getRelation(i) ); }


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


	/*===== SETTERS =====*/
	public void setNomAttribut(int i, int j, String nom)                   { this.getAttribut(i, j).setNom( nom );               }
	public void setTypeAttribut(int i, int j, String type)                 { this.getAttribut(i, j).setType( type );             }
	public void setVisibiliteAttribut(int i, int j, Visibilite visibilite) { this.getAttribut(i, j).setVisibilite( visibilite ); }

	public void setAttributStatic(int i, int j, boolean estStatic) { this.getAttribut(i, j).setEstStatic( estStatic ); }
	public void setAttributFinal(int i, int j, boolean estFinal)   { this.getAttribut(i, j).setEstFinal( estFinal );   }


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterAttribut(int i)          { this.getClasse(i).ajouterAttribut();           }
	public void supprimerAttribut(int i, int j) { this.getClasse(i).getAttributs().remove( j ); }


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
			((Constante) variable).setValeur( valeur );
	}

	public void setAttributConstante(int i, int j, boolean estConstante)
	{
		Attribut attribut = this.getAttribut(i, j);
		Variable variable = attribut.getVariable();

		if (estConstante && !attribut.estConstante())
		{
			attribut.setVariable( new Constante(variable.getNom(), variable.getType(), "") );
			attribut.setEstFinal( true );
		}
		else if (!estConstante && attribut.estConstante())
		{
			attribut.setVariable( new Variable(variable.getNom(), variable.getType()) );
		}
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	/*===== GETTERS =====*/
	public String     getNomMethode(int i, int j)        { return this.getMethode(i, j).getNom();        }
	public String     getTypeRetourMethode(int i, int j) { return this.getMethode(i, j).getTypeRetour(); }
	public Visibilite getVisibiliteMethode(int i, int j) { return this.getMethode(i, j).getVisibilite(); }

	public boolean    estMethodeAbstraite(int i, int j) { return this.getMethode(i, j).estAbstraite(); }
	public boolean    estMethodeStatic(int i, int j)    { return this.getMethode(i, j).estStatic();    }
	public boolean    estMethodeFinal(int i, int j)     { return this.getMethode(i, j).estFinal();     }

	public int        getNbParametresMethode(int i, int j) { return this.getMethode(i, j).getParametres().size(); }


	/*===== SETTERS =====*/
	public void setNomMethode(int i, int j, String nom)                   { this.getMethode(i, j).setNom( nom );               }
	public void setTypeRetourMethode(int i, int j, String typeRetour)     { this.getMethode(i, j).setTypeRetour( typeRetour ); }
	public void setVisibiliteMethode(int i, int j, Visibilite visibilite) { this.getMethode(i, j).setVisibilite( visibilite ); }

	public void setMethodeAbstraite(int i, int j, boolean estAbstraite) { this.getMethode(i, j).setEstAbstraite( estAbstraite ); }
	public void setMethodeStatic(int i, int j, boolean estStatic)       { this.getMethode(i, j).setEstStatic( estStatic );       }
	public void setMethodeFinal(int i, int j, boolean estFinal)         { this.getMethode(i, j).setEstFinal( estFinal );         }


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterMethode(int i)          { this.getClasse(i).ajouterMethode();          }
	public void supprimerMethode(int i, int j) { this.getClasse(i).getMethodes().remove( j ); }


	/*=================================*/
	/*===== PARAMETRES DE METHODE =====*/
	/*=================================*/

	/*===== GETTERS =====*/
	public String getNomParametreMethode(int i, int j, int k)  { return this.getParametreMethode(i, j, k).getNom();  }
	public String getTypeParametreMethode(int i, int j, int k) { return this.getParametreMethode(i, j, k).getType(); }


	/*===== SETTERS =====*/
	public void setNomParametreMethode(int i, int j, int k, String nom)   { this.getParametreMethode(i, j, k).setNom( nom );   }
	public void setTypeParametreMethode(int i, int j, int k, String type) { this.getParametreMethode(i, j, k).setType( type ); }


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterParametreMethode(int i, int j)          { this.getMethode(i, j).ajouterParametre();       }
	public void supprimerParametreMethode(int i, int j, int k) { this.getMethode(i, j).supprimerParametre( k ); }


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
	}


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterConstructeur(int i)          { this.getClasse(i).ajouterConstructeur();          }
	public void supprimerConstructeur(int i, int j) { this.getClasse(i).getConstructeurs().remove( j ); }


	/*======================================*/
	/*===== PARAMETRES DE CONSTRUCTEUR =====*/
	/*======================================*/

	/*===== GETTERS =====*/
	public String getNomParametreConstructeur(int i, int j, int k)  { return this.getParametreConstructeur(i, j, k).getNom();  }
	public String getTypeParametreConstructeur(int i, int j, int k) { return this.getParametreConstructeur(i, j, k).getType(); }


	/*===== SETTERS =====*/
	public void setNomParametreConstructeur(int i, int j, int k, String nom)   { this.getParametreConstructeur(i, j, k).setNom( nom );   }
	public void setTypeParametreConstructeur(int i, int j, int k, String type) { this.getParametreConstructeur(i, j, k).setType( type ); }


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterParametreConstructeur(int i, int j)          { this.getConstructeur(i, j).ajouterParametre();       }
	public void supprimerParametreConstructeur(int i, int j, int k) { this.getConstructeur(i, j).supprimerParametre( k ); }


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
	public void setNomConstanteEnum(int i, int j, String nom) { this.getConstanteEnum(i, j).setNom( nom ); }

	public void setValeurConstanteEnum(int i, int j, int k, String valeur)
	{
		this.getConstanteEnum(i, j).getLstString().set( k, valeur );
	}


	/*===== AJOUTS ET SUPPRESSIONS =====*/
	public void ajouterConstanteEnum(int i)          { this.getClasse(i).ajouterConstanteEnum();          }
	public void supprimerConstanteEnum(int i, int j) { this.getClasse(i).getConstantesEnum().remove( j ); }

	public void ajouterValeurConstanteEnum(int i, int j)          { this.getConstanteEnum(i, j).ajouterString( "" );  }
	public void supprimerValeurConstanteEnum(int i, int j, int k) { this.getConstanteEnum(i, j).supprimerEnum( k ); }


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


	/*======================*/
	/*===== LectureXML =====*/
	/*======================*/

	public Projet getProjet()
	{
		return this.projet;
	}

	// Appelee par le bouton "Ouvrir"
	public void ouvrir(String fichier)
	{
		this.projet = this.lireFichier(fichier);
		this.ihm.majProjet();

		this.viderHistorique();
		this.enregistrerAction();
	}


	private Projet lireFichier(String fichier)
	{
		LectureXML lecture = new LectureXML(fichier);

		return new Projet(fichier, lecture.getClasses(), lecture.getRelations());
	}


/*======================*/
/*===== HISTORIQUE =====*/
/*======================*/

/*===== GETTERS =====*/
public boolean peutAnnuler()  { return this.actions.peutAnnuler();  }
public boolean peutRetablir() { return this.actions.peutRetablir(); }


/*===== METHODES =====*/
public void enregistrerAction() { this.actions.ajouterAction( new Action(this.projet) ); }
public void viderHistorique()   { this.actions.vider();                                  }

public void annuler()
{
	Action act = this.actions.annuler();

	//if ( act != null )
		//this.projet = act.getProjet();
}

public void retablir()
{
	Action act = this.actions.retablir();

	//if ( act != null )
		//this.projet = act.getProjet();
}


	/*================*/
	/*===== MAIN =====*/
	/*================*/

	public static void main(String[] a)
	{
		new Controleur();
	}
}
