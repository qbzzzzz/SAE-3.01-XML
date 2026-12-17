package application.ihm;

import application.Controleur;
import application.metier.architecture_donnees.*;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;


/*
 * Dessin d'UNE classe UML avec ses trois compartiments (L2.1) :
 *   1) stereotypes, nom, proprietes
 *   2) attributs
 *   3) methodes (et constructeurs)
 *
 * Chaque ligne de membre est un JLabel qui retient le type et l'indice du membre
 * (putClientProperty) : un clic sur la ligne permet de selectionner le membre (M1).
 */
public class PanelClasse extends JPanel
{
	/*=====================*/
	/*===== CONSTANTES =====*/
	/*=====================*/
	private static final Color COULEUR_NOM       = new Color(220, 230, 245);
	private static final Color COULEUR_SELECTION = new Color(255, 230, 150);

	private static final Font  POLICE_NOM        = new Font("SansSerif", Font.BOLD,  13);
	private static final Font  POLICE_MEMBRE     = new Font("SansSerif", Font.PLAIN, 12);

	private static final Border BORDURE_NORMALE  = BorderFactory.createLineBorder(Color.BLACK, 1);
	private static final Border BORDURE_SELECTION= BorderFactory.createLineBorder(Color.BLUE,  3);


	/*=====================*/
	/*===== ATTRIBUTS =====*/
	/*=====================*/
	private final Classe classe;
	private final int    indice;      // indice de la classe dans le projet

	private final JPanel panelNom;
	private final JPanel panelAttributs;
	private final JPanel panelMethodes;

	// Zoom du diagramme : polices et marges sont multipliees par ce facteur
	private final double zoom;
	private final Font   policeNom;
	private final Font   policeMembre;


	/*=========================*/
	/*===== CONSTRUCTEURS =====*/
	/*=========================*/
	public PanelClasse(FrameApplication frmAppli, Classe classe, int indice, double zoom)
	{
		this.classe = classe;
		this.indice = indice;

		this.zoom         = zoom;
		this.policeNom    = PanelClasse.POLICE_NOM   .deriveFont( (float) (PanelClasse.POLICE_NOM   .getSize2D() * zoom) );
		this.policeMembre = PanelClasse.POLICE_MEMBRE.deriveFont( (float) (PanelClasse.POLICE_MEMBRE.getSize2D() * zoom) );

		this.setLayout    ( new BoxLayout(this, BoxLayout.Y_AXIS) );
		this.setBackground( Color.WHITE );
		this.setBorder    ( PanelClasse.BORDURE_NORMALE );

		/*----- Compartiment 1 : le nom -----*/
		this.panelNom = this.creerCompartiment( PanelClasse.COULEUR_NOM );
		this.ajouterContenuNom();
		this.add( this.panelNom );

		/*----- Compartiment 2 : les attributs (L3.1, L3.3) -----*/
		this.panelAttributs = this.creerCompartiment( Color.WHITE );
		this.ajouterContenuAttributs(frmAppli);

		/*----- Compartiment 3 : les methodes (L3.2, L3.3) -----*/
		this.panelMethodes = this.creerCompartiment( Color.WHITE );
		this.ajouterContenuMethodes(frmAppli);

		// La taille de la classe depend de son contenu.
		// On la calcule avec la bordure epaisse de selection : ainsi le texte
		// ne passe pas a la ligne quand la classe est selectionnee.
		// (+8 pixels de marge : le texte est un peu plus large dans l'export PDF)
		this.setBorder( PanelClasse.BORDURE_SELECTION );
		this.setSize( this.getPreferredSize().width + this.aEchelle(8), this.getPreferredSize().height );
		this.setBorder( PanelClasse.BORDURE_NORMALE );
	}

	private void ajouterContenuNom()
	{
		for ( String stereotype : this.classe.getStereotypes() )
			this.panelNom.add( this.creerLigneCentree("«" + stereotype + "»", false, false) );

		this.panelNom.add( this.creerLigneCentree(this.classe.getNom(), true, this.classe.estAbstract()) );

		String proprietes = this.texteProprietesClasse();
		if ( !proprietes.isEmpty() )
			this.panelNom.add( this.creerLigneCentree(proprietes, false, false) );
	}

