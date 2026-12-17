import java.util.Hashtable;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Vue du jeu : la fenêtre Swing et l'affichage des entités.
 *
 * <p>Reprise du TP1 : la vue est un {@link Observer} de chaque entité et ne connaît pas le jeu.
 * Une nouvelle entité (missile...) obtient automatiquement son image à sa première notification.</p>
 */
public class View implements Observer {
    JFrame frame = new JFrame("Space Invaders");
    JPanel panel = new JPanel();

    /** Associe à chaque entité l'image ({@code JLabel}) qui la représente à l'écran. */
    Hashtable<Entity, JLabel> table;

    public View() {
        table = new Hashtable<Entity, JLabel>();
        panel.setLayout(null);
        frame.add(panel);
        frame.pack();
        frame.setSize(400, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    /** Branche le clavier de la fenêtre sur le contrôleur (délégation). */
    public void addListeners(Controller controller) {
        frame.addKeyListener(controller);
    }

    /**
     * Appelée par le thread qui a modifié l'entité (thread d'un missile, du bloc d'ennemis...).
     * <p>Swing n'est pas thread-safe : modifier les composants depuis un autre thread que le sien
     * provoque des erreurs de dessin ({@code ArrayIndexOutOfBoundsException} dans
     * {@code JComponent.paint}). On confie donc la mise à jour au thread Swing avec
     * {@link SwingUtilities#invokeLater}, qui l'exécute entre deux dessins.</p>
     */
    @Override
    public void update(Observable obs) {
        Entity entity = (Entity) obs;
        SwingUtilities.invokeLater(() -> refresh(entity));
    }

    /**
     * Met à jour l'image d'une entité (exécutée uniquement par le thread Swing). Trois cas :
     * entité morte affichée (on retire l'image), entité vivante pas encore affichée (on la crée),
     * entité vivante déjà affichée (on la déplace).
     */
    private void refresh(Entity entity) {
        JLabel jlabel = table.get(entity);

        if (!entity.isalive() && jlabel != null) {
            panel.remove(jlabel);
            table.remove(entity);
        }
        else if (entity.isalive() && jlabel == null) {
            jlabel = new JLabel();
            jlabel.setIcon(entity.getimage());
            table.put(entity, jlabel);
            panel.add(jlabel);
            jlabel.setBounds(entity.getX(), entity.getY(), entity.sizeX(), entity.sizeY());
        }
        else if (entity.isalive() && jlabel != null) {
            jlabel.setBounds(entity.getX(), entity.getY(), entity.sizeX(), entity.sizeY());
        }

        frame.getContentPane().repaint();
    }
}
