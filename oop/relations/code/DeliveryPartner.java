package relations.code;

public class DeliveryPartner {
    private final String name;
    private Order currentOrder;

    public DeliveryPartner(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
    public Order getCurrentOrder(){
        return currentOrder;
    }

    public boolean isFree() {
        return currentOrder == null;
    }

    void link(Order order) {
        currentOrder = order;
    }

    void unlink() {
        currentOrder = null;
    }

    @Override
    public String toString() {
        return isFree() ? name + " (free)" : name + " (delivering " + currentOrder.getId() + ")";
    }
}
