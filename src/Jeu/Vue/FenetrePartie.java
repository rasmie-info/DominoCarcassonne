package Jeu.Vue;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.Timer;

import Jeu.Controleur.Joueur;
import Jeu.Controleur.JoueurIA;
import Jeu.Controleur.Partie;

/**
 * Fenetre de jeu : le plateau à gauche, les infos et les boutons à droite
 * Elle transmet les actions du joueur à la Partie puis rafraîchit l'affichage
 */
public class FenetrePartie extends JFrame {

    private final Partie partie;
    private final VuePlateau plateau;
    private final JLabel lblJoueur = new JLabel();
    private final JLabel lblScores = new JLabel();
    private final JLabel lblMessage = new JLabel(" ");
    private final JLabel lblRestantes = new JLabel();
    private final JButton btnTourner = new JButton("Tourner (R)");
    private final JButton btnDefausser = new JButton("Défausser (D)");
    private final JButton btnAbandonner = new JButton("Abandonner");
    private final Timer minuterieIA;

    public FenetrePartie(Partie partie) {
        super(partie.getNomDuJeu());
        this.partie = partie;
        this.plateau = new VuePlateau(partie, this);

        // Plateau défilant au centre
        JScrollPane defilement = new JScrollPane(plateau);
        defilement.getVerticalScrollBar().setUnitIncrement(20);
        defilement.getHorizontalScrollBar().setUnitIncrement(20);
        add(defilement, BorderLayout.CENTER);
        add(panneauLateral(), BorderLayout.EAST);

        // Boutons et raccourcis clavier
        btnTourner.addActionListener(e -> clicTourner());
        btnDefausser.addActionListener(e -> clicDefausser());
        btnAbandonner.addActionListener(e -> clicAbandonner());
        raccourci("R", this::clicTourner);
        raccourci("D", this::clicDefausser);

        // L'IA joue toute seule après une petite pause, pour qu'on voie ses coups
        minuterieIA = new Timer(700, e -> tourIA());
        minuterieIA.setRepeats(false);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setVisible(true);
        rafraichir();
    }

    // Colonne de droite : joueur courant, tuile à poser, boutons, scores
    private JPanel panneauLateral() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        p.setPreferredSize(new Dimension(260, 0));

