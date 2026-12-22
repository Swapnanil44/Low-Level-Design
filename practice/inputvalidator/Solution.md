# Design an Input Validator: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
At first glance, this looks like three small string checks. The real design challenge is deciding **where those checks belong**.

The form should **coordinate** validation, not perform it. It needs to walk through its rules, ask each one whether a value is valid, and stop when a rule rejects it. The form does not need to know whether the current rule checks for an `@`, measures length, or looks for a digit.

That separation gives each part one clear responsibility:
- A **validator** decides whether a value passes its rule and provides the rule's display name.
- The **form** stores validators in insertion order and coordinates them.
- `validate` answers whether every rule passes.
- `report` identifies the first rule that fails.

**Rules are objects rather than labels** because a rule may carry its own state. In particular, every `LengthValidator` stores the minimum it was created with. This allows minimums such as 3 and 10 to coexist on the same form without overwriting or interfering with each other.

## One contract, independent rules
Every validator answers the same two questions:
1. Does this value satisfy the rule?
2. What should this rule be called in a failure report?

The shared `Validator` contract captures those questions as `isValid` and `name`. The concrete classes supply different answers.

| Validator | Owns | Passes when | Name |
|---|---|---|---|
| `EmailValidator` | No configuration | The value contains `@` | `Email` |
| `LengthValidator` | Its own minimum length | The value is at least that long | `Length` |
| `DigitValidator` | No configuration | The value contains a digit from `0` to `9` | `Digit` |

Only the length rule needs configuration. Keeping that minimum inside each `LengthValidator` instance is what makes two differently configured length rules truly independent.

## Class diagram
```mermaid
classDiagram
    class Validator {
        <<interface>>
        +isValid(String value) boolean
        +name() String
    }
    class EmailValidator {
        +isValid(String value) boolean
        +name() String
    }
    class LengthValidator {
        -int minLength
        ~LengthValidator(int minLength)
        +isValid(String value) boolean
        +name() String
    }
    class DigitValidator {
        +isValid(String value) boolean
        +name() String
    }
    class RegistrationForm {
        -List~Validator~ rules
        +RegistrationForm()
        +addEmailRule() int
        +addLengthRule(int minLength) int
        +addDigitRule() int
        +validate(String value) boolean
        +report(String value) String
        +ruleCount() int
    }
    Validator <|.. EmailValidator
    Validator <|.. LengthValidator
    Validator <|.. DigitValidator
    RegistrationForm o-- "*" Validator : rules
```

In languages with interfaces, an **interface** is a natural fit because the validators share a capability, not an implementation or a piece of state. Python and C++ express the same design with an abstract base class.

## Building the validation system
- **Start with the `Validator` contract.** Its `isValid` method contains the behaviour the form needs, while `name` gives the form enough information to produce a useful failure message. Keeping the display name on the validator matters: otherwise, `report` would need a type check or a separate map from rule types to labels.
- **`EmailValidator` and `DigitValidator` are stateless.** Their answers depend only on the value they receive.
- **`LengthValidator` accepts `minLength` in its constructor** and stores it for future checks. The configuration belongs to the rule instance that uses it.
- **The form stores these objects through the shared contract.** Its add methods create the appropriate validator, append it to the list, and return its new index. Those methods are the only parts of the form that need to mention concrete validator classes.
- **Both validation operations work polymorphically.** `validate` returns `false` as soon as one rule rejects the value; if it reaches the end, every rule passed. This also handles an empty form naturally: there is no failing rule, so the result is `true`.
- **`report` uses the same traversal** but returns the first failure and asks that validator for its name. Order is important. If `Digit` is added before `Email`, the value `hello` is reported as `FAILED (Digit)`. Add the same rules in the opposite order, and the report becomes `FAILED (Email)`.

**This design is easy to extend.** A new rule only needs another class that follows the contract and an add method that creates it. Neither `validate` nor `report` needs a new branch.

## Code
[`code/RegistrationForm.java`](code/RegistrationForm.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
interface Validator {
    boolean isValid(String value);

    String name();
}

class EmailValidator implements Validator {
    @Override
    public boolean isValid(String value) {
        return value.contains("@");
    }

    @Override
    public String name() {
        return "Email";
    }
}

class LengthValidator implements Validator {
    private final int minLength;

    LengthValidator(int minLength) {
        this.minLength = minLength;
    }

    @Override
    public boolean isValid(String value) {
        return value.length() >= minLength;
    }

    @Override
    public String name() {
        return "Length";
    }
}

class DigitValidator implements Validator {
    @Override
    public boolean isValid(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c >= '0' && c <= '9') {
                return true;
            }
        }
        return false;
    }

    @Override
    public String name() {
        return "Digit";
    }
}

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

## Test it
[`code/RegistrationFormTest.java`](code/RegistrationFormTest.java) replays both examples, each validator on its own (including the length and digit boundaries), rule order in reports, two length rules with different minimums, an empty value, and the design rules from the grading criteria:
```bash
practice/test.sh inputvalidator
```
