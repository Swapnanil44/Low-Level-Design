package relations.code;

public class MenuItem {
    private final String name;
    private final double price;

    public MenuItem(String name, double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("price muct be positive");
        }
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return name + " " + price;
    }
}
