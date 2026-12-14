package xml2uml.ihm;

import xml2uml.metier.Attribut;
import xml2uml.metier.Classe;

import javax.swing.table.AbstractTableModel;

/** Modele du tableau des attributs de la classe selectionnee (comme GrilleDonneesModel du TP8).
  * Le tableau sert a afficher et a choisir un attribut : la modification se fait dans le formulaire.
  * @author Equipe SAE 3.01
  */
public class AttributModel extends AbstractTableModel
{
	private String[]   tabEntetes;
	private Object[][] tabDonnees;

	public AttributModel ( Classe classe )
	{
		Attribut att;

		this.tabEntetes = new String[] { "Visibilite", "Nom", "Type", "Multiplicite", "Statique", "Visible" };
		this.tabDonnees = new Object[classe.getNbAttribut()][6];

		for ( int lig = 0; lig < classe.getNbAttribut(); lig++ )
		{
			att = classe.getAttribut ( lig );

			this.tabDonnees[lig][0] = att.getVisibilite().getLibelle();
			this.tabDonnees[lig][1] = att.getNom       ();
			this.tabDonnees[lig][2] = att.getType      ();
			this.tabDonnees[lig][3] = att.getMultiplicite();
			this.tabDonnees[lig][4] = att.estStatique  ();
			this.tabDonnees[lig][5] = att.estVisible   ();
		}
	}

	public int    getColumnCount()                   { return this.tabEntetes.length;    }
	public int    getRowCount   ()                   { return this.tabDonnees.length;    }
	public String getColumnName ( int col )          { return this.tabEntetes[col];      }
	public Object getValueAt    ( int lig, int col ) { return this.tabDonnees[lig][col]; }

	/** Les colonnes Statique et Visible s'affichent avec des cases a cocher */
	public Class getColumnClass ( int col )
	{
		if ( col >= 4 ) return Boolean.class;
		return String.class;
	}
}
