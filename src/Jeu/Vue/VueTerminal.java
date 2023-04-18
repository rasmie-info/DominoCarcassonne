package Jeu.Vue;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import Jeu.Controleur.Joueur;
import Jeu.Controleur.JoueurIA;
import Jeu.Controleur.Partie;
import Jeu.Modele.Plateau;
import Jeu.Modele.Tuile;
import Jeu.Modele.TuileDomino;

// Version texte du Domino, jouable entièrement dans le terminal
public class VueTerminal {

    private final Scanner sc = new Scanner(System.in);

    public void lancer() {
        System.out.println("=== DOMINO (version terminal) ===");
        Partie partie = Partie.domino(creerJoueurs());

        // Boucle principale : un tour par itération
        while (!partie.estFinie()) {
            Joueur j = partie.getJoueurCourant();
            afficherPlateau(partie);
            afficherScores(partie);

            if (j.estIA()) {
                ((JoueurIA) j).jouerTour(partie);
                System.out.println(">> " + partie.getDernierMessage());
            } else {
                tourHumain(partie);
            }
        }

        // Fin de partie
        afficherPlateau(partie);
        System.out.println("\n=== Fin de la partie ===");
        afficherScores(partie);
        List<Joueur> g = partie.getGagnants();
        if (g.isEmpty()) System.out.println("Tout le monde a abandonné.");
        else if (g.size() == 1) System.out.println("Gagnant : " + g.get(0).getNom() + " !");
        else System.out.println("Égalité !");
    }

    // Demande le nb de joueurs puis le nom et le type de chacun
    private List<Joueur> creerJoueurs() {
        int n = lireEntier("Nombre de joueurs (1 à 4) : ", 1, 4);
        List<Joueur> joueurs = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            System.out.print("Nom du joueur " + i + " : ");
            String nom = sc.nextLine().trim();
            if (nom.isEmpty()) nom = "Joueur " + i;
            int type = lireEntier(nom + " est un humain (0) ou une IA (1) ? ", 0, 1);
            joueurs.add(type == 1 ? new JoueurIA(nom) : new Joueur(nom));
        }
        return joueurs;
    }

    // Le joueur tourne sa tuile autant qu'il veut, puis pose, défausse ou abandonne
    private void tourHumain(Partie partie) {
        while (true) {
            Tuile t = partie.getTuileCourante();
            List<Point> places = partie.getPlateau().placesPossibles(t);
            System.out.println("\n" + partie.getJoueurCourant().getNom() + ", ta tuile :");
            for (String ligne : lignes((TuileDomino) t)) System.out.println("   " + ligne);
            System.out.println("Cases possibles (x,y) : " + (places.isEmpty() ? "aucune, essaie de tourner" : texte(places)));
            System.out.println("Commandes : t = tourner | p x y = poser | d = défausser | a = abandonner");
            System.out.print("> ");
            String[] mots = sc.nextLine().trim().split("\\s+");

            switch (mots[0]) {
                case "t":
                    partie.tourner();
                    break;
                case "d":
                    partie.defausser();
                    return;
                case "a":
                    partie.abandonner();
                    return;
                case "p":
                    try {
                        int x = Integer.parseInt(mots[1]), y = Integer.parseInt(mots[2]);
                        if (partie.poser(x, y)) {
                            System.out.println(">> " + partie.getDernierMessage());
                            return;
                        }
                        System.out.println("Impossible de poser en (" + x + "," + y + ").");
                    } catch (Exception e) {
                        System.out.println("Écris par exemple : p 1 0");
                    }
                    break;
                default:
                    System.out.println("Commande inconnue.");
            }
        }
    }

    // Affichage 

    // Une tuile fait 5 lignes de 5 caractères :  +123+ / 1   4 / ... / +789+
    private static String[] lignes(TuileDomino t) {
        int[] h = t.getCote(Tuile.HAUT), d = t.getCote(Tuile.DROITE);
        int[] b = t.getCote(Tuile.BAS), g = t.getCote(Tuile.GAUCHE);
        return new String[] { "+" + h[0] + h[1] + h[2] + "+", g[0] + "   " + d[0], g[1] + "   " + d[1],
                g[2] + "   " + d[2], "+" + b[0] + b[1] + b[2] + "+" };
    }

    // Affiche les tuiles posées avc les num de colonnes (x) et de lignes (y)
    private void afficherPlateau(Partie partie) {
        Plateau p = partie.getPlateau();
        int x0 = p.getMinX() - 1, x1 = p.getMaxX() + 1, y0 = p.getMinY() - 1, y1 = p.getMaxY() + 1;

        StringBuilder sb = new StringBuilder("\n     ");
        for (int x = x0; x <= x1; x++) sb.append(String.format("%4d   ", x));
        sb.append("\n");
        for (int y = y0; y <= y1; y++) {
            for (int l = 0; l < 5; l++) {
                sb.append(l == 2 ? String.format("%4d ", y) : "     ");
                for (int x = x0; x <= x1; x++) {
                    Tuile t = p.get(x, y);
                    String morceau = (t == null) ? (l == 2 ? "  .  " : "     ") : lignes((TuileDomino) t)[l];
                    sb.append(" ").append(morceau).append(" ");
                }
                sb.append("\n");
            }
        }
        System.out.print(sb);
    }

    private void afficherScores(Partie partie) {
        StringBuilder sb = new StringBuilder("Scores : ");
        for (Joueur j : partie.getJoueurs())
            sb.append(j.getNom()).append(j.aAbandonne() ? " (abandon)" : " = " + j.getPoints()).append("   ");
        sb.append("| Tuiles restantes : ").append(partie.tuilesRestantes());
        System.out.println(sb);
    }

    private static String texte(List<Point> places) {
        StringBuilder sb = new StringBuilder();
        for (Point p : places) sb.append("(").append(p.x).append(",").append(p.y).append(") ");
        return sb.toString();
    }

    private int lireEntier(String question, int min, int max) {
        while (true) {
            System.out.print(question);
            try {
                int n = Integer.parseInt(sc.nextLine().trim());
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException e) {
                // on redemande
            }
            System.out.println("Entre un nombre entre " + min + " et " + max + ".");
        }
    }
}
