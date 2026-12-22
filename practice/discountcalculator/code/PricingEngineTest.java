package discountcalculator.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design a Discount Calculator. Run from anywhere:  practice/test.sh discountcalculator */
public class PricingEngineTest {
    private static final List<Class<?>> SUBCLASSES =
            List.of(PercentageDiscount.class, FlatDiscount.class, BuyOneGetOneFree.class);

    public static void main(String[] args) {
        System.out.println("Design a Discount Calculator");

        section("Examples from the problem");
        test("Example 1: a percentage and a flat discount", () -> {
            PricingEngine engine = new PricingEngine();
            eq(0, engine.addPercentage(20));
            eq(1, engine.addFlat(15));
            eq("20% off: $100.00 -> $80.00", engine.describe(0, 100));
            eq("$15.00 off: $100.00 -> $85.00", engine.describe(1, 100));
            near(80.0, engine.priceAfter(0, 100));
        });
        test("Example 2: buy one get one free", () -> {
            PricingEngine engine = new PricingEngine();
            eq(0, engine.addBuyOneGetOne());
            near(39.99, engine.priceAfter(0, 79.98));
            eq("Buy 1 Get 1 Free: $79.98 -> $39.99", engine.describe(0, 79.98));
            eq(1, engine.discountCount());
        });

        section("Pricing, one discount at a time");
        test("Percentage: price * (1 - percent / 100)", () -> {
            near(80.0, new PercentageDiscount(20).apply(100));
            near(6.7, new PercentageDiscount(33).apply(10));
            near(37.5, new PercentageDiscount(25).apply(50));
        });
        test("Percentage: percent / 100 is not integer division (20% of 100 is 80, not 100)", () -> {
            near(80.0, new PercentageDiscount(20).apply(100));
            near(99.0, new PercentageDiscount(1).apply(100));
        });
        test("Percentage: 0% changes nothing and 100% makes it free", () -> {
            near(100.0, new PercentageDiscount(0).apply(100));
            near(0.0, new PercentageDiscount(100).apply(100));
        });
        test("Flat: subtracts the amount", () -> {
            near(85.0, new FlatDiscount(15).apply(100));
            near(92.5, new FlatDiscount(7.5).apply(100));
            near(100.0, new FlatDiscount(0).apply(100));
        });
        test("Flat: exactly the price leaves 0", () -> {
            near(0.0, new FlatDiscount(15).apply(15));
        });
        test("Flat: never goes below 0 (a 15 discount on 5 gives 0, not -10)", () -> {
            near(0.0, new FlatDiscount(15).apply(5));
            near(0.0, new FlatDiscount(10000).apply(0.01));
        });
        test("Buy one get one free: halves the price", () -> {
            near(50.0, new BuyOneGetOneFree().apply(100));
            near(39.99, new BuyOneGetOneFree().apply(79.98));
        });
        test("a zero price stays 0 under every discount", () -> {
            near(0.0, new PercentageDiscount(20).apply(0));
            near(0.0, new FlatDiscount(15).apply(0));
            near(0.0, new BuyOneGetOneFree().apply(0));
        });
        test("apply returns the unrounded price (9.99 halved is 4.995)", () -> {
            near(4.995, new BuyOneGetOneFree().apply(9.99));
            near(6.6933, new PercentageDiscount(33).apply(9.99));
        });

        section("Labels and descriptions");
        test("labels: \"<percent>% off\", \"$<amount> off\", \"Buy 1 Get 1 Free\"", () -> {
            eq("20% off", new PercentageDiscount(20).label());
            eq("0% off", new PercentageDiscount(0).label());
            eq("100% off", new PercentageDiscount(100).label());
            eq("$15.00 off", new FlatDiscount(15).label());
            eq("$7.50 off", new FlatDiscount(7.5).label());
            eq("Buy 1 Get 1 Free", new BuyOneGetOneFree().label());
        });
        test("describe uses each discount's own label and calculation", () -> {
            eq("25% off: $50.00 -> $37.50", new PercentageDiscount(25).describe(50));
            eq("$7.50 off: $100.00 -> $92.50", new FlatDiscount(7.5).describe(100));
            eq("Buy 1 Get 1 Free: $100.00 -> $50.00", new BuyOneGetOneFree().describe(100));
        });
        test("describe shows a clamped flat discount as $0.00", () -> {
            eq("$15.00 off: $5.00 -> $0.00", new FlatDiscount(15).describe(5));
        });
        test("describe rounds the new price to two decimals", () -> {
            eq("33% off: $9.99 -> $6.69", new PercentageDiscount(33).describe(9.99));   // 6.6933
        });
        test("large amounts print without thousand separators", () -> {
            eq("10% off: $10000.00 -> $9000.00", new PercentageDiscount(10).describe(10000));
            eq("$10000.00 off", new FlatDiscount(10000).label());
        });
        test("same labels and descriptions on a machine with a German locale", () -> {
            Locale original = Locale.getDefault();
            Locale.setDefault(Locale.GERMANY);
            try {
                eq("$7.50 off", new FlatDiscount(7.5).label());
                eq("$15.00 off: $100.00 -> $85.00", new FlatDiscount(15).describe(100));
                eq("Buy 1 Get 1 Free: $79.98 -> $39.99", new BuyOneGetOneFree().describe(79.98));
            } finally {
                Locale.setDefault(original);
            }
        });

        section("Pricing engine");
        test("indices follow insertion order across all three kinds", () -> {
            PricingEngine engine = new PricingEngine();
            eq(0, engine.addBuyOneGetOne());
            eq(1, engine.addFlat(5));
            eq(2, engine.addPercentage(10));
            near(50.0, engine.priceAfter(0, 100));
            near(95.0, engine.priceAfter(1, 100));
            near(90.0, engine.priceAfter(2, 100));
            eq("Buy 1 Get 1 Free", engine.label(0));
            eq("$5.00 off", engine.label(1));
            eq("10% off", engine.label(2));
            eq(3, engine.discountCount());
        });
        test("two of the same kind keep their own settings", () -> {
            PricingEngine engine = new PricingEngine();
            engine.addPercentage(10);
            engine.addPercentage(20);
            engine.addFlat(5);
            engine.addFlat(50);
            near(90.0, engine.priceAfter(0, 100));
            near(80.0, engine.priceAfter(1, 100));
            near(95.0, engine.priceAfter(2, 100));
            near(50.0, engine.priceAfter(3, 100));
            eq("10% off", engine.label(0));
            eq("20% off", engine.label(1));
        });
        test("a new engine holds no discounts", () -> {
            eq(0, new PricingEngine().discountCount());
        });
        test("applying a discount doesn't change it: the same discount works on many prices", () -> {
            PricingEngine engine = new PricingEngine();
            engine.addFlat(15);
            near(85.0, engine.priceAfter(0, 100));
            near(0.0, engine.priceAfter(0, 10));
            near(85.0, engine.priceAfter(0, 100));
            eq("$15.00 off: $40.00 -> $25.00", engine.describe(0, 40));
            eq(1, engine.discountCount());
        });
        test("the engine's describe matches the clamp too", () -> {
            PricingEngine engine = new PricingEngine();
            engine.addFlat(15);
            eq("$15.00 off: $5.00 -> $0.00", engine.describe(0, 5));
        });
        test("two engines are independent", () -> {
            PricingEngine a = new PricingEngine();
            PricingEngine b = new PricingEngine();
            a.addPercentage(20);
            eq(0, b.addFlat(1));
            near(80.0, a.priceAfter(0, 100));
            near(99.0, b.priceAfter(0, 100));
            eq(1, b.discountCount());
        });

        section("Design (from the grading criteria)");
        test("Discount is abstract and declares abstract apply(double) and label()", () -> {
            isTrue(Modifier.isAbstract(Discount.class.getModifiers()) && !Discount.class.isInterface(),
                    "Discount should be an abstract class");
            Method apply = method(Discount.class, "apply", double.class);
            isTrue(apply != null && Modifier.isAbstract(apply.getModifiers()), "Discount should declare abstract apply(double)");
            Method label = method(Discount.class, "label");
            isTrue(label != null && Modifier.isAbstract(label.getModifiers()), "Discount should declare abstract label()");
        });
        test("each discount extends Discount and supplies apply(double) and label()", () -> {
            for (Class<?> c : SUBCLASSES) {
                isTrue(c.getSuperclass() == Discount.class, c.getSimpleName() + " should extend Discount");
                isTrue(!Modifier.isAbstract(c.getModifiers()), c.getSimpleName() + " should be concrete");
                isTrue(method(c, "apply", double.class) != null, c.getSimpleName() + " should implement its own apply(double)");
                isTrue(method(c, "label") != null, c.getSimpleName() + " should implement its own label()");
            }
        });
        test("describe(double) is written once, on Discount, and not overridden", () -> {
            Method m = method(Discount.class, "describe", double.class);
            isTrue(m != null && !Modifier.isAbstract(m.getModifiers()), "Discount should implement describe(double)");
            for (Class<?> c : SUBCLASSES) {
                isTrue(method(c, "describe", double.class) == null, c.getSimpleName() + " should not override describe(double)");
            }
        });
        test("a brand-new kind of discount gets describe for free", () -> {
            Discount custom = new Discount() {
                @Override
                public double apply(double price) {
                    return price - 1;
                }

                @Override
                public String label() {
                    return "Loyalty";
                }
            };
            eq("Loyalty: $10.00 -> $9.00", custom.describe(10));
        });
        test("each discount holds only its own setting", () -> {
            eq(1, instanceFields(PercentageDiscount.class, int.class).size());
            eq(1, instanceFieldNames(PercentageDiscount.class).size());
            eq(1, instanceFields(FlatDiscount.class, double.class).size());
            eq(1, instanceFieldNames(FlatDiscount.class).size());
            eq(List.of(), instanceFieldNames(BuyOneGetOneFree.class));
        });
        test("no public fields anywhere in the hierarchy", () -> {
            List<String> open = new ArrayList<>();
            for (Class<?> c : List.of(Discount.class, PercentageDiscount.class, FlatDiscount.class, BuyOneGetOneFree.class)) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isPublic(f.getModifiers())) open.add(c.getSimpleName() + "." + f.getName());
                }
            }
            isTrue(open.isEmpty(), "found public fields " + open);
        });
        test("PricingEngine is unchanged: it holds only a List of Discount (no settings, no counter)", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : PricingEngine.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "") + " " + f.getName());
            }
            eq(List.of("List<Discount> discounts"), fields);
        });
        test("PricingEngine is unchanged: only its seven methods", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : PricingEngine.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addBuyOneGetOne", "addFlat", "addPercentage", "describe", "discountCount", "label", "priceAfter")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Discount.class, PercentageDiscount.class, FlatDiscount.class, BuyOneGetOneFree.class, PricingEngine.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                PricingEngine engine = new PricingEngine();
                engine.addPercentage(20);
                engine.addFlat(15);
                engine.addBuyOneGetOne();
                for (int i = 0; i < 3; i++) {
                    engine.priceAfter(i, 10);
                    engine.label(i);
                    engine.describe(i, 10);
                }
                engine.discountCount();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** The method with this name and these parameter types declared directly on the class, or null. */
    private static Method method(Class<?> c, String name, Class<?>... params) {
        try {
            Method m = c.getDeclaredMethod(name, params);
            return m.isSynthetic() ? null : m;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /** Names of the class's own instance (non-static) fields. */
    private static List<String> instanceFieldNames(Class<?> c) {
        List<String> names = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) names.add(f.getName());
        }
        return names;
    }
}
