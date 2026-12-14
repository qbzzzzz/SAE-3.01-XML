
package application.ihm;

import application.Controleur;

import javax.swing.*;
import java.awt.*;


public class panelOutils extends JPanel
{
    private frameApplication frmAppli;
    private Controleur ctrl;


    public panelOutils(frameApplication frmAppli, Controleur ctrl)
    {
        this.frmAppli = frmAppli;
        this.ctrl = ctrl;

        PanelModifClasses panelModifClass =
            new PanelModifClasses(frmAppli, ctrl);

        PanelPropriete panelModifPropriete =
            new PanelPropriete(frmAppli, ctrl);

        PanelAffichage panelAffichage =
            new PanelAffichage(frmAppli, ctrl);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        panelModifClass.setOpaque(false);
        panelModifPropriete.setOpaque(false);
        panelAffichage.setOpaque(false);

        panelModifClass.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelModifPropriete.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelAffichage.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Le panneau des propriétés est caché au démarrage
        panelModifPropriete.setVisible(false);

        this.add(panelModifClass);
        this.add(panelModifPropriete);
        this.add(panelAffichage);
    }
}
