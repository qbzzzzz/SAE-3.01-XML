
package application.ihm;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;

import application.Controleur;
import application.metier.architecture_donnees.*;
import application.metier.architecture_donnees.enums.*;


public class PanelDiagramme extends JPanel
{
    private static final double ZOOM_MIN = 0.30;
    private static final double ZOOM_MAX = 3.00;
    private static final double ZOOM_PAS = 0.10;

    private PanelClasse classeSelectionnee;

    private double zoom = 1.0;

    private int decalageX;
    private int decalageY;

    private MouseAdapter souris;
    private Projet projet;

    private boolean modeRelier = false;
    private String nomRelation;
    private TypeRelation typeRelation;
    private PanelClasse classeDepartRelation;
    private Controleur ctrlRelation;


    /*=========================*/
    /*===== CONSTRUCTEUR =======*/
    /*=========================*/

    public PanelDiagramme()
    {
        this.setLayout(null);
        this.setBackground(new Color(240, 242, 245));
        this.setPreferredSize(new Dimension(1200, 800));

        this.classeSelectionnee = null;

        this.souris = new MouseAdapter()
        {
            @Override
            public void mousePressed(MouseEvent e)
            {
                if (PanelDiagramme.this.modeRelier)
                {
                    PanelDiagramme.this.traiterClicRelation(
                        PanelDiagramme.this.trouverPanelClasse(e.getComponent())
                    );
                    return;
                }

                PanelClasse classe =
                    PanelDiagramme.this.trouverPanelClasse(e.getComponent());

                // Clic sur une zone vide
                if (classe == null)
                {
                    PanelDiagramme.this.selectionnerClasse(null);
                    return;
                }

                PanelDiagramme.this.selectionnerClasse(classe);

                Point p = SwingUtilities.convertPoint(
                    e.getComponent(),
                    e.getPoint(),
                    PanelDiagramme.this
                );

                PanelDiagramme.this.decalageX = p.x - classe.getX();
                PanelDiagramme.this.decalageY = p.y - classe.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e)
            {
                if (PanelDiagramme.this.modeRelier)
                    return;

                PanelClasse classe =
                    PanelDiagramme.this.trouverPanelClasse(e.getComponent());

                if (classe == null)
                    return;

                Point p = SwingUtilities.convertPoint(
                    e.getComponent(),
                    e.getPoint(),
                    PanelDiagramme.this
                );

                int x = p.x - PanelDiagramme.this.decalageX;
                int y = p.y - PanelDiagramme.this.decalageY;

                if (x < 0) x = 0;
                if (y < 0) y = 0;

                PanelDiagramme.this.deplacerClasse(classe, x, y);
                PanelDiagramme.this.agrandirSiBesoin(classe);
            }
        };

        // Permet de détecter les clics sur le fond du diagramme
        this.addMouseListener(this.souris);
        this.addMouseMotionListener(this.souris);

        // Ctrl + molette : zoom centré sur le curseur, sinon défilement normal
        this.addMouseWheelListener(new MouseWheelListener()
        {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e)
            {
                if (!e.isControlDown())
                {
                    PanelDiagramme.this.transmettreAuDefilement(e);
                    return;
                }

                if (e.getWheelRotation() < 0)
                    PanelDiagramme.this.zoomer(PanelDiagramme.this.zoom + ZOOM_PAS, e.getPoint());

                if (e.getWheelRotation() > 0)
                    PanelDiagramme.this.zoomer(PanelDiagramme.this.zoom - ZOOM_PAS, e.getPoint());
            }
        });

