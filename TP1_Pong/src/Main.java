/**
 * TP1 -- Le jeu Pong (version finale : MVC + pattern Observer).
 *
 * <p>Point d'entrée. L'ordre de création suit les dépendances : le modèle, puis la vue,
 * puis le contrôleur qui relie les deux.</p>
 *
 * <p>Compilation et lancement, depuis ce dossier :
 * {@code javac *.java} puis {@code java Main}.</p>
 */
public class Main {
    public static void main(String[] arg) {
        Pong pong = new Pong();                             // modèle
        View view = new View();                             // vue (ne connaît pas le modèle)
        Controller controller = new Controller(view, pong); // contrôleur
    }
}
