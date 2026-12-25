package playlistlibrary.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Playlist Library. Run from anywhere:  practice/test.sh playlistlibrary */
public class PlaylistLibraryTest {
    public static void main(String[] args) {
        System.out.println("Design Playlist Library");

        section("Examples from the problem");
        test("Example 1: a playlist refers to a song without creating another", () -> {
            PlaylistLibrary library = new PlaylistLibrary();
            eq(true, library.addSong("Song A"));
            eq(true, library.createPlaylist("Gym"));
            eq(true, library.addToPlaylist("Gym", "Song A"));
            eq(List.of("Song A"), songs(library, "Gym"));
            eq(1, library.songCount());
        });
        test("Example 2: two playlists share one song", () -> {
            PlaylistLibrary library = new PlaylistLibrary();
            eq(true, library.addSong("Shared"));
            eq(true, library.createPlaylist("Gym"));
            eq(true, library.createPlaylist("Chill"));
            eq(true, library.addToPlaylist("Gym", "Shared"));
            eq(true, library.addToPlaylist("Chill", "Shared"));
            eq(List.of("Shared"), songs(library, "Gym"));
            eq(List.of("Shared"), songs(library, "Chill"));
            eq(1, library.songCount());
        });

        section("Song and Playlist on their own");
        test("Song stores its title", () -> eq("Song A", new Song("Song A").getTitle()));
        test("a new Playlist has its name and no songs", () -> {
            Playlist gym = new Playlist("Gym");
            eq("Gym", gym.getName());
            eq(0, gym.getSongs().size());
        });
        test("add keeps the very same Song objects, in insertion order", () -> {
            Song b = new Song("B");
            Song a = new Song("A");
            Playlist gym = new Playlist("Gym");
            eq(true, gym.add(b));
            eq(true, gym.add(a));
            eq(2, gym.getSongs().size());
            isTrue(gym.getSongs().get(0) == b && gym.getSongs().get(1) == a,
                    "getSongs() should hold the same objects that were added, in order");
        });
        test("add refuses a song already in the playlist", () -> {
            Song a = new Song("A");
            Playlist gym = new Playlist("Gym");
            eq(true, gym.add(a));
            eq(false, gym.add(a));
            eq(1, gym.getSongs().size());
        });
        test("clear empties one playlist, not another holding the same song", () -> {
            Song a = new Song("A");
            Playlist gym = new Playlist("Gym");
            Playlist chill = new Playlist("Chill");
            gym.add(a);
            chill.add(a);
            gym.clear();
            eq(0, gym.getSongs().size());
            eq("Gym", gym.getName());
            eq(1, chill.getSongs().size());
            isTrue(chill.getSongs().get(0) == a, "the other playlist should still hold the same song");
            eq("A", a.getTitle());
        });
        test("callers can't change a playlist through getSongs()", () -> {
            Playlist gym = new Playlist("Gym");
            gym.add(new Song("A"));
            attempt(() -> gym.getSongs().add(new Song("Sneaky")));
            eq(1, gym.getSongs().size());
            attempt(() -> gym.getSongs().clear());
            eq(1, gym.getSongs().size());
        });

        section("Adding songs and playlists");
        test("a new library is empty", () -> {
            PlaylistLibrary library = new PlaylistLibrary();
            eq(0, library.songCount());
            eq(List.of(), songs(library, "Gym"));
        });
        test("duplicate songs and playlist names are refused", () -> {
            PlaylistLibrary library = new PlaylistLibrary();
            eq(true, library.addSong("A"));
            eq(false, library.addSong("A"));
            eq(1, library.songCount());
            eq(true, library.createPlaylist("Gym"));
            eq(false, library.createPlaylist("Gym"));
        });
        test("a refused duplicate playlist keeps the existing songs", () -> {
            PlaylistLibrary library = library(List.of("A"), List.of("Gym"));
            library.addToPlaylist("Gym", "A");
            eq(false, library.createPlaylist("Gym"));
            eq(List.of("A"), songs(library, "Gym"));
        });
        test("a song and a playlist may share the same text", () -> {
            PlaylistLibrary library = library(List.of("Gym"), List.of("Gym"));
            eq(true, library.addToPlaylist("Gym", "Gym"));
            eq(List.of("Gym"), songs(library, "Gym"));
        });

        section("Adding to playlists");
        test("an unknown playlist, an unknown song, or both: false", () -> {
            PlaylistLibrary library = library(List.of("A"), List.of("Gym"));
            eq(false, library.addToPlaylist("Ghost", "A"));
            eq(false, library.addToPlaylist("Gym", "Ghost"));
            eq(false, library.addToPlaylist("Ghost", "Ghost"));
        });
        test("a refused addition changes nothing and creates nothing", () -> {
            PlaylistLibrary library = library(List.of("A"), List.of("Gym"));
            library.addToPlaylist("New playlist", "A");
            library.addToPlaylist("Gym", "New song");
            eq(1, library.songCount());
            eq(List.of(), songs(library, "Gym"));
            eq(true, library.createPlaylist("New playlist"));
            eq(true, library.addSong("New song"));
        });
        test("the same song twice in one playlist is refused, and keeps its place", () -> {
            PlaylistLibrary library = library(List.of("A", "B"), List.of("Gym"));
            eq(true, library.addToPlaylist("Gym", "A"));
            eq(true, library.addToPlaylist("Gym", "B"));
            eq(false, library.addToPlaylist("Gym", "A"));
            eq(List.of("A", "B"), songs(library, "Gym"));
        });
        test("songs come back in the order they were added to the playlist", () -> {
            PlaylistLibrary library = library(List.of("A", "B", "C", "D"), List.of("Gym", "Chill"));
            for (String title : List.of("C", "A", "D", "B")) library.addToPlaylist("Gym", title);
            for (String title : List.of("D", "C")) library.addToPlaylist("Chill", title);
            eq(List.of("C", "A", "D", "B"), songs(library, "Gym"));
            eq(List.of("D", "C"), songs(library, "Chill"));
        });

        section("Clearing: the songs outlive the playlist");
        test("clearing keeps every song in the library", () -> {
            PlaylistLibrary library = library(List.of("A", "B"), List.of("Gym"));
            library.addToPlaylist("Gym", "A");
            library.addToPlaylist("Gym", "B");
            eq(true, library.clearPlaylist("Gym"));
            eq(List.of(), songs(library, "Gym"));
            eq(2, library.songCount());
            eq(false, library.addSong("A"));
        });
        test("clearing one playlist leaves the others alone", () -> {
            PlaylistLibrary library = library(List.of("Shared"), List.of("Gym", "Chill"));
            library.addToPlaylist("Gym", "Shared");
            library.addToPlaylist("Chill", "Shared");
            library.clearPlaylist("Gym");
            eq(List.of(), songs(library, "Gym"));
            eq(List.of("Shared"), songs(library, "Chill"));
        });
        test("a cleared playlist still exists and can be refilled in a new order", () -> {
            PlaylistLibrary library = library(List.of("A", "B"), List.of("Gym"));
            library.addToPlaylist("Gym", "A");
            library.addToPlaylist("Gym", "B");
            library.clearPlaylist("Gym");
            eq(false, library.createPlaylist("Gym"));
            eq(true, library.addToPlaylist("Gym", "B"));
            eq(true, library.addToPlaylist("Gym", "A"));
            eq(List.of("B", "A"), songs(library, "Gym"));
        });
        test("clearing an empty playlist is true, an unknown one is false", () -> {
            PlaylistLibrary library = library(List.of(), List.of("Gym"));
            eq(true, library.clearPlaylist("Gym"));
            eq(false, library.clearPlaylist("Ghost"));
        });
        test("two libraries are independent", () -> {
            PlaylistLibrary a = library(List.of("A"), List.of("Gym"));
            PlaylistLibrary b = library(List.of("A"), List.of("Gym"));
            a.addToPlaylist("Gym", "A");
            eq(List.of(), songs(b, "Gym"));
            b.clearPlaylist("Gym");
            eq(List.of("A"), songs(a, "Gym"));
        });

        section("Design (from the grading criteria)");
        test("Playlist holds a collection of Song references", () -> {
            boolean found = false;
            for (Field f : ownFields(Playlist.class)) {
                if (typeOf(f).contains("Song")) found = true;
            }
            isTrue(found, "Playlist should have a field such as List<Song>");
        });
        test("Playlist's only text is its name (no copied song titles)", () -> {
            List<String> text = new ArrayList<>();
            for (Field f : ownFields(Playlist.class)) {
                if (typeOf(f).contains("String")) text.add(typeOf(f));
            }
            eq(List.of("String"), text);
        });
        test("Song stores only its title: it doesn't know its playlists", () -> {
            eq(1, instanceFields(Song.class, String.class).size());
            eq(1, ownFields(Song.class).size());
        });
        test("Song's title and Playlist's name are immutable (final)", () -> {
            for (Class<?> c : List.of(Song.class, Playlist.class)) {
                for (Field f : instanceFields(c, String.class)) {
                    isTrue(Modifier.isFinal(f.getModifiers()), c.getSimpleName() + "." + f.getName() + " should be final");
                }
            }
        });
        test("each is created on its own: Song(String) and Playlist(String)", () -> {
            onlyConstructor(Song.class, String.class);
            onlyConstructor(Playlist.class, String.class);
        });
        test("Playlist.add takes a Song, so it can't create one from a title", () -> {
            for (Method m : Playlist.class.getDeclaredMethods()) {
                if (m.getName().equals("add")) eq(List.of(Song.class), List.of(m.getParameterTypes()));
            }
        });
        test("all fields are private", () -> {
            List<String> open = new ArrayList<>();
            for (Class<?> c : List.of(Song.class, Playlist.class)) {
                for (Field f : nonPrivateFields(c)) open.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(open.isEmpty(), "found non-private fields " + open);
        });
        test("PlaylistLibrary is unchanged: it holds only its two maps", () -> {
            Set<String> fields = new TreeSet<>();
            for (Field f : PlaylistLibrary.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(typeOf(f) + " " + f.getName());
            }
            eq(new TreeSet<>(List.of("Map<String, Song> songsByTitle", "Map<String, Playlist> playlistsByName")), fields);
        });
        test("PlaylistLibrary is unchanged: only its six operations", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : PlaylistLibrary.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addSong", "addToPlaylist", "clearPlaylist", "createPlaylist", "playlistSongs", "songCount")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Song.class, Playlist.class, PlaylistLibrary.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                PlaylistLibrary library = library(List.of("A"), List.of("Gym"));
                library.addSong("A");
                library.addToPlaylist("Gym", "A");
                library.addToPlaylist("Gym", "A");
                library.playlistSongs("Gym");
                library.clearPlaylist("Gym");
                library.songCount();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** A library holding these songs and empty playlists. */
    private static PlaylistLibrary library(List<String> titles, List<String> playlists) {
        PlaylistLibrary library = new PlaylistLibrary();
        for (String title : titles) library.addSong(title);
        for (String name : playlists) library.createPlaylist(name);
        return library;
    }

    /** playlistSongs as a List, so it can be compared and printed. */
    private static List<String> songs(PlaylistLibrary library, String playlistName) {
        return List.of(library.playlistSongs(playlistName));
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

    /** The field's type with generics but no package names, e.g. "List<Song>". */
    private static String typeOf(Field f) {
        return f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "");
    }
}
