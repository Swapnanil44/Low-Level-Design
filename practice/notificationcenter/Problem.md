# Design Notification Center

**Difficulty:** Easy · **Topics:** polymorphism, abstract classes, inheritance

Design a notification center that can send messages through **Email**, **SMS** and **Push** channels. Every channel has a destination and can identify itself, but **each one renders messages differently**.

The provided `NotificationCenter` class supports these operations:

| Member | Behaviour |
|---|---|
| `NotificationCenter()` | Creates a center with no channels. |
| `int addEmail(String to)` | Adds an Email channel and returns its index. |
| `int addSms(String phone)` | Adds an SMS channel and returns its index. |
| `int addPush(String device)` | Adds a Push channel and returns its index. |
| `int count()` | Returns how many channels have been added. |
| `String channelOf(int index)` | Returns `"email"`, `"sms"` or `"push"`. |
| `String send(int index, String message)` | Returns what that channel produces. |
| `String[] sendAll(String message)` | Returns what every channel produces, in the order they were added. |

Each channel owns its rendering rule:

| Channel | Output | Rule |
|---|---|---|
| Email | `"EMAIL to <to>: <message>"` | the message is unchanged |
| SMS | `"SMS to <phone>: <message>"` | messages longer than 20 characters are shortened to their first 20 characters |
| Push | `"PUSH to <device>: <MESSAGE>"` | the message is converted to uppercase |

Indexes are assigned in the order channels are added, starting at 0. An index outside that range returns `"UNKNOWN"` from both `send` and `channelOf`.

**Your task** is to implement the abstract `Alert` base class and the concrete `EmailAlert`, `SmsAlert` and `PushAlert` subclasses. Do not modify the provided `NotificationCenter` class. The center should be able to call `channel` and `render` through the shared type without checking which concrete channel it holds.

## Examples

### Example 1
```
Input:
operations = ["NotificationCenter","addEmail","addSms","send","send","count"]
args       = [[],["alice@mail.com"],["9876543210"],[0,"Your order has shipped"],[1,"Your order has shipped"],[]]

Output:
[null,0,1,"EMAIL to alice@mail.com: Your order has shipped","SMS to 9876543210: Your order has shipp",2]
```
**Explanation:** The Email and SMS channels are stored at indices 0 and 1. Email preserves the full message, while SMS keeps only its first 20 characters. Those decisions are made by the channel objects, not by the center.

### Example 2
```
Input:
operations = ["NotificationCenter","addPush","send","channelOf","sendAll"]
args       = [[],["device-42"],[0,"Build passed"],[0],["Build passed"]]

Output:
[null,0,"PUSH to device-42: BUILD PASSED","push",["PUSH to device-42: BUILD PASSED"]]
```
**Explanation:** The Push channel converts the message to uppercase. Calling `send` directly and calling `sendAll` produce the same output, because both delegate to the channel's `render` method.

## Constraints
- `1 <= to.length, phone.length, device.length <= 30`
- `0 <= message.length <= 100`
- At most 20 channels are added to one center.
- At most 100 calls in total are made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **One call, many behaviours** | All three channels share one type and the center calls the same method on whichever it holds, so each channel decides its own wording. | (heavily) `send` branches on a channel name or a stored kind tag to choose the format. |
| **Each channel owns its rule** | The SMS length limit and the push capitalisation live inside their own channels. | Either transformation is applied by the center before handing the message over, or the limit appears outside the SMS channel. |
| **Structure and naming** | `sendAll` renders every channel in the order they were added using the same call `send` uses, and an out-of-range index returns `UNKNOWN` from both `send` and `channelOf`. | The two disagree for any input, or it prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define an abstract Alert class that stores the target and declares
// channel() and render().
//
// Implement EmailAlert, SmsAlert, and PushAlert as subclasses.
// NotificationCenter is provided. Do not modify it.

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

---
## Check your answer
Put your code in [`code/NotificationCenter.java`](code/NotificationCenter.java). Keep its first lines, `package notificationcenter.code;` and the `java.util` imports that the judge adds for you, and write `Alert` and its three subclasses above `NotificationCenter` in the same file. Then run:
```bash
practice/test.sh notificationcenter
```
Try it yourself first, then compare with the [solution](Solution.md).
