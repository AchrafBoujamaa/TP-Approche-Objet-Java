import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.Timer;

/**
 * Contrôleur : reçoit les événements du clavier et du Timer et agit sur le jeu.
 *
 * <p>Les déplacements des missiles et des ennemis sont faits par leurs propres threads ;
 * le Timer ne sert plus qu'à tester les collisions.</p>
 */
public class Controller implements KeyListener, ActionListener {
    private View view;
    private SpaceInvaders game;

    /** Déclenche le test des collisions toutes les 10 ms. */
    private Timer timer;

    public Controller(View view, SpaceInvaders game) {
        this.view = view;
        this.game = game;
        view.addListeners(this);

        game.getSprite().add(view);           // la vue observe le vaisseau du joueur
        game.getSprite().notifyObserver();    // premier affichage

        timer = new Timer(10, this);
        timer.start();
    }

    /** Tic du Timer : test des collisions. */
    @Override
    public void actionPerformed(ActionEvent e) {
        game.collisions();
    }

    /** Flèches : déplacement du vaisseau ; espace : tir. */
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
