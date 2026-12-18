package relief.donations;

import relief.data.Database;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DonationRepository {
    private Database db;

    public DonationRepository(Path database) throws SQLException {
        if (database == null) {
            throw new IllegalArgumentException("Database path is required.");
        }

        db = new Database(database);

        try (Connection connection = db.open(); Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS donations (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "donor_name TEXT NOT NULL, " +
                            "item_name TEXT NOT NULL, " +
                            "quantity INTEGER NOT NULL CHECK(quantity > 0), " +
                            "received_at TEXT NOT NULL, " +
                            "expiration_date TEXT, " +
                            "status TEXT NOT NULL)"
            );
        }
    }

    public long saveDonation(Donation donation) throws SQLException {
        if (donation == null) {
            throw new IllegalArgumentException("Donation cannot be null.");
        }

        if (donation.getId() != 0) {
            throw new IllegalArgumentException("Only new donations can be saved.");
        }

        String sql =
                "INSERT INTO donations " +
                        "(donor_name, item_name, quantity, received_at, expiration_date, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";

        try (Connection connection = db.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, donation.getDonorName());
            statement.setString(2, donation.getItemName());
            statement.setInt(3, donation.getQuantity());
            statement.setString(4, donation.getReceivedAt().toString());
            statement.setString(5, donation.getExpirationDate());
            statement.setString(6, donation.getStatus().name());

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Missing donation ID.");
                }

                long id = result.getLong(1);
                donation.setId(id);

                return id;
            }
        }
    }

    public List<Donation> getAllDonations() throws SQLException {
        List<Donation> donations = new ArrayList<>();

        String sql = "SELECT * FROM donations ORDER BY id DESC";

        try (Connection connection = db.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                Donation donation = new Donation(
                        result.getLong("id"),
                        result.getString("donor_name"),
                        result.getString("item_name"),
                        result.getInt("quantity"),
                        LocalDateTime.parse(result.getString("received_at")),
                        result.getString("expiration_date"),
                        DonationStatus.valueOf(result.getString("status"))
                );

                donations.add(donation);
            }
        }

        return donations;
    }

    public void updateStatus(long id, DonationStatus status) throws SQLException {
        if (id <= 0 || status == null) {
            throw new IllegalArgumentException("Invalid donation ID or status.");
        }

        if (status == DonationStatus.RECEIVED) {
            throw new IllegalArgumentException("Cannot change a donation back to RECEIVED.");
        }

        String sql = "UPDATE donations SET status = ? WHERE id = ? AND status = 'RECEIVED'";

        try (Connection connection = db.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setLong(2, id);

            if (statement.executeUpdate() != 1) {
                throw new IllegalStateException("Donation not found or already processed.");
            }
        }
    }
}
