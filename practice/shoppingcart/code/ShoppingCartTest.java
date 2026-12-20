package shoppingcart.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design a Shopping Cart. Run from anywhere:  practice/test.sh shoppingcart */
public class ShoppingCartTest {
    public static void main(String[] args) {
        System.out.println("Design a Shopping Cart");

        section("Examples from the problem");
        test("Example 1: 1000 + 30 = 1030, then SAVE10 makes it 927", () -> {
            ShoppingCart cart = new ShoppingCart();
            eq(true, cart.addItem("Laptop", 1000));
            eq(true, cart.addItem("Mouse", 30));
            near(1030.0, cart.getTotal());
            eq(true, cart.applyDiscount("SAVE10"));
            near(927.0, cart.getTotal());
        });
        test("Example 2: after checkout, adding is refused and the total stays 20", () -> {
            ShoppingCart cart = new ShoppingCart();
            eq(true, cart.addItem("Book", 20));
            eq(true, cart.checkout());
            eq(false, cart.addItem("Pen", 5));
            near(20.0, cart.getTotal());
            eq(true, cart.isCheckedOut());
        });

        section("An open cart");
        test("a new cart: total 0, not checked out", () -> {
            ShoppingCart cart = new ShoppingCart();
            near(0.0, cart.getTotal());
            eq(false, cart.isCheckedOut());
        });
        test("prices add up, including decimals and duplicate names", () -> {
            ShoppingCart cart = new ShoppingCart();
            cart.addItem("Pen", 1.25);
            cart.addItem("Pen", 1.25);
            cart.addItem("Notebook", 3.5);
            near(6.0, cart.getTotal());
        });
        test("a free item (price 0) is still an item: it can be checked out", () -> {
            ShoppingCart cart = new ShoppingCart();
            eq(true, cart.addItem("Sticker", 0));
            near(0.0, cart.getTotal());
            eq(true, cart.checkout());
        });
        test("getTotal doesn't change the cart", () -> {
            ShoppingCart cart = new ShoppingCart();
            cart.addItem("Mug", 12);
            cart.getTotal();
            cart.getTotal();
            near(12.0, cart.getTotal());
            eq(false, cart.isCheckedOut());
        });

        section("The discount");
        test("only the exact code \"SAVE10\" is accepted", () -> {
            ShoppingCart cart = new ShoppingCart();
            cart.addItem("Lamp", 100);
            eq(false, cart.applyDiscount("save10"));
            eq(false, cart.applyDiscount("SAVE20"));
            eq(false, cart.applyDiscount("SAVE10 "));
            eq(false, cart.applyDiscount(""));
            near(100.0, cart.getTotal());
            eq(true, cart.applyDiscount("SAVE10"));
            near(90.0, cart.getTotal());
        });
        test("the discount applies once: a second SAVE10 is refused and changes nothing", () -> {
            ShoppingCart cart = new ShoppingCart();
            cart.addItem("Lamp", 100);
            eq(true, cart.applyDiscount("SAVE10"));
            eq(false, cart.applyDiscount("SAVE10"));
            near(90.0, cart.getTotal());
        });
        test("a wrong code first doesn't use up the discount", () -> {
            ShoppingCart cart = new ShoppingCart();
            cart.addItem("Lamp", 100);
            eq(false, cart.applyDiscount("WRONG"));
            eq(true, cart.applyDiscount("SAVE10"));
            near(90.0, cart.getTotal());
        });
        test("the discount on an empty cart covers items added later", () -> {
            ShoppingCart cart = new ShoppingCart();
            eq(true, cart.applyDiscount("SAVE10"));
            near(0.0, cart.getTotal());
            cart.addItem("Chair", 50);
            cart.addItem("Desk", 150);
            near(180.0, cart.getTotal());
        });
        test("items added after the discount get it too", () -> {
            ShoppingCart cart = new ShoppingCart();
            cart.addItem("A", 40);
            cart.applyDiscount("SAVE10");
            cart.addItem("B", 60);
            near(90.0, cart.getTotal());
        });
        test("a discount on an empty cart doesn't make it checkable", () -> {
            ShoppingCart cart = new ShoppingCart();
            cart.applyDiscount("SAVE10");
            eq(false, cart.checkout());
            eq(false, cart.isCheckedOut());
        });

        section("Checkout");
        test("an empty cart can't be checked out", () -> {
            ShoppingCart cart = new ShoppingCart();
            eq(false, cart.checkout());
            eq(false, cart.isCheckedOut());
            eq(true, cart.addItem("Late", 5));
            eq(true, cart.checkout());
        });
        test("checkout works once: the second call is refused", () -> {
            ShoppingCart cart = new ShoppingCart();
            cart.addItem("Book", 20);
            eq(true, cart.checkout());
            eq(false, cart.checkout());
            eq(true, cart.isCheckedOut());
        });
        test("after checkout, the discount is refused and the total is unchanged", () -> {
            ShoppingCart cart = new ShoppingCart();
            cart.addItem("Book", 20);
            cart.checkout();
            eq(false, cart.applyDiscount("SAVE10"));
            near(20.0, cart.getTotal());
        });
        test("a discount accepted before checkout stays in the final total", () -> {
            ShoppingCart cart = new ShoppingCart();
            cart.addItem("Bag", 80);
            cart.applyDiscount("SAVE10");
            cart.checkout();
            eq(false, cart.addItem("Extra", 20));
            near(72.0, cart.getTotal());
        });
        test("100 items at the maximum price add up exactly", () -> {
            ShoppingCart cart = new ShoppingCart();
            for (int i = 0; i < 100; i++) {
                cart.addItem("Item" + i, 100_000);
            }
            near(10_000_000.0, cart.getTotal());
            cart.applyDiscount("SAVE10");
            isTrue(Math.abs(cart.getTotal() - 9_000_000.0) < 1e-6, "expected 9000000.0 but got " + cart.getTotal());
        });
        test("two carts are independent", () -> {
            ShoppingCart a = new ShoppingCart();
            ShoppingCart b = new ShoppingCart();
            a.addItem("A", 10);
            a.applyDiscount("SAVE10");
            a.checkout();
            near(0.0, b.getTotal());
            eq(false, b.isCheckedOut());
            eq(true, b.applyDiscount("SAVE10"));
            eq(true, b.addItem("B", 10));
        });

        section("Design (from the grading criteria)");
        test("every field is private: no public or package-visible state", () -> {
            List<Field> open = nonPrivateFields(ShoppingCart.class);
            isTrue(open.isEmpty(), "these fields are not private: " + names(open));
        });
        test("the only public methods are the five in the problem: no setters or item getter", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : ShoppingCart.class.getDeclaredMethods()) {
                if (Modifier.isPublic(m.getModifiers()) && !m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addItem", "applyDiscount", "checkout", "getTotal", "isCheckedOut")), methods);
        });
        test("items are kept in one collection, not parallel ones for names and prices", () -> {
            List<String> collections = new ArrayList<>();
            for (Field f : ShoppingCart.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) continue;
                Class<?> t = f.getType();
                if (t.isArray() || Collection.class.isAssignableFrom(t) || Map.class.isAssignableFrom(t)) {
                    collections.add(f.getName());
                }
            }
            eq(1, collections.size());
        });
        test("the total is worked out, not stored: no total or sum field", () -> {
            List<Field> stored = new ArrayList<>();
            for (Field f : ShoppingCart.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) continue;
                String name = f.getName().toLowerCase();
                if (name.contains("total") || name.contains("sum")) stored.add(f);
            }
            isTrue(stored.isEmpty(), "a stored total can drift from the items: " + names(stored));
        });
        test("no shared mutable static state", () -> {
            List<Field> statics = mutableStaticFields(ShoppingCart.class);
            isTrue(statics.isEmpty(), "static fields are shared by every cart: " + names(statics));
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                ShoppingCart cart = new ShoppingCart();
                cart.checkout();
                cart.applyDiscount("NOPE");
                cart.addItem("Quiet", 10);
                cart.applyDiscount("SAVE10");
                cart.applyDiscount("SAVE10");
                cart.getTotal();
                cart.checkout();
                cart.addItem("Late", 1);
                cart.isCheckedOut();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    private static String names(List<Field> fields) {
        return fields.stream().map(Field::getName).toList().toString();
    }
}
