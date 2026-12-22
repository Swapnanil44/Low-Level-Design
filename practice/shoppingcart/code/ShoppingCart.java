package shoppingcart.code;

import java.util.ArrayList;
import java.util.List;

class ShoppingCart {
    private static final String VALID_CODE = "SAVE10";
    private static final double DISCOUNT_RATE = 0.10;

    private static class Item {
        private final String name;
        private final double price;

        Item(String name, double price) {
            this.name = name;
            this.price = price;
        }
    }

    private final List<Item> items = new ArrayList<>();
    private boolean discountApplied = false;
    private boolean checkedOut = false;

    public ShoppingCart() {
    }

    public boolean addItem(String name, double price) {
        if (checkedOut) {
            return false;
        }
        items.add(new Item(name, price));
        return true;
    }

    public boolean applyDiscount(String code) {
        if (checkedOut || discountApplied || !VALID_CODE.equals(code)) {
            return false;
        }
        discountApplied = true;
        return true;
    }

    public double getTotal() {
        double sum = 0;
        for (Item item : items) {
            sum += item.price;
        }
        return discountApplied ? sum * (1 - DISCOUNT_RATE) : sum;
    }

    public boolean checkout() {
        if (checkedOut || items.isEmpty()) {
            return false;
        }
        checkedOut = true;
        return true;
    }

    public boolean isCheckedOut() {
        return checkedOut;
    }
}
