/**
 * Observateur du pattern Observer.
 *
 * <p>Toute classe qui veut être prévenue des changements d'un {@link Observable} implémente
 * cette interface et s'abonne avec {@code observable.add(this)}.</p>
 */
public interface Observer {

    /**
     * Appelée par l'objet observé à chaque changement.
     * @param objet l'objet qui vient de changer
     */
    public void update(Observable objet);
}
