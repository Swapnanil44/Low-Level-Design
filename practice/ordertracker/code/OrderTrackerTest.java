package ordertracker.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Order Tracker. Run from anywhere:  practice/test.sh ordertracker */
public class OrderTrackerTest {
    public static void main(String[] args) {
        System.out.println("Design Order Tracker");

        section("Examples from the problem");
        test("Example 1: PLACED offers PACKED or CANCELLED, packing is one step", () -> {
            OrderTracker order = new OrderTracker();
            eq("PLACED", order.status());
            eq(List.of("PACKED", "CANCELLED"), Arrays.asList(order.allowedNext()));
            eq(true, order.advanceTo("PACKED"));
            eq("PACKED", order.status());
            eq(1, order.stepCount());
        });
        test("Example 2: PLACED can't jump to SHIPPED, but can be cancelled", () -> {
            OrderTracker order = new OrderTracker();
            eq(false, order.advanceTo("SHIPPED"));
            eq("PLACED", order.status());
            eq(true, order.advanceTo("CANCELLED"));
            eq(true, order.isTerminal());
            eq(1, order.stepCount());
        });

        section("The OrderStatus enum on its own");
        test("allowedNext for each status, in the order the problem lists them", () -> {
            eq(List.of(OrderStatus.PACKED, OrderStatus.CANCELLED), OrderStatus.PLACED.allowedNext());
            eq(List.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED), OrderStatus.PACKED.allowedNext());
            eq(List.of(OrderStatus.DELIVERED), OrderStatus.SHIPPED.allowedNext());
            eq(List.of(), OrderStatus.DELIVERED.allowedNext());
            eq(List.of(), OrderStatus.CANCELLED.allowedNext());
        });
        test("only DELIVERED and CANCELLED are terminal", () -> {
            eq(false, OrderStatus.PLACED.isTerminal());
            eq(false, OrderStatus.PACKED.isTerminal());
            eq(false, OrderStatus.SHIPPED.isTerminal());
            eq(true, OrderStatus.DELIVERED.isTerminal());
            eq(true, OrderStatus.CANCELLED.isTerminal());
        });
        test("canAdvanceTo allows exactly the five moves in the table", () -> {
            Set<String> allowed = new TreeSet<>();
            for (OrderStatus from : OrderStatus.values()) {
                for (OrderStatus to : OrderStatus.values()) {
                    if (from.canAdvanceTo(to)) allowed.add(from + "->" + to);
                }
            }
            eq(new TreeSet<>(List.of("PACKED->CANCELLED", "PACKED->SHIPPED", "PLACED->CANCELLED",
                    "PLACED->PACKED", "SHIPPED->DELIVERED")), allowed);
        });
        test("fromName finds every status by its exact name", () -> {
            for (OrderStatus status : OrderStatus.values()) {
                eq(status, OrderStatus.fromName(status.name()));
            }
        });
        test("fromName returns null for unknown or wrongly cased names", () -> {
            eq(null, OrderStatus.fromName("REFUNDED"));
            eq(null, OrderStatus.fromName("packed"));
            eq(null, OrderStatus.fromName("Packed"));
            eq(null, OrderStatus.fromName(""));
            eq(null, OrderStatus.fromName(null));
        });

        section("Workflows");
        test("the full happy path: PLACED -> PACKED -> SHIPPED -> DELIVERED", () -> {
            OrderTracker order = new OrderTracker();
            eq(true, order.advanceTo("PACKED"));
            eq(List.of("SHIPPED", "CANCELLED"), Arrays.asList(order.allowedNext()));
            eq(true, order.advanceTo("SHIPPED"));
            eq(List.of("DELIVERED"), Arrays.asList(order.allowedNext()));
            eq(false, order.isTerminal());
            eq(true, order.advanceTo("DELIVERED"));
            eq("DELIVERED", order.status());
            eq(true, order.isTerminal());
            eq(0, order.allowedNext().length);
            eq(3, order.stepCount());
        });
        test("cancelling after packing", () -> {
            OrderTracker order = new OrderTracker();
            order.advanceTo("PACKED");
            eq(true, order.advanceTo("CANCELLED"));
            eq("CANCELLED", order.status());
            eq(true, order.isTerminal());
            eq(2, order.stepCount());
        });
        test("a shipped order can't be cancelled", () -> {
            OrderTracker order = new OrderTracker();
            order.advanceTo("PACKED");
            order.advanceTo("SHIPPED");
            eq(false, order.advanceTo("CANCELLED"));
            eq("SHIPPED", order.status());
            eq(2, order.stepCount());
        });
        test("terminal orders refuse every move, and the count stays put", () -> {
            OrderTracker delivered = new OrderTracker();
            delivered.advanceTo("PACKED");
            delivered.advanceTo("SHIPPED");
            delivered.advanceTo("DELIVERED");
            OrderTracker cancelled = new OrderTracker();
            cancelled.advanceTo("CANCELLED");
            for (OrderStatus target : OrderStatus.values()) {
                eq(false, delivered.advanceTo(target.name()));
                eq(false, cancelled.advanceTo(target.name()));
            }
            eq("DELIVERED", delivered.status());
            eq(3, delivered.stepCount());
            eq("CANCELLED", cancelled.status());
            eq(1, cancelled.stepCount());
        });
        test("no moving backwards, skipping ahead, or staying in place", () -> {
            OrderTracker order = new OrderTracker();
            eq(false, order.advanceTo("PLACED"));
            eq(false, order.advanceTo("DELIVERED"));
            order.advanceTo("PACKED");
            eq(false, order.advanceTo("PLACED"));
            eq(false, order.advanceTo("PACKED"));
            eq(false, order.advanceTo("DELIVERED"));
            eq("PACKED", order.status());
            eq(1, order.stepCount());
        });
        test("unknown and wrongly cased names are refused without changing anything", () -> {
            OrderTracker order = new OrderTracker();
            eq(false, order.advanceTo("REFUNDED"));
            eq(false, order.advanceTo("packed"));
            eq(false, order.advanceTo(""));
            eq("PLACED", order.status());
            eq(0, order.stepCount());
            eq(List.of("PACKED", "CANCELLED"), Arrays.asList(order.allowedNext()));
        });
        test("a new order: PLACED, 0 steps, not terminal", () -> {
            OrderTracker order = new OrderTracker();
            eq("PLACED", order.status());
            eq(0, order.stepCount());
            eq(false, order.isTerminal());
        });
        test("the queries don't change the order", () -> {
            OrderTracker order = new OrderTracker();
            order.status();
            order.allowedNext();
            order.isTerminal();
            order.stepCount();
            eq("PLACED", order.status());
            eq(0, order.stepCount());
        });
        test("two orders move independently", () -> {
            OrderTracker a = new OrderTracker();
            OrderTracker b = new OrderTracker();
            a.advanceTo("PACKED");
            a.advanceTo("SHIPPED");
            b.advanceTo("CANCELLED");
            eq("SHIPPED", a.status());
            eq(2, a.stepCount());
            eq("CANCELLED", b.status());
            eq(1, b.stepCount());
        });

