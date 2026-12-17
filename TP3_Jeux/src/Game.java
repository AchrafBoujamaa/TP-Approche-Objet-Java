/**
 * Classe mère de tous les jeux.
 *
 * <p>Elle regroupe les méthodes appelées par le contrôleur et l'état de la partie
 * (Play, Pause, Win, Lost). Le contrôleur ne manipule que des {@code Game} : grâce au
 * polymorphisme, il pilote Pong ou Space Invaders sans savoir lequel est en cours.</p>
 *
 * <p>Les commandes ont un corps vide par défaut : chaque jeu redéfinit ({@code @Override})
 * celles qui le concernent. La classe n'est pas abstraite, car la fabrique crée un
 * {@code new Game()} « vide », utilisé avant le premier clic sur « Play ».</p>
 *
 * <p>États : trois booléens suffisent, le pattern State n'est pas nécessaire ici
 * (quatre états qui ne changent qu'une chose : le jeu accepte ou ignore les commandes).
 * Ils sont {@code volatile} car écrits et lus par plusieurs threads.</p>
 */
public class Game {
    /** {@code false} quand la partie est terminée ou arrêtée. */
    volatile boolean alive = true;
    private volatile boolean pause = false;
    private volatile boolean won   = false;
    private volatile boolean lost  = false;

    public boolean isAlive() { return alive; }

    // ---------------------------------------------------------------- pause
    public boolean isPause() { return pause; }

    /** Bascule entre Play et Pause (sans effet sur une partie terminée). */
    public void togglePlayPause() {
        if (isOver()) return;
        pause = !pause;
    }

    // ---------------------------------------------------------- fin de partie
    public boolean isWon()  { return won; }
    public boolean isLost() { return lost; }
    public boolean isOver() { return won || lost; }

    /** Passe dans l'état Win (une seule fois). */
    protected void win()  { if (!isOver()) { won = true;  alive = false; } }

    /** Passe dans l'état Lost (une seule fois). */
    protected void lose() { if (!isOver()) { lost = true; alive = false; } }

    /** @return {@code true} si le jeu accepte les commandes (état Play uniquement) */
    protected boolean playing() { return alive && !pause && !isOver(); }

    // ------------------------------ commandes appelées par le contrôleur
    /** Flèche gauche. */
    public void moveLeft()           {}
    /** Flèche droite. */
    public void moveRight()          {}
    /** Tic du Timer : redéfinie par Pong (déplacement de la balle). */
    public void moveBall()           {}
    /** Tic du Timer : redéfinie par Space Invaders (collisions et fin de partie). */
    public void collisions()         {}
    /** Barre d'espace : redéfinie par Space Invaders. */
    public void launchPlayerBullet() {}

    /** Arrête la partie (threads, entités) avant d'en lancer une autre. */
    public void kill() { alive = false; }
}
