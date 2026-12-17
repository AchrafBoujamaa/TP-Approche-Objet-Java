import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Bloc d'ennemis qui se déplace de manière synchronisée.
 *
 * <p>Le bloc avance horizontalement ; dès qu'un lutin atteint un bord, <b>tout</b> le bloc
 * descend d'un cran, change de sens et accélère. Il se déplace dans son propre thread.</p>
 */
public class Enemies implements Runnable {

    /**
     * Lutins ennemis encore en vie.
     * <p>{@link CopyOnWriteArrayList} : la liste est parcourue par le thread du bloc
     * ({@link #move()}) pendant que les collisions en retirent des lutins (Timer Swing).
     * Avec une {@code ArrayList}, on obtiendrait une {@code ConcurrentModificationException}.</p>
     */
    private List<Entity> sprites;

    /** Bord droit de la zone de jeu. */
    private int maxPositionX;

    /** Niveau du joueur : le bloc s'arrête lorsqu'il l'atteint. */
    private int maxPositionY;

    /** Pas horizontal : positif vers la droite, négatif vers la gauche. */
    private int speed;

    /** Le thread du bloc tourne tant que ce booléen est vrai. */
    private volatile boolean alive;

    /** Bloc figé pendant la pause ou en fin de partie. */
    private volatile boolean pause = false;

    /** Descente du bloc à chaque bord, en pixels. */
    private static final int STEP_DOWN = 10;

    /** Vitesse horizontale maximale, pour que le jeu reste jouable. */
    private static final int MAX_SPEED = 6;

    /**
     * Crée le bloc en grille.
     * @param rows         nombre de lignes
     * @param cols         nombre de colonnes
     * @param maxPositionX bord droit de la zone de jeu
     * @param maxPositionY niveau du joueur
     */
    public Enemies(int rows, int cols, int maxPositionX, int maxPositionY) {
        this.maxPositionX = maxPositionX;
        this.maxPositionY = maxPositionY;
        this.speed = 1;
        this.alive = true;
        sprites = new CopyOnWriteArrayList<Entity>();

        // lutins espacés de 40 px horizontalement et de 30 px verticalement
        for (int row = 0; row < rows; row++)
            for (int col = 0; col < cols; col++)
                sprites.add(new Entity("alien.png", 20 + col * 40, 20 + row * 30));
    }

    public int getSpeed()          { return speed; }
    public List<Entity> getList()  { return sprites; }
    public boolean isalive()       { return alive; }

    /** Fige ou libère le bloc : son thread continue de tourner mais ne le déplace plus. */
    public void setPause(boolean pause) { this.pause = pause; }

    /** Arrête le déplacement et détruit tous les ennemis (chaque {@code kill()} notifie la vue). */
    public void kill() {
        alive = false;
        for (Entity e : sprites) e.kill();
    }

    /**
     * Déplace tout le bloc d'un pas.
     * <p>On décide <b>d'abord</b> pour tout le bloc (un lutin va-t-il toucher un bord ?), puis
     * on applique la même action à tous. Si l'on testait et déplaçait les lutins un par un, les
     * premiers auraient déjà avancé quand le dernier touche le bord, et le bloc se « casserait ».</p>
     */
    public void move() {
        // 1) un des lutins va-t-il sortir de l'écran au prochain pas ?
        boolean edge = false;
        for (Entity e : sprites) {
            int nextX = e.getX() + speed;
            if (nextX < 0 || nextX + e.sizeX() > maxPositionX) { edge = true; break; }
        }

        if (edge) {
            // 2a) bord atteint : tout le bloc descend, change de sens et accélère
            for (Entity e : sprites) e.move(0, STEP_DOWN);
            int abs = Math.min(Math.abs(speed) + 1, MAX_SPEED);
            speed = (speed > 0) ? -abs : abs;
        } else {
            // 2b) sinon : tout le bloc avance horizontalement
            for (Entity e : sprites) e.move(speed, 0);
        }
    }

    /** @return {@code true} si un ennemi a atteint le niveau du joueur */
    public boolean reachedBottom() {
        for (Entity e : sprites)
            if (e.getY() + e.sizeY() >= maxPositionY) return true;
        return false;
    }

    /** Code exécuté par le thread du bloc : un pas toutes les 50 ms (sauf en pause). */
    @Override
    public void run() {
        while (alive) {
            try {
                Thread.sleep(50);
                if (pause) continue;
                if (sprites.isEmpty()) { alive = false; break; }   // tous détruits : victoire
                move();
                if (reachedBottom()) alive = false;               // arrivés en bas : arrêt
            } catch (InterruptedException e) {}
        }
    }
}
