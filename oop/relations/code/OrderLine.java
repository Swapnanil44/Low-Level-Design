package relations.code;

public class OrderLine {
    private final MenuItem item;
    private final int quantity;

    OrderLine(MenuItem item, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("qnatity must be posititve");
        }
        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public double total() {
        return item.getPrice() * quantity;
    }

    @Override
    public String toString(){
        return item.getName() + "X" + quantity;
    }
}
