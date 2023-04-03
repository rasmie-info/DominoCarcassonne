package Jeu.Modele;

// Les types de bord d'une tuile Carcassonne, avec les points qu'ils rapportent
public enum Terrain {
    CHAMP(1), ROUTE(2), VILLE(3);

    public final int points;

    Terrain(int points) {
        this.points = points;
    }
}
