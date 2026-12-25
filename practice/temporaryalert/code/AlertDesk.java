package temporaryalert.code;

class Alert {
    private final String message;
    private final String severity;

    Alert(String message, String severity) {
        this.message = message;
        this.severity = severity;
    }

    String message() {
        return message;
    }

    String severity() {
        return severity;
    }
}

class AlertFormatter {
    String format(Alert alert) {
        return alert.severity().toUpperCase(java.util.Locale.ROOT) + ":" + alert.message();
    }
}

class AlertDesk {
    private int count;
    private String last = "NONE";

    public AlertDesk() {
    }

    private boolean supported(String severity) {
        return severity.equals("info")
            || severity.equals("warning")
            || severity.equals("critical");
    }

    public String preview(String message, String severity) {
        if (message.isEmpty() || !supported(severity)) {
            return "INVALID";
        }
        Alert alert = new Alert(message, severity);
        AlertFormatter formatter = new AlertFormatter();
        String result = formatter.format(alert);
        count++;
        last = severity;
        return result;
    }

    public int previewCount() {
        return count;
    }

    public String lastSeverity() {
        return last;
    }
}
