# Dominos & Carcassonne

Projet de Programmation Orientée Objet (L2, Université Paris Cité, 2023), fait en binôme, amélioré par la suite.

Ce jeu de tuiles en Java/Swing propose deux variantes qui partagent le même moteur :

- **Domino carré** : chaque tuile a 4 côtés et 3 chiffres par côté. On ne peut coller deux tuiles que si leurs côtés en contact portent exactement les mêmes chiffres.
- **Carcassonne (version simplifiée)** : les côtés sont des champs, des routes ou des villes. Deux tuiles se collent si les terrains en contact sont identiques.


## Fonctionnalités

- Menu d'accueil : choix du jeu, de 1 à 4 joueurs, et Humain ou IA pour chacun
- Version graphique pour les deux jeux
- Version texte du Domino, jouable entièrement dans le terminal
- Cases jouables surlignées en vert, avec un aperçu de la tuile sous la souris
- IA simple qui joue le coup rapportant le plus de points
- Abandon, fin de partie et rejouer

## Règles

À son tour, le joueur reçoit une tuile tirée de la pioche. Il peut :

- la tourner (bouton, touche `R` ou clic droit), autant de fois qu'il veut ;
- la poser sur une case libre, à côté d'au moins une tuile, à condition que tous les côtés en contact correspondent ;
- la défausser s'il ne peut pas (ou ne veut pas) la poser ;
- abandonner la partie.

Points : chaque côté raccordé rapporte des points.

- Domino : la somme des 3 chiffres du côté.
- Carcassonne : champ = 1, route = 2, ville = 3.

La partie se termine quand la pioche est vide, ou quand il ne reste plus qu'un joueur. Le joueur qui a le plus de points gagne.

## Lancer le jeu

Il faut Java 8 ou plus récent.

- **Windows** : double-cliquer sur `lancer.bat` (version graphique) ou `lancer-terminal.bat` (Domino en mode texte)
- **En ligne de commande** :
  ```
  java -jar DominoCarcassonne.jar
  java -jar DominoCarcassonne.jar terminal
  ```

En mode terminal, tape `t` pour tourner, `p x y` pour poser (par exemple `p 1 0`), `d` pour défausser et `a` pour abandonner. Les cases possibles sont listées à chaque tour.

## Compiler

- **Windows** : `compiler.bat` recompile tout et refait le `.jar`.
- **À la main** :
  ```
  javac -encoding UTF-8 -d bin src/Jeu/*/*.java
  cp -r src/Ressources bin/
  java -cp bin Jeu.Controleur.Jeu
  ```
- **Eclipse** : *File > Import > Existing Projects into Workspace*, puis lancer `Jeu.Controleur.Jeu`.

## Architecture (Modèle - Vue - Contrôleur)

```
src/
├── Jeu/Modele/           les données et les règles de pose
│   ├── Tuile.java              classe abstraite (4 côtés, tourner, correspond, points)
│   ├── TuileDomino.java        3 chiffres par côté
│   ├── TuileCarcassonne.java   un Terrain par côté + image
│   ├── Terrain.java            CHAMP, ROUTE, VILLE
│   ├── Plateau.java            grille sans limite, vérifie les poses
│   └── Sac.java                la pioche
├── Jeu/Controleur/       le déroulement de la partie
│   ├── Jeu.java                point d'entrée (main)
│   ├── Partie.java             tours, pose, défausse, abandon, fin, gagnants
│   ├── Joueur.java             joueur humain
│   └── JoueurIA.java           IA : cherche le meilleur coup
├── Jeu/Vue/              l'affichage
│   ├── FenetreMenu.java        menu d'accueil
│   ├── FenetrePartie.java      fenêtre de jeu
│   ├── VuePlateau.java         dessin du plateau et clics
│   ├── DessinTuile.java        dessin d'une tuile (domino ou image)
│   └── VueTerminal.java        version texte
└── Ressources/Images/    images des tuiles Carcassonne et du menu
```

Le moteur (`Plateau`, `Partie`, `JoueurIA`) ne connaît que la classe abstraite `Tuile` : il fonctionne pareil pour les deux jeux. Ajouter un nouveau jeu de tuiles revient surtout à écrire une nouvelle sous-classe de `Tuile`.


