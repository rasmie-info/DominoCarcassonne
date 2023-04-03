package Jeu.Modele;

/**
 * Une tuile carrée avec 4 côtés : HAUT, DROITE, BAS, GAUCHE.
 * Les deux jeux (Domino et Carcassonne) partagent cette base.
 */
public abstract class Tuile {

    // Numeros des cotes
    public static final int HAUT = 0, DROITE = 1, BAS = 2, GAUCHE = 3;

    //Tourne la tuile d'un quart de tour vers la droite
    public abstract void tourner();

    // Vrai si le côté "cote" de cette tuile peut toucher la tuile voisine
    public abstract boolean correspond(Tuile voisine, int cote);

    // Points gagnés quand le côté "cote" est raccordé à une voisine
    public abstract int points(int cote);

    // Côté opposé (HAUT <-> BAS, DROITE <-> GAUCHE)
    public static int oppose(int cote) {
        return (cote + 2) % 4;
    }
}
