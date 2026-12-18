
package relief.donations;

import java.nio.file.Paths;
import java.util.List;

public class DonationRepositoryTest {

    public static void main(String[] args) throws Exception {

        DonationRepository repository =
                new DonationRepository(Paths.get("donation_test.db"));

        // Create a donation
        Donation donation =
                new Donation("Ahmed", "Rice", 20, "2027-06-30");

        // Save it
        long id = repository.saveDonation(donation);

        System.out.println("Saved donation ID: " + id);

        // Retrieve donations
        List<Donation> donations =
                repository.getAllDonations();

        // Verify results
        if (donations.isEmpty()) {
            throw new AssertionError("No donations were retrieved.");
        }

        Donation retrieved = donations.get(0);

        if (retrieved.getId() != id) {
            throw new AssertionError("Incorrect donation ID.");
        }

        if (!retrieved.getDonorName().equals("Ahmed")) {
            throw new AssertionError("Incorrect donor name.");
        }

        if (!retrieved.getItemName().equals("Rice")) {
            throw new AssertionError("Incorrect item name.");
        }

        if (retrieved.getQuantity() != 20) {
            throw new AssertionError("Incorrect quantity.");
        }

        if (retrieved.getStatus() != DonationStatus.RECEIVED) {
            throw new AssertionError("Incorrect donation status.");
        }

        if (retrieved.getReceivedAt() == null) {
            throw new AssertionError("Missing received timestamp.");
        }

        System.out.println("Retrieved donation:");
        System.out.println("ID: " + retrieved.getId());
        System.out.println("Donor: " + retrieved.getDonorName());
        System.out.println("Item: " + retrieved.getItemName());
        System.out.println("Quantity: " + retrieved.getQuantity());
        System.out.println("Status: " + retrieved.getStatus());
        System.out.println("Received at: " + retrieved.getReceivedAt());

        System.out.println("\nALL DONATION TESTS PASSED.");
    }
}
