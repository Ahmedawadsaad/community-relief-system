package relief.notify;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Keeps a list of subscribers and tells them all when an event happens.
 * Other modules publish events here instead of talking to each other directly.
 */
public class ReliefEventPublisher {

    private final List<ReliefObserver> observers = new ArrayList<>();
    private final List<ReliefEvent> history = new ArrayList<>();

    public void subscribe(ReliefObserver observer) {
        if (observer == null) throw new IllegalArgumentException("Observer cannot be null.");
        observers.add(observer);
    }

    public void publish(ReliefEvent event) {
        if (event == null) throw new IllegalArgumentException("Event cannot be null.");
        history.add(event);
        for (ReliefObserver observer : observers) {
            observer.onEvent(event);
        }
    }

    /** All events published so far, oldest first. Used by the report screen. */
    public List<ReliefEvent> getHistory() {
        return Collections.unmodifiableList(new ArrayList<>(history));
    }
}
