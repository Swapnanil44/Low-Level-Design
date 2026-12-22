package notificationcenter.code;

import java.util.ArrayList;
import java.util.List;

abstract class Alert {
    protected final String target;

    protected Alert(String target) {
        this.target = target;
    }

    public abstract String channel();

    public abstract String render(String message);
}

class EmailAlert extends Alert {
    public EmailAlert(String to) {
        super(to);
    }

    @Override
    public String channel() {
        return "email";
    }

    @Override
    public String render(String message) {
        return "EMAIL to " + target + ": " + message;
    }
}

class SmsAlert extends Alert {
    private static final int LIMIT = 20;

    public SmsAlert(String phone) {
        super(phone);
    }

    @Override
    public String channel() {
        return "sms";
    }

    @Override
    public String render(String message) {
        String body = message.length() > LIMIT
            ? message.substring(0, LIMIT)
            : message;
        return "SMS to " + target + ": " + body;
    }
}

class PushAlert extends Alert {
    public PushAlert(String device) {
        super(device);
    }

    @Override
    public String channel() {
        return "push";
    }

    @Override
    public String render(String message) {
        return "PUSH to " + target + ": "
            + message.toUpperCase(java.util.Locale.ROOT);
    }
}

class NotificationCenter {
    private final List<Alert> channels = new ArrayList<>();

    public NotificationCenter() {
    }

    private Alert channelAt(int index) {
        if (index < 0 || index >= channels.size()) {
            return null;
        }
        return channels.get(index);
    }

    public int addEmail(String to) {
        channels.add(new EmailAlert(to));
        return channels.size() - 1;
    }

    public int addSms(String phone) {
        channels.add(new SmsAlert(phone));
        return channels.size() - 1;
    }

    public int addPush(String device) {
        channels.add(new PushAlert(device));
        return channels.size() - 1;
    }

    public int count() {
        return channels.size();
    }

    public String channelOf(int index) {
        Alert channel = channelAt(index);
        return channel == null ? "UNKNOWN" : channel.channel();
    }

    public String send(int index, String message) {
        Alert channel = channelAt(index);
        return channel == null ? "UNKNOWN" : channel.render(message);
    }

    public String[] sendAll(String message) {
        String[] results = new String[channels.size()];
        for (int i = 0; i < channels.size(); i++) {
            results[i] = channels.get(i).render(message);
        }
        return results;
    }
}
