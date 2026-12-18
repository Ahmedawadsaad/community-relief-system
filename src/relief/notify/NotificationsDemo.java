package relief.notify;

/**
 * Small console demo for the Notifications & Reports module.
 * Run it to see the Observer pattern working end to end:
 * events are published, subscribers react, and reports are printed.
 */
public class NotificationsDemo {

    public static void main(String[] args) throws Exception {
        java.nio.file.Path db = java.nio.file.Path.of("notify-demo.db");
        java.nio.file.Files.deleteIfExists(db);

        ReliefEventPublisher publisher = new ReliefEventPublisher();

        PartnerNotifier partners = new PartnerNotifier(java.util.Arrays.asList(
            ReliefEvent.Kind.REQUEST_SUBMITTED,
            ReliefEvent.Kind.REQUEST_PROCESSED,
            ReliefEvent.Kind.DONATION_RECEIVED));
        publisher.subscribe(partners);

        ShortageEscalator escalator = new ShortageEscalator(5);
        publisher.subscribe(escalator);

        relief.ReliefRequestFacade requests =
            new relief.ReliefRequestFacade(db, publisher);

        // 1) A partner submits a request -> partners get notified.
        relief.ReliefRequest first = requests.submitRequest(relief.ReliefRequest.Type.FOOD,
            "Al-Amal Family", "Weekly food box");
        requests.submitRequest(relief.ReliefRequest.Type.MEDICAL,
            "Hope Center", "First aid kits");

        // 2) Admin processes one request -> partners get notified again.
        requests.processRequest(first.id);

        // 3) A donation arrives -> partners get notified.
        publisher.publish(new ReliefEvent(
            ReliefEvent.Kind.DONATION_RECEIVED,
            "Donation from Tarek: 30 x Rice bags"));

        // 4) Stock drops -> shortage escalator raises an alert.
        publisher.publish(new ReliefEvent(
            ReliefEvent.Kind.STOCK_LOW,
            "Item Rice bags has 4 left"));

        // 5) Print the reports.
        System.out.println(partners.getNotifications());
        System.out.println("Partner notification count: " + partners.getCount());
        System.out.println();
        for (String alert : escalator.getAlerts()) {
            System.out.println(alert);
        }
    }
}
