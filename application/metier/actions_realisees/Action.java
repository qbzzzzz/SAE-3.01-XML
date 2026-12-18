package application.metier.actions_realisees;

import application.metier.architecture_donnees.*;

public class Action
{


	/*===== ATTRIBUTS =====*/
	private final Projet projet;
	private final boolean lectureSeule;
	private final boolean modificationProjet;


	/*===== CONSTRUCTEURS =====*/
	public Action(Projet projet, boolean lectureSeule, boolean modificationProjet)
	{
		this.projet             = projet.copier();
		this.lectureSeule       = lectureSeule;
		this.modificationProjet = modificationProjet;
	}


	/*===== GETTERS =====*/
	public Projet  getProjet()             { return this.projet.copier();    }
	public boolean isLectureSeule()        { return this.lectureSeule;       }
	public boolean estModificationProjet() { return this.modificationProjet; }
}
