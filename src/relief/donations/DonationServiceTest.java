
package relief.donations;

import java.nio.file.Paths;
import java.util.List;

public class DonationServiceTest {

    public static void main(String[] args) throws Exception {

        DonationRepository repository =
                new DonationRepository(Paths.get("donation_test.db"));

        DonationService service =
                new DonationService(repository);

        // Test 1: Register donation
        Donation donation =
                service.registerDonation("Mona", "Medical Kits", 15, "2027-01-01");

        if (donation.getId() <= 0) {
            throw new AssertionError("Donation was not saved.");
        }

        System.out.println("TEST 1 PASSED: Donation registered.");

        // Test 2: Verify donation
        service.verifyDonation(donation);

        if (donation.getStatus() != DonationStatus.VERIFIED) {
            throw new AssertionError("Donation verification failed.");
        }

        System.out.println("TEST 2 PASSED: Donation verified.");

        // Test 3: Check database persistence
        List<Donation> donations = service.getAllDonations();

        Donation retrieved = null;

        for (Donation item : donations) {
            if (item.getId() == donation.getId()) {
                retrieved = item;
                break;
            }
        }

        if (retrieved == null ||
                retrieved.getStatus() != DonationStatus.VERIFIED) {
            throw new AssertionError("Verified status was not persisted.");
        }

        System.out.println("TEST 3 PASSED: Verified status persisted.");

        // Test 4: Prevent processing twice
        try {
            service.rejectDonation(donation);
            throw new AssertionError(
                    "A verified donation should not be rejected again."
            );
        } catch (IllegalStateException expected) {
            System.out.println(
                    "TEST 4 PASSED: Duplicate status transition prevented."
            );
        }

        // Test 5: Reject another donation
        Donation secondDonation =
                service.registerDonation("Omar", "Blankets", 10, "");

        service.rejectDonation(secondDonation);

        if (secondDonation.getStatus() != DonationStatus.REJECTED) {
            throw new AssertionError("Donation rejection failed.");
        }

        System.out.println("TEST 5 PASSED: Donation rejected.");

        System.out.println("\nALL SERVICE TESTS PASSED.");
    }
}
