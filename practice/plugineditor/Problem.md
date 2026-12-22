# Design Plugin Editor

**Difficulty:** Easy · **Topics:** interfaces, realization, polymorphism, pipelines

Design the plugin system used by a `PluginEditor` class. Every plugin follows the same contract: it has a **name** and knows how to **transform a piece of text**. The editor can therefore run any installed plugin without knowing its concrete type or implementation.

The `PluginEditor` class is **provided**. Complete the shared plugin contract and the three concrete plugin types so the editor behaves as follows:

| Member | Behaviour |
|---|---|
| `PluginEditor()` | Creates an editor with no installed plugins. |
| `boolean install(String name)` | Installs a known plugin and returns `true`. If the name is unknown or the plugin is already installed, leaves the editor unchanged and returns `false`. |
| `String[] installed()` | Returns the installed plugin names in installation order. |
| `int pluginCount()` | Returns the number of installed plugins. |
| `String run(String text)` | Passes the text through every installed plugin in order. Each plugin receives the previous plugin's output, and the final transformed text is returned. With no plugins installed, returns the original text unchanged. |

Implement these plugins:

| Plugin | `name()` | `execute(text)` |
|---|---|---|
| `UpperPlugin` | `"upper"` | converts text to uppercase |
| `TrimPlugin` | `"trim"` | removes leading and trailing spaces |
| `ExclaimPlugin` | `"exclaim"` | appends `!` |

**Installation order matters** because transformations are chained. For example, running `trim` and then `exclaim` on `" b "` produces `"b!"`, while running `exclaim` and then `trim` produces `"b !"`.

Adding another plugin later may require registering it with the editor's factory, but it **must not require changing `run`**.

## Examples

### Example 1
```
Input:
operations = ["PluginEditor","install","install","run","installed","pluginCount"]
args       = [[],["trim"],["upper"],["  hi  "],[],[]]

Output:
[null,true,true,"HI",["trim","upper"],2]
```
**Explanation:** Two plugins are installed and run in installation order, the second receiving what the first produced.

### Example 2
```
Input:
operations = ["PluginEditor","install","install","run"]
args       = [[],["exclaim"],["upper"],["ab"]]

Output:
[null,true,true,"AB!"]
```
**Explanation:** `exclaim` first produces `ab!`, then `upper` changes the letters to give `AB!`.

## Constraints
- `1 <= text.length <= 60`
- `name` is a lowercase word.
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Realization** | A single plugin contract declares the transformation and the name, each plugin is a separate type implementing it, and the editor holds the contract rather than the concrete types. | (heavily) `run` contains an `if` or `switch` over plugin names, or the editor stores names and transforms the text itself. |
| **Chaining** | `run` threads each plugin's output into the next in installation order, so a text passing through two plugins reflects both. | Only the first or last plugin is applied, they run in another order, or each plugin receives the original text. |
| **Structure and naming** | An unknown plugin name is refused, installing the same plugin twice is refused, and the plugin names live on the plugins themselves. | A name appears both in the editor and inside its own type, or it prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Implement interface EditorPlugin with:
// - String execute(String text)
// - String name()
//
// Implement UpperPlugin, TrimPlugin, and ExclaimPlugin.
// Each class must implement EditorPlugin and report its own required name.
// PluginEditor is complete; do not modify it.

class PluginEditor {
    private final List<EditorPlugin> installed = new ArrayList<>();

    public PluginEditor() {
    }

    private EditorPlugin create(String name) {
        EditorPlugin[] available = {
            new UpperPlugin(), new TrimPlugin(), new ExclaimPlugin()
        };
        for (EditorPlugin plugin : available) {
            if (plugin.name().equals(name)) {
                return plugin;
            }
        }
        return null;
    }

    public boolean install(String name) {
        EditorPlugin plugin = create(name);
        if (plugin == null) {
            return false;
        }
        for (EditorPlugin p : installed) {
            if (p.name().equals(name)) {
                return false;
            }
        }
        installed.add(plugin);
        return true;
    }

    public String[] installed() {
        String[] out = new String[installed.size()];
        for (int i = 0; i < installed.size(); i++) {
            out[i] = installed.get(i).name();
        }
        return out;
    }

    public int pluginCount() {
        return installed.size();
    }

    public String run(String text) {
        String out = text;
        for (EditorPlugin p : installed) {
            out = p.execute(out);
        }
        return out;
    }
}
```

---
## Check your answer
Put your code in [`code/PluginEditor.java`](code/PluginEditor.java). Keep its first lines, `package plugineditor.code;` and the `java.util` imports that the judge adds for you, and write the interface and the three plugins above `PluginEditor` in the same file. Then run:
```bash
practice/test.sh plugineditor
```
Try it yourself first, then compare with the [solution](Solution.md).
