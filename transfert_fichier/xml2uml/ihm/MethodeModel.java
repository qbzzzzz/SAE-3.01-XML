package xml2uml.ihm;

import xml2uml.metier.Classe;
import xml2uml.metier.Methode;

import javax.swing.table.AbstractTableModel;

/** Modele du tableau des methodes de la classe selectionnee.
  * Le tableau sert a afficher et a choisir une methode : la modification se fait dans le formulaire.
  * @author Equipe SAE 3.01
  */
public class MethodeModel extends AbstractTableModel
{
	private String[]   tabEntetes;
	private Object[][] tabDonnees;

	public MethodeModel ( Classe classe )
	{
		Methode met;

		this.tabEntetes = new String[] { "Visibilite", "Nom", "Parametres", "Retour", "Statique", "Visible" };
		this.tabDonnees = new Object[classe.getNbMethode()][6];

		for ( int lig = 0; lig < classe.getNbMethode(); lig++ )
		{
			met = classe.getMethode ( lig );

			this.tabDonnees[lig][0] = met.getVisibilite().getLibelle();
			this.tabDonnees[lig][1] = met.getNom             ();
			this.tabDonnees[lig][2] = met.getParametres       ();
			this.tabDonnees[lig][3] = met.getType            ();
			this.tabDonnees[lig][4] = met.estStatique        ();
			this.tabDonnees[lig][5] = met.estVisible         ();
		}
	}

	public int    getColumnCount()                   { return this.tabEntetes.length;    }
	public int    getRowCount   ()                   { return this.tabDonnees.length;    }
	public String getColumnName ( int col )          { return this.tabEntetes[col];      }
	public Object getValueAt    ( int lig, int col ) { return this.tabDonnees[lig][col]; }

	public Class getColumnClass ( int col )
	{
		if ( col >= 4 ) return Boolean.class;
		return String.class;
	}
}
