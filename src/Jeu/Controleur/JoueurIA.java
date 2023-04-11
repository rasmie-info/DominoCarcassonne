package Jeu.Controleur;

import java.awt.Point;

import Jeu.Modele.Plateau;
import Jeu.Modele.Tuile;

/**
 * IA simple : elle essaie les 4 orientations et toutes les cases possibles,
 * puis joue le coup qui rapporte le plus de points. Sinon elle defausse
 */
public class JoueurIA extends Joueur {

    public JoueurIA(String nom) {
        super(nom);
    }

    @Override
    public boolean estIA() {
        return true;
    }

    public void jouerTour(Partie partie) {
        Tuile t = partie.getTuileCourante();
        Plateau plateau = partie.getPlateau();

        // Recherche du meilleur coup
        int meilleursPoints = -1, meilleureRotation = 0;
        Point meilleurePlace = null;
        for (int r = 0; r < 4; r++) {
            for (Point p : plateau.placesPossibles(t)) {
                int pts = plateau.pointsSi(t, p.x, p.y);
                if (pts > meilleursPoints) {
                    meilleursPoints = pts;
                    meilleureRotation = r;
                    meilleurePlace = p;
                }
            }
            t.tourner();
        }

        // On joue ce coup (la tuile est revenue à sa position de depart après 4 tours)
        if (meilleurePlace == null) {
            partie.defausser();
        } else {
            for (int r = 0; r < meilleureRotation; r++) partie.tourner();
            partie.poser(meilleurePlace.x, meilleurePlace.y);
        }
    }
}
