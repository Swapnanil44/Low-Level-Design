# Design Notification Center: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
The center sends the same message through different channels, but **the output depends on the object receiving the call**. Email preserves the message, SMS truncates it, and Push converts it to uppercase.

This is polymorphism in its simplest form: **one call site, several behaviours**. `NotificationCenter` calls `render` without knowing how a particular channel will implement it. The concrete channel makes that decision.

## One message, three results
Send `"Your order has shipped"` to all three channels:

| Channel | Result |
|---|---|
| email | `EMAIL to alice@mail.com: Your order has shipped` |
| sms | `SMS to 9876543210: Your order has shipp` |
| push | `PUSH to device-42: YOUR ORDER HAS SHIPPED` |

The SMS output stops after twenty characters, while Push capitalises the entire message. These transformations **belong to the channel classes**. If the center performed them, it would need to understand every channel's internal rules.

Compare the two possible designs. Branching on a channel name creates a growing chain of conditions and leaks the SMS limit and the Push transformation into the center. Delegating to `render` keeps `send` unchanged when another channel is introduced.

`sendAll` applies the same idea in a loop. It calls `render` on each stored channel in insertion order, so it **can't disagree** with `send` for the same channel and message.

```mermaid
classDiagram
    class Alert {
        <<abstract>>
        #String target
        #Alert(String target)
        +channel()* String
        +render(String message)* String
    }
    class EmailAlert {
        +channel() String
        +render(String message) String
    }
    class SmsAlert {
        -int LIMIT$ = 20
        +channel() String
        +render(String message) String
    }
    class PushAlert {
        +channel() String
        +render(String message) String
    }
    class NotificationCenter {
        -List~Alert~ channels
        -channelAt(int index) Alert
        +addEmail(String to) int
        +addSms(String phone) int
        +addPush(String device) int
        +count() int
        +channelOf(int index) String
        +send(int index, String message) String
        +sendAll(String message) String[]
    }
    Alert <|-- EmailAlert
    Alert <|-- SmsAlert
    Alert <|-- PushAlert
    NotificationCenter o-- "*" Alert : channels
```

## Designing the channels
- **Start with `Alert`.** Every channel has a destination, so the base class stores `target`. `channel` and `render` stay `abstract` because their results depend on the concrete channel.
- **Each subclass owns one focused rule:**
  - `EmailAlert` returns the email channel name and preserves the message.
  - `SmsAlert` keeps the first 20 characters before rendering.
  - `PushAlert` converts the message to uppercase before rendering.
- **Keep the SMS limit as a named constant inside `SmsAlert`.** It is an SMS rule, not a general notification rule, and no other class should need to know it.
- **Uppercase with `Locale.ROOT`.** `toUpperCase()` without a locale follows the machine's language settings; on a Turkish machine `"i"` becomes `"İ"`. `Locale.ROOT` gives the same result everywhere.
- **The center only resolves and delegates.** The provided `NotificationCenter` stores every channel through the shared `Alert` type, and its `add` methods are the only places that name concrete classes. `send` and `channelOf` first resolve a valid index through `channelAt`, returning `"UNKNOWN"` when there is none, and otherwise delegate to the selected channel.
- **`count` is derived from the list.** The center doesn't keep a second counter that could fall out of sync.

## Code
[`code/NotificationCenter.java`](code/NotificationCenter.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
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
```

## Test it
[`code/NotificationCenterTest.java`](code/NotificationCenterTest.java) replays both examples, each channel on its own (SMS at 20 and 21 characters, empty messages, uppercase on a Turkish-locale machine), out-of-range indexes, `sendAll` agreeing with `send`, and the design rules from the grading criteria:
```bash
practice/test.sh notificationcenter
```
