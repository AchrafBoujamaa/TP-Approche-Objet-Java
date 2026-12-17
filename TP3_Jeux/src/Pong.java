/**
 * Jeu Pong, repris du TP1 et intégré à l'application.
 *
 * <ul>
 *   <li>Win : 5 rebonds sur la raquette ;</li>
 *   <li>Lost : la balle passe sous la raquette.</li>
 * </ul>
 */
public class Pong extends Game {

    /** Haut de la zone de jeu : sous la liste déroulante et le bouton « Play ». */
    public static final int TOP = 25;

    /** Nombre de rebonds sur la raquette pour gagner. */
    public static final int BOUNCES_TO_WIN = 5;

    Entity ball;
    Entity paddle;

    /** Sens de déplacement de la balle : +1 ou -1 sur chaque axe. */
    int speedX, speedY;

    private int bounces = 0;

    /**
     * Crée la partie et abonne la vue à la balle et à la raquette.
     * Le constructeur reçoit la vue comme celui de {@link SpaceInvaders}, pour que la fabrique
     * crée les deux jeux de la même façon.
     */
    public Pong(View view) {
        ball = new Entity("ball.png", 0, TOP);
        paddle = new Entity("paddle.png", 200, 300);
        speedX = 1;
        speedY = 1;

        ball.add(view);
        paddle.add(view);
        ball.notifyObserver();               // premier affichage
        paddle.notifyObserver();
    }

    public Entity getBall()   { return ball; }
    public Entity getPaddle() { return paddle; }
    public int getBounces()   { return bounces; }

    @Override
    public void moveRight() { if (playing()) paddle.move(10, 0); }

    @Override
    public void moveLeft()  { if (playing()) paddle.move(-10, 0); }

    /**
     * Fait avancer la balle d'un pas (à chaque tic du Timer), sauf en pause ou en fin de partie.
     * <p>La balle reste en contact avec la raquette pendant plusieurs tics : on ne compte donc
     * un rebond que si la balle <b>descendait</b> au moment du contact, sinon un seul rebond
     * serait compté plusieurs fois.</p>
     */
    @Override
    public void moveBall() {
        if (ball == null || !playing()) return;
        if (ball.getX() > 400 - ball.sizeX()) speedX = -1;   // bord droit (bord de l'image)
        if (ball.getX() < 0)   speedX = 1;                   // bord gauche
        if (ball.getY() < TOP) speedY = 1;                   // haut, sous les widgets

        if (ball.collides(paddle) && speedY > 0) {           // rebond sur la raquette
            speedY = -1;
            bounces++;
            if (bounces >= BOUNCES_TO_WIN) { win(); return; }
        }

        ball.move(speedX, speedY);
        if (ball.getY() > 300) {                             // balle perdue
            ball.kill();
            ball = null;
            lose();
        }
    }

    /** Efface la balle et la raquette (changement de jeu). */
    @Override
    public void kill() {
        super.kill();
        if (ball != null) { ball.kill(); ball = null; }
        paddle.kill();
    }
}
