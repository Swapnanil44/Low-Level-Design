# Design Plugin Editor: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
The editor works with several objects that **behave differently** but offer the **same two operations**: return a name and transform some text. That shared behaviour is the **contract**.

Each concrete plugin implements the contract in its own way. `UpperPlugin` changes letter case, `TrimPlugin` removes surrounding whitespace, and `ExclaimPlugin` adds punctuation. The editor stores them all through the common plugin type, so it never needs an `if` or `switch` inside `run` to discover what each one does.

Running the editor is a **pipeline**. The first plugin receives the original text, the second receives the first plugin's output, and so on. Because every stage builds on the previous one, installation order is part of the result.

## One contract, three implementations
The same input can produce different output depending on which plugins are installed and in what order:

| Input | Installed plugins | Transformation | Result |
|---|---|---|---|
| `" hi "` | trim, upper | `" hi "` → `"hi"` → `"HI"` | `"HI"` |
| `" b "` | trim, exclaim | `" b "` → `"b"` → `"b!"` | `"b!"` |
| `" b "` | exclaim, trim | `" b "` → `" b !"` → `"b !"` | `"b !"` |
| `"plain"` | none | no transformations | `"plain"` |

The middle two rows make the ordering rule visible. When trimming happens first, the exclamation mark is attached directly to the letter. When `exclaim` runs first, the original trailing space becomes an internal space, and `trim` no longer removes it.

```mermaid
classDiagram
    class EditorPlugin {
        <<interface>>
        +execute(String text) String
        +name() String
    }
    class UpperPlugin {
        +execute(String text) String
        +name() String
    }
    class TrimPlugin {
        +execute(String text) String
        +name() String
    }
    class ExclaimPlugin {
        +execute(String text) String
        +name() String
    }
    class PluginEditor {
        -List~EditorPlugin~ installed
        +PluginEditor()
        -create(String name) EditorPlugin
        +install(String name) boolean
        +installed() String[]
        +pluginCount() int
        +run(String text) String
    }
    EditorPlugin <|.. UpperPlugin
    EditorPlugin <|.. TrimPlugin
    EditorPlugin <|.. ExclaimPlugin
    PluginEditor o-- "*" EditorPlugin : installed
```

Each dotted arrow means that a concrete plugin **implements** (realizes) the `EditorPlugin` contract. The editor depends on that contract, not on any one plugin class. That is what lets the list hold different plugin types and process them uniformly.

## Writing the plugin system
- **Start with the common contract.** It declares `execute`, which takes and returns text, and `name`, which returns the plugin's installation name. The plugins share behaviour but no state or reusable implementation, so an **interface** is the natural fit (an abstract class would have nothing to hold).
- **Each concrete plugin has one focused job.** It implements the two contract methods and knows nothing about the editor or the other plugins. This keeps each transformation independently testable and easy to extend.
- **The editor stores a list of the contract type.** Its factory method `create` turns a recognised name into the matching concrete object. `install` rejects an unknown name or a duplicate **before** changing the list, so a failed installation has no side effects.
- **`run` begins with the input text and repeatedly replaces it with the next plugin's output.** It contains no plugin names and no type checks. The same loop works for one plugin, many plugins, or an empty list; the empty case naturally returns the original text.
- **The plugin owns its name.** `installed()` asks each object for its name instead of keeping a second list of strings. With one source of truth, the reported names and the installed objects can't drift apart.

## Code
[`code/PluginEditor.java`](code/PluginEditor.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
interface EditorPlugin {
    String execute(String text);

    String name();
}

class UpperPlugin implements EditorPlugin {
    @Override
    public String execute(String text) {
        return text.toUpperCase(java.util.Locale.ROOT);
    }

    @Override
    public String name() {
        return "upper";
    }
}

class TrimPlugin implements EditorPlugin {
    @Override
    public String execute(String text) {
        return text.trim();
    }

    @Override
    public String name() {
        return "trim";
    }
}

class ExclaimPlugin implements EditorPlugin {
    @Override
    public String execute(String text) {
        return text + "!";
    }

    @Override
    public String name() {
        return "exclaim";
    }
}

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

## Test it
[`code/PluginEditorTest.java`](code/PluginEditorTest.java) replays both examples, each plugin on its own, every row of the table above, refused installs (unknown and duplicate), and the design rules from the grading criteria:
```bash
practice/test.sh plugineditor
```
