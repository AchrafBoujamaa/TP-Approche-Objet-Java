import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Modèle du jeu Space Invaders : le joueur, le bloc d'ennemis, les missiles et les collisions.
 *
 * <p>Il implémente {@link Runnable} : son thread déclenche périodiquement les tirs ennemis.</p>
 */
public class SpaceInvaders implements Runnable {

    /** Dimensions utiles de la zone de jeu, en pixels. */
    public static final int WIDTH  = 385;
    public static final int HEIGHT = 360;

    /** Probabilité de tir de chaque ennemi, à chaque tour de 100 ms (bloc tout en haut). */
    public static final double ShootProbability = 0.004;

    /** Vue à abonner aux entités créées par le jeu (ennemis, missiles). */
    private View view;

    private Enemies enemies;

    /**
     * Tous les missiles en vol (joueur et ennemis).
     * <p>{@link CopyOnWriteArrayList} : la liste est modifiée par trois threads différents
     * (thread Swing lors d'un tir, thread des tirs ennemis, Timer des collisions).</p>
     */
    private List<Bullet> bullets;

    /** Vaisseau du joueur ; {@code null} une fois détruit. */
    Sprite playerSprite;

    public SpaceInvaders(View view) {
        this.view = view;
        bullets = new CopyOnWriteArrayList<Bullet>();

        // le joueur est centré en bas de l'écran
        playerSprite = new Sprite("player.png", 0, 0, WIDTH);
        playerSprite.setX((WIDTH - playerSprite.sizeX()) / 2);
        playerSprite.setY(HEIGHT - playerSprite.sizeY() - 10);

        // bloc de 3 lignes x 7 colonnes, qui s'arrête au niveau du joueur
        enemies = new Enemies(3, 7, WIDTH, playerSprite.getY());
        for (Entity e : enemies.getList()) {
            e.add(view);                     // la vue observe chaque ennemi
            e.notifyObserver();              // premier affichage
        }

        new Thread(enemies).start();         // thread du bloc d'ennemis
        new Thread(this).start();            // thread des tirs ennemis
    }

    public Sprite getSprite()        { return playerSprite; }
    public Enemies getEnemies()      { return enemies; }
    public List<Bullet> getBullets() { return bullets; }

    // Le joueur peut avoir été détruit : on vérifie avant de l'utiliser (sinon NullPointerException).
    public void moveRight() { if (playerSprite != null) playerSprite.moveRight(); }
    public void moveLeft()  { if (playerSprite != null) playerSprite.moveLeft(); }

    /** Tir du joueur (barre d'espace) : un missile part du milieu du vaisseau vers le haut. */
    public void launchPlayerBullet() {
        if (playerSprite == null) return;
        int x = playerSprite.getX() + playerSprite.sizeX() / 2;
        int y = playerSprite.getY() - 10;
        launchBullet(x, y, -1);
    }

    /**
     * Tirs ennemis : chaque ennemi tire au hasard sous lui.
     * <p>On tire un nombre aléatoire entre 0 et 1 ; s'il est inférieur à la probabilité, on crée
     * un missile. La probabilité augmente quand le bloc descend (×1 en haut, jusqu'à ×3 en bas) :
     * plus le bloc se rapproche du joueur, plus il tire souvent.</p>
     */
    public void launchEnemyBullet() {
        double probability = ShootProbability * (1 + 2.0 * lowestEnemyY() / HEIGHT);
        for (Entity enemy : enemies.getList()) {
            if (Math.random() < probability) {
                int x = enemy.getX() + enemy.sizeX() / 2;
                int y = enemy.getY() + enemy.sizeY();
                launchBullet(x, y, 2);       // vitesse positive : le missile descend
            }
        }
    }

    /** @return l'ordonnée de l'ennemi le plus bas */
    private int lowestEnemyY() {
        int max = 0;
        for (Entity e : enemies.getList()) max = Math.max(max, e.getY());
        return max;
    }

    /**
     * Crée un missile, l'abonne à la vue et démarre son thread.
     * <p>L'abonnement se fait <b>avant</b> {@code start()} : sinon le thread pourrait déplacer
     * le missile avant que la vue soit abonnée (situation de compétition).</p>
     */
    private void launchBullet(final int x, final int y, final int speed) {
        Bullet bullet = new Bullet(speed, "shoot1.png", x, y, HEIGHT);
        bullet.add(view);
        bullets.add(bullet);
        new Thread(bullet).start();
    }

    /**
     * Teste les collisions entre missiles et vaisseaux (appelée toutes les 10 ms par le Timer).
     * <ul>
     *   <li>missile ennemi ({@code speed > 0}) qui touche le joueur : les deux sont détruits ;</li>
     *   <li>missile du joueur ({@code speed < 0}) qui touche un ennemi : les deux sont détruits ;</li>
     *   <li>missile sorti de l'écran (déjà tué par {@code Bullet.move}) : retiré de la liste.</li>
     * </ul>
     * <p>Le parcours des ennemis est refait pour <b>chaque</b> missile : un itérateur unique
     * créé hors de la boucle (code du sujet) serait épuisé dès le premier missile.</p>
     */
    public void collisions() {
        for (Bullet bullet : bullets) {

            // missile sorti de l'écran : on le retire de la liste
            if (!bullet.isalive()) {
                bullets.remove(bullet);
                continue;
            }

            // missile ennemi qui touche le joueur
            if (playerSprite != null && bullet.getSpeed() > 0 && bullet.collides(playerSprite)) {
                playerSprite.kill();
                bullet.kill();
                bullets.remove(bullet);
                playerSprite = null;
                return;
            }

            // missile du joueur qui touche un ennemi
            if (bullet.getSpeed() < 0) {
                for (Entity enemy : enemies.getList()) {
                    if (bullet.collides(enemy)) {
                        enemy.kill();                       // notifie la vue -> image retirée
                        bullet.kill();                      // arrête le thread du missile
                        bullets.remove(bullet);
                        enemies.getList().remove(enemy);    // remove() direct : l'itérateur
                        return;                             // d'une CopyOnWriteArrayList n'en a pas
                    }
                }
            }
        }
    }

    /** Code exécuté par le thread des tirs ennemis : un tour toutes les 100 ms. */
    @Override
    public void run() {
        while (enemies.isalive()) {
            try {
                Thread.sleep(100);
                launchEnemyBullet();
            } catch (InterruptedException e) {}
        }
    }
}
