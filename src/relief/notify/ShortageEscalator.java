package relief.notify;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ShortageEscalator implements ReliefObserver {
    private int minimumLevel;
    private List<String> alerts = new ArrayList<>();

    public ShortageEscalator(int minimumLevel) {
        if (minimumLevel < 0) {
            throw new IllegalArgumentException("Minimum level cannot be negative.");
        }
        this.minimumLevel = minimumLevel;
    }

    @Override
    public void onEvent(ReliefEvent event) {
        if (event.getKind() == ReliefEvent.Kind.SHORTAGE_ESCALATED) {
            alerts.add("UNMET NEED: " + event.getMessage());
            return;
        }
        if (event.getKind() != ReliefEvent.Kind.STOCK_LOW) {
            return;
        }

        if (event.getLevel() != null && event.getLevel() <= minimumLevel) {
            alerts.add("SHORTAGE ALERT (min " + minimumLevel + "): " + event.getMessage());
        }
    }

    public List<String> getAlerts() {
        return Collections.unmodifiableList(alerts);
    }
}
