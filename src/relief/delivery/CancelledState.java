package relief.delivery;

public class CancelledState extends BaseDeliveryState {
    @Override
    public String getName() {
        return "Cancelled";
    }

    @Override
    public boolean isFinal() {
        return true;
    }
}
