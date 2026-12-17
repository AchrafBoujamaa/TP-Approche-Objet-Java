/**
 * TP3 -- Application de jeux : Pong et Space Invaders, créés par une fabrique.
 *
 * <p>{@code Main} ne crée que la vue et le contrôleur : les jeux sont créés par
 * {@link GameFactory} lorsque l'utilisateur clique sur « Play ».</p>
 *
 * <p>Compilation et lancement, depuis ce dossier :
 * {@code javac *.java} puis {@code java Main}.
 * Choisir un jeu dans la liste puis cliquer sur « Play » ; le même bouton met en pause.
 * Flèches gauche/droite pour se déplacer, espace pour tirer (Space Invaders).</p>
 */
public class Main {
    public static void main(String[] arg) {
        View view = new View();
        Controller controller = new Controller(view);
    }
}
