package Jeu.Modele;

/**
 * Tuile Carcassonne : chaque côté est un champ, une route ou une ville
 * On garde le nom de l'image et le nombre de quarts de tour pour l'affichage
 */
public class TuileCarcassonne extends Tuile {

    private Terrain[] cotes = new Terrain[4];
    private final String image;
    private int rotation = 0; // de 0 à 3 quarts de tour

    public TuileCarcassonne(String image, Terrain haut, Terrain droite, Terrain bas, Terrain gauche) {
        this.image = image;
        cotes[HAUT] = haut;
        cotes[DROITE] = droite;
        cotes[BAS] = bas;
        cotes[GAUCHE] = gauche;
    }

    //La tuile de départ posée au centre du plateau
    public static TuileCarcassonne depart() {
        return new TuileCarcassonne("tuile_base", Terrain.VILLE, Terrain.ROUTE, Terrain.CHAMP, Terrain.ROUTE);
    }

    public TuileCarcassonne copie() {
        return new TuileCarcassonne(image, cotes[HAUT], cotes[DROITE], cotes[BAS], cotes[GAUCHE]);
    }

    public String getImage() {
        return image;
    }

    public int getRotation() {
        return rotation;
    }

    public Terrain getCote(int cote) {
        return cotes[cote];
    }

    // Quart de tour à droite : le côté gauche passe en haut, etc
    @Override
    public void tourner() {
        Terrain[] n = new Terrain[4];
        n[HAUT] = cotes[GAUCHE];
        n[DROITE] = cotes[HAUT];
        n[BAS] = cotes[DROITE];
        n[GAUCHE] = cotes[BAS];
        cotes = n;
        rotation = (rotation + 1) % 4;
    }

    // Deux côtés collés doivent avoir le mm terrain
    @Override
    public boolean correspond(Tuile voisine, int cote) {
        if (!(voisine instanceof TuileCarcassonne)) return false;
        return cotes[cote] == ((TuileCarcassonne) voisine).cotes[oppose(cote)];
    }

    @Override
    public int points(int cote) {
        return cotes[cote].points;
    }

    @Override
    public String toString() {
        return image + " (" + cotes[HAUT] + ", " + cotes[DROITE] + ", " + cotes[BAS] + ", " + cotes[GAUCHE] + ")";
    }
}
