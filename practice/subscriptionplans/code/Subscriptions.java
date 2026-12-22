package subscriptionplans.code;

import java.util.ArrayList;
import java.util.List;

abstract class Plan {
    private final String customer;
    private final String tier;

    protected Plan(String customer, String tier) {
        this.customer = customer;
        this.tier = tier;
    }

    public abstract double monthlyCost();

    public String invoiceLine() {
        return String.format(java.util.Locale.US,
            "%s (%s): $%.2f", customer, tier, monthlyCost());
    }
}

class FreePlan extends Plan {
    FreePlan(String customer) {
        super(customer, "Free");
    }

    @Override
    public double monthlyCost() {
        return 0.0;
    }
}

class ProPlan extends Plan {
    private static final double PRICE_PER_SEAT = 12;
    private final int seats;

    ProPlan(String customer, int seats) {
        super(customer, "Pro");
        this.seats = seats;
    }

    @Override
    public double monthlyCost() {
        return PRICE_PER_SEAT * seats;
    }
}

class EnterprisePlan extends Plan {
    private static final double PRICE_PER_SEAT = 20;
    private final int seats;
    private final double discountPercent;

    EnterprisePlan(String customer, int seats, double discountPercent) {
        super(customer, "Enterprise");
        this.seats = seats;
        this.discountPercent = discountPercent;
    }

    @Override
    public double monthlyCost() {
        return PRICE_PER_SEAT * seats * (1 - discountPercent / 100);
    }
}

class Subscriptions {
    private final List<Plan> plans = new ArrayList<>();

    public Subscriptions() {
    }

    public int addFree(String customer) {
        plans.add(new FreePlan(customer));
        return plans.size() - 1;
    }

    public int addPro(String customer, int seats) {
        plans.add(new ProPlan(customer, seats));
        return plans.size() - 1;
    }

    public int addEnterprise(String customer, int seats, double discountPercent) {
        plans.add(new EnterprisePlan(customer, seats, discountPercent));
        return plans.size() - 1;
    }

    public double monthlyCost(int index) {
        return plans.get(index).monthlyCost();
    }

    public String invoiceLine(int index) {
        return plans.get(index).invoiceLine();
    }

    public double totalMonthly() {
        double sum = 0;
        for (Plan plan : plans) {
            sum += plan.monthlyCost();
        }
        return sum;
    }

    public int planCount() {
        return plans.size();
    }
}
