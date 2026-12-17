/**
 * Missile, tiré par le joueur ou par un ennemi.
 *
 * <p>Chaque missile se déplace tout seul dans son propre thread ({@link Runnable}) et se
 * détruit lorsqu'il sort de la zone de jeu.</p>
 *
 * <p>Le signe de {@code speed} indique le tireur : l'axe y étant orienté vers le bas,
 * un missile du joueur monte ({@code speed < 0}) et un missile ennemi descend
 * ({@code speed > 0}).</p>
 */
public class Bullet extends Entity implements Runnable {

    /** Bas de la zone de jeu : au-delà, le missile est détruit. */
    private int maxPositionY;

    /** Déplacement vertical à chaque pas (négatif : monte, positif : descend). */
    private int speed;

    /** Missile figé pendant la pause ou en fin de partie ({@code volatile} : écrit par un autre thread). */
    private volatile boolean pause = false;

    public Bullet(int speed, String imgPath, int x, int y, int maxPositionY) {
        super(imgPath, x, y);
        this.speed = speed;
        this.maxPositionY = maxPositionY;
    }

    public int getSpeed() { return speed; }

    /** Fige ou libère le missile : son thread continue de tourner mais ne le déplace plus. */
    public void setPause(boolean pause) { this.pause = pause; }

    /**
     * Déplace le missile (et notifie la vue grâce à {@code super.move}), puis le détruit
     * s'il est sorti de la zone de jeu.
     */
    @Override
    public void move(int shiftX, int shiftY) {
        super.move(shiftX, shiftY);
        if (getY() < 0 || getY() > maxPositionY)
            kill();
    }

    /**
     * Code exécuté par le thread du missile : un pas toutes les 10 ms tant qu'il est vivant
     * (sauf en pause).
     * Quand {@link #move} appelle {@code kill()}, la boucle s'arrête et le thread se termine.
     */
    @Override
    public void run() {
        while (isalive()) {
            try {
                Thread.sleep(10);
                if (!pause) move(0, speed);
            } catch (InterruptedException e) {}
        }
    }
}
