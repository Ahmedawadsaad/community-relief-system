package relief;

public final class StockItem {
    public final long id;
    public final String name;
    public final int quantity;
    public final String location;

    public StockItem(long id, String name, int quantity, String location) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.location = location;
    }

    @Override public String toString() { return name + " (" + quantity + ")"; }
}
