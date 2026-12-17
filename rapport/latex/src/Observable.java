import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Sujet observé du pattern Observer.
 *
 * <p>Un objet observable tient la liste de ses observateurs (ses « abonnés ») et les prévient
 * à chaque changement en appelant {@link #notifyObserver()}. C'est ainsi que le modèle prévient
 * la vue qu'elle doit se redessiner, sans connaître la classe concrète de la vue.</p>
 *
 * <p>Classe abstraite (et non interface) car elle contient un attribut et du code.</p>
 */
public abstract class Observable {

    /**
     * Abonnés de cet objet.
     * <p>{@link CopyOnWriteArrayList} plutôt qu'{@code ArrayList} : la liste peut être parcourue
     * par un thread (notification) pendant qu'un autre la modifie (abonnement). Chaque écriture
     * travaille sur une copie, donc un parcours en cours n'est jamais perturbé
     * (pas de {@code ConcurrentModificationException}).</p>
     */
    private List<Observer> observers = new CopyOnWriteArrayList<>();

    /**
     * Abonne un observateur à cet objet.
     * @param obs l'observateur à prévenir lors des changements
     */
    public void add(Observer obs) {
        observers.add(obs);
    }

    /** Prévient tous les abonnés que cet objet a changé. */
    public void notifyObserver() {
        for (Observer o : observers) o.update(this);
    }
}
