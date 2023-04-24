package Jeu.Vue;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

import Jeu.Controleur.Joueur;
import Jeu.Controleur.JoueurIA;
import Jeu.Controleur.Partie;

// Menu d'accueil : choix du jeu, du nb de joueurs et du type de chaque joueur
public class FenetreMenu extends JFrame {

    private final JToggleButton btnDomino = boutonJeu("Domino", "domino.jpeg");
    private final JToggleButton btnCarcassonne = boutonJeu("Carcassonne", "carcassonne.jpeg");
    private final JSpinner nbJoueurs = new JSpinner(new SpinnerNumberModel(2, 1, 4, 1));
    private final JTextField[] noms = new JTextField[4];
    @SuppressWarnings("unchecked")
    private final JComboBox<String>[] types = new JComboBox[4];

    public FenetreMenu() {
        super("Dominos & Carcassonne");
        JPanel contenu = new JPanel(new BorderLayout(10, 10));
        contenu.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Titre
        JLabel titre = new JLabel("Dominos & Carcassonne", SwingConstants.CENTER);
        titre.setFont(new Font("Serif", Font.BOLD, 30));
        contenu.add(titre, BorderLayout.NORTH);

        // Choix jeu
        JPanel jeux = new JPanel(new GridLayout(1, 2, 15, 0));
        ButtonGroup groupe = new ButtonGroup();
        groupe.add(btnDomino);
        groupe.add(btnCarcassonne);
        btnDomino.setSelected(true);
        jeux.add(btnDomino);
        jeux.add(btnCarcassonne);

        // Reglage des joueurs nom et Humain/IA pour chacun
        JPanel joueurs = new JPanel(new GridLayout(5, 1, 0, 6));
        joueurs.setBorder(BorderFactory.createTitledBorder("Joueurs"));
        JPanel ligneNb = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ligneNb.add(new JLabel("Nombre de joueurs :"));
        ligneNb.add(nbJoueurs);
        joueurs.add(ligneNb);
        for (int i = 0; i < 4; i++) {
            noms[i] = new JTextField("Joueur " + (i + 1), 12);
            types[i] = new JComboBox<>(new String[] { "Humain", "IA" });
            if (i > 0) types[i].setSelectedItem("IA");
            JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT));
            ligne.add(new JLabel((i + 1) + ". "));
            ligne.add(noms[i]);
            ligne.add(types[i]);
            joueurs.add(ligne);
        }
        nbJoueurs.addChangeListener(e -> majLignes());
        majLignes();

        JPanel centre = new JPanel(new BorderLayout(10, 10));
        centre.add(jeux, BorderLayout.CENTER);
        centre.add(joueurs, BorderLayout.SOUTH);
        contenu.add(centre, BorderLayout.CENTER);

        // Bouton pour lancer
        JButton lancer = new JButton("Lancer la partie");
        lancer.setFont(new Font("SansSerif", Font.BOLD, 18));
        lancer.setBackground(new Color(70, 140, 80));
        lancer.addActionListener(e -> lancerPartie());
        contenu.add(lancer, BorderLayout.SOUTH);

        setContentPane(contenu);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private static JToggleButton boutonJeu(String nom, String image) {
        JToggleButton b = new JToggleButton(nom);
        BufferedImage img = DessinTuile.image(image);
        if (img != null) {
            int h = 160, w = img.getWidth() * h / img.getHeight();
            b.setIcon(new ImageIcon(img.getScaledInstance(Math.min(w, 260), h, Image.SCALE_SMOOTH)));
        }
        b.setHorizontalTextPosition(SwingConstants.CENTER);
        b.setVerticalTextPosition(SwingConstants.BOTTOM);
        b.setFont(new Font("SansSerif", Font.BOLD, 16));
        return b;
    }

    // Seules les lignes des joueurs utilisés sont actives
    private void majLignes() {
        int n = (Integer) nbJoueurs.getValue();
        for (int i = 0; i < 4; i++) {
            noms[i].setEnabled(i < n);
            types[i].setEnabled(i < n);
        }
    }

    private void lancerPartie() {
        List<Joueur> liste = new ArrayList<>();
        int n = (Integer) nbJoueurs.getValue();
        for (int i = 0; i < n; i++) {
            String nom = noms[i].getText().trim().isEmpty() ? "Joueur " + (i + 1) : noms[i].getText().trim();
            liste.add(types[i].getSelectedItem().equals("IA") ? new JoueurIA(nom) : new Joueur(nom));
        }
        dispose();
        new FenetrePartie(btnDomino.isSelected() ? Partie.domino(liste) : Partie.carcassonne(liste));
    }
}
