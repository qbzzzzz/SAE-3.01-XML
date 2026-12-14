
package application.ihm;

import application.Controleur;

import javax.swing.*;
import java.awt.*;


public class panelOutils extends JPanel
{
    private frameApplication frmAppli;
    private Controleur ctrl;

	private PanelPropriete   panelModifPropriete;


    public panelOutils(frameApplication frmAppli, Controleur ctrl)
    {
        this.frmAppli = frmAppli;
        this.ctrl = ctrl;

<<<<<<< HEAD
		PanelModifClasses panelModifClass = new PanelModifClasses(frmAppli, ctrl);
		PanelAffichage    panelAffichage  = new PanelAffichage(frmAppli, ctrl);

		this.panelModifPropriete = new PanelPropriete(frmAppli, ctrl);
=======
        PanelModifClasses panelModifClass =
            new PanelModifClasses(frmAppli, ctrl);
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

        PanelPropriete panelModifPropriete =
            new PanelPropriete(frmAppli, ctrl);

        PanelAffichage panelAffichage =
            new PanelAffichage(frmAppli, ctrl);

<<<<<<< HEAD
		panelModifClass          .setOpaque( false );
		this.panelModifPropriete .setOpaque( false );
		panelAffichage           .setOpaque( false );
=======
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d

        panelModifClass.setOpaque(false);
        panelModifPropriete.setOpaque(false);
        panelAffichage.setOpaque(false);

        panelModifClass.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelModifPropriete.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelAffichage.setAlignmentX(Component.LEFT_ALIGNMENT);

<<<<<<< HEAD
		this.add( panelModifClass          );
		this.add( this.panelModifPropriete );
		this.add( panelAffichage           );
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	// Affiche ou cache les boutons de propriété selon la sélection
	public void majSelection(boolean classeSelectionnee)
	{
		this.panelModifPropriete.majSelection( classeSelectionnee );
	}
=======
        // Le panneau des propriétés est caché au démarrage
        panelModifPropriete.setVisible(false);

        this.add(panelModifClass);
        this.add(panelModifPropriete);
        this.add(panelAffichage);
    }
>>>>>>> 3f3fb6680720ba0e0f335f01e51db48ec3fb625d
}