        // Ctrl + 0 : retour à 100 %
        Action actionReset = new AbstractAction()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                PanelDiagramme.this.reinitialiserZoom();
            }
        };

        this.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_0, InputEvent.CTRL_DOWN_MASK), "zoomReset");
        this.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0, InputEvent.CTRL_DOWN_MASK), "zoomReset");
        this.getActionMap().put("zoomReset", actionReset);
    }


    /*===================*/
    /*===== GETTERS =====*/
    /*===================*/

    public PanelClasse getClasseSelectionnee()
    {
        return this.classeSelectionnee;
    }

    public double getZoom()
    {
        return this.zoom;
    }

    public int getIndiceClasse(PanelClasse classe)
    {
        if (this.projet == null || classe == null)
            return -1;

        return this.projet.getClasses().indexOf(classe.getClasse());
    }


    /*==================*/
    /*===== ZOOM =======*/
    /*==================*/

    public void zoomAvant()
    {
        this.zoomer(this.zoom + ZOOM_PAS, this.centreVisible());
    }

    public void zoomArriere()
    {
        this.zoomer(this.zoom - ZOOM_PAS, this.centreVisible());
    }

    public void reinitialiserZoom()
    {
        this.zoomer(1.0, this.centreVisible());
    }


    // Change le zoom ; "ancre" est le point (en pixels du diagramme) qui reste sous le curseur
    private void zoomer(double nouveauZoom, Point ancre)
    {
        nouveauZoom = Math.max(ZOOM_MIN, Math.min(ZOOM_MAX, nouveauZoom));
        nouveauZoom = Math.round(nouveauZoom * 100) / 100.0;

        if (nouveauZoom == this.zoom)
            return;

        double rapport = nouveauZoom / this.zoom;

        this.zoom = nouveauZoom;

        for (Component composant : this.getComponents())
        {
            if (composant instanceof PanelClasse)
            {
                PanelClasse panel = (PanelClasse) composant;

                int x = (int) Math.round(panel.getX() * rapport);
                int y = (int) Math.round(panel.getY() * rapport);

                panel.setZoom(this.zoom);
                panel.setLocation(x, y);
            }
        }

        this.majTaillePreferee();

        // Garde le point visé au même endroit à l'écran
        if (ancre != null && this.getParent() instanceof JViewport)
        {
            JViewport vue = (JViewport) this.getParent();
            Point     pos = vue.getViewPosition();

            int x = (int) Math.round(ancre.x * rapport) - (ancre.x - pos.x);
            int y = (int) Math.round(ancre.y * rapport) - (ancre.y - pos.y);

            vue.setViewPosition(new Point(Math.max(0, x), Math.max(0, y)));
        }

        this.revalidate();
        this.repaint();
    }


    // Taille d'origine multipliée par le zoom
    private int echelle(int valeur)
    {
        return (int) Math.round(valeur * this.zoom);
    }


    // Recalcule la taille du diagramme pour contenir toutes les classes
    private void majTaillePreferee()
    {
        int largeur = this.echelle(1200);
        int hauteur = this.echelle(800);

        for (Component composant : this.getComponents())
        {
            if (composant instanceof PanelClasse)
            {
                largeur = Math.max(largeur, composant.getX() + composant.getWidth()  + 50);
                hauteur = Math.max(hauteur, composant.getY() + composant.getHeight() + 50);
            }
        }

        Dimension taille = new Dimension(largeur, hauteur);

        this.setPreferredSize(taille);
        this.setSize(taille);
    }


    // Centre de la zone actuellement visible (null si pas dans un JScrollPane)
    private Point centreVisible()
    {
        if (!(this.getParent() instanceof JViewport))
            return null;

        JViewport vue = (JViewport) this.getParent();
        Point     pos = vue.getViewPosition();

        return new Point(pos.x + vue.getWidth() / 2, pos.y + vue.getHeight() / 2);
    }


    // Sans Ctrl, la molette doit continuer à faire défiler le JScrollPane
    private void transmettreAuDefilement(MouseWheelEvent e)
    {
        Container parent = this.getParent();

        if (parent == null)
            return;

        parent.dispatchEvent(SwingUtilities.convertMouseEvent(this, e, parent));
    }


    /*=====================*/
    /*===== AFFICHAGE =====*/
    /*=====================*/

    public void afficherProjet(Projet projet)
    {
        this.removeAll();

        this.classeSelectionnee = null;
        this.projet = projet;

        this.actualiserVisibiliteProprietes();

        int x = this.echelle(20);
        int y = this.echelle(20);
        int hauteurMax = 0;
        int nb = 0;

        for (Classe c : projet.getClasses())
        {
            PanelClasse panel = this.creerPanelClasse(c);
            this.ajouterClasse(panel, x, y);

            x = x + panel.getLargeur() + this.echelle(120);

            if (panel.getHeight() > hauteurMax)
                hauteurMax = panel.getHeight();

            nb++;

            if (nb % 3 == 0)
            {
                x = this.echelle(20);
                y = y + hauteurMax + this.echelle(80);
                hauteurMax = 0;
            }
        }

        this.revalidate();
        this.repaint();
    }


    private PanelClasse creerPanelClasse(Classe c)
    {
        String titre = c.getNom();

        if (c.getDeclaration() == Declaration.INTERFACE)
            titre = "<<interface>> " + titre;

        if (c.getDeclaration() == Declaration.ENUM)
            titre = "<<enumeration>> " + titre;

        if (c.estAbstraite())
            titre = titre + " {abstract}";

        PanelClasse panel = new PanelClasse(titre);
        panel.setClasse(c);
        panel.setZoom(this.zoom);

        for (ConstanteEnum ce : c.getConstantesEnum())
            panel.ajouterAttribut(ce.getNom());

        for (Attribut a : c.getAttributs())
        {
            String symbole = a.getVisibilite() != null
                ? a.getVisibilite().getSymbole() : "";

            String texte = symbole + " " + a.getNom() + " : " + a.getType();

            if (a.estStatic()) texte += " {static}";
            if (a.estFinal()) texte += " {frozen}";

            panel.ajouterAttribut(texte);
        }

        for (Constructeur constructeur : c.getConstructeurs())
        {
            String parametres = "";

            for (Variable v : constructeur.getParametres())
            {
                if (!parametres.isEmpty())
                    parametres += ", ";

                parametres += v.getNom() + " : " + v.getType();
            }

            String symbole = constructeur.getVisibilite() != null
                ? constructeur.getVisibilite().getSymbole() : "";

            String texte = symbole + " " + constructeur.getNom()
                + "(" + parametres + ")";

            panel.ajouterMethode(texte);
        }

        for (Methode m : c.getMethodes())
        {
            String symbole = m.getVisibilite() != null
                ? m.getVisibilite().getSymbole() : "";

            String texte = symbole + " " + m.getNom()
                + "(" + m.getParametre() + ")";

            if (m.getTypeRetour() != null && !m.getTypeRetour().equals("void"))
                texte += " : " + m.getTypeRetour();

            if (m.estStatic()) texte += " {static}";
            if (m.estAbstraite()) texte += " {abstract}";

            panel.ajouterMethode(texte);
        }

        return panel;
    }


    public PanelClasse ajouterClasseDuProjet(Classe classe, int x, int y)
    {
        PanelClasse panel = this.creerPanelClasse(classe);
        this.ajouterClasse(panel, x, y);

        return panel;
    }


    /*===============================*/
    /*===== GESTION DES CLASSES =====*/
    /*===============================*/

    public void ajouterClasse(PanelClasse classe, int x, int y)
    {
        Dimension taille = classe.getPreferredSize();

        Rectangle zone = new Rectangle(
            x, y, taille.width, taille.height
        );

        while (!this.zoneLibre(zone, null))
            zone.y += 20;

        classe.setBounds(zone.x, zone.y, zone.width, zone.height);
        classe.putClientProperty("bordureInitiale", classe.getBorder());

        this.add(classe);
        this.ajouterEcouteurClic(classe);

        this.revalidate();
        this.repaint();
    }


    public void selectionnerClasse(PanelClasse classe)
    {
        if (this.classeSelectionnee != null)
        {
            Border ancienneBordure =
                (Border) this.classeSelectionnee.getClientProperty("bordureInitiale");

            this.classeSelectionnee.setBorder(ancienneBordure);
        }

        this.classeSelectionnee = classe;

        if (classe != null)
            classe.setBorder(new LineBorder(Color.BLUE, 3));

        this.actualiserVisibiliteProprietes();

        this.repaint();
    }


    public void deplacerClasse(PanelClasse classe, int x, int y)
    {
        if (classe.getParent() == this)
        {
            Rectangle zone = classe.getBounds();

            int pasX = Integer.compare(x, zone.x);
            int pasY = Integer.compare(y, zone.y);

            while (zone.x != x)
            {
                zone.x += pasX;

                if (!this.zoneLibre(zone, classe))
                {
                    zone.x -= pasX;
                    break;
                }
            }

            while (zone.y != y)
            {
                zone.y += pasY;

                if (!this.zoneLibre(zone, classe))
                {
                    zone.y -= pasY;
                    break;
                }
            }

            classe.setLocation(zone.x, zone.y);

            this.revalidate();
            this.repaint();
        }
    }


    public void supprimerClasse(PanelClasse classe)
    {
        if (classe == this.classeSelectionnee)
            this.selectionnerClasse(null);

        if (classe.getParent() == this)
        {
            this.remove(classe);
            this.revalidate();
            this.repaint();
        }
    }


    public void actualiserClasse(PanelClasse ancienne)
    {
        if (ancienne == null || ancienne.getParent() != this)
            return;

        Classe classe = ancienne.getClasse();
        Rectangle position = ancienne.getBounds();

        boolean etaitSelectionnee =
            (ancienne == this.classeSelectionnee);

        this.remove(ancienne);

        PanelClasse nouveau = this.creerPanelClasse(classe);

        nouveau.setBounds(position);
        nouveau.putClientProperty("bordureInitiale", nouveau.getBorder());

        this.add(nouveau);
        this.ajouterEcouteurClic(nouveau);

        if (etaitSelectionnee)
        {
            this.classeSelectionnee = null;
            this.selectionnerClasse(nouveau);
        }

        this.revalidate();
        this.repaint();
    }


    /*==========================================*/
    /*===== AFFICHAGE DU PANNEAU PROPRIETES =====*/
    /*==========================================*/

    private void actualiserVisibiliteProprietes()
    {
        Container fenetre = SwingUtilities.getWindowAncestor(this);

        if (fenetre == null)
            return;

        PanelPropriete panel = this.trouverPanelPropriete(fenetre);

        if (panel != null)
        {
            panel.setVisible(this.classeSelectionnee != null);

            panel.getParent().revalidate();
            panel.getParent().repaint();
        }
    }


    private PanelPropriete trouverPanelPropriete(Container conteneur)
    {
        for (Component composant : conteneur.getComponents())
        {
            if (composant instanceof PanelPropriete)
                return (PanelPropriete) composant;

            if (composant instanceof Container)
            {
                PanelPropriete resultat =
                    this.trouverPanelPropriete((Container) composant);

                if (resultat != null)
                    return resultat;
            }
        }

        return null;
    }


    /*============================*/
    /*===== METHODES PRIVEES =====*/
    /*============================*/

    private void ajouterEcouteurClic(Component composant)
    {
        composant.addMouseListener(this.souris);
        composant.addMouseMotionListener(this.souris);

        if (composant instanceof Container)
        {
            Container conteneur = (Container) composant;

            for (Component enfant : conteneur.getComponents())
                this.ajouterEcouteurClic(enfant);
        }
    }


    private PanelClasse trouverPanelClasse(Component composant)
    {
        Component element = composant;

        while (element != null && !(element instanceof PanelClasse))
            element = element.getParent();

        return (PanelClasse) element;
    }


    private void agrandirSiBesoin(PanelClasse classe)
    {
        int largeur = this.getPreferredSize().width;
        int hauteur = this.getPreferredSize().height;

        if (classe.getX() + classe.getWidth() + 50 > largeur)
            largeur = classe.getX() + classe.getWidth() + 50;

        if (classe.getY() + classe.getHeight() + 50 > hauteur)
            hauteur = classe.getY() + classe.getHeight() + 50;

        this.setPreferredSize(new Dimension(largeur, hauteur));
        this.revalidate();
    }


    private PanelClasse trouverPanel(Classe classe)
    {
        for (Component composant : this.getComponents())
        {
            if (composant instanceof PanelClasse)
            {
                PanelClasse panel = (PanelClasse) composant;

                if (panel.getClasse() == classe)
                    return panel;
            }
        }

        return null;
    }


    private boolean zoneLibre(Rectangle zone, PanelClasse classeIgnoree)
    {
        for (Component composant : this.getComponents())
        {
            if (composant instanceof PanelClasse && composant != classeIgnoree)
            {
                if (zone.intersects(composant.getBounds()))
                    return false;
            }
        }

        return true;
    }


    private Point pointBordure(PanelClasse classe, PanelClasse autre)
    {
        double centreX = classe.getX() + classe.getWidth() / 2.0;
        double centreY = classe.getY() + classe.getHeight() / 2.0;

        double dx = autre.getX() + autre.getWidth() / 2.0 - centreX;
        double dy = autre.getY() + autre.getHeight() / 2.0 - centreY;

        if (dx == 0 && dy == 0)
            return new Point((int) centreX, (int) centreY);

        double facteur = 1.0 / Math.max(
            Math.abs(dx) / (classe.getWidth() / 2.0),
            Math.abs(dy) / (classe.getHeight() / 2.0)
        );

        return new Point(
            (int) Math.round(centreX + dx * facteur),
            (int) Math.round(centreY + dy * facteur)
        );
    }


    /*================================*/
    /*===== DESSIN DES RELATIONS =====*/
    /*================================*/

    public void activerModeRelier(String nomRelation, TypeRelation type, Controleur ctrl)
    {
        this.modeRelier = true;
        this.nomRelation = nomRelation;
        this.typeRelation = type;
        this.classeDepartRelation = null;
        this.ctrlRelation = ctrl;
    }


    private void traiterClicRelation(PanelClasse classe)
    {
        if (classe == null)
            return;

        if (this.classeDepartRelation == null)
        {
            this.classeDepartRelation = classe;
            this.selectionnerClasse(classe);
            return;
        }

        int indiceDepart = this.getIndiceClasse(this.classeDepartRelation);
        int indiceArrivee = this.getIndiceClasse(classe);

        if (indiceDepart == -1 || indiceArrivee == -1)
        {
            this.annulerModeRelier();
            return;
        }

        this.ctrlRelation.ajouterRelation();

        int indiceRelation = this.ctrlRelation.getNbRelations() - 1;

        this.ctrlRelation.setNomRelation(indiceRelation, this.nomRelation);
        this.ctrlRelation.setTypeRelation(indiceRelation, this.typeRelation);
        this.ctrlRelation.setClasseDepartRelation(indiceRelation, indiceDepart);
        this.ctrlRelation.setClasseArriveeRelation(indiceRelation, indiceArrivee);

        this.selectionnerClasse(classe);
        this.annulerModeRelier();

        this.repaint();
    }


    private void annulerModeRelier()
    {
        this.modeRelier = false;
        this.nomRelation = null;
        this.typeRelation = null;
        this.classeDepartRelation = null;
        this.ctrlRelation = null;
    }


    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        if (this.projet == null)
            return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(g2.getFont().deriveFont((float) (g2.getFont().getSize2D() * this.zoom)));

        for (Relation r : this.projet.getRelations())
        {
            PanelClasse depart = this.trouverPanel(r.getClasseDepart());
            PanelClasse arrivee = this.trouverPanel(r.getClasseArrivee());
            TypeRelation type = r.getType();

            if (depart == null || arrivee == null || type == null)
                continue;

            Point[] points;

            if (depart == arrivee)
            {
                int ecart = this.echelle(30);
                int x = depart.getX() + depart.getWidth();
                int y1 = depart.getY() + depart.getHeight() / 3;
                int y2 = depart.getY() + depart.getHeight() * 2 / 3;

                points = new Point[] {
                    new Point(x, y1),
                    new Point(x + ecart, y1),
                    new Point(x + ecart, y2),
                    new Point(x, y2)
                };
            }
            else
            {
                points = new Point[] {
                    this.pointBordure(depart, arrivee),
                    this.pointBordure(arrivee, depart)
                };
            }

            for (int i = 0; i < points.length - 1; i++)
            {
                this.dessinerSegment(
                    g2, type, points[i], points[i + 1],
                    i == points.length - 2
                );
            }

            String nom = r.getNom();

            if (nom != null && !nom.isEmpty())
            {
                int x = (points[0].x + points[1].x) / 2;
                int y = (points[0].y + points[1].y) / 2;

                if (depart == arrivee)
                {
                    x = points[1].x + 5;
                    y = (points[1].y + points[2].y) / 2;
                }
                else
                {
                    x -= g2.getFontMetrics().stringWidth(nom) / 2;
                    y -= 5;
                }

                g2.drawString(nom, x, y);
            }
        }

        g2.dispose();
    }


    private void dessinerSegment(
        Graphics2D g,
        TypeRelation type,
        Point depart,
        Point arrivee,
        boolean symbole
    )
    {
        double dx = arrivee.x - depart.x;
        double dy = arrivee.y - depart.y;

        int longueur = (int) Math.round(Math.hypot(dx, dy));

        if (longueur == 0)
            return;

        Graphics2D g2 = (Graphics2D) g.create();

        g2.translate(depart.x, depart.y);
        g2.rotate(Math.atan2(dy, dx));

        int taille = Math.min(this.echelle(16), longueur);
        int demi = Math.min(this.echelle(7), taille / 2);

        boolean triangle = symbole &&
            (type == TypeRelation.HERITAGE ||
             type == TypeRelation.IMPLEMENTATION);

        int fin = triangle ? longueur - taille : longueur;

        if (type == TypeRelation.IMPLEMENTATION)
        {
            g2.setStroke(new BasicStroke(
                1,
                BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER,
                10,
                new float[] {6, 4},
                0
            ));
        }

        g2.drawLine(0, 0, fin, 0);

        if (triangle)
        {
            g2.setStroke(new BasicStroke(1));

            g2.drawPolygon(
                new int[] {longueur, longueur - taille, longueur - taille},
                new int[] {0, -demi, demi},
                3
            );
        }

        g2.dispose();
    }
}
