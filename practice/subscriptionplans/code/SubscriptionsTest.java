package subscriptionplans.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Subscription Plans. Run from anywhere:  practice/test.sh subscriptionplans */
public class SubscriptionsTest {
    private static final List<Class<?>> SUBCLASSES = List.of(FreePlan.class, ProPlan.class, EnterprisePlan.class);

    public static void main(String[] args) {
        System.out.println("Design Subscription Plans");

        section("Examples from the problem");
        test("Example 1: a Free and a Pro plan", () -> {
            Subscriptions subscriptions = new Subscriptions();
            eq(0, subscriptions.addFree("Acme"));
            eq(1, subscriptions.addPro("Globex", 10));
            eq("Acme (Free): $0.00", subscriptions.invoiceLine(0));
            eq("Globex (Pro): $120.00", subscriptions.invoiceLine(1));
            near(120.0, subscriptions.totalMonthly());
        });
        test("Example 2: a discounted Enterprise plan", () -> {
            Subscriptions subscriptions = new Subscriptions();
            eq(0, subscriptions.addEnterprise("Initech", 50, 10));
            near(900.0, subscriptions.monthlyCost(0));
            eq(1, subscriptions.planCount());
            near(900.0, subscriptions.totalMonthly());
        });

        section("Pricing, one tier at a time");
        test("Free: always 0", () -> {
            near(0.0, new FreePlan("F").monthlyCost());
        });
        test("Pro: 12 per seat", () -> {
            near(12.0, new ProPlan("P", 1).monthlyCost());
            near(60.0, new ProPlan("P", 5).monthlyCost());
            near(120000.0, new ProPlan("P", 10000).monthlyCost());
        });
        test("Enterprise: 20 per seat with no discount", () -> {
            near(100.0, new EnterprisePlan("E", 5, 0).monthlyCost());
        });
        test("Enterprise: 20 per seat less the discount (5 seats at 10% is 90)", () -> {
            near(90.0, new EnterprisePlan("E", 5, 10).monthlyCost());
            near(52.5, new EnterprisePlan("E", 3, 12.5).monthlyCost());
        });
        test("Enterprise: a 100% discount makes it free", () -> {
            near(0.0, new EnterprisePlan("E", 50, 100).monthlyCost());
        });
        test("zero seats cost nothing on Pro and Enterprise", () -> {
            near(0.0, new ProPlan("Z", 0).monthlyCost());
            near(0.0, new EnterprisePlan("Z", 0, 10).monthlyCost());
        });

        section("Invoice lines");
        test("each tier names itself in the invoice: Free, Pro, Enterprise", () -> {
            eq("A (Free): $0.00", new FreePlan("A").invoiceLine());
            eq("B (Pro): $60.00", new ProPlan("B", 5).invoiceLine());
            eq("C (Enterprise): $90.00", new EnterprisePlan("C", 5, 10).invoiceLine());
        });
        test("fractional costs are rounded to two decimal places for display", () -> {
            eq("D (Enterprise): $17.53", new EnterprisePlan("D", 1, 12.345).invoiceLine());   // 17.531
            eq("D (Enterprise): $52.50", new EnterprisePlan("D", 3, 12.5).invoiceLine());
        });
        test("large costs print without thousand separators", () -> {
            eq("BIG (Pro): $120000.00", new ProPlan("BIG", 10000).invoiceLine());
        });
        test("same invoice line on a machine with a German locale", () -> {
            Locale original = Locale.getDefault();
            Locale.setDefault(Locale.GERMANY);
            try {
                eq("Initech (Enterprise): $900.00", new EnterprisePlan("Initech", 50, 10).invoiceLine());
            } finally {
                Locale.setDefault(original);
            }
        });

        section("Subscriptions");
        test("indices follow insertion order across all three tiers", () -> {
            Subscriptions subscriptions = new Subscriptions();
            eq(0, subscriptions.addEnterprise("E1", 1, 0));
            eq(1, subscriptions.addFree("F1"));
            eq(2, subscriptions.addPro("P1", 2));
            eq(3, subscriptions.addPro("P2", 3));
            near(20.0, subscriptions.monthlyCost(0));
            near(0.0, subscriptions.monthlyCost(1));
            near(24.0, subscriptions.monthlyCost(2));
            near(36.0, subscriptions.monthlyCost(3));
            eq("P2 (Pro): $36.00", subscriptions.invoiceLine(3));
            eq(4, subscriptions.planCount());
        });
        test("a new service has no plans and costs nothing", () -> {
            Subscriptions subscriptions = new Subscriptions();
            eq(0, subscriptions.planCount());
            near(0.0, subscriptions.totalMonthly());
        });
        test("the same customer can hold several plans", () -> {
            Subscriptions subscriptions = new Subscriptions();
            subscriptions.addFree("Acme");
            subscriptions.addPro("Acme", 2);
            eq(2, subscriptions.planCount());
            near(24.0, subscriptions.totalMonthly());
        });
        test("totalMonthly adds full-precision costs, not the rounded ones", () -> {
            Subscriptions subscriptions = new Subscriptions();
            subscriptions.addEnterprise("A", 1, 99.975);   // 0.005 each
            subscriptions.addEnterprise("B", 1, 99.975);
            subscriptions.addEnterprise("C", 1, 99.975);
            near(0.015, subscriptions.totalMonthly());     // rounding each first would give 0.03
        });
        test("totalMonthly mixes every tier", () -> {
            Subscriptions subscriptions = new Subscriptions();
            subscriptions.addFree("A");                    // 0
            subscriptions.addPro("B", 10);                 // 120
            subscriptions.addEnterprise("C", 50, 10);      // 900
            subscriptions.addEnterprise("D", 5, 100);      // 0
            near(1020.0, subscriptions.totalMonthly());
        });
        test("two services are independent", () -> {
            Subscriptions a = new Subscriptions();
            Subscriptions b = new Subscriptions();
            a.addPro("A", 10);
            eq(0, b.addPro("B", 1));
            near(120.0, a.totalMonthly());
            near(12.0, b.totalMonthly());
            eq(1, b.planCount());
        });

        section("Design (from the grading criteria)");
        test("Plan is abstract and declares an abstract monthlyCost()", () -> {
            isTrue(Modifier.isAbstract(Plan.class.getModifiers()) && !Plan.class.isInterface(),
                    "Plan should be an abstract class");
            Method cost = method(Plan.class, "monthlyCost");
            isTrue(cost != null && Modifier.isAbstract(cost.getModifiers()), "Plan should declare abstract monthlyCost()");
        });
        test("Free, Pro and Enterprise plans extend Plan and each supply monthlyCost()", () -> {
            for (Class<?> c : SUBCLASSES) {
                isTrue(c.getSuperclass() == Plan.class, c.getSimpleName() + " should extend Plan");
                isTrue(!Modifier.isAbstract(c.getModifiers()), c.getSimpleName() + " should be concrete");
                isTrue(method(c, "monthlyCost") != null, c.getSimpleName() + " should implement its own monthlyCost()");
            }
        });
        test("invoiceLine is written once, on Plan, and not overridden", () -> {
            Method m = method(Plan.class, "invoiceLine");
            isTrue(m != null && !Modifier.isAbstract(m.getModifiers()), "Plan should implement invoiceLine()");
            for (Class<?> c : SUBCLASSES) {
                isTrue(method(c, "invoiceLine") == null, c.getSimpleName() + " should not override invoiceLine()");
            }
        });
        test("a brand-new tier gets invoiceLine for free", () -> {
            Plan custom = new Plan("Hooli", "Startup") {
                @Override
                public double monthlyCost() {
                    return 7.5;
                }
            };
            eq("Hooli (Startup): $7.50", custom.invoiceLine());
        });
        test("Plan holds the customer and tier, and nothing tier-specific like seats", () -> {
            eq(2, instanceFields(Plan.class, String.class).size());
            List<String> extra = new ArrayList<>();
            for (Field f : Plan.class.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic() && f.getType() != String.class) extra.add(f.getName());
            }
            isTrue(extra.isEmpty(), "seats and discounts belong on the subclasses that use them, but Plan has " + extra);
        });
        test("each subclass keeps only the state its pricing needs", () -> {
            eq(List.of(), instanceFieldNames(FreePlan.class));
            eq(1, instanceFields(ProPlan.class, int.class).size());
            eq(1, instanceFieldNames(ProPlan.class).size());
            eq(1, instanceFields(EnterprisePlan.class, int.class).size());
            eq(1, instanceFields(EnterprisePlan.class, double.class).size());
            eq(2, instanceFieldNames(EnterprisePlan.class).size());
        });
        test("Pro and Enterprise name their per-seat price as a constant", () -> {
            for (Class<?> c : List.of(ProPlan.class, EnterprisePlan.class)) {
                boolean named = false;
                for (Field f : c.getDeclaredFields()) {
                    int m = f.getModifiers();
                    boolean numeric = f.getType() == double.class || f.getType() == int.class;
                    if (Modifier.isStatic(m) && Modifier.isFinal(m) && numeric) named = true;
                }
                isTrue(named, c.getSimpleName() + " should name its per-seat price, e.g. private static final double PRICE_PER_SEAT");
            }
        });
        test("no public fields anywhere in the hierarchy", () -> {
            List<String> open = new ArrayList<>();
            for (Class<?> c : List.of(Plan.class, FreePlan.class, ProPlan.class, EnterprisePlan.class)) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isPublic(f.getModifiers())) open.add(c.getSimpleName() + "." + f.getName());
                }
            }
            isTrue(open.isEmpty(), "found public fields " + open);
        });
        test("Subscriptions is unchanged: it holds only a List of Plan (no running total)", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : Subscriptions.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "") + " " + f.getName());
            }
            eq(List.of("List<Plan> plans"), fields);
        });
        test("Subscriptions is unchanged: only its seven methods", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : Subscriptions.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addEnterprise", "addFree", "addPro", "invoiceLine", "monthlyCost", "planCount", "totalMonthly")), methods);
        });
        test("no shared mutable static state (prices must be final)", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Plan.class, FreePlan.class, ProPlan.class, EnterprisePlan.class, Subscriptions.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                Subscriptions subscriptions = new Subscriptions();
                subscriptions.addFree("A");
                subscriptions.addPro("B", 3);
                subscriptions.addEnterprise("C", 4, 25);
                for (int i = 0; i < 3; i++) {
                    subscriptions.monthlyCost(i);
                    subscriptions.invoiceLine(i);
                }
                subscriptions.totalMonthly();
                subscriptions.planCount();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** The no-argument method with this name declared directly on the class, or null. */
    private static Method method(Class<?> c, String name) {
        for (Method m : c.getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 0 && !m.isSynthetic()) return m;
        }
        return null;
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