        lblJoueur.setFont(new Font("SansSerif", Font.BOLD, 18));
        JComponent apercu = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                if (partie.getTuileCourante() != null)
                    DessinTuile.dessiner((Graphics2D) g, partie.getTuileCourante(), 0, 0, 140);
            }
        };
        apercu.setPreferredSize(new Dimension(140, 140));
        apercu.setMaximumSize(new Dimension(140, 140));

        JCheckBox aide = new JCheckBox("Montrer les cases possibles", true);
        aide.addActionListener(e -> plateau.setAfficherAide(aide.isSelected()));

        JButton btnMenu = new JButton("Retour au menu");
        btnMenu.addActionListener(e -> retourMenu());

        lblMessage.setForeground(new Color(30, 90, 160));

        Component[] elements = { lblJoueur, Box.createVerticalStrut(5), new JLabel("Tuile à poser :"),
                Box.createVerticalStrut(5), apercu, Box.createVerticalStrut(10), btnTourner,
                Box.createVerticalStrut(5), btnDefausser, Box.createVerticalStrut(5), btnAbandonner,
                Box.createVerticalStrut(10), aide, Box.createVerticalStrut(15), lblScores,
                Box.createVerticalStrut(10), lblRestantes, Box.createVerticalStrut(10), lblMessage,
                Box.createVerticalGlue(), btnMenu,
                new JLabel("<html><small>Clic gauche : poser · Clic droit : tourner</small></html>") };
        for (Component c : elements) {
            if (c instanceof JComponent) ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            if (c instanceof JButton) ((JButton) c).setMaximumSize(new Dimension(230, 32));
            p.add(c);
        }
        return p;
    }

    private void raccourci(String touche, Runnable action) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(touche), touche);
        getRootPane().getActionMap().put(touche, new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
            }
        });
    }

    //  Actions du joueur humain 

    private boolean tourHumain() {
        return !partie.estFinie() && !partie.getJoueurCourant().estIA();
    }

    public void clicCase(int x, int y) {
        if (!tourHumain()) return;
        if (partie.poser(x, y)) rafraichir();
        else lblMessage.setText("Impossible de poser ici");
    }

    public void clicTourner() {
        if (!tourHumain()) return;
        partie.tourner();
        rafraichir();
    }

    private void clicDefausser() {
        if (!tourHumain()) return;
        partie.defausser();
        rafraichir();
    }

    private void clicAbandonner() {
        if (!tourHumain()) return;
        int rep = JOptionPane.showConfirmDialog(this, "Abandonner la partie ?", "Abandon", JOptionPane.YES_NO_OPTION);
        if (rep == JOptionPane.YES_OPTION) {
            partie.abandonner();
            rafraichir();
        }
    }

    private void tourIA() {
        if (partie.estFinie() || !partie.getJoueurCourant().estIA()) return;
        ((JoueurIA) partie.getJoueurCourant()).jouerTour(partie);
        rafraichir();
    }

    // Maj de l'affichage 

    private void rafraichir() {
        if (!partie.getDernierMessage().isEmpty()) lblMessage.setText(partie.getDernierMessage());

        // Tab des scores
        StringBuilder sb = new StringBuilder("<html><b>Scores</b><br>");
        for (Joueur j : partie.getJoueurs()) {
            String nom = j.getNom() + (j.estIA() ? " (IA)" : "");
            if (j.aAbandonne()) sb.append("<s>").append(nom).append("</s> : abandon<br>");
            else sb.append(j == partie.getJoueurCourant() ? "▶ " : "&nbsp;&nbsp;&nbsp;")
                    .append(nom).append(" : ").append(j.getPoints()).append("<br>");
        }
        lblScores.setText(sb.append("</html>").toString());
        lblRestantes.setText("Tuiles restantes : " + partie.tuilesRestantes());

        if (partie.estFinie()) {
            lblJoueur.setText("Partie terminée");
        } else {
            lblJoueur.setText("Au tour de " + partie.getJoueurCourant().getNom());
            // conseil si la tuile ne rentre nulle part
            if (tourHumain() && !partie.tuileJouable())
                lblMessage.setText("<html>Cette tuile ne rentre nulle part : défaussez-la.</html>");
        }
        btnTourner.setEnabled(tourHumain());
        btnDefausser.setEnabled(tourHumain());
        btnAbandonner.setEnabled(tourHumain());

        plateau.revalidate();
        repaint();

        if (partie.estFinie()) finDePartie();
        else if (partie.getJoueurCourant().estIA()) minuterieIA.restart();
    }

    private void finDePartie() {
        List<Joueur> gagnants = partie.getGagnants();
        String texte;
        if (gagnants.isEmpty()) {
            texte = "Tout le monde a abandonné !";
        } else if (gagnants.size() == 1) {
            texte = gagnants.get(0).getNom() + " gagne avec " + gagnants.get(0).getPoints() + " points !";
        } else {
            texte = "Égalité à " + gagnants.get(0).getPoints() + " points !";
        }
        Object[] choix = { "Rejouer", "Menu", "Quitter" };
        int rep = JOptionPane.showOptionDialog(this, texte, "Fin de la partie", JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE, null, choix, choix[0]);
        if (rep == 0) rejouer();
        else if (rep == 1) retourMenu();
        else if (rep == 2) System.exit(0);
    }

    // New partie avec les mm joueurs (scores remis à zéro)
    private void rejouer() {
        List<Joueur> nouveaux = new java.util.ArrayList<>();
        for (Joueur j : partie.getJoueurs())
            nouveaux.add(j.estIA() ? new JoueurIA(j.getNom()) : new Joueur(j.getNom()));
        dispose();
        new FenetrePartie(partie.getNomDuJeu().equals("Domino") ? Partie.domino(nouveaux) : Partie.carcassonne(nouveaux));
    }

    private void retourMenu() {
        dispose();
        new FenetreMenu();
    }

    @Override
    public void dispose() {
        minuterieIA.stop();
        super.dispose();
    }
}