	private void ajouterContenuAttributs(FrameApplication frmAppli)
	{
		if ( !this.classe.getAfficherAttributs() || !frmAppli.getAfficherAttributs() ) return;

		boolean masque = false;

		for ( int j = 0; j < this.classe.getConstantesEnum().size(); j++ )
			this.ajouterLigne( this.panelAttributs, FrameApplication.CONSTANTE, j,
			                   PanelClasse.texteHtml(this.classe.getConstantesEnum().get(j).getNom(), false, false) );

		for ( int j = 0; j < this.classe.getAttributs().size(); j++ )
		{
			Attribut attribut = this.classe.getAttributs().get(j);

			if ( attribut.estAffiche() )
				this.ajouterLigne( this.panelAttributs, FrameApplication.ATTRIBUT, j,
				                   PanelClasse.texteHtml(PanelClasse.texteAttribut(attribut), attribut.estStatic(), false) );
			else
				masque = true;
		}

		if ( masque ) this.ajouterLigne( this.panelAttributs, null, -1, "..." );

		this.ajouterSeparateur();
		this.add( this.panelAttributs );
	}

	private void ajouterContenuMethodes(FrameApplication frmAppli)
	{
		if ( !this.classe.getAfficherMethodes() || !frmAppli.getAfficherMethodes() ) return;

		boolean masque = false;

		for ( int j = 0; j < this.classe.getConstructeurs().size(); j++ )
			this.ajouterLigne( this.panelMethodes, FrameApplication.CONSTRUCTEUR, j,
			                   PanelClasse.texteHtml(PanelClasse.texteConstructeur(this.classe.getConstructeurs().get(j)), false, false) );

		for ( int j = 0; j < this.classe.getMethodes().size(); j++ )
		{
			Methode methode = this.classe.getMethodes().get(j);

			if ( methode.estAffiche() )
				this.ajouterLigne( this.panelMethodes, FrameApplication.METHODE, j,
				                   PanelClasse.texteHtml(PanelClasse.texteMethode(methode), methode.estStatic(), methode.estAbstract()) );
			else
				masque = true;
		}

		if ( masque ) this.ajouterLigne( this.panelMethodes, null, -1, "..." );

		this.ajouterSeparateur();
		this.add( this.panelMethodes );
	}


	/*===================*/
	/*===== GETTERS =====*/
	/*===================*/
	public int    getIndice()  { return this.indice; }


	/*=====================*/
	/*===== SELECTION =====*/
	/*=====================*/

	// Met en evidence la classe entiere (type CLASSE) ou une ligne de membre
	public void majSelection(String type, int j)
	{
		if ( FrameApplication.CLASSE.equals(type) ) this.setBorder( PanelClasse.BORDURE_SELECTION );
		else                                        this.setBorder( PanelClasse.BORDURE_NORMALE   );

		this.colorierLignes( this.panelAttributs, type, j );
		this.colorierLignes( this.panelMethodes,  type, j );

		this.repaint();
	}

	private void colorierLignes(JPanel compartiment, String type, int j)
	{
		for ( Component composant : compartiment.getComponents() )
		{
			JLabel lbl      = (JLabel) composant;
			String typeLbl  = (String)  lbl.getClientProperty("type");
			Integer indLbl  = (Integer) lbl.getClientProperty("indice");

			boolean estSelectionne = typeLbl != null && typeLbl.equals(type) && indLbl == j;

			lbl.setOpaque( estSelectionne );
			lbl.setBackground( PanelClasse.COULEUR_SELECTION );
		}
	}


	/*==================================*/
	/*===== TEXTES (notation UML) =====*/
	/*==================================*/

	// {abstract}, {leaf}, ... sous le nom de la classe
	private String texteProprietesClasse()
	{
		StringBuilder texte = new StringBuilder();

		if ( this.classe.estAbstract() ) texte.append("abstract, ");
		if ( this.classe.estFinal()    ) texte.append("leaf, ");
		if ( this.classe.estStatic()   ) texte.append("static, ");

		for ( String propriete : this.classe.getProprietes() )
			texte.append(propriete).append(", ");

		if ( texte.length() == 0 ) return "";

		texte.setLength(texte.length() - 2);
		return "{" + texte + "}";
	}

