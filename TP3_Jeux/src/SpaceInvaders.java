import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Jeu Space Invaders, repris du TP2 et intégré à l'application.
 *
 * <ul>
 *   <li>Win : tous les ennemis sont détruits ;</li>
 *   <li>Lost : les ennemis atteignent le niveau du joueur, ou le joueur est touché.</li>
 * </ul>
 * <p>Il implémente {@link Runnable} : son thread déclenche périodiquement les tirs ennemis.</p>
 */
public class SpaceInvaders extends Game implements Runnable {

    /** Dimensions utiles de la zone de jeu, en pixels. */
    public static final int WIDTH  = 385;
    public static final int HEIGHT = 360;

    /** Probabilité de tir de chaque ennemi, à chaque tour de 100 ms (bloc tout en haut). */
    public static final double ShootProbability = 0.004;

    /** Vue à abonner aux entités créées par le jeu. */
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

    /** Crée la partie : joueur, bloc d'ennemis, et démarre les threads. */
    public SpaceInvaders(View view) {
        this.view = view;
        bullets = new CopyOnWriteArrayList<Bullet>();

        // le joueur est centré en bas de l'écran ; le jeu abonne lui-même la vue
        playerSprite = new Sprite("player.png", 0, 0, WIDTH);
        playerSprite.setX((WIDTH - playerSprite.sizeX()) / 2);
        playerSprite.setY(HEIGHT - playerSprite.sizeY() - 10);
        playerSprite.add(view);
        playerSprite.notifyObserver();

        // bloc de 3 lignes x 7 colonnes, qui s'arrête au niveau du joueur
        enemies = new Enemies(3, 7, WIDTH, playerSprite.getY());
        for (Entity e : enemies.getList()) {
            e.add(view);
            e.notifyObserver();
        }

        new Thread(enemies).start();         // thread du bloc d'ennemis
        new Thread(this).start();            // thread des tirs ennemis
    }

    public Sprite getSprite()        { return playerSprite; }
    public Enemies getEnemies()      { return enemies; }
    public List<Bullet> getBullets() { return bullets; }

    // Commandes ignorées hors de l'état Play ; le joueur peut aussi avoir été détruit (null).
    @Override
    public void moveRight() { if (playing() && playerSprite != null) playerSprite.moveRight(); }

    @Override
    public void moveLeft()  { if (playing() && playerSprite != null) playerSprite.moveLeft(); }

    /**
     * Play / Pause. Les ennemis et les missiles bougent dans leurs propres threads :
     * il faut donc leur transmettre la pause pour qu'ils se figent.
     */
    @Override
    public void togglePlayPause() {
        super.togglePlayPause();
        freeze(isPause());
    }

    /** Fige (ou libère) le bloc d'ennemis et tous les missiles en vol. */
    private void freeze(boolean frozen) {
        enemies.setPause(frozen);
        for (Bullet b : bullets) b.setPause(frozen);
    }

    /** Tir du joueur (barre d'espace) : un missile part du milieu du vaisseau vers le haut. */
    @Override
    public void launchPlayerBullet() {
        if (!playing() || playerSprite == null) return;
        int x = playerSprite.getX() + playerSprite.sizeX() / 2;
        int y = playerSprite.getY() - 10;
        launchBullet(x, y, -1);              // vitesse négative : le missile monte
    }

    /**
     * Tirs ennemis : chaque ennemi tire au hasard sous lui. La probabilité augmente quand le bloc
     * descend (×1 en haut, jusqu'à ×3 en bas).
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

    /** Crée un missile, abonne la vue <b>avant</b> de démarrer son thread, puis le démarre. */
    private void launchBullet(final int x, final int y, final int speed) {
        Bullet bullet = new Bullet(speed, "shoot1.png", x, y, HEIGHT);
        bullet.add(view);
        bullets.add(bullet);
        new Thread(bullet).start();
    }

    /**
     * Appelée toutes les 10 ms par le Timer : teste la fin de partie, puis les collisions.
     * <p>Voir le TP2 pour le détail des collisions (parcours des ennemis refait pour chaque
     * missile, suppression par {@code remove(enemy)} sur la {@code CopyOnWriteArrayList}).</p>
     */
    @Override
    public void collisions() {
        if (!playing()) return;

        // fin de partie
        if (enemies.getList().isEmpty()) {                          // victoire
            win();
            freeze(true);
            return;
        }
        if (playerSprite == null || enemies.reachedBottom()) {     // défaite
            lose();
            freeze(true);
            return;
        }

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
                        enemy.kill();
                        bullet.kill();
                        bullets.remove(bullet);
                        enemies.getList().remove(enemy);
                        return;
                    }
                }
            }
        }
    }

    /** Arrête la partie et efface toutes ses entités (avant de lancer un autre jeu). */
    @Override
    public void kill() {
        super.kill();
        enemies.kill();                      // arrête le bloc et donc les tirs ennemis
        for (Bullet b : bullets) b.kill();   // arrête les threads des missiles
        bullets.clear();
        if (playerSprite != null) { playerSprite.kill(); playerSprite = null; }
    }

    /** Thread des tirs ennemis : un tour toutes les 100 ms, sauf en pause. */
    @Override
    public void run() {
        while (enemies.isalive() && !isOver()) {
            try {
                Thread.sleep(100);
                if (playing()) launchEnemyBullet();
            } catch (InterruptedException e) {}
        }
    }
}
