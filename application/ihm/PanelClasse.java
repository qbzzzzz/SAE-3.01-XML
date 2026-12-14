package application.ihm;

import application.metier.architecture_donnees.Classe;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;


public class PanelClasse extends JPanel
{
	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private final JPanel panelNom;
	private final JPanel panelAttributs;
	private final JPanel panelMethodes;

	private int    largeur;
	private Classe classe;
	private double zoom = 1.0;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelClasse(String nom)
	{
		this.setLayout( new BoxLayout(this, BoxLayout.Y_AXIS) );
		this.setBackground( Color.WHITE );

		this.setBorder( BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(Color.BLACK, 1),
			BorderFactory.createEmptyBorder(3, 3, 3, 3)
		) );

		// Panneau du nom
		this.panelNom = new JPanel();
		this.panelNom.setBackground( new Color(220, 230, 245)                 );
		this.panelNom.setLayout    ( new BoxLayout(this.panelNom, BoxLayout.Y_AXIS) );
		this.panelNom.setAlignmentX( Component.LEFT_ALIGNMENT                 );

		JLabel lblNom = new JLabel(nom, SwingConstants.CENTER);
		lblNom.setFont      ( new Font("Monospaced", Font.BOLD, 13) );
		lblNom.setAlignmentX( Component.CENTER_ALIGNMENT         );
		lblNom.putClientProperty( "tailleBase", 13 );

		this.panelNom.add( lblNom );

		// Panneau des attributs
		this.panelAttributs = new JPanel();
		this.panelAttributs.setBackground( Color.WHITE                                         );
		this.panelAttributs.setLayout    ( new BoxLayout(this.panelAttributs, BoxLayout.Y_AXIS) );
		this.panelAttributs.setAlignmentX( Component.LEFT_ALIGNMENT                            );

		// Panneau des méthodes
		this.panelMethodes = new JPanel();
		this.panelMethodes.setBackground( Color.WHITE                                        );
		this.panelMethodes.setLayout    ( new BoxLayout(this.panelMethodes, BoxLayout.Y_AXIS) );
		this.panelMethodes.setAlignmentX( Component.LEFT_ALIGNMENT                           );

		// Ajout des panneaux et séparateurs
		this.add( this.panelNom          );
		this.add( this.creerSeparateur() );
		this.add( this.panelAttributs    );
		this.add( this.creerSeparateur() );
		this.add( this.panelMethodes     );

