package Jeu.Modele;

import java.util.Arrays;

/**
 * Tuile de domino carré : chaque côté porte 3 chiffres.
 * Les côtés HAUT et BAS se lisent de gauche à droite,
 * les côtés GAUCHE et DROITE de haut en bas.
 */
public class TuileDomino extends Tuile {

    private int[][] cotes = new int[4][];

    public TuileDomino(int[] haut, int[] droite, int[] bas, int[] gauche) {
        cotes[HAUT] = haut.clone();
        cotes[DROITE] = droite.clone();
        cotes[BAS] = bas.clone();
        cotes[GAUCHE] = gauche.clone();
    }

    public int[] getCote(int cote) {
        return cotes[cote];
    }

    // Quart de tour à droite : certains côtés changent de sens de lecture, on les inverse
    @Override
    public void tourner() {
        int[][] n = new int[4][];
        n[HAUT] = inverse(cotes[GAUCHE]);
        n[DROITE] = cotes[HAUT];
        n[BAS] = inverse(cotes[DROITE]);
        n[GAUCHE] = cotes[BAS];
        cotes = n;
    }

    private static int[] inverse(int[] t) {
        return new int[] { t[2], t[1], t[0] };
    }

    // Deux côtés collés doivent porter exactement les mm chiffres
    @Override
    public boolean correspond(Tuile voisine, int cote) {
        if (!(voisine instanceof TuileDomino)) return false;
        return Arrays.equals(cotes[cote], ((TuileDomino) voisine).cotes[oppose(cote)]);
    }

    // Un côté raccordé rapporte la somme de ses chiffres
    @Override
    public int points(int cote) {
        return cotes[cote][0] + cotes[cote][1] + cotes[cote][2];
    }

    @Override
    public String toString() {
        return "h:" + Arrays.toString(cotes[HAUT]) + " d:" + Arrays.toString(cotes[DROITE])
                + " b:" + Arrays.toString(cotes[BAS]) + " g:" + Arrays.toString(cotes[GAUCHE]);
    }
}
