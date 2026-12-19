package relations.code;

public class BillPrinter {
    public String print(Order order) {                      // dependency on Order: a parameter
        StringBuilder bill = new StringBuilder();           // dependency on StringBuilder: a local variable
        bill.append("Bill ").append(order.getId())
            .append(" | ").append(order.getCustomer().getName())
            .append(" | ").append(order.getRestaurant().getName()).append('\n');
        for (OrderLine line : order.getLines()) {           // dependency on OrderLine: a loop variable
            bill.append(String.format("  %-18s %7.1f%n", line, line.total()));
        }
        if (order.getDiscount() > 0) {
            bill.append(String.format("  %-18s %7.1f%n", "Discount", -order.getDiscount()));
        }
        bill.append(String.format("  %-18s %7.1f", "Total", order.total()));
        return bill.toString();
    }
}
