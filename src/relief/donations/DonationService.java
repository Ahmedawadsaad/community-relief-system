
package relief.donations;

import java.sql.SQLException;
import java.util.List;

public class DonationService {

    private final DonationRepository repository;

    public DonationService(DonationRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "Donation repository cannot be null."
            );
        }

        this.repository = repository;
    }

    public Donation registerDonation(
            String donorName,
            String itemName,
            int quantity) throws SQLException {

        Donation donation =
                new Donation(donorName, itemName, quantity);

        repository.saveDonation(donation);

        return donation;
    }

    public List<Donation> getAllDonations() throws SQLException {
        return repository.getAllDonations();
    }

    public void verifyDonation(Donation donation) throws SQLException {
        updateStatus(donation, DonationStatus.VERIFIED);
    }

    public void rejectDonation(Donation donation) throws SQLException {
        updateStatus(donation, DonationStatus.REJECTED);
    }

    private void updateStatus(
            Donation donation,
            DonationStatus newStatus) throws SQLException {

        if (donation == null) {
            throw new IllegalArgumentException(
                    "Donation cannot be null."
            );
        }

        if (donation.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Donation must be saved before updating its status."
            );
        }

        if (donation.getStatus() != DonationStatus.RECEIVED) {
            throw new IllegalStateException(
                    "Only received donations can be verified or rejected."
            );
        }

        repository.updateStatus(donation.getId(), newStatus);
        donation.setStatus(newStatus);
    }
}
