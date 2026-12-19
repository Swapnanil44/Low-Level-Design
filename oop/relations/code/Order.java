package relations.code;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class Order {
    private static int nxtId = 101;

    private final String id;
    private final Customer customer;
    private final Restaurant restaurant;
    private DeliveryPartner partner;
    private OrderStatus status = OrderStatus.OPEN;
    private final List<OrderLine> lines = new ArrayList<>();
    private double discount;

    public Order(Customer customer, Restaurant resturant) {
        if (!resturant.isOpen()) {
            throw new IllegalStateException("The " + resturant.getName() + "is closed");
        }
        this.id = "O" + nxtId++;
        this.customer = customer;
        this.restaurant = resturant;
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Restaurant getResturant() {
        return restaurant;
    }

    public DeliveryPartner getDeliveryPartner() {
        return partner;
    }
    public Restaurant getRestaurant(){
        return restaurant;
    }

    public double getDiscount(){
        return discount;
    }

    public List<OrderLine> getLines(){
        return Collections.unmodifiableList(lines);
    }

    public void addItem(MenuItem item, int quantity){
        requireStatus(OrderStatus.OPEN, "add items to");
        if(quantity <= 0){
            throw new IllegalArgumentException("quantity must be posititve");
        }
        lines.add(new OrderLine(item, quantity));
    }

    public double subtotal(){
        double sum = 0;
        for (OrderLine line: lines){
            sum += line.total();
        }
        return sum;
    }

    public double total(){
        return subtotal() - discount;
    }

    public void place() {
        requireStatus(OrderStatus.OPEN, "place");
        if(lines.isEmpty()){
            throw new IllegalStateException("Can't place order " + id + " : it has no items");
        }
        status = OrderStatus.PLACED;
    }

    public void place(Coupon cupon){
        place();
        discount = cupon.discountOn(subtotal());
    }

    public void assign(DeliveryPartner partner) {
        requireStatus(OrderStatus.PLACED, "assign");
        if (!partner.isFree()) {
            throw new IllegalStateException("Delivery partner " + partner.getName() + " is already assigned to "
                    + partner.getCurrentOrder().getId());
        }
        this.partner = partner;
        partner.link(this);
        status = OrderStatus.OUT_FOR_DELIVERY;
    }

    public void markDelivered() {
        requireStatus(OrderStatus.OUT_FOR_DELIVERY, "deliver");
        partner.unlink();
        status = OrderStatus.DELIVERED;
    }

    private void requireStatus(OrderStatus expected, String action) {
        if (status != expected) {
            throw new IllegalStateException("Cannot " + action + " when  order " + id + " status is " + status);
        }
    }

    @Override
    public String toString() {
        String by = (partner == null) ? "" : " by " + partner.getName();
        return id + " " + customer + " from " + restaurant.getName() + ": " + status + by;
    }
}
