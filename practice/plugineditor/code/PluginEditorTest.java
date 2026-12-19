package plugineditor.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Plugin Editor. Run from anywhere:  practice/test.sh plugineditor */
public class PluginEditorTest {
    private static final List<Class<?>> PLUGINS = List.of(UpperPlugin.class, TrimPlugin.class, ExclaimPlugin.class);

    public static void main(String[] args) {
        System.out.println("Design Plugin Editor");

        section("Examples from the problem");
        test("Example 1: trim then upper", () -> {
            PluginEditor editor = new PluginEditor();
            eq(true, editor.install("trim"));
            eq(true, editor.install("upper"));
            eq("HI", editor.run("  hi  "));
            eq(List.of("trim", "upper"), Arrays.asList(editor.installed()));
            eq(2, editor.pluginCount());
        });
        test("Example 2: exclaim then upper", () -> {
            PluginEditor editor = new PluginEditor();
            eq(true, editor.install("exclaim"));
            eq(true, editor.install("upper"));
            eq("AB!", editor.run("ab"));
        });

        section("Each plugin on its own");
        test("UpperPlugin is named \"upper\" and uppercases", () -> {
            EditorPlugin p = new UpperPlugin();
            eq("upper", p.name());
            eq("HELLO, WORLD 42", p.execute("Hello, World 42"));
        });
        test("TrimPlugin is named \"trim\" and removes only leading and trailing spaces", () -> {
            EditorPlugin p = new TrimPlugin();
            eq("trim", p.name());
            eq("a b", p.execute("   a b   "));
            eq("ab", p.execute("ab"));
        });
        test("ExclaimPlugin is named \"exclaim\" and appends !", () -> {
            EditorPlugin p = new ExclaimPlugin();
            eq("exclaim", p.name());
            eq("hey!", p.execute("hey"));
            eq("hey!!", p.execute("hey!"));
        });

        section("Chaining (every row of the table)");
        test("\" hi \" through trim, upper gives \"HI\"", () -> {
            eq("HI", editorWith("trim", "upper").run(" hi "));
        });
        test("\" b \" through trim, exclaim gives \"b!\"", () -> {
            eq("b!", editorWith("trim", "exclaim").run(" b "));
        });
        test("\" b \" through exclaim, trim gives \"b !\" (order matters)", () -> {
            eq("b !", editorWith("exclaim", "trim").run(" b "));
        });
        test("no plugins: run returns the text unchanged", () -> {
            PluginEditor editor = new PluginEditor();
            eq("plain", editor.run("plain"));
            eq("  spaced  ", editor.run("  spaced  "));
        });
        test("all three chain, each getting the previous output", () -> {
            eq("GO!", editorWith("trim", "upper", "exclaim").run("  go  "));
            eq("GO !", editorWith("exclaim", "upper", "trim").run("  go "));
        });

        section("Installing");
        test("a new editor has no plugins", () -> {
            PluginEditor editor = new PluginEditor();
            eq(0, editor.pluginCount());
            eq(0, editor.installed().length);
        });
        test("an unknown name is refused and changes nothing", () -> {
            PluginEditor editor = editorWith("trim");
            eq(false, editor.install("reverse"));
            eq(false, editor.install("UPPER"));       // names are exact
            eq(1, editor.pluginCount());
            eq(List.of("trim"), Arrays.asList(editor.installed()));
        });
        test("installing the same plugin twice is refused and changes nothing", () -> {
            PluginEditor editor = editorWith("upper", "exclaim");
            eq(false, editor.install("upper"));
            eq(2, editor.pluginCount());
            eq("HI!", editor.run("hi"));              // upper not applied twice
        });
        test("installed() lists names in installation order", () -> {
            eq(List.of("exclaim", "trim", "upper"), Arrays.asList(editorWith("exclaim", "trim", "upper").installed()));
        });
        test("run can be called again with the same result", () -> {
            PluginEditor editor = editorWith("trim", "exclaim");
            eq("x!", editor.run(" x "));
            eq("x!", editor.run(" x "));
            eq(2, editor.pluginCount());
        });
        test("two editors are independent", () -> {
            PluginEditor a = editorWith("upper");
            PluginEditor b = new PluginEditor();
            eq("HI", a.run("hi"));
            eq("hi", b.run("hi"));
            eq(true, b.install("upper"));             // not blocked by a's install
        });

        section("Design (from the grading criteria)");
        test("EditorPlugin is an interface declaring execute(String) and name()", () -> {
            isTrue(EditorPlugin.class.isInterface(), "EditorPlugin should be an interface");
            Set<String> methods = new TreeSet<>();
            for (Method m : EditorPlugin.class.getDeclaredMethods()) methods.add(m.getName());
            eq(new TreeSet<>(List.of("execute", "name")), methods);
        });
        test("each plugin is its own class that implements EditorPlugin", () -> {
            for (Class<?> c : PLUGINS) {
                isTrue(EditorPlugin.class.isAssignableFrom(c), c.getSimpleName() + " should implement EditorPlugin");
                isTrue(!c.isInterface() && !Modifier.isAbstract(c.getModifiers()), c.getSimpleName() + " should be a concrete class");
            }
        });
        test("plugins hold no state: no instance fields", () -> {
            List<String> found = new ArrayList<>();
            for (Class<?> c : PLUGINS) {
                for (Field f : c.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) found.add(c.getSimpleName() + "." + f.getName());
                }
            }
            isTrue(found.isEmpty(), "found " + found);
        });
        test("PluginEditor is unchanged: it holds only a List of EditorPlugin", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : PluginEditor.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "") + " " + f.getName());
            }
            eq(List.of("List<EditorPlugin> installed"), fields);
        });
        test("PluginEditor is unchanged: only its five methods", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : PluginEditor.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("create", "install", "installed", "pluginCount", "run")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(PluginEditor.class, UpperPlugin.class, TrimPlugin.class, ExclaimPlugin.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                PluginEditor editor = new PluginEditor();
                editor.install("trim");
                editor.install("upper");
                editor.install("exclaim");
                editor.install("nope");
                editor.install("trim");
                editor.installed();
                editor.pluginCount();
                editor.run("  quiet  ");
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    private static PluginEditor editorWith(String... names) {
        PluginEditor editor = new PluginEditor();
        for (String name : names) {
            isTrue(editor.install(name), "setup: install(\"" + name + "\") should return true");
        }
        return editor;
    }
}
