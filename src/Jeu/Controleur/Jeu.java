package Jeu.Controleur;

import javax.swing.SwingUtilities;

import Jeu.Vue.FenetreMenu;
import Jeu.Vue.VueTerminal;

/**
 * Point d'entrée du programme
 *   java -jar DominoCarcassonne.jar : version graphique
 *   java -jar DominoCarcassonne.jar terminal : domino dans le terminal
 */
public class Jeu {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("terminal")) {
            new VueTerminal().lancer();
        } else {
            SwingUtilities.invokeLater(() -> new FenetreMenu());
        }
    }
}
