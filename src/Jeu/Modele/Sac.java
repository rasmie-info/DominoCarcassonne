package Jeu.Modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

// La pioche : une liste de tuiles melangees
public class Sac {

    private final ArrayList<Tuile> tuiles = new ArrayList<>();

    public void ajouter(Tuile t) {
        tuiles.add(t);
    }

    public void melanger() {
        Collections.shuffle(tuiles);
    }

    // Retire et renvoie une tuile, ou null si le sac est vide
    public Tuile piocher() {
        if (tuiles.isEmpty()) return null;
        return tuiles.remove(tuiles.size() - 1);
    }

    public boolean estVide() {
        return tuiles.isEmpty();
    }

    public int taille() {
        return tuiles.size();
    }

    // Sac de 28 dominos. Les côtés sont tirés dans une petite liste de motifs
    // pour que les tuiles puissent souvent se raccorder
    public static Sac domino() {
        Random rd = new Random();
        int[][] motifs = new int[6][3];
        for (int[] m : motifs) {
            for (int i = 0; i < 3; i++) m[i] = rd.nextInt(5);
        }
        Sac sac = new Sac();
        for (int n = 0; n < 28; n++) {
            sac.ajouter(new TuileDomino(motifs[rd.nextInt(6)], motifs[rd.nextInt(6)],
                    motifs[rd.nextInt(6)], motifs[rd.nextInt(6)]));
        }
        return sac;
    }

    // Sac Carcassonne : chaque modèle (image + 4 côtés) est copié plusieurs fois
    public static Sac carcassonne() {
        Terrain C = Terrain.CHAMP, R = Terrain.ROUTE, V = Terrain.VILLE;
        Object[][] modeles = {
                // image, haut, droite, bas, gauche, nombre d'exemplaires
                { "c", C, C, C, C, 2 },
                { "r_4", R, R, R, R, 1 },
                { "c_r1", C, C, R, C, 2 },
                { "c2_v2", V, C, V, C, 2 },
                { "vv", C, V, C, V, 2 },
                { "vccc", V, C, C, C, 4 },
                { "vrcr", V, R, C, R, 3 },
                { "vccv", V, C, C, V, 2 },
                { "vc", V, C, C, V, 3 },
                { "r_3", C, R, R, R, 4 },
                { "r_2", C, C, R, R, 5 },
                { "rr", R, C, R, C, 5 },
                { "vr", V, R, R, V, 3 },
                { "vrrr", V, R, R, R, 2 },
                { "vcr", V, C, R, R, 3 },
                { "v3", V, V, R, V, 2 },
                { "rv", V, R, R, C, 3 },
        };
        Sac sac = new Sac();
        for (Object[] m : modeles) {
            TuileCarcassonne t = new TuileCarcassonne((String) m[0],
                    (Terrain) m[1], (Terrain) m[2], (Terrain) m[3], (Terrain) m[4]);
            for (int i = 0; i < (Integer) m[5]; i++) sac.ajouter(t.copie());
        }
        sac.melanger();
        return sac;
    }
}
