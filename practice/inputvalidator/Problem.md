# Design an Input Validator

**Difficulty:** Medium · **Topics:** interfaces, polymorphism, per-instance configuration

Design a reusable input-validation system for a registration form. The form applies a list of rules to a string, but it **should not need rule-specific logic** to do so. Instead, every rule must follow the same contract while keeping its own validation behaviour.

The `RegistrationForm` class is **provided**. Complete the shared `Validator` contract and implement the three validator classes it uses:

| Validator | Accepts a value when | `name()` |
|---|---|---|
| `EmailValidator` | it contains `@` | `"Email"` |
| `LengthValidator` | its length is **at least** the `minLength` the validator was created with | `"Length"` |
| `DigitValidator` | it contains at least one digit from `0` to `9` | `"Digit"` |

Each validator provides an `isValid` operation for the check and a `name` operation for reporting. The email rule is intentionally simple for this exercise: any value containing `@` passes it.

The provided form supports these operations:

| Member | Behaviour |
|---|---|
| `RegistrationForm()` | Creates a form with no rules. |
| `int addEmailRule()` | Adds an email rule and returns its zero-based index. |
| `int addLengthRule(int minLength)` | Adds a length rule configured with `minLength` and returns its zero-based index. |
| `int addDigitRule()` | Adds a digit rule and returns its zero-based index. |
| `boolean validate(String value)` | Returns `true` only when `value` satisfies **every** rule. A form with no rules accepts any value. |
| `String report(String value)` | Returns `"<value> - PASSED"` when every rule passes. Otherwise, returns `"<value> - FAILED (<rule>)"` using the name of the **first** rule that fails. |
| `int ruleCount()` | Returns the number of rules on the form. |

Rules remain **in the order they were added**, and multiple instances of the same rule type are allowed. For example, a form may contain two length rules with different minimums. The design should also be open to a fourth validator type **without requiring changes to `validate` or `report`**.

## Examples

### Example 1
```
Input:
operations = ["RegistrationForm","addEmailRule","addLengthRule","report","report","validate"]
args       = [[],[],[8],["user@example.com"],["invalid-email"],["user@example.com"]]

Output:
[null,0,1,"user@example.com - PASSED","invalid-email - FAILED (Email)",true]
```
**Explanation:** The email and length rules are stored at indices 0 and 1. `user@example.com` satisfies both rules. `invalid-email` is long enough, but it does not contain `@`, so the form reports the first failing rule: `Email`.

### Example 2
```
Input:
operations = ["RegistrationForm","validate","report","ruleCount","addDigitRule","validate"]
args       = [[],["anything"],["anything"],[],[],["anything"]]

Output:
[null,true,"anything - PASSED",0,0,false]
```
**Explanation:** With no rules, the form accepts anything and reports a pass. After a digit rule is added at index 0, the same value fails because it contains no digit.

## Constraints
- `0 <= value.length <= 40`
- `0 <= minLength <= 40`
- `value` consists of printable ASCII characters.
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Interface modelling** | A single validation contract (an interface, or the closest equivalent the language offers) declares both the check and the rule name, and each rule is a separate implementation of it. | (heavily) The form stores a rule-kind tag and branches on it in `validate` or `report` instead of asking the rule itself. |
| **Rule independence** | Each rule carries its own configuration, so two length rules with different minimums can sit on the same form without interfering. | A rule's setting is stored on the form, rules share mutable state, or adding a fourth rule type would mean editing `validate` or `report`. |
| **Structure and naming** | The form stores rules rather than parallel arrays of kinds and settings, with descriptive names and no dead code. | It prints to stdout, or a rule's display name appears anywhere other than the rule itself. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define interface Validator with:
// - boolean isValid(String value)
// - String name()
//
// Implement EmailValidator, LengthValidator, and DigitValidator.
// Each class must implement Validator. LengthValidator must have a
// constructor that accepts int minLength.
//
// RegistrationForm is provided. Do not modify it.

class RegistrationForm {
    private final List<Validator> rules = new ArrayList<>();

    public RegistrationForm() {
    }

    public int addEmailRule() {
        rules.add(new EmailValidator());
        return rules.size() - 1;
    }

    public int addLengthRule(int minLength) {
        rules.add(new LengthValidator(minLength));
        return rules.size() - 1;
    }

    public int addDigitRule() {
        rules.add(new DigitValidator());
        return rules.size() - 1;
    }

    public boolean validate(String value) {
        for (Validator rule : rules) {
            if (!rule.isValid(value)) {
                return false;
            }
        }
        return true;
    }

    public String report(String value) {
        for (Validator rule : rules) {
            if (!rule.isValid(value)) {
                return value + " - FAILED (" + rule.name() + ")";
            }
        }
        return value + " - PASSED";
    }

    public int ruleCount() {
        return rules.size();
    }
}
```

---
## Check your answer
Put your code in [`code/RegistrationForm.java`](code/RegistrationForm.java). Keep its first lines, `package inputvalidator.code;` and the `java.util` imports that the judge adds for you, and write `Validator` and the three validators above `RegistrationForm` in the same file. Then run:
```bash
practice/test.sh inputvalidator
```
Try it yourself first, then compare with the [solution](Solution.md).