        section("Design (from the grading criteria)");
        test("OrderStatus is an enum with exactly the five statuses", () -> {
            isTrue(OrderStatus.class.isEnum(), "OrderStatus should be an enum");
            Set<String> names = new TreeSet<>();
            for (OrderStatus s : OrderStatus.values()) {
                names.add(s.name());
            }
            eq(new TreeSet<>(List.of("CANCELLED", "DELIVERED", "PACKED", "PLACED", "SHIPPED")), names);
        });
        test("isTerminal and canAdvanceTo agree with allowedNext for every status", () -> {
            for (OrderStatus from : OrderStatus.values()) {
                eq(from.allowedNext().isEmpty(), from.isTerminal());
                for (OrderStatus to : OrderStatus.values()) {
                    isTrue(from.canAdvanceTo(to) == from.allowedNext().contains(to),
                            "canAdvanceTo(" + to + ") disagrees with allowedNext() for " + from);
                }
            }
        });
        test("changing the list allowedNext returns doesn't change the rules", () -> {
            for (OrderStatus status : OrderStatus.values()) {
                List<OrderStatus> list = status.allowedNext();
                try {
                    if (!list.isEmpty()) list.set(0, OrderStatus.DELIVERED);
                    list.add(OrderStatus.PLACED);
                } catch (UnsupportedOperationException readOnly) {
                    // a read-only list is fine too
                }
            }
            eq(List.of(OrderStatus.PACKED, OrderStatus.CANCELLED), OrderStatus.PLACED.allowedNext());
            eq(List.of(OrderStatus.DELIVERED), OrderStatus.SHIPPED.allowedNext());
            eq(true, OrderStatus.CANCELLED.isTerminal());
            eq(false, OrderStatus.PLACED.canAdvanceTo(OrderStatus.PLACED));
        });
        test("OrderStatus's own data is fixed: its instance fields are private final", () -> {
            for (Field f : OrderStatus.class.getDeclaredFields()) {
                int m = f.getModifiers();
                if (Modifier.isStatic(m) || f.isSynthetic()) continue;
                isTrue(Modifier.isPrivate(m) && Modifier.isFinal(m),
                        "field '" + f.getName() + "' should be private final, so no one can change a status's rules");
            }
        });
        test("no shared mutable static state in OrderStatus or OrderTracker", () -> {
            List<String> statics = new ArrayList<>();
            for (Field f : mutableStaticFields(OrderStatus.class)) statics.add("OrderStatus." + f.getName());
            for (Field f : mutableStaticFields(OrderTracker.class)) statics.add("OrderTracker." + f.getName());
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("OrderTracker is unchanged: a private OrderStatus and a private int step count", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : OrderTracker.class.getDeclaredFields()) {
                if (f.isSynthetic()) continue;
                fields.add(f.getType().getSimpleName() + " " + f.getName());
                isTrue(isPrivate(f), "field '" + f.getName() + "' should be private");
            }
            eq(2, fields.size());
            eq(1, instanceFields(OrderTracker.class, OrderStatus.class).size());
            eq(1, instanceFields(OrderTracker.class, int.class).size());
        });
        test("OrderTracker is unchanged: only its five public methods", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : OrderTracker.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("advanceTo", "allowedNext", "isTerminal", "status", "stepCount")), methods);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                OrderTracker order = new OrderTracker();
                order.advanceTo("REFUNDED");
                order.advanceTo("SHIPPED");
                order.advanceTo("PACKED");
                order.allowedNext();
                order.isTerminal();
                order.status();
                order.stepCount();
                for (OrderStatus s : OrderStatus.values()) {
                    s.allowedNext();
                    s.isTerminal();
                    s.canAdvanceTo(OrderStatus.CANCELLED);
                }
                OrderStatus.fromName("UNKNOWN");
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }
}
