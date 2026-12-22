package discountcalculator.code;

import java.util.ArrayList;
import java.util.List;

abstract class Discount {
    public abstract double apply(double price);

    public abstract String label();

    public String describe(double price) {
        return String.format(java.util.Locale.US,
            "%s: $%.2f -> $%.2f", label(), price, apply(price));
    }
}

class PercentageDiscount extends Discount {
    private final int percent;

    PercentageDiscount(int percent) {
        this.percent = percent;
    }

    @Override
    public double apply(double price) {
        return price * (1 - percent / 100.0);
    }

    @Override
    public String label() {
        return percent + "% off";
    }
}

class FlatDiscount extends Discount {
    private final double amount;

    FlatDiscount(double amount) {
        this.amount = amount;
    }

    @Override
    public double apply(double price) {
        return Math.max(0.0, price - amount);
    }

    @Override
    public String label() {
        return String.format(java.util.Locale.US, "$%.2f off", amount);
    }
}

class BuyOneGetOneFree extends Discount {
    @Override
    public double apply(double price) {
        return price / 2;
    }

    @Override
    public String label() {
        return "Buy 1 Get 1 Free";
    }
}

class PricingEngine {
    private final List<Discount> discounts = new ArrayList<>();

    public PricingEngine() {
    }

    public int addPercentage(int percent) {
        discounts.add(new PercentageDiscount(percent));
        return discounts.size() - 1;
    }

    public int addFlat(double amount) {
        discounts.add(new FlatDiscount(amount));
        return discounts.size() - 1;
    }

    public int addBuyOneGetOne() {
        discounts.add(new BuyOneGetOneFree());
        return discounts.size() - 1;
    }

    public double priceAfter(int index, double price) {
        return discounts.get(index).apply(price);
    }

    public String label(int index) {
        return discounts.get(index).label();
    }

    public String describe(int index, double price) {
        return discounts.get(index).describe(price);
    }

    public int discountCount() {
        return discounts.size();
    }
}
