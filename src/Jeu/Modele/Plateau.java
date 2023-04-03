package Jeu.Modele;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Le plateau : une grille ss limite, la tuile de départ est en (0, 0).
 * x augmente vers la droite, y augmente vers le bas.
 */
public class Plateau {

    private final Map<Point, Tuile> cases = new HashMap<>();

    // Decalages pour aller vers HAUT, DROITE, BAS, GAUCHE
    private static final int[] DX = { 0, 1, 0, -1 };
    private static final int[] DY = { -1, 0, 1, 0 };

    private int minX, maxX, minY, maxY;

    public Plateau(Tuile depart) {
        cases.put(new Point(0, 0), depart);
    }

    public Tuile get(int x, int y) {
        return cases.get(new Point(x, y));
    }

    public int nombreDeTuiles() {
        return cases.size();
    }

    // La tuile se pose sur une case vide, à côté d'au moins une tuile, et tous ses voisins doivent correspondre
    public boolean peutPoser(Tuile t, int x, int y) {
        if (get(x, y) != null) return false;
        int voisins = 0;
        for (int cote = 0; cote < 4; cote++) {
            Tuile v = get(x + DX[cote], y + DY[cote]);
            if (v != null) {
                voisins++;
                if (!t.correspond(v, cote)) return false;
            }
        }
        return voisins > 0;
    }

    // Points que rapporterait la tuile posée en (x, y)
    public int pointsSi(Tuile t, int x, int y) {
        int total = 0;
        for (int cote = 0; cote < 4; cote++) {
            if (get(x + DX[cote], y + DY[cote]) != null) total += t.points(cote);
        }
        return total;
    }

    // Pose la tuil et renvoie les points gagnés
    public int poser(Tuile t, int x, int y) {
        int pts = pointsSi(t, x, y);
        cases.put(new Point(x, y), t);
        minX = Math.min(minX, x);
        maxX = Math.max(maxX, x);
        minY = Math.min(minY, y);
        maxY = Math.max(maxY, y);
        return pts;
    }

    // Toutes les cases où la tuile peut aller dans son orientation actuelle
    public List<Point> placesPossibles(Tuile t) {
        List<Point> res = new ArrayList<>();
        for (int y = minY - 1; y <= maxY + 1; y++) {
            for (int x = minX - 1; x <= maxX + 1; x++) {
                if (peutPoser(t, x, y)) res.add(new Point(x, y));
            }
        }
        return res;
    }

    // Vrai si la tuile peut être posée qlq part, en essayant les 4 orientations
    public boolean peutJouer(Tuile t) {
        boolean ok = false;
        for (int r = 0; r < 4; r++) {
            if (!ok && !placesPossibles(t).isEmpty()) ok = true;
            t.tourner(); // après 4 tours la tuile revient comme avant
        }
        return ok;
    }

    public int getMinX() { return minX; }
    public int getMaxX() { return maxX; }
    public int getMinY() { return minY; }
    public int getMaxY() { return maxY; }
}
