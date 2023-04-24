package Jeu.Vue;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import Jeu.Modele.Tuile;
import Jeu.Modele.TuileCarcassonne;
import Jeu.Modele.TuileDomino;

//Dessine une tuile (domino ou Carcassonne) dans un carré de taille donnée
public class DessinTuile {

    // Une couleur par chiffre pour reperer plus facilement les côtés identiques
    private static final Color[] COULEURS = {
            new Color(120, 120, 120), new Color(200, 60, 60), new Color(50, 110, 200),
            new Color(40, 150, 70), new Color(230, 140, 20) };

    private static final Map<String, BufferedImage> cache = new HashMap<>();

    // Charge une img du dossier Ressources/Images
    public static BufferedImage image(String nomFichier) {
        if (!cache.containsKey(nomFichier)) {
            BufferedImage img = null;
            try {
                URL url = DessinTuile.class.getResource("/Ressources/Images/" + nomFichier);
                if (url != null) img = ImageIO.read(url);
            } catch (IOException e) {
                System.err.println("Image introuvable : " + nomFichier);
            }
            cache.put(nomFichier, img);
        }
        return cache.get(nomFichier);
    }

    public static void dessiner(Graphics2D g, Tuile t, int x, int y, int taille) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (t instanceof TuileDomino) dessinerDomino(g, (TuileDomino) t, x, y, taille);
        else if (t instanceof TuileCarcassonne) dessinerCarcassonne(g, (TuileCarcassonne) t, x, y, taille);
    }

    // Image de la tuile, tournée du bon nombre de quarts de tour autour de son centre
    private static void dessinerCarcassonne(Graphics2D g, TuileCarcassonne t, int x, int y, int taille) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.rotate(Math.toRadians(90 * t.getRotation()), x + taille / 2.0, y + taille / 2.0);
        BufferedImage img = image(t.getImage() + ".PNG");
        if (img != null) g2.drawImage(img, x, y, taille, taille, null);
        g2.dispose();
        g.setColor(new Color(0, 0, 0, 60));
        g.drawRect(x, y, taille - 1, taille - 1);
    }

    // Carré avec 3 pastilles numérotées sur chaque côté
    private static void dessinerDomino(Graphics2D g, TuileDomino t, int x, int y, int taille) {
        g.setColor(new Color(250, 245, 230));
        g.fillRoundRect(x + 1, y + 1, taille - 2, taille - 2, 12, 12);
        g.setColor(new Color(90, 70, 50));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x + 1, y + 1, taille - 2, taille - 2, 12, 12);

        double[] pos = { 0.31, 0.5, 0.69 };   // position des 3 pastilles le long d'un côté
        double bord = 0.13;                    // distance des pastilles au bord
        int r = Math.max(5, taille / 12);      // rayon d'une pastille
        g.setFont(new Font("SansSerif", Font.BOLD, Math.max(8, taille / 10)));

        for (int i = 0; i < 3; i++) {
            pastille(g, t.getCote(Tuile.HAUT)[i], x + pos[i] * taille, y + bord * taille, r);
            pastille(g, t.getCote(Tuile.BAS)[i], x + pos[i] * taille, y + (1 - bord) * taille, r);
            pastille(g, t.getCote(Tuile.GAUCHE)[i], x + bord * taille, y + pos[i] * taille, r);
            pastille(g, t.getCote(Tuile.DROITE)[i], x + (1 - bord) * taille, y + pos[i] * taille, r);
        }
    }

    private static void pastille(Graphics2D g, int chiffre, double cx, double cy, int r) {
        g.setColor(COULEURS[chiffre % COULEURS.length]);
        g.fillOval((int) (cx - r), (int) (cy - r), 2 * r, 2 * r);
        g.setColor(Color.WHITE);
        String s = String.valueOf(chiffre);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, (int) (cx - fm.stringWidth(s) / 2.0), (int) (cy + fm.getAscent() / 2.0 - 2));
    }
}
