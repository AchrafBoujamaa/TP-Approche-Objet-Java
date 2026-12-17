/**
 * Fabrique de jeux (pattern Factory).
 *
 * <p>C'est la <b>seule</b> classe du programme qui connaît les jeux concrets ({@link Pong},
 * {@link SpaceInvaders}). Le contrôleur lui demande un jeu et reçoit un {@link Game} : il reste
 * faiblement couplé, et ajouter un jeu ne modifie que cette classe.</p>
 *
 * <p>Correction du sujet : {@code public static class GameFactory} ne compile pas
 * ({@code static} n'est permis que pour une classe imbriquée). La classe est donc normale,
 * et ses méthodes sont statiques pour être appelées sans instancier la fabrique.</p>
 */
public class GameFactory {

    /**
     * Crée le jeu demandé.
     * @param type jeu à créer
     * @param view vue à abonner aux entités du jeu
     * @return le jeu créé, vu comme un {@link Game}
     */
    public static Game createGame(TypeGame type, View view) {
        Game game = null;
        switch (type) {
            case PONG:
                game = new Pong(view);
                break;
            case SPACEINVADERS:
                game = new SpaceInvaders(view);
                break;
        }
        return game;
    }

    /** @return un jeu « vide », qui ignore toutes les commandes (avant le premier Play) */
    public static Game createGame() { return new Game(); }
}
