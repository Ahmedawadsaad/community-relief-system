package relief.notify;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PartnerNotifier implements ReliefObserver {
    private List<ReliefEvent> notifications = new ArrayList<>();

    private List<ReliefEvent.Kind> visibleKinds;

    public PartnerNotifier(List<ReliefEvent.Kind> visibleKinds) {
        if (visibleKinds == null || visibleKinds.isEmpty()) {
            throw new IllegalArgumentException("Visible kinds are required.");
        }
        this.visibleKinds = visibleKinds;
    }

    @Override
    public void onEvent(ReliefEvent event) {
        if (visibleKinds.contains(event.getKind())) {
            notifications.add(event);
        }
    }

    public List<ReliefEvent> getNotifications() {
        return Collections.unmodifiableList(new ArrayList<>(notifications));
    }

    public List<ReliefEvent> getNotificationsFor(long partnerId) {
        List<ReliefEvent> list = new ArrayList<>();
        for (ReliefEvent event : notifications) {
            if (event.getPartnerId() != null && event.getPartnerId() == partnerId) {
                list.add(event);
            }
        }
        return list;
    }

    public int getCount() {
        return notifications.size();
    }
}