		this.actualiser();
	}


	/*===== GETTERS =====*/
	public Classe getClasse()  { return this.classe;  }
	public int    getLargeur() { return this.largeur; }

	public String getNom()
	{
		return this.panelNom.getComponent(0) instanceof JLabel ? ((JLabel) this.panelNom.getComponent(0)).getText() : "";
	}


	/*===== SETTERS =====*/
	public void setClasse(Classe classe) { this.classe = classe; }

	// Change l'échelle d'affichage de la classe (1.0 = 100 %)
	public void setZoom(double zoom)
	{
		this.zoom = zoom;

		this.majPolices( this.panelNom       );
		this.majPolices( this.panelAttributs );
		this.majPolices( this.panelMethodes  );

		this.actualiser();
	}


	/*====================*/
	/*===== METHODES =====*/
	/*====================*/

	// Applique l'échelle à la police de chaque libellé du panneau
	private void majPolices(JPanel panneau)
	{
		for ( Component composant : panneau.getComponents() )
		{
			if ( composant instanceof JLabel )
			{
				JLabel lbl  = (JLabel) composant;
				Object base = lbl.getClientProperty("tailleBase");

				if ( base instanceof Integer )
					lbl.setFont( lbl.getFont().deriveFont( (float) ((Integer) base * this.zoom) ) );
			}
		}
	}

	// Taille d'origine multipliée par le zoom
	private int echelle(int valeur)
	{
		return (int) Math.round( valeur * this.zoom );
	}

	// Créer un séparateur fin
	private JPanel creerSeparateur()
	{
		JPanel ligne = new JPanel();

		ligne.setBackground   ( Color.LIGHT_GRAY                   );
		ligne.setAlignmentX   ( LEFT_ALIGNMENT                     );
		ligne.setPreferredSize( new Dimension(1, 1)                );
		ligne.setMinimumSize  ( new Dimension(1, 1)                );
		ligne.setMaximumSize  ( new Dimension(Integer.MAX_VALUE, 1) );

		return ligne;
	}

	// Ajouter un attribut
	public void ajouterAttribut(String attribut)
	{
		JLabel lbl = new JLabel(attribut);
		lbl.setFont      ( new Font("Monospaced", Font.PLAIN, 11).deriveFont( (float) (11 * this.zoom) ) );
		lbl.setAlignmentX( Component.LEFT_ALIGNMENT             );
		lbl.putClientProperty( "tailleBase", 11 );

		this.panelAttributs.add( lbl );
		this.actualiser();
	}

	// Ajouter une méthode
	public void ajouterMethode(String methode)
	{
		JLabel lbl = new JLabel(methode);
		lbl.setFont      ( new Font("Monospaced", Font.PLAIN, 11).deriveFont( (float) (11 * this.zoom) ) );
		lbl.setAlignmentX( Component.LEFT_ALIGNMENT             );
		lbl.putClientProperty( "tailleBase", 11 );

		this.panelMethodes.add( lbl );
		this.actualiser();
	}

	// Actualiser les dimensions de la classe
	public void actualiser()
	{
		int largeurMax = this.echelle(120);

		// Largeur du nom
		for ( Component composant : this.panelNom.getComponents() )
		{
			largeurMax = Math.max( largeurMax, composant.getPreferredSize().width + this.echelle(20) );
		}

		// Largeur des attributs
		for ( Component composant : this.panelAttributs.getComponents() )
		{
			largeurMax = Math.max( largeurMax, composant.getPreferredSize().width + this.echelle(20) );
		}

		// Largeur des méthodes
		for ( Component composant : this.panelMethodes.getComponents() )
		{
			largeurMax = Math.max( largeurMax, composant.getPreferredSize().width + this.echelle(20) );
		}

		this.largeur = largeurMax;

		// Hauteur des panneaux
		int hauteurNom       = this.echelle(30);
		int hauteurAttributs = this.panelAttributs.getLayout().preferredLayoutSize(this.panelAttributs).height + this.echelle(10);
		int hauteurMethodes  = this.panelMethodes .getLayout().preferredLayoutSize(this.panelMethodes) .height + this.echelle(10);

		// Dimensions des panneaux
		Dimension tailleNom       = new Dimension(largeurMax, hauteurNom);
		Dimension tailleAttributs = new Dimension(largeurMax, hauteurAttributs);
		Dimension tailleMethodes  = new Dimension(largeurMax, hauteurMethodes);

		this.panelNom.setPreferredSize( tailleNom );
		this.panelNom.setMinimumSize  ( tailleNom );
		this.panelNom.setMaximumSize  ( tailleNom );

		this.panelAttributs.setPreferredSize( tailleAttributs );
		this.panelAttributs.setMinimumSize  ( tailleAttributs );
		this.panelAttributs.setMaximumSize  ( tailleAttributs );

		this.panelMethodes.setPreferredSize( tailleMethodes );
		this.panelMethodes.setMinimumSize  ( tailleMethodes );
		this.panelMethodes.setMaximumSize  ( tailleMethodes );

		// Dimensions de la classe
		int hauteur = hauteurNom + hauteurAttributs + hauteurMethodes + 12;

		Dimension tailleClasse = new Dimension(largeurMax + 6, hauteur + 6);

		this.setPreferredSize( tailleClasse );
		this.setMinimumSize  ( tailleClasse );
		this.setMaximumSize  ( tailleClasse );
		this.setSize         ( tailleClasse );

		this.revalidate();
		this.repaint();
	}
}
