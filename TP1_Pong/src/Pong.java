/**
 * Modèle du jeu Pong : une balle et une raquette, et la logique de rebond.
 *
 * <p>Le modèle ne connaît ni la vue ni Swing. Ce sont ses entités ({@link Entity}), observables,
 * qui préviennent la vue à chaque déplacement (parties IV et V du TP).</p>
 */
public class Pong {
    Entity ball;
    Entity paddle;

    /** Sens de déplacement de la balle : +1 ou -1 sur chaque axe. */
    int speedX, speedY;

    public Pong() {
        ball = new Entity("ball.png", 0, 0);
        paddle = new Entity("paddle.png", 200, 300);
        speedX = 1;
        speedY = 1;
    }

    /** @return la balle, ou {@code null} si elle a été perdue */
    public Entity getBall()   { return ball; }
    public Entity getPaddle() { return paddle; }

    /** Déplace la raquette de 10 px vers la droite (flèche droite). */
    public void moveRight() { paddle.move(10, 0); }

    /** Déplace la raquette de 10 px vers la gauche (flèche gauche). */
    public void moveLeft()  { paddle.move(-10, 0); }

    /**
     * Fait avancer la balle d'un pas (appelée à chaque tic du Timer).
     * <p>Rebonds sur les bords gauche, droit et haut, et sur la raquette. Si la balle passe
     * sous la raquette, elle est détruite : {@code kill()} prévient la vue qui retire son image.</p>
     */
    public void moveBall() {
        if (ball.getX() > 400) speedX = -1;          // bord droit
        if (ball.getX() < 0)   speedX = 1;           // bord gauche
        if (ball.getY() < 0)   speedY = 1;           // bord haut
        if (ball.collides(paddle)) speedY = -1;      // rebond sur la raquette
        ball.move(speedX, speedY);                   // déplace + notifie la vue
        if (ball.getY() > 300) { ball.kill(); ball = null; }   // balle perdue
    }
}
