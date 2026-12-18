package relief.notify;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Subscribed observer: raises an alert whenever stock is running low. */
public class ShortageEscalator implements ReliefObserver {

    private final int minimumLevel;
    private final List<String> alerts = new ArrayList<>();

    public ShortageEscalator(int minimumLevel) {
        if (minimumLevel < 0) throw new IllegalArgumentException("Minimum level cannot be negative.");
        this.minimumLevel = minimumLevel;
    }

    @Override public void onEvent(ReliefEvent event) {
        if (event.getKind() != ReliefEvent.Kind.STOCK_LOW) return;

        String message = event.getMessage();
        // Messages look like "Item name has 4 left" - read the number at the end.
        int level = -1;
        try {
            level = Integer.parseInt(message.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException ignored) {
        }

        if (level >= 0 && level <= minimumLevel) {
            alerts.add("SHORTAGE ALERT (min " + minimumLevel + "): " + message);
        }
    }

    public List<String> getAlerts() {
        return Collections.unmodifiableList(alerts);
    }
}
