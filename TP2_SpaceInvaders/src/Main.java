/**
 * TP2 -- Le jeu Space Invaders (version finale : joueur, ennemis, tirs, collisions).
 *
 * <p>La vue est créée avant le jeu, car {@link SpaceInvaders} en a besoin pour abonner la vue
 * aux entités qu'il crée (ennemis, missiles).</p>
 *
 * <p>Compilation et lancement, depuis ce dossier :
 * {@code javac *.java} puis {@code java Main}.
 * Commandes : flèches gauche/droite pour se déplacer, espace pour tirer.</p>
 */
public class Main {
    public static void main(String[] arg) {
        View view = new View();
        SpaceInvaders game = new SpaceInvaders(view);
        Controller controller = new Controller(view, game);
    }
}
