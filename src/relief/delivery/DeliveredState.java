package relief.delivery;

public class DeliveredState extends BaseDeliveryState {
    @Override
    public String getName() {
        return "Delivered";
    }

    @Override
    public boolean isFinal() {
        return true;
    }
}
