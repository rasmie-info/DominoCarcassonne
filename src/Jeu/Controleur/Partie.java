package Jeu.Controleur;

import java.util.ArrayList;
import java.util.List;

import Jeu.Modele.Plateau;
import Jeu.Modele.Sac;
import Jeu.Modele.Tuile;
import Jeu.Modele.TuileCarcassonne;

/**
 * Deroulement d'une partie, carcassonne ou domino
 * A chaque tour, le joueur reçoit 1 tuile : il peut la tourner,
 * puis la poser, la defausser ou abandonner la partie
 */
public class Partie {

    private final String nomDuJeu;
    private final List<Joueur> joueurs;
    private final Plateau plateau;
    private final Sac sac;
    private Tuile tuileCourante;
    private int indexJoueur = 0;
    private boolean finie = false;
    private String dernierMessage = "";

    private Partie(String nomDuJeu, List<Joueur> joueurs, Sac sac, Tuile depart) {
        this.nomDuJeu = nomDuJeu;
        this.joueurs = joueurs;
        this.sac = sac;
        this.plateau = new Plateau(depart);
        this.tuileCourante = sac.piocher();
    }

    // Domino : la premiere tuile du sac sert de depart
    public static Partie domino(List<Joueur> joueurs) {
        Sac sac = Sac.domino();
        return new Partie("Domino", joueurs, sac, sac.piocher());
    }

    // Carcassonne : on commence avec la tuile de depart officielle
    public static Partie carcassonne(List<Joueur> joueurs) {
        return new Partie("Carcassonne", joueurs, Sac.carcassonne(), TuileCarcassonne.depart());
    }

    //  Actions du joueur courant 

    public void tourner() {
        if (!finie) tuileCourante.tourner();
    }

    // Pose la tuile en (x, y). Renvoie false si le coup est interdit 
    public boolean poser(int x, int y) {
        if (finie || !plateau.peutPoser(tuileCourante, x, y)) return false;
        int pts = plateau.poser(tuileCourante, x, y);
        getJoueurCourant().ajouterPoints(pts);
        dernierMessage = getJoueurCourant().getNom() + " pose une tuile : +" + pts + " points";
        tourSuivant();
        return true;
    }

    public void defausser() {
        if (finie) return;
        dernierMessage = getJoueurCourant().getNom() + " défausse sa tuile";
        tourSuivant();
    }

    public void abandonner() {
        if (finie) return;
        Joueur j = getJoueurCourant();
        j.abandonner();
        dernierMessage = j.getNom() + " abandonne";

        // Fin si plus personne ne joue, ou s'il ne reste qu'un joueur dans une partie à plusieurs
        int restants = joueursEnJeu().size();
        if (restants == 0 || (joueurs.size() > 1 && restants == 1)) {
            finie = true;
        } else {
            tourSuivant();
        }
    }

    // Pioche la tuile suivante et passe au prochain joueur encore en jeu
    private void tourSuivant() {
        tuileCourante = sac.piocher();
        if (tuileCourante == null) {
            finie = true;
            return;
        }
        do {
            indexJoueur = (indexJoueur + 1) % joueurs.size();
        } while (joueurs.get(indexJoueur).aAbandonne());
    }

    //  Informations 

    public List<Joueur> joueursEnJeu() {
        List<Joueur> res = new ArrayList<>();
        for (Joueur j : joueurs) if (!j.aAbandonne()) res.add(j);
        return res;
    }

    //Le ou les joueurs qui ont le plus de points
    public List<Joueur> getGagnants() {
        List<Joueur> res = new ArrayList<>();
        int max = -1;
        for (Joueur j : joueursEnJeu()) {
            if (j.getPoints() > max) {
                max = j.getPoints();
                res.clear();
            }
            if (j.getPoints() == max) res.add(j);
        }
        return res;
    }

    // Vrai si la tuile courante peut etre posee quelque part
    public boolean tuileJouable() {
        return !finie && plateau.peutJouer(tuileCourante);
    }

    public String getNomDuJeu() { return nomDuJeu; }
    public List<Joueur> getJoueurs() { return joueurs; }
    public Joueur getJoueurCourant() { return joueurs.get(indexJoueur); }
    public Plateau getPlateau() { return plateau; }
    public Tuile getTuileCourante() { return tuileCourante; }
    public int tuilesRestantes() { return sac.taille(); }
    public boolean estFinie() { return finie; }
    public String getDernierMessage() { return dernierMessage; }
}
