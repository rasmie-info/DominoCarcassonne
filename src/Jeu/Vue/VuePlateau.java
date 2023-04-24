package Jeu.Vue;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import Jeu.Controleur.Partie;
import Jeu.Modele.Plateau;
import Jeu.Modele.Tuile;

/**
 * Affiche le plateau. Les cases où la tuile courante peut aller sont surlignées en vert
 * Clic gauche : poser la tuile. Clic droit : la tourner
 */
public class VuePlateau extends JPanel {

    public static final int TAILLE = 90; // taille d'une case en pixels

    private final Partie partie;
    private final FenetrePartie fenetre;
    private Point survol = null;          // case sous la souris
    private boolean afficherAide = true;

    public VuePlateau(Partie partie, FenetrePartie fenetre) {
        this.partie = partie;
        this.fenetre = fenetre;
        boolean domino = partie.getNomDuJeu().equals("Domino");
        setBackground(domino ? new Color(35, 90, 60) : new Color(60, 85, 45));

        // Souris : survol pour l'aperçu, clic pour jouer
        MouseAdapter souris = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                survol = caseSous(e.getX(), e.getY());
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                survol = null;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                Point c = caseSous(e.getX(), e.getY());
                if (SwingUtilities.isRightMouseButton(e)) fenetre.clicTourner();
                else fenetre.clicCase(c.x, c.y);
            }
        };
        addMouseListener(souris);
        addMouseMotionListener(souris);
    }

    public void setAfficherAide(boolean b) {
        afficherAide = b;
        repaint();
    }

    // Zone affichee : les tuiles posées + une case vide tout autour
    private int x0() { return partie.getPlateau().getMinX() - 1; }
    private int y0() { return partie.getPlateau().getMinY() - 1; }

    // Decalage pour centrer le plateau qnd la fenetre est plus grande que lui
    private int ox() { return Math.max(0, (getWidth() - getPreferredSize().width) / 2); }
    private int oy() { return Math.max(0, (getHeight() - getPreferredSize().height) / 2); }

    // Position en pixels d'une case du plateau
    private int px(int x) { return ox() + (x - x0()) * TAILLE; }
    private int py(int y) { return oy() + (y - y0()) * TAILLE; }

    private Point caseSous(int sx, int sy) {
        return new Point(Math.floorDiv(sx - ox(), TAILLE) + x0(), Math.floorDiv(sy - oy(), TAILLE) + y0());
    }

    @Override
    public Dimension getPreferredSize() {
        Plateau p = partie.getPlateau();
        return new Dimension((p.getMaxX() - p.getMinX() + 3) * TAILLE, (p.getMaxY() - p.getMinY() + 3) * TAILLE);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        Plateau p = partie.getPlateau();
        Tuile courante = partie.getTuileCourante();
        boolean humain = !partie.estFinie() && !partie.getJoueurCourant().estIA();

        // Quadrillage leger
        g.setColor(new Color(255, 255, 255, 25));
        for (int x = ox() % TAILLE; x <= getWidth(); x += TAILLE) g.drawLine(x, 0, x, getHeight());
        for (int y = oy() % TAILLE; y <= getHeight(); y += TAILLE) g.drawLine(0, y, getWidth(), y);

        // Tuiles deja posees
        for (int y = p.getMinY(); y <= p.getMaxY(); y++) {
            for (int x = p.getMinX(); x <= p.getMaxX(); x++) {
                Tuile t = p.get(x, y);
                if (t != null) DessinTuile.dessiner(g, t, px(x), py(y), TAILLE);
            }
        }

        if (!humain || courante == null) return;

        // Cases où la tuile peut aller
        List<Point> places = p.placesPossibles(courante);
        if (afficherAide) {
            g.setStroke(new BasicStroke(3));
            for (Point c : places) {
                int cx = px(c.x), cy = py(c.y);
                g.setColor(new Color(120, 255, 120, 70));
                g.fillRect(cx + 4, cy + 4, TAILLE - 8, TAILLE - 8);
                g.setColor(new Color(120, 255, 120, 200));
                g.drawRect(cx + 4, cy + 4, TAILLE - 8, TAILLE - 8);
            }
        }

        // Aperçu transparent de la tuile sous la souris (rouge si interdit)
        if (survol != null && p.get(survol.x, survol.y) == null) {
            int sx = px(survol.x), sy = py(survol.y);
            Composite avant = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
            DessinTuile.dessiner(g, courante, sx, sy, TAILLE);
            g.setComposite(avant);
            if (!places.contains(survol)) {
                g.setColor(new Color(220, 40, 40, 90));
                g.fillRect(sx, sy, TAILLE, TAILLE);
            }
        }
    }
}
