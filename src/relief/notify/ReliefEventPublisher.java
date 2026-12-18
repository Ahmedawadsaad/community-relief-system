package relief.notify;

import java.util.ArrayList;
import java.util.List;

public class ReliefEventPublisher {
    private List<ReliefObserver> observers = new ArrayList<>();

    public void subscribe(ReliefObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null.");
        }
        observers.add(observer);
    }

    public void publish(ReliefEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null.");
        }
        for (ReliefObserver observer : observers) {
            observer.onEvent(event);
        }
    }
}
