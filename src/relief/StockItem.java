package relief;

public class StockItem {
    private long id;
    private String name;
    private int quantity;
    private String location;

    public StockItem(long id, String name, int quantity, String location) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.location = location;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public String toString() {
        return name + " (" + quantity + ")";
    }
}
