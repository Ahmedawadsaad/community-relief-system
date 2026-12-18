package relief.notify;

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

        relief.ReliefRequestFacade requests = new relief.ReliefRequestFacade(db, publisher);

        relief.ReliefRequest first = requests.submitRequest(relief.ReliefRequest.Type.FOOD,
            "Al-Amal Family", "Weekly food box");
        requests.submitRequest(relief.ReliefRequest.Type.MEDICAL, "Hope Center", "First aid kits");

        requests.processRequest(first.getId());

        publisher.publish(new ReliefEvent(ReliefEvent.Kind.DONATION_RECEIVED, "Donation from Tarek: 30 x Rice bags"));

        publisher.publish(new ReliefEvent(ReliefEvent.Kind.STOCK_LOW, "Item Rice bags has 4 left", null, 4));

        System.out.println(partners.getNotifications());
        System.out.println("Partner notification count: " + partners.getCount());
        System.out.println();
        for (String alert : escalator.getAlerts()) {
            System.out.println(alert);
        }
    }
}
