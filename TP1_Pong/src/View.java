import java.util.Hashtable;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Vue du jeu : la fenêtre Swing et l'affichage des entités.
 *
 * <p>La vue est un {@link Observer} : elle s'abonne à chaque entité et reçoit dans
 * {@link #update(Observable)} l'entité qui vient de changer. Elle ne connaît <b>pas</b> le
 * modèle ({@code Pong}) : on pourrait la remplacer sans modifier le jeu (partie V du TP).</p>
 */
public class View implements Observer {
    JFrame frame = new JFrame("Pong");
    JPanel panel = new JPanel();

    /** Associe à chaque entité l'image ({@code JLabel}) qui la représente à l'écran. */
    Hashtable<Entity, JLabel> table;

    public View() {
        table = new Hashtable<Entity, JLabel>();
        panel.setLayout(null);                       // positionnement libre (setBounds)
        frame.add(panel);
        frame.pack();
        frame.setSize(400, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    /**
     * Branche le clavier de la fenêtre sur le contrôleur.
     * <p>Délégation : la fenêtre appartient à la vue, c'est donc elle qui fait le branchement
     * à la demande du contrôleur, qui n'a pas besoin de connaître {@code JFrame}.</p>
     */
    public void addListeners(Controller controller) {
        frame.addKeyListener(controller);
    }

    /**
     * Met à jour l'image de l'entité qui vient de changer. Trois cas :
     * <ul>
     *   <li>entité morte et affichée : on retire son image ;</li>
     *   <li>entité vivante pas encore affichée : on crée son image ;</li>
     *   <li>entité vivante déjà affichée : on déplace son image.</li>
     * </ul>
     */
    @Override
    public void update(Observable obs) {
        Entity entity = (Entity) obs;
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
            jlabel.setBounds(entity.getX(), entity.getY(), 60, 20);
        }
        else if (entity.isalive() && jlabel != null) {
            jlabel.setBounds(entity.getX(), entity.getY(), 60, 20);
        }

        frame.getContentPane().repaint();
    }
}
