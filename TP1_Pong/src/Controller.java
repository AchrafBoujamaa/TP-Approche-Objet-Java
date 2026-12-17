import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.Timer;

/**
 * Contrôleur : reçoit les événements extérieurs (clavier et Timer) et agit sur le modèle.
 *
 * <p>Il ne demande jamais à la vue de se redessiner : avec le pattern Observer, ce sont les
 * entités du modèle qui préviennent la vue lorsqu'elles changent.</p>
 */
public class Controller implements KeyListener, ActionListener {
    private View view;
    private Pong pong;

    /** Déclenche {@link #actionPerformed(ActionEvent)} toutes les 10 ms. */
    private Timer timer;

    public Controller(View view, Pong pong) {
        this.view = view;
        this.pong = pong;
        view.addListeners(this);

        // la vue s'abonne à la balle et à la raquette
        pong.getBall().add(view);
        pong.getPaddle().add(view);

        // premier affichage : la vue ne crée l'image d'une entité qu'à sa première notification ;
        // sans ces deux lignes, la raquette n'apparaîtrait qu'au premier appui sur une flèche
        pong.getBall().notifyObserver();
        pong.getPaddle().notifyObserver();

        timer = new Timer(10, this);
        timer.start();
    }

    /** Tic du Timer : fait avancer la balle tant qu'elle existe. */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (pong.getBall() != null) pong.moveBall();
    }

    /** Flèches gauche/droite : déplacent la raquette. */
    @Override
    public void keyPressed(KeyEvent kev) {
        switch (kev.getKeyCode()) {
            case KeyEvent.VK_LEFT:  pong.moveLeft();  break;
            case KeyEvent.VK_RIGHT: pong.moveRight(); break;
        }
    }

    @Override
    public void keyReleased(KeyEvent kev) {}

    @Override
    public void keyTyped(KeyEvent kev) {}
}
