package notificationcenter.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Notification Center. Run from anywhere:  practice/test.sh notificationcenter */
public class NotificationCenterTest {
    private static final List<Class<?>> CHANNELS = List.of(EmailAlert.class, SmsAlert.class, PushAlert.class);
    private static final String SHIPPED = "Your order has shipped";

    public static void main(String[] args) {
        System.out.println("Design Notification Center");

        section("Examples from the problem");
        test("Example 1: email keeps the message, SMS cuts it to 20 characters", () -> {
            NotificationCenter center = new NotificationCenter();
            eq(0, center.addEmail("alice@mail.com"));
            eq(1, center.addSms("9876543210"));
            eq("EMAIL to alice@mail.com: Your order has shipped", center.send(0, SHIPPED));
            eq("SMS to 9876543210: Your order has shipp", center.send(1, SHIPPED));
            eq(2, center.count());
        });
        test("Example 2: push uppercases, and sendAll matches send", () -> {
            NotificationCenter center = new NotificationCenter();
            eq(0, center.addPush("device-42"));
            eq("PUSH to device-42: BUILD PASSED", center.send(0, "Build passed"));
            eq("push", center.channelOf(0));
            eq(List.of("PUSH to device-42: BUILD PASSED"), Arrays.asList(center.sendAll("Build passed")));
        });

        section("Each channel on its own");
        test("EmailAlert: channel \"email\", message unchanged (no cut, no uppercase)", () -> {
            Alert email = new EmailAlert("bob@mail.com");
            eq("email", email.channel());
            String longMessage = "This message is clearly longer than twenty characters";
            eq("EMAIL to bob@mail.com: " + longMessage, email.render(longMessage));
            eq("EMAIL to bob@mail.com: lower Case", email.render("lower Case"));
        });
        test("SmsAlert: channel \"sms\", short messages unchanged", () -> {
            Alert sms = new SmsAlert("555");
            eq("sms", sms.channel());
            eq("SMS to 555: Hi there", sms.render("Hi there"));
        });
        test("SmsAlert: 19 and exactly 20 characters are kept whole, 21 is cut to 20", () -> {
            Alert sms = new SmsAlert("555");
            eq("SMS to 555: 1234567890123456789", sms.render("1234567890123456789"));
            eq("SMS to 555: 12345678901234567890", sms.render("12345678901234567890"));
            eq("SMS to 555: 12345678901234567890", sms.render("123456789012345678901"));
        });
        test("SmsAlert doesn't change case", () -> {
            eq("SMS to 555: MiXeD", new SmsAlert("555").render("MiXeD"));
        });
        test("PushAlert: channel \"push\", uppercases but never cuts", () -> {
            Alert push = new PushAlert("pixel-7");
            eq("push", push.channel());
            eq("PUSH to pixel-7: ORDER #42 IS READY, PICK IT UP AT THE COUNTER",
                    push.render("Order #42 is ready, pick it up at the counter"));
        });
        test("PushAlert uppercases the message only, not the device name", () -> {
            eq("PUSH to device-ab: HELLO", new PushAlert("device-ab").render("hello"));
        });
        test("an empty message works on every channel", () -> {
            eq("EMAIL to a@b.c: ", new EmailAlert("a@b.c").render(""));
            eq("SMS to 1: ", new SmsAlert("1").render(""));
            eq("PUSH to d: ", new PushAlert("d").render(""));
        });
        test("push gives the same output on a machine with a Turkish locale", () -> {
            Locale original = Locale.getDefault();
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            try {
                eq("PUSH to d: SHIPPING INFO", new PushAlert("d").render("shipping info"));
            } finally {
                Locale.setDefault(original);
            }
        });

        section("Center");
        test("one message through all three channels (the table in the solution)", () -> {
            NotificationCenter center = new NotificationCenter();
            center.addEmail("alice@mail.com");
            center.addSms("9876543210");
            center.addPush("device-42");
            eq(List.of(
                    "EMAIL to alice@mail.com: Your order has shipped",
                    "SMS to 9876543210: Your order has shipp",
                    "PUSH to device-42: YOUR ORDER HAS SHIPPED"), Arrays.asList(center.sendAll(SHIPPED)));
        });
        test("indexes follow insertion order, and channelOf names each one", () -> {
            NotificationCenter center = new NotificationCenter();
            eq(0, center.addPush("p"));
            eq(1, center.addEmail("e"));
            eq(2, center.addSms("s"));
            eq(3, center.addEmail("e2"));
            eq(List.of("push", "email", "sms", "email"),
                    List.of(center.channelOf(0), center.channelOf(1), center.channelOf(2), center.channelOf(3)));
            eq(4, center.count());
        });
        test("an index out of range gives UNKNOWN from both send and channelOf", () -> {
            NotificationCenter center = new NotificationCenter();
            center.addEmail("e");
            for (int bad : new int[] {-1, 1, 5, Integer.MAX_VALUE, Integer.MIN_VALUE}) {
                eq("UNKNOWN", center.send(bad, "hi"));
                eq("UNKNOWN", center.channelOf(bad));
            }
        });
        test("an empty center: count 0, UNKNOWN for index 0, sendAll returns an empty array", () -> {
            NotificationCenter center = new NotificationCenter();
            eq(0, center.count());
            eq("UNKNOWN", center.send(0, "hi"));
            eq("UNKNOWN", center.channelOf(0));
            eq(0, center.sendAll("hi").length);
        });
        test("sendAll agrees with send for every channel and message", () -> {
            NotificationCenter center = new NotificationCenter();
            center.addSms("1");
            center.addPush("2");
            center.addEmail("3");
            for (String message : List.of("", "short", "a message that is well over twenty chars")) {
                String[] all = center.sendAll(message);
                for (int i = 0; i < center.count(); i++) {
                    eq(center.send(i, message), all[i]);
                }
            }
        });
        test("two centers are independent", () -> {
            NotificationCenter a = new NotificationCenter();
            NotificationCenter b = new NotificationCenter();
            a.addEmail("x");
            a.addSms("y");
            eq(0, b.addPush("z"));
            eq(2, a.count());
            eq(1, b.count());
        });

        section("Design (from the grading criteria)");
        test("Alert is abstract and declares abstract channel() and render(String)", () -> {
            isTrue(Modifier.isAbstract(Alert.class.getModifiers()), "Alert should be abstract");
            for (String name : List.of("channel", "render")) {
                Method m = method(Alert.class, name);
                isTrue(m != null && Modifier.isAbstract(m.getModifiers()), "Alert should declare abstract " + name + "()");
            }
        });
        test("Email, SMS and Push alerts extend Alert and each supply both methods", () -> {
            for (Class<?> c : CHANNELS) {
                isTrue(c.getSuperclass() == Alert.class, c.getSimpleName() + " should extend Alert");
                isTrue(!Modifier.isAbstract(c.getModifiers()), c.getSimpleName() + " should be concrete");
                for (String name : List.of("channel", "render")) {
                    isTrue(method(c, name) != null, c.getSimpleName() + " should implement its own " + name + "()");
                }
            }
        });
        test("the target is stored once, on Alert; channels add no instance state", () -> {
            eq(1, instanceFields(Alert.class, String.class).size());
            List<String> extra = new ArrayList<>();
            for (Class<?> c : CHANNELS) {
                for (Field f : c.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) extra.add(c.getSimpleName() + "." + f.getName());
                }
            }
            isTrue(extra.isEmpty(), "channels should only add a rule, but found fields " + extra);
        });
        test("no public fields anywhere in the hierarchy", () -> {
            List<String> open = new ArrayList<>();
            for (Class<?> c : List.of(Alert.class, EmailAlert.class, SmsAlert.class, PushAlert.class)) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isPublic(f.getModifiers())) open.add(c.getSimpleName() + "." + f.getName());
                }
            }
            isTrue(open.isEmpty(), "found public fields " + open);
        });
        test("NotificationCenter is unchanged: it holds only a List of Alert", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : NotificationCenter.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "") + " " + f.getName());
            }
            eq(List.of("List<Alert> channels"), fields);
        });
        test("NotificationCenter is unchanged: only its eight methods", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : NotificationCenter.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addEmail", "addPush", "addSms", "channelAt", "channelOf", "count", "send", "sendAll")), methods);
        });
        test("no shared mutable static state (the SMS limit must be final)", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Alert.class, EmailAlert.class, SmsAlert.class, PushAlert.class, NotificationCenter.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                NotificationCenter center = new NotificationCenter();
                center.addEmail("e");
                center.addSms("s");
                center.addPush("p");
                center.count();
                for (int i = -1; i <= 3; i++) {
                    center.channelOf(i);
                    center.send(i, "a message longer than twenty characters");
                }
                center.sendAll("hello");
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** The method with this name declared directly on the class (any parameters), or null. */
    private static Method method(Class<?> c, String name) {
        for (Method m : c.getDeclaredMethods()) {
            if (m.getName().equals(name) && !m.isSynthetic()) return m;
        }
        return null;
    }
}
