package followgraph.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Follow Graph. Run from anywhere:  practice/test.sh followgraph */
public class FollowGraphTest {
    public static void main(String[] args) {
        System.out.println("Design Follow Graph");

        section("Examples from the problem");
        test("Example 1: one follow, visible from both users", () -> {
            FollowGraph graph = new FollowGraph();
            eq(true, graph.addUser("ada"));
            eq(true, graph.addUser("bob"));
            eq(true, graph.follow("ada", "bob"));
            eq(List.of("bob"), following(graph, "ada"));
            eq(List.of("ada"), followers(graph, "bob"));
            eq(true, graph.isFollowing("ada", "bob"));
        });
        test("Example 2: self-follows and unknown users are refused", () -> {
            FollowGraph graph = new FollowGraph();
            eq(true, graph.addUser("ada"));
            eq(false, graph.follow("ada", "ada"));
            eq(false, graph.follow("ada", "ghost"));
            eq(List.of(), following(graph, "ada"));
        });

        section("User on its own");
        test("a new User has its name and no connections", () -> {
            User ada = new User("ada");
            eq("ada", ada.name());
            eq(0, ada.following().size());
            eq(0, ada.followers().size());
        });
        test("one startFollowing call updates both users, with the same objects", () -> {
            User ada = new User("ada");
            User bob = new User("bob");
            eq(true, ada.startFollowing(bob));
            eq(1, ada.following().size());
            eq(1, bob.followers().size());
            isTrue(ada.following().get(0) == bob, "ada.following() should hold the same User object, bob");
            isTrue(bob.followers().get(0) == ada, "bob.followers() should hold the same User object, ada");
            eq(0, bob.following().size());
            eq(0, ada.followers().size());
        });
        test("one stopFollowing call updates both users", () -> {
            User ada = new User("ada");
            User bob = new User("bob");
            ada.startFollowing(bob);
            eq(true, ada.stopFollowing(bob));
            eq(0, ada.following().size());
            eq(0, bob.followers().size());
        });
        test("a repeated start or stop returns false and changes neither user", () -> {
            User ada = new User("ada");
            User bob = new User("bob");
            eq(false, ada.stopFollowing(bob));
            ada.startFollowing(bob);
            eq(false, ada.startFollowing(bob));
            eq(1, ada.following().size());
            eq(1, bob.followers().size());
            eq(false, bob.stopFollowing(ada));
            eq(1, ada.following().size());
            eq(1, bob.followers().size());
        });
        test("callers can't change the links through following() or followers()", () -> {
            User ada = new User("ada");
            User bob = new User("bob");
            ada.startFollowing(bob);
            attempt(() -> ada.following().clear());
            attempt(() -> bob.followers().clear());
            attempt(() -> bob.following().add(ada));
            eq(1, ada.following().size());
            eq(1, bob.followers().size());
            eq(0, bob.following().size());
        });

        section("Adding users");
        test("a new graph knows nobody", () -> {
            FollowGraph graph = new FollowGraph();
            eq(List.of(), following(graph, "ada"));
            eq(List.of(), followers(graph, "ada"));
            eq(false, graph.isFollowing("ada", "bob"));
        });
        test("a duplicate name is refused and keeps the existing links", () -> {
            FollowGraph graph = graph("ada", "bob");
            graph.follow("ada", "bob");
            eq(false, graph.addUser("ada"));
            eq(false, graph.addUser("bob"));
            eq(List.of("bob"), following(graph, "ada"));
            eq(List.of("ada"), followers(graph, "bob"));
        });

        section("Following");
        test("a follow is directional: the target doesn't follow back", () -> {
            FollowGraph graph = graph("ada", "bob");
            graph.follow("ada", "bob");
            eq(false, graph.isFollowing("bob", "ada"));
            eq(List.of(), following(graph, "bob"));
            eq(List.of(), followers(graph, "ada"));
        });
        test("mutual follows are two links: removing one keeps the other", () -> {
            FollowGraph graph = graph("ada", "bob");
            eq(true, graph.follow("ada", "bob"));
            eq(true, graph.follow("bob", "ada"));
            eq(true, graph.unfollow("ada", "bob"));
            eq(false, graph.isFollowing("ada", "bob"));
            eq(true, graph.isFollowing("bob", "ada"));
            eq(List.of("bob"), followers(graph, "ada"));
            eq(List.of(), followers(graph, "bob"));
        });
        test("a repeat follow is refused and listed once on both sides", () -> {
            FollowGraph graph = graph("ada", "bob");
            eq(true, graph.follow("ada", "bob"));
            eq(false, graph.follow("ada", "bob"));
            eq(List.of("bob"), following(graph, "ada"));
            eq(List.of("ada"), followers(graph, "bob"));
        });
        test("a self-follow changes neither list", () -> {
            FollowGraph graph = graph("ada");
            eq(false, graph.follow("ada", "ada"));
            eq(List.of(), following(graph, "ada"));
            eq(List.of(), followers(graph, "ada"));
            eq(false, graph.isFollowing("ada", "ada"));
        });
        test("unknown names are refused on either side and don't add a user", () -> {
            FollowGraph graph = graph("ada");
            eq(false, graph.follow("ada", "ghost"));
            eq(false, graph.follow("ghost", "ada"));
            eq(false, graph.follow("ghost", "ghost"));
            eq(List.of(), followers(graph, "ada"));
            eq(true, graph.addUser("ghost"));
            eq(List.of(), following(graph, "ghost"));
        });
        test("both lists keep the order follows were made (not added, not alphabetical)", () -> {
            FollowGraph graph = graph("ada", "bob", "cat", "dan");
            for (String target : List.of("dan", "bob", "cat")) graph.follow("ada", target);
            eq(List.of("dan", "bob", "cat"), following(graph, "ada"));
            for (String follower : List.of("cat", "ada", "bob")) graph.follow(follower, "dan");
            eq(List.of("ada", "cat", "bob"), followers(graph, "dan"));   // ada was already first
        });

        section("Unfollowing");
        test("unfollowing removes both entries and keeps every other connection", () -> {
            FollowGraph graph = graph("ada", "bob", "cat");
            graph.follow("ada", "bob");
            graph.follow("ada", "cat");
            graph.follow("cat", "bob");
            eq(true, graph.unfollow("ada", "bob"));
            eq(false, graph.isFollowing("ada", "bob"));
            eq(List.of("cat"), following(graph, "ada"));
            eq(List.of("cat"), followers(graph, "bob"));
            eq(List.of("ada"), followers(graph, "cat"));
        });
        test("both users survive an unfollow", () -> {
            FollowGraph graph = graph("ada", "bob");
            graph.follow("ada", "bob");
            graph.unfollow("ada", "bob");
            eq(false, graph.addUser("ada"));
            eq(false, graph.addUser("bob"));
        });
        test("a follow that doesn't exist: false, even when the reverse one does", () -> {
            FollowGraph graph = graph("ada", "bob");
            eq(false, graph.unfollow("ada", "bob"));
            graph.follow("ada", "bob");
            eq(false, graph.unfollow("bob", "ada"));
            eq(false, graph.unfollow("ada", "ada"));
            eq(false, graph.unfollow("ada", "ghost"));
            eq(false, graph.unfollow("ghost", "bob"));
            eq(true, graph.isFollowing("ada", "bob"));
            eq(List.of("ada"), followers(graph, "bob"));
        });
        test("following again after an unfollow goes to the end of both lists", () -> {
            FollowGraph graph = graph("ada", "bob", "cat");
            graph.follow("ada", "bob");
            graph.follow("ada", "cat");
            graph.follow("cat", "bob");
            graph.unfollow("ada", "bob");
            eq(true, graph.follow("ada", "bob"));
            eq(List.of("cat", "bob"), following(graph, "ada"));
            eq(List.of("cat", "ada"), followers(graph, "bob"));
        });

        section("The two views never disagree");
        test("after 2000 random follows and unfollows, both sides match a simple table", () -> {
            String[] names = {"ada", "bob", "cat", "dan", "eve"};
            FollowGraph graph = graph(names);
            boolean[][] follows = new boolean[names.length][names.length];
            Random random = new Random(7);                       // fixed seed: the same run every time
            for (int step = 0; step < 2000; step++) {
                int a = random.nextInt(names.length);
                int b = random.nextInt(names.length);
                if (random.nextBoolean()) {
                    eq(a != b && !follows[a][b], graph.follow(names[a], names[b]));
                    if (a != b) follows[a][b] = true;
                } else {
                    eq(follows[a][b], graph.unfollow(names[a], names[b]));
                    follows[a][b] = false;
                }
                for (int i = 0; i < names.length; i++) {
                    for (int j = 0; j < names.length; j++) {
                        eq(follows[i][j], graph.isFollowing(names[i], names[j]));
                        eq(follows[i][j], following(graph, names[i]).contains(names[j]));
                        eq(follows[i][j], followers(graph, names[j]).contains(names[i]));
                    }
                }
            }
        });
        test("two graphs are independent", () -> {
            FollowGraph a = graph("ada", "bob");
            FollowGraph b = graph("ada", "bob");
            a.follow("ada", "bob");
            eq(false, b.isFollowing("ada", "bob"));
            eq(List.of(), followers(b, "bob"));
        });

        section("Design (from the grading criteria)");
        test("User holds two collections of User references: following and followers", () -> {
            int links = 0;
            for (Field f : ownFields(User.class)) {
                if (typeOf(f).contains("User")) links++;
            }
            eq(2, links);
        });
        test("User's only text is its final name (no copied names of other users)", () -> {
            List<String> text = new ArrayList<>();
            for (Field f : ownFields(User.class)) {
                if (typeOf(f).contains("String")) text.add(typeOf(f));
            }
            eq(List.of("String"), text);
            for (Field f : instanceFields(User.class, String.class)) {
                isTrue(Modifier.isFinal(f.getModifiers()), "User." + f.getName() + " should be final");
            }
        });
        test("a User is created on its own: User(String)", () -> onlyConstructor(User.class, String.class));
        test("startFollowing and stopFollowing take a User, not a name", () -> {
            for (Method m : User.class.getDeclaredMethods()) {
                if (m.getName().equals("startFollowing") || m.getName().equals("stopFollowing")) {
                    eq(List.of(User.class), List.of(m.getParameterTypes()));
                }
            }
        });
        test("all of User's fields are private", () -> {
            List<String> open = new ArrayList<>();
            for (Field f : nonPrivateFields(User.class)) open.add(f.getName());
            isTrue(open.isEmpty(), "found non-private fields " + open);
        });
        test("FollowGraph is unchanged: it holds only its users, no table of follows", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : FollowGraph.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(typeOf(f) + " " + f.getName());
            }
            eq(List.of("List<User> users"), fields);
        });
        test("FollowGraph is unchanged: only its six operations and two helpers", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : FollowGraph.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addUser", "find", "follow", "followers", "following", "isFollowing", "names", "unfollow")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(User.class, FollowGraph.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                FollowGraph graph = graph("ada", "bob");
                graph.addUser("ada");
                graph.follow("ada", "bob");
                graph.follow("ada", "bob");
                graph.follow("ada", "ada");
                graph.following("ada");
                graph.followers("bob");
                graph.isFollowing("ada", "bob");
                graph.unfollow("ada", "bob");
                graph.unfollow("ada", "bob");
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** A graph with these users and no follows. */
    private static FollowGraph graph(String... names) {
        FollowGraph graph = new FollowGraph();
        for (String name : names) graph.addUser(name);
        return graph;
    }

    /** following as a List, so it can be compared and printed. */
    private static List<String> following(FollowGraph graph, String name) {
        return List.of(graph.following(name));
    }

    /** followers as a List, so it can be compared and printed. */
    private static List<String> followers(FollowGraph graph, String name) {
        return List.of(graph.followers(name));
    }

    /** Runs a change that a read-only list may reject. A copy accepts it, which is fine too. */
    private static void attempt(Runnable change) {
        try {
            change.run();
        } catch (UnsupportedOperationException expected) {
            // a read-only view refuses the change
        }
    }

    /** The class's own instance (non-static) fields. */
    private static List<Field> ownFields(Class<?> c) {
        List<Field> result = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) result.add(f);
        }
        return result;
    }

    /** The field's type with generics but no package names, e.g. "List<User>". */
    private static String typeOf(Field f) {
        return f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "");
    }
}
