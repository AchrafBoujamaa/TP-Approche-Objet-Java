/**
 * Vaisseau du joueur : une {@link Entity} pilotée au clavier.
 *
 * <p>Par rapport à la raquette du Pong, il ne peut pas sortir de la zone de jeu.</p>
 */
public class Sprite extends Entity {

    /** Bord droit de la zone de jeu, en pixels. */
    private int maxPositionX;

    public Sprite(String imgPath, int x, int y, int maxPositionX) {
        super(imgPath, x, y);          // construit d'abord la partie Entity
        this.maxPositionX = maxPositionX;
    }

    /** Déplace le vaisseau de 10 px vers la droite, sans dépasser le bord. */
    public void moveRight() {
        if (getX() + sizeX() + 10 <= maxPositionX)
            move(10, 0);
    }

    /** Déplace le vaisseau de 10 px vers la gauche, sans dépasser le bord. */
    public void moveLeft() {
        if (getX() - 10 >= 0)
            move(-10, 0);
    }
}
