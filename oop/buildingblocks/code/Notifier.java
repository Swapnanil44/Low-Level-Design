package buildingblocks.code;

public interface Notifier {

    // 1. Constant: really public static final String BANK_NAME = "OOP Bank";
    String BANK_NAME = "OOP Bank";

    // 2. Abstract method: really public abstract void send(...); no body
    void send(Customer to, String message);

    // 3. Default methods: have a body, every implementer gets them for free
    default void sendAlert(Customer to, String message) {
        send(to, tag("ALERT", message));
    }

    default void sendOtp(Customer to, int otp) {
        send(to, tag("OTP", "your one-time password is " + otp));
    }

    // 4. Static method: belongs to the interface itself, called as
    // Notifier.silent()
    static Notifier silent() {
        return (to, message) -> {
        }; // a Notifier that does nothing
    }

    // 5. Private method: helper for the default methods, invisible outside this
    // interface
    private String tag(String label, String message) {
        return label + "! " + message;
    }
}