	// - nom : Type [0..*] {frozen}
	public static String texteAttribut(Attribut attribut)
	{
		StringBuilder texte = new StringBuilder(attribut.getVisibilite().getSymbole() + " ");

		for ( String stereotype : attribut.getStereotypes() )
			texte.append("«").append(stereotype).append("» ");

		texte.append(attribut.getNom()).append(" : ").append(attribut.getType());

		if ( !attribut.getMultiplicite().equals("1") )
			texte.append(" [").append(attribut.getMultiplicite()).append("]");

		StringBuilder proprietes = new StringBuilder();
		if ( attribut.estFinal() ) proprietes.append("frozen, ");
		for ( String propriete : attribut.getProprietes() )
			proprietes.append(propriete).append(", ");

		if ( proprietes.length() > 0 )
			texte.append(" {").append(proprietes.substring(0, proprietes.length() - 2)).append("}");

		return texte.toString();
	}

	// + nom(a : int) : Type [0..*]
	public static String texteMethode(Methode methode)
	{
		StringBuilder texte = new StringBuilder(methode.getVisibilite().getSymbole() + " ");

		for ( String stereotype : methode.getStereotypes() )
			texte.append("«").append(stereotype).append("» ");

		texte.append(methode.getNom()).append("(").append(Controleur.texteParametres(methode.getParametres())).append(")");

		if ( !methode.getTypeRetour().equals("void") )
			texte.append(" : ").append(methode.getTypeRetour());

		if ( !methode.getMultiplicite().equals("1") )
			texte.append(" [").append(methode.getMultiplicite()).append("]");

		StringBuilder proprietes = new StringBuilder();
		if ( methode.estFinal() ) proprietes.append("leaf, ");
		for ( String propriete : methode.getProprietes() )
			proprietes.append(propriete).append(", ");

		if ( proprietes.length() > 0 )
			texte.append(" {").append(proprietes.substring(0, proprietes.length() - 2)).append("}");

		return texte.toString();
	}

	public static String texteConstructeur(Constructeur constructeur)
	{
		return constructeur.getVisibilite().getSymbole() + " " + constructeur.getNom()
		       + "(" + Controleur.texteParametres(constructeur.getParametres()) + ")";
	}

	// Texte HTML : souligne si static, italique si abstract (notation UML)
	public static String texteHtml(String texte, boolean souligne, boolean italique)
	{
		// Les caracteres < > & ont un sens en HTML (ex : List<String>)
		texte = texte.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");

		if ( souligne ) texte = "<u>" + texte + "</u>";
		if ( italique ) texte = "<i>" + texte + "</i>";

		return "<html>" + texte + "</html>";
	}


	/*============================*/
	/*===== METHODES PRIVEES =====*/
	/*============================*/
	// Taille d'origine multipliee par le zoom
	private int aEchelle(int valeur)
	{
		return (int) Math.round( valeur * this.zoom );
	}

	private JPanel creerCompartiment(Color couleur)
	{
		JPanel compartiment = new JPanel();

		compartiment.setLayout    ( new BoxLayout(compartiment, BoxLayout.Y_AXIS) );
		compartiment.setBackground( couleur );
		compartiment.setBorder    ( BorderFactory.createEmptyBorder(this.aEchelle(4), this.aEchelle(6), this.aEchelle(4), this.aEchelle(6)) );
		compartiment.setAlignmentX( Component.LEFT_ALIGNMENT );

		return compartiment;
	}

	// Ligne du compartiment du nom (centree)
	private JLabel creerLigneCentree(String texte, boolean gras, boolean italique)
	{
		JLabel lbl = new JLabel(PanelClasse.texteHtml(texte, false, italique));

		if ( gras ) lbl.setFont( this.policeNom    );
		else        lbl.setFont( this.policeMembre );

		lbl.setMaximumSize        ( new Dimension(Integer.MAX_VALUE, lbl.getPreferredSize().height) );
		lbl.setHorizontalAlignment( SwingConstants.CENTER );

		return lbl;
	}

	// Ligne d'un membre : on retient son type et son indice pour la selection
	private void ajouterLigne(JPanel compartiment, String type, int j, String texte)
	{
		JLabel lbl = new JLabel(texte);

		lbl.setFont      ( this.policeMembre );
		lbl.setAlignmentX( Component.LEFT_ALIGNMENT );

		lbl.putClientProperty( "type",   type );
		lbl.putClientProperty( "indice", j    );

		compartiment.add( lbl );
	}

	private void ajouterSeparateur()
	{
		JPanel ligne = new JPanel();

		ligne.setBackground   ( Color.BLACK                         );
		ligne.setAlignmentX   ( Component.LEFT_ALIGNMENT            );
		ligne.setPreferredSize( new Dimension(1, 1)                 );
		ligne.setMaximumSize  ( new Dimension(Integer.MAX_VALUE, 1) );

		this.add( ligne );
	}
}
