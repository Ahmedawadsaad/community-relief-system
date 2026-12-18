package relief.notify;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ShortageEscalator implements ReliefObserver {

    private final int minimumLevel;
    private final List<String> alerts = new ArrayList<>();

    public ShortageEscalator(int minimumLevel) {
        if (minimumLevel < 0) throw new IllegalArgumentException("Minimum level cannot be negative.");
        this.minimumLevel = minimumLevel;
    }

    @Override public void onEvent(ReliefEvent event) {
        if (event.getKind() == ReliefEvent.Kind.SHORTAGE_ESCALATED) {
            alerts.add("UNMET NEED: " + event.getMessage());
            return;
        }
        if (event.getKind() != ReliefEvent.Kind.STOCK_LOW) return;

        int level = event.getLevel() != null ? event.getLevel() : lastNumber(event.getMessage());
        if (level >= 0 && level <= minimumLevel) {
            alerts.add("SHORTAGE ALERT (min " + minimumLevel + "): " + event.getMessage());
        }
    }

    private int lastNumber(String message) {
        String[] words = message.split("[^0-9]+");
        for (int i = words.length - 1; i >= 0; i--) {
            if (!words[i].isEmpty()) return Integer.parseInt(words[i]);
        }
        return -1;
    }

    public List<String> getAlerts() {
        return Collections.unmodifiableList(alerts);
    }
}
