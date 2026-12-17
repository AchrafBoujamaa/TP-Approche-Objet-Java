import javax.swing.ImageIcon;

/**
 * Élément affichable du jeu (balle, raquette, vaisseau, alien, missile...).
 *
 * <p>Une entité a une position, une image et un état « vivant ». Elle est {@link Observable} :
 * chaque déplacement ou destruction prévient automatiquement la vue, qui reçoit l'entité
 * concernée et met à jour son image. La vue n'a donc pas besoin de connaître le jeu.</p>
 */
class Entity extends Observable {

    /** Position du coin supérieur gauche, en pixels (l'axe y est orienté vers le bas). */
    int x, y;

    /** Image de l'entité, chargée depuis le dossier des classes compilées. */
    ImageIcon image;

    /** {@code volatile} : lu et écrit par plusieurs threads (missiles, ennemis, Swing). */
    volatile boolean alive = true;

    /**
     * Crée une entité.
     * @param imgPath nom du fichier image (ex. {@code "ball.png"}), placé à côté des .class
     * @param x       position horizontale initiale
     * @param y       position verticale initiale
     */
    public Entity(String imgPath, int x, int y) {
        this.x = x;
        this.y = y;
        alive = true;
        // getResource cherche l'image à côté des .class : si elle est absente, il renvoie null
        image = new ImageIcon(getClass().getResource(imgPath));
    }

    public ImageIcon getimage() { return image; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }

    /** @return largeur de l'image, en pixels */
    public int sizeX() { return image.getIconWidth(); }

    /** @return hauteur de l'image, en pixels */
    public int sizeY() { return image.getIconHeight(); }

    public boolean isalive() { return alive; }

    /**
     * Détruit l'entité et prévient la vue, qui retire alors son image.
     * (Sans cette notification, l'image d'une entité morte resterait figée à l'écran.)
     */
    public void kill() {
        alive = false;
        notifyObserver();
    }

    /**
     * Déplace l'entité puis prévient la vue.
     * @param shiftX décalage horizontal (positif vers la droite)
     * @param shiftY décalage vertical (positif vers le bas)
     */
    public void move(int shiftX, int shiftY) {
        x += shiftX;
        y += shiftY;
        notifyObserver();
    }

    /**
     * Teste le chevauchement de deux rectangles englobants.
     * <p>Les deux rectangles ne se touchent PAS si l'un est entièrement à droite, à gauche,
     * au-dessus ou en dessous de l'autre ; dans tous les autres cas, ils se chevauchent.</p>
     * @param e l'autre entité
     * @return {@code true} si les deux entités se touchent
     */
    public boolean collides(final Entity e) {
        int xm1 = getX();                 // bords de cette entité
        int ym1 = getY();
        int xp1 = getX() + sizeX();
        int yp1 = getY() + sizeY();
        int xm2 = e.getX();               // bords de l'autre entité
        int ym2 = e.getY();
        int xp2 = e.getX() + e.sizeX();
        int yp2 = e.getY() + e.sizeY();
        return !(xm2 > xp1 || xm1 > xp2 || ym2 > yp1 || ym1 > yp2);
    }
}
