package inputvalidator.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design an Input Validator. Run from anywhere:  practice/test.sh inputvalidator */
public class RegistrationFormTest {
    private static final List<Class<?>> VALIDATORS =
            List.of(EmailValidator.class, LengthValidator.class, DigitValidator.class);

    public static void main(String[] args) {
        System.out.println("Design an Input Validator");

        section("Examples from the problem");
        test("Example 1: email + length(8), the first failing rule is reported", () -> {
            RegistrationForm form = new RegistrationForm();
            eq(0, form.addEmailRule());
            eq(1, form.addLengthRule(8));
            eq("user@example.com - PASSED", form.report("user@example.com"));
            eq("invalid-email - FAILED (Email)", form.report("invalid-email"));
            eq(true, form.validate("user@example.com"));
        });
        test("Example 2: an empty form accepts anything, a digit rule then rejects it", () -> {
            RegistrationForm form = new RegistrationForm();
            eq(true, form.validate("anything"));
            eq("anything - PASSED", form.report("anything"));
            eq(0, form.ruleCount());
            eq(0, form.addDigitRule());
            eq(false, form.validate("anything"));
        });

        section("Each validator on its own");
        test("EmailValidator: passes anything containing @, named \"Email\"", () -> {
            Validator email = new EmailValidator();
            eq("Email", email.name());
            eq(true, email.isValid("a@b"));
            eq(true, email.isValid("@"));
            eq(true, email.isValid("no-dot@domain"));
            eq(false, email.isValid("user.example.com"));
            eq(false, email.isValid(""));
        });
        test("LengthValidator: at least minLength, so exactly minLength passes", () -> {
            Validator length = new LengthValidator(5);
            eq("Length", length.name());
            eq(false, length.isValid("abcd"));
            eq(true, length.isValid("abcde"));
            eq(true, length.isValid("abcdef"));
        });
        test("LengthValidator(0) accepts the empty string", () -> {
            eq(true, new LengthValidator(0).isValid(""));
            eq(false, new LengthValidator(1).isValid(""));
        });
        test("LengthValidator counts spaces and symbols too", () -> {
            eq(true, new LengthValidator(3).isValid("   "));
            eq(true, new LengthValidator(3).isValid("@!?"));
        });
        test("DigitValidator: passes on any digit 0-9, anywhere in the value, named \"Digit\"", () -> {
            Validator digit = new DigitValidator();
            eq("Digit", digit.name());
            eq(true, digit.isValid("0"));
            eq(true, digit.isValid("9"));
            eq(true, digit.isValid("abc7"));
            eq(true, digit.isValid("5abc"));
            eq(false, digit.isValid("abcdef"));
            eq(false, digit.isValid(""));
        });
        test("DigitValidator: '/' and ':' (the characters either side of 0-9) are not digits", () -> {
            Validator digit = new DigitValidator();
            eq(false, digit.isValid("/"));
            eq(false, digit.isValid(":"));
            eq(false, digit.isValid("/:"));
        });

        section("The form");
        test("indexes count up from 0 across all rule types", () -> {
            RegistrationForm form = new RegistrationForm();
            eq(0, form.addDigitRule());
            eq(1, form.addEmailRule());
            eq(2, form.addLengthRule(3));
            eq(3, form.addDigitRule());
            eq(4, form.ruleCount());
        });
        test("rule order decides the reported failure: Digit first vs Email first", () -> {
            RegistrationForm digitFirst = new RegistrationForm();
            digitFirst.addDigitRule();
            digitFirst.addEmailRule();
            eq("hello - FAILED (Digit)", digitFirst.report("hello"));

            RegistrationForm emailFirst = new RegistrationForm();
            emailFirst.addEmailRule();
            emailFirst.addDigitRule();
            eq("hello - FAILED (Email)", emailFirst.report("hello"));
        });
        test("a later rule is reported when the earlier ones pass", () -> {
            RegistrationForm form = new RegistrationForm();
            form.addEmailRule();
            form.addLengthRule(10);
            form.addDigitRule();
            eq("a@b - FAILED (Length)", form.report("a@b"));
            eq("abc@example.com - FAILED (Digit)", form.report("abc@example.com"));
            eq("abc1@example.com - PASSED", form.report("abc1@example.com"));
        });
        test("two length rules with different minimums don't interfere", () -> {
            RegistrationForm form = new RegistrationForm();
            form.addLengthRule(3);
            form.addLengthRule(10);
            eq(false, form.validate("ab"));
            eq(false, form.validate("abcdef"));
            eq(true, form.validate("abcdefghij"));

            RegistrationForm reversed = new RegistrationForm();
            reversed.addLengthRule(10);
            reversed.addLengthRule(3);
            eq(false, reversed.validate("abcdef"));
            eq(true, reversed.validate("abcdefghij"));
        });
        test("the same rule type twice works, and the count includes both", () -> {
            RegistrationForm form = new RegistrationForm();
            form.addEmailRule();
            form.addEmailRule();
            eq(2, form.ruleCount());
            eq(true, form.validate("x@y"));
            eq("xy - FAILED (Email)", form.report("xy"));
        });
        test("the empty value: passes an empty form and length 0, fails the others", () -> {
            eq(" - PASSED", new RegistrationForm().report(""));
            RegistrationForm form = new RegistrationForm();
            form.addLengthRule(0);
            eq(true, form.validate(""));
            form.addEmailRule();
            eq(" - FAILED (Email)", form.report(""));
        });
        test("the value appears in the report exactly as given (spaces and symbols kept)", () -> {
            RegistrationForm form = new RegistrationForm();
            form.addDigitRule();
            eq("  a b  - FAILED (Digit)", form.report("  a b "));
            eq("@ 1 ! - PASSED", form.report("@ 1 !"));
        });
        test("validate and report always agree", () -> {
            RegistrationForm form = new RegistrationForm();
            form.addEmailRule();
            form.addLengthRule(6);
            form.addDigitRule();
            for (String value : List.of("", "a@b", "a@bcdef", "a@bcde9", "abcdef9", "123456", "@@@@@@1")) {
                boolean passed = form.validate(value);
                eq(passed, form.report(value).endsWith(" - PASSED"));
            }
        });
        test("validating doesn't change the form, and two forms are independent", () -> {
            RegistrationForm a = new RegistrationForm();
            RegistrationForm b = new RegistrationForm();
            a.addEmailRule();
            a.validate("x");
            a.report("x");
            eq(1, a.ruleCount());
            eq(0, b.ruleCount());
            eq(true, b.validate("x"));
        });

        section("Design (from the grading criteria)");
        test("Validator is an interface declaring isValid(String) and name()", () -> {
            isTrue(Validator.class.isInterface(), "Validator should be an interface");
            Set<String> methods = new TreeSet<>();
            for (Method m : Validator.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("isValid", "name")), methods);
        });
        test("each validator is its own concrete class that implements Validator", () -> {
            for (Class<?> c : VALIDATORS) {
                isTrue(Validator.class.isAssignableFrom(c), c.getSimpleName() + " should implement Validator");
                isTrue(!c.isInterface() && !Modifier.isAbstract(c.getModifiers()), c.getSimpleName() + " should be a concrete class");
            }
        });
        test("EmailValidator and DigitValidator hold no state", () -> {
            List<String> found = new ArrayList<>();
            for (Class<?> c : List.of(EmailValidator.class, DigitValidator.class)) {
                for (Field f : c.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) found.add(c.getSimpleName() + "." + f.getName());
                }
            }
            isTrue(found.isEmpty(), "found " + found);
        });
        test("LengthValidator keeps its own minimum: one private final int field", () -> {
            onlyConstructor(LengthValidator.class, int.class);
            List<Field> ints = instanceFields(LengthValidator.class, int.class);
            eq(1, ints.size());
            int m = ints.get(0).getModifiers();
            isTrue(Modifier.isPrivate(m) && Modifier.isFinal(m),
                    "'" + ints.get(0).getName() + "' should be private final, so a rule's minimum can't change after it is made");
            List<String> others = new ArrayList<>();
            for (Field f : LengthValidator.class.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic() && f.getType() != int.class) others.add(f.getName());
            }
            isTrue(others.isEmpty(), "LengthValidator should hold only its minimum, but also has " + others);
        });
        test("no shared mutable static state (rules mustn't share settings)", () -> {
            List<String> statics = new ArrayList<>();
            List<Class<?>> all = new ArrayList<>(VALIDATORS);
            all.add(RegistrationForm.class);
            for (Class<?> c : all) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("RegistrationForm is unchanged: it holds only a List of Validator", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : RegistrationForm.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "") + " " + f.getName());
            }
            eq(List.of("List<Validator> rules"), fields);
        });
        test("RegistrationForm is unchanged: only its six methods", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : RegistrationForm.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addDigitRule", "addEmailRule", "addLengthRule", "report", "ruleCount", "validate")), methods);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                RegistrationForm form = new RegistrationForm();
                form.addEmailRule();
                form.addLengthRule(4);
                form.addDigitRule();
                form.validate("quiet");
                form.report("quiet");
                form.report("qu1et@x");
                form.ruleCount();
                for (Validator v : List.of(new EmailValidator(), new LengthValidator(2), new DigitValidator())) {
                    v.isValid("x");
                    v.name();
                }
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }
}
