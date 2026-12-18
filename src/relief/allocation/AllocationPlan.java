package relief.allocation;

import java.util.Collections;
import java.util.List;

public final class AllocationPlan {
    private final String itemName;
    private final long itemId;
    private final int available;
    private final List<AllocationLine> lines;

    public AllocationPlan(String itemName, long itemId, int available, List<AllocationLine> lines) {
        int total = 0;
        for (AllocationLine line : lines) total += line.getGranted();
        if (total > available) throw new IllegalStateException("Plan for " + itemName + " exceeds available stock.");
        this.itemName = itemName;
        this.itemId = itemId;
        this.available = available;
        this.lines = Collections.unmodifiableList(lines);
    }

    public String getItemName() { return itemName; }
    public long getItemId() { return itemId; }
    public int getAvailable() { return available; }
    public List<AllocationLine> getLines() { return lines; }

    public int getTotalGranted() {
        int total = 0;
        for (AllocationLine line : lines) total += line.getGranted();
        return total;
    }
}
