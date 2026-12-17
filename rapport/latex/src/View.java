import java.awt.Color;
import java.awt.Font;
import java.util.Hashtable;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Vue de l'application : la fenêtre, le choix du jeu, le message d'état et les entités.
 *
 * <p>Comme aux TP1 et TP2, la vue est un {@link Observer} de chaque entité et ne connaît aucun
 * jeu : la même vue affiche Pong et Space Invaders.</p>
 */
public class View implements Observer {
    JFrame frame = new JFrame("Jeux");
    JPanel panel = new JPanel();

    /** Associe à chaque entité l'image ({@code JLabel}) qui la représente à l'écran. */
    Hashtable<Entity, JLabel> table;

    /** Bouton « Play » / « Pause ». */
    private JButton button;

    /** Liste déroulante de choix du jeu. */
    private JComboBox<String> comboBox;

    /** Message affiché au centre (« PAUSE », « GAGNÉ ! », « PERDU ! »). */
    private JLabel message;

    public View() {
        table = new Hashtable<Entity, JLabel>();
        panel.setLayout(null);

        // bouton : la commande reste "Play" même quand le texte devient "Pause"
        button = new JButton("Play");
        button.setActionCommand("Play");
        // sans setFocusable(false), le bouton garderait le focus après un clic
        // et les flèches n'arriveraient plus à la fenêtre
        button.setFocusable(false);
        panel.add(button);
        button.setBounds(180, 0, 80, 20);

        // liste déroulante des jeux (textes = noms de TypeGame, en minuscules)
        String[] strcomboBox = { "Pong", "SpaceInvaders" };
        comboBox = new JComboBox<String>(strcomboBox);
        comboBox.setFocusable(false);
        comboBox.setBounds(40, 0, 140, 20);
        panel.add(comboBox);

        // message centré, en gros caractères
        message = new JLabel("", JLabel.CENTER);
        message.setFont(new Font("SansSerif", Font.BOLD, 36));
        message.setBounds(0, 150, 385, 50);
        panel.add(message);

        frame.add(panel);
        frame.pack();
        frame.setSize(400, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    /** Branche le clavier et le bouton sur le contrôleur (délégation). */
    public void addListeners(Controller controller) {
        frame.addKeyListener(controller);
        button.addActionListener(controller);
    }

    /** @return le jeu sélectionné dans la liste (« Pong » ou « SpaceInvaders ») */
    public String getTypeGame() {
        return (String) comboBox.getSelectedItem();
    }

    /**
     * Affiche un message au centre de la fenêtre (chaîne vide : aucun message).
     * Appelée par le contrôleur, depuis le thread Swing.
     */
    public void setMessage(String text, Color color) {
        if (!text.equals(message.getText())) {
            message.setText(text);
            message.setForeground(color);
            panel.setComponentZOrder(message, 0);   // toujours devant les images
        }
    }

    /** Le bouton affiche l'action qu'il déclenchera : « Pause » pendant le jeu, « Play » sinon. */
    public void setButtonText(String text) {
        if (!text.equals(button.getText())) button.setText(text);
    }

    /**
     * Appelée par le thread qui a modifié l'entité (missile, bloc d'ennemis, Timer...).
     * <p>Swing n'est pas thread-safe : modifier les composants depuis un autre thread que le sien
     * provoque des erreurs de dessin ({@code ArrayIndexOutOfBoundsException} dans
     * {@code JComponent.paint}). La mise à jour est donc confiée au thread Swing avec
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
