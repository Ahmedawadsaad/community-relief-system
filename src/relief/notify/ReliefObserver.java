package relief.notify;

/** A subscriber that wants to be told about system events. */
public interface ReliefObserver {
    void onEvent(ReliefEvent event);
}
