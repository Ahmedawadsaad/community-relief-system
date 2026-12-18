package relief.notify;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Subscribed observer: keeps the notifications that partners should see. */
public class PartnerNotifier implements ReliefObserver {

    private final List<ReliefEvent> notifications = new ArrayList<>();

    /** Only these event kinds are shown to partners; others are ignored. */
    private final List<ReliefEvent.Kind> visibleKinds;

    public PartnerNotifier(List<ReliefEvent.Kind> visibleKinds) {
        if (visibleKinds == null || visibleKinds.isEmpty())
            throw new IllegalArgumentException("Visible kinds are required.");
        this.visibleKinds = visibleKinds;
    }

    @Override public void onEvent(ReliefEvent event) {
        if (visibleKinds.contains(event.getKind())) {
            notifications.add(event);
        }
    }

    public List<ReliefEvent> getNotifications() {
        return Collections.unmodifiableList(new ArrayList<>(notifications));
    }

    public int getCount() { return notifications.size(); }
}
