package inputvalidator.code;

import java.util.ArrayList;
import java.util.List;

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
