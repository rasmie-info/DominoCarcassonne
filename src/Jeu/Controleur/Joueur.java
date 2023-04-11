package Jeu.Controleur;

// Un joueur humain : un nom, un score, et s'il a abandonné
public class Joueur {

    private final String nom;
    private int points = 0;
    private boolean abandon = false;

    public Joueur(String nom) {
        this.nom = nom;
    }

    public String getNom() { return nom; }
    public int getPoints() { return points; }
    public boolean aAbandonne() { return abandon; }

    public void ajouterPoints(int p) { points += p; }
    public void abandonner() { abandon = true; }

    // Un humain joue avec la souris ou le clavier, pas automatiquement
    public boolean estIA() {
        return false;
    }
}
