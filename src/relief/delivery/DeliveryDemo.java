package relief.delivery;

import relief.dispatch.Skill;
import relief.dispatch.Volunteer;

import java.util.EnumSet;

public final class DeliveryDemo {
    public static void main(String[] args) {
        Volunteer volunteer = new Volunteer("V900", "Amina Example", EnumSet.of(Skill.LOGISTICS), true);
        Delivery delivery = new Delivery(101L, 9001L, null, 1L, "Family Food Kit", 2);

        printStatus(delivery);
        delivery.assignTo(volunteer);
        printStatus(delivery);
        delivery.schedulePickup("2026-12-20 10:30");
        printStatus(delivery);
        delivery.confirmPickup();
        printStatus(delivery);
        delivery.reportFailure("Nobody at the address");
        printStatus(delivery);
        delivery.retry();
        printStatus(delivery);
        delivery.assignTo(volunteer);
        delivery.schedulePickup("2026-12-21 09:00");
        delivery.confirmPickup();
        delivery.confirmHandoff("Head of household");
        printStatus(delivery);

        try {
            delivery.cancel("too late");
        } catch (IllegalStateException e) {
            System.out.println("Invalid transition rejected: " + e.getMessage());
        }

        System.out.println("Volunteer available: " + volunteer.isAvailable());
        System.out.println("Attempts: " + delivery.getAttempts());
    }

    private static void printStatus(Delivery delivery) {
        System.out.println("Delivery " + delivery.getId()
            + " status: " + delivery.getStatus());
    }
}
