
package relief.donations;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import relief.InventoryService;
import relief.notify.ReliefEvent;
import relief.notify.ReliefEventPublisher;

public class DonationService {

    private final DonationRepository repository;
    private final InventoryService inventoryService;
    private final ReliefEventPublisher publisher;

    public DonationService(DonationRepository repository) {
        this(repository, null, null);
    }

    // Full constructor: donations can be added to stock and announced.
    public DonationService(DonationRepository repository,
                           InventoryService inventoryService,
                           ReliefEventPublisher publisher) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "Donation repository cannot be null."
            );
        }

        this.repository = repository;
        this.inventoryService = inventoryService;
        this.publisher = publisher;
    }

    public Donation registerDonation(
            String donorName,
            String itemName,
            int quantity,
            String expirationDate) throws SQLException {

        checkExpirationDate(expirationDate);

        Donation donation =
                new Donation(donorName, itemName, quantity, expirationDate);

        repository.saveDonation(donation);

        if (publisher != null) {
            publisher.publish(new ReliefEvent(
                    ReliefEvent.Kind.DONATION_RECEIVED,
                    "Donation #" + donation.getId() + " from " + donorName
                    + ": " + quantity + " x " + itemName));
        }

        return donation;
    }

    public List<Donation> getAllDonations() throws SQLException {
        return repository.getAllDonations();
    }

    public Donation findDonation(long id) throws SQLException {
        for (Donation donation : repository.getAllDonations()) {
            if (donation.getId() == id) {
                return donation;
            }
        }
        throw new IllegalArgumentException("Donation #" + id + " not found.");
    }

    private void checkExpirationDate(String date) {
        if (date == null || date.trim().isEmpty()) {
            return;
        }
        try {
            LocalDate.parse(date.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Expiration date must look like 2027-05-31.");
        }
    }

    public void verifyDonation(Donation donation) throws SQLException {
        updateStatus(donation, DonationStatus.VERIFIED);
        addVerifiedDonationToStock(donation);
    }

    // A verified donation is accepted, so its quantity joins warehouse stock.
    private void addVerifiedDonationToStock(Donation donation) throws SQLException {
        if (inventoryService == null) return;
        long itemId = inventoryService.findOrCreateItem(donation.getItemName());
        inventoryService.releaseStock(itemId, donation.getQuantity());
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
