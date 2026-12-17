import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.Timer;

/**
 * Contrôleur de l'application : clavier, bouton « Play / Pause » et Timer.
 *
 * <p>Il ne connaît que {@link Game} et {@link GameFactory} : aucune dépendance vers
 * {@code Pong} ou {@code SpaceInvaders} (couplage faible). Chaque jeu réagit aux commandes
 * qui le concernent, grâce au polymorphisme.</p>
 */
public class Controller implements KeyListener, ActionListener {
    private View view;

    /** Jeu en cours, vu uniquement comme un {@code Game}. */
    private Game game;

    /** Type du jeu en cours ({@code null} : aucun jeu lancé). */
    private TypeGame currentType = null;

    /** Tic toutes les 10 ms : avance du jeu et mise à jour de l'état affiché. */
    private Timer timer;

    public Controller(View view) {
        this.view = view;
        view.addListeners(this);
        game = GameFactory.createGame();     // jeu vide en attendant le premier « Play »

        timer = new Timer(10, this);
        timer.start();
    }

    /**
     * Reçoit deux sortes d'événements : les clics sur le bouton et les tics du Timer.
     * <p>On les distingue par {@code getActionCommand()} : "Play" pour le bouton, {@code null}
     * pour le Timer. La comparaison se fait avec {@code "Play".equals(...)} et non {@code ==}
     * (qui compare les références et non le contenu des chaînes) ; la constante à gauche évite
     * une {@code NullPointerException} pour le Timer.</p>
     */
    @Override
    public void actionPerformed(ActionEvent event) {
        // ---- clic sur le bouton ----
        if ("Play".equals(event.getActionCommand())) {
            TypeGame selected = TypeGame.valueOf(view.getTypeGame().toUpperCase()); // "Pong" -> PONG

            if (currentType == null || game.isOver() || selected != currentType) {
                // aucun jeu, partie terminée ou autre jeu choisi : nouvelle partie par la fabrique
                game.kill();
                game = GameFactory.createGame(selected, view);
                currentType = selected;
            } else {
                // même jeu en cours : Play <-> Pause
                game.togglePlayPause();
            }
            return;
        }

        // ---- tic du Timer : chaque jeu fait ce qui le concerne ----
        game.moveBall();                     // Pong
        game.collisions();                   // Space Invaders
        updateStatus();
    }

    /** Reflète l'état du jeu dans la vue : message central et texte du bouton. */
    private void updateStatus() {
        if (game.isWon())        view.setMessage("GAGNÉ !", new Color(0, 150, 0));
        else if (game.isLost())  view.setMessage("PERDU !", Color.RED);
        else if (game.isPause()) view.setMessage("PAUSE",   Color.GRAY);
        else                     view.setMessage("",        Color.BLACK);

        boolean running = currentType != null && !game.isOver() && !game.isPause();
        view.setButtonText(running ? "Pause" : "Play");
    }

    /** Flèches : déplacement ; espace : tir (ignoré par Pong). */
    @Override
    public void keyPressed(KeyEvent kev) {
        switch (kev.getKeyCode()) {
            case KeyEvent.VK_LEFT:  game.moveLeft();           break;
            case KeyEvent.VK_RIGHT: game.moveRight();          break;
            case KeyEvent.VK_SPACE: game.launchPlayerBullet(); break;
        }
    }

    @Override
    public void keyReleased(KeyEvent kev) {}

    @Override
    public void keyTyped(KeyEvent kev) {}
}
