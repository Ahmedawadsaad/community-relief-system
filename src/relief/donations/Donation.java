
package relief.donations;

import java.time.LocalDateTime;

public class Donation {

    private long id;
    private String donorName;
    private String itemName;
    private int quantity;
    private LocalDateTime receivedAt;
    private String expirationDate; // simple text date, e.g. "2026-05-31"
    private DonationStatus status;

    // Constructor for a new donation
    public Donation(String donorName, String itemName, int quantity, String expirationDate) {
        this(0, donorName, itemName, quantity,
                LocalDateTime.now(), expirationDate, DonationStatus.RECEIVED);
    }

    // Constructor for restoring a donation from the database
    public Donation(long id, String donorName, String itemName,
                    int quantity, LocalDateTime receivedAt,
                    String expirationDate, DonationStatus status) {

        if (id < 0) {
            throw new IllegalArgumentException("ID cannot be negative.");
        }

        if (donorName == null || donorName.trim().isEmpty()) {
            throw new IllegalArgumentException("Donor name cannot be empty.");
        }

        if (itemName == null || itemName.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        if (receivedAt == null || status == null) {
            throw new IllegalArgumentException("Timestamp and status are required.");
        }

        this.id = id;
        this.donorName = donorName.trim();
        this.itemName = itemName.trim();
        this.quantity = quantity;
        this.receivedAt = receivedAt;
        this.expirationDate = (expirationDate == null || expirationDate.trim().isEmpty())
                ? "" : expirationDate.trim();
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive.");
        }
        this.id = id;
    }

    public String getDonorName() {
        return donorName;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public DonationStatus getStatus() {
        return status;
    }

    public void setStatus(DonationStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }
        this.status = status;
    }
}
