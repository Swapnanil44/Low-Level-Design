package musiccatalog.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Music Catalog. Run from anywhere:  practice/test.sh musiccatalog */
public class MusicCatalogTest {
    private static final int[] NEVER_VALID = {-1, 99, Integer.MAX_VALUE, Integer.MIN_VALUE};

    public static void main(String[] args) {
        System.out.println("Design Music Catalog");

        section("Examples from the problem");
        test("Example 1: an album lists an existing song, which keeps its artist", () -> {
            MusicCatalog catalog = new MusicCatalog();
            eq(0, catalog.addArtist("Adele"));
            eq(0, catalog.addSong("Hello", 0));
            eq(0, catalog.createAlbum("25"));
            eq(true, catalog.addToAlbum(0, 0));
            eq(List.of("Hello"), titles(catalog, 0));
            eq("Adele", catalog.artistOf(0));
            eq(1, catalog.songCount());
        });
        test("Example 2: removing one album keeps the song and the other album", () -> {
            MusicCatalog catalog = new MusicCatalog();
            eq(0, catalog.addArtist("Sia"));
            eq(0, catalog.addSong("Titan", 0));
            eq(0, catalog.createAlbum("A1"));
            eq(1, catalog.createAlbum("A2"));
            eq(true, catalog.addToAlbum(0, 0));
            eq(true, catalog.addToAlbum(1, 0));
            eq(true, catalog.removeAlbum(0));
            eq(1, catalog.songCount());
            eq("Sia", catalog.artistOf(0));
            eq(List.of("Titan"), titles(catalog, 1));
        });

        section("Artist, Song and Album on their own");
        test("Artist stores a name; Song stores a title and the very same Artist object", () -> {
            Artist adele = new Artist("Adele");
            Song hello = new Song("Hello", adele);
            eq("Adele", adele.getName());
            eq("Hello", hello.getTitle());
            isTrue(hello.getArtist() == adele, "getArtist() should return the same Artist object, not a copy");
        });
        test("a new Album has its name and no songs", () -> {
            Album album = new Album("25");
            eq("25", album.getName());
            eq(0, album.getSongs().size());
        });
        test("Album keeps the very same Song objects, in order, and refuses a repeat", () -> {
            Artist adele = new Artist("Adele");
            Song b = new Song("B", adele);
            Song a = new Song("A", adele);
            Album album = new Album("25");
            eq(true, album.add(b));
            eq(true, album.add(a));
            eq(false, album.add(b));
            eq(2, album.getSongs().size());
            isTrue(album.getSongs().get(0) == b && album.getSongs().get(1) == a,
                    "getSongs() should hold the same objects that were added, in order");
        });
        test("Album.remove takes out one song, and is false when it isn't there", () -> {
            Artist adele = new Artist("Adele");
            Song a = new Song("A", adele);
            Song b = new Song("B", adele);
            Album album = new Album("25");
            album.add(a);
            eq(false, album.remove(b));
            eq(true, album.remove(a));
            eq(false, album.remove(a));
            eq(0, album.getSongs().size());
        });
        test("callers can't change an album through getSongs()", () -> {
            Album album = new Album("25");
            album.add(new Song("A", new Artist("Adele")));
            attempt(() -> album.getSongs().clear());
            eq(1, album.getSongs().size());
            attempt(() -> album.getSongs().add(new Song("Sneaky", new Artist("X"))));
            eq(1, album.getSongs().size());
        });

        section("Adding artists and songs");
        test("a new catalog is empty", () -> {
            MusicCatalog catalog = new MusicCatalog();
            eq(0, catalog.songCount());
            eq(0, catalog.artistCount());
            eq("UNKNOWN", catalog.artistOf(0));
            eq(List.of(), titles(catalog, 0));
        });
        test("artist, song and album ids each count from 0 on their own", () -> {
            MusicCatalog catalog = new MusicCatalog();
            eq(0, catalog.addArtist("a0"));
            eq(1, catalog.addArtist("a1"));
            eq(0, catalog.createAlbum("x"));
            eq(0, catalog.addSong("s0", 1));
            eq(1, catalog.addSong("s1", 0));
            eq(2, catalog.addSong("s2", 1));
            eq(1, catalog.createAlbum("y"));
            eq(2, catalog.artistCount());
            eq(3, catalog.songCount());
            eq(List.of("a1", "a0", "a1"), List.of(catalog.artistOf(0), catalog.artistOf(1), catalog.artistOf(2)));
        });
        test("a song for an unknown artist is -1 and adds nothing", () -> {
            MusicCatalog catalog = new MusicCatalog();
            eq(-1, catalog.addSong("Orphan", 0));
            catalog.addArtist("Adele");
            for (int artistId : NEVER_VALID) eq(-1, catalog.addSong("Orphan", artistId));
            eq(-1, catalog.addSong("Orphan", 1));
            eq(0, catalog.songCount());
            eq(1, catalog.artistCount());
            eq(0, catalog.addSong("Hello", 0));
        });
        test("two artists may share a name, and names and titles may be empty", () -> {
            MusicCatalog catalog = new MusicCatalog();
            eq(0, catalog.addArtist("Same"));
            eq(1, catalog.addArtist("Same"));
            eq(2, catalog.addArtist(""));
            eq(0, catalog.addSong("", 2));
            eq("", catalog.artistOf(0));
            catalog.createAlbum("");
            eq(true, catalog.addToAlbum(0, 0));
            eq(List.of(""), titles(catalog, 0));
        });

        section("Collecting songs in albums");
        test("songs are listed in the order they were added to the album", () -> {
            MusicCatalog catalog = catalog(4, 1);
            for (int song : new int[] {2, 0, 3, 1}) eq(true, catalog.addToAlbum(0, song));
            eq(List.of("song2", "song0", "song3", "song1"), titles(catalog, 0));
        });
        test("the same song twice in one album is refused, and keeps its place", () -> {
            MusicCatalog catalog = catalog(2, 1);
            catalog.addToAlbum(0, 0);
            catalog.addToAlbum(0, 1);
            eq(false, catalog.addToAlbum(0, 0));
            eq(List.of("song0", "song1"), titles(catalog, 0));
        });
        test("two different songs with the same title can share an album", () -> {
            MusicCatalog catalog = new MusicCatalog();
            catalog.addArtist("Adele");
            catalog.addArtist("Lionel Richie");
            catalog.addSong("Hello", 0);
            catalog.addSong("Hello", 1);
            catalog.createAlbum("Greetings");
            eq(true, catalog.addToAlbum(0, 0));
            eq(true, catalog.addToAlbum(0, 1));
            eq(List.of("Hello", "Hello"), titles(catalog, 0));
            eq(true, catalog.removeFromAlbum(0, 1));
            eq(false, catalog.removeFromAlbum(0, 1));
            eq(List.of("Hello"), titles(catalog, 0));
        });
        test("adding a song to several albums doesn't create more songs", () -> {
            MusicCatalog catalog = catalog(1, 3);
            for (int album = 0; album < 3; album++) eq(true, catalog.addToAlbum(album, 0));
            eq(1, catalog.songCount());
            for (int album = 0; album < 3; album++) eq(List.of("song0"), titles(catalog, album));
        });
        test("unknown album or song ids are refused", () -> {
            MusicCatalog catalog = catalog(1, 1);
            for (int id : NEVER_VALID) {
                eq(false, catalog.addToAlbum(id, 0));
                eq(false, catalog.addToAlbum(0, id));
                eq(false, catalog.removeFromAlbum(id, 0));
                eq(false, catalog.removeFromAlbum(0, id));
                eq(false, catalog.removeAlbum(id));
                eq(List.of(), titles(catalog, id));
                eq("UNKNOWN", catalog.artistOf(id));
            }
            eq(List.of(), titles(catalog, 0));
        });

        section("Removing a song from an album");
        test("it leaves that album only: the catalog and other albums keep it", () -> {
            MusicCatalog catalog = catalog(3, 2);
            for (int song = 0; song < 3; song++) {
                catalog.addToAlbum(0, song);
                catalog.addToAlbum(1, song);
            }
            eq(true, catalog.removeFromAlbum(0, 1));
            eq(List.of("song0", "song2"), titles(catalog, 0));
            eq(List.of("song0", "song1", "song2"), titles(catalog, 1));
            eq(3, catalog.songCount());
            eq("artist", catalog.artistOf(1));
        });
        test("a song that isn't in the album is false", () -> {
            MusicCatalog catalog = catalog(2, 1);
            catalog.addToAlbum(0, 0);
            eq(false, catalog.removeFromAlbum(0, 1));
            eq(List.of("song0"), titles(catalog, 0));
        });
        test("a removed song can be added again, at the end", () -> {
            MusicCatalog catalog = catalog(2, 1);
            catalog.addToAlbum(0, 0);
            catalog.addToAlbum(0, 1);
            catalog.removeFromAlbum(0, 0);
            eq(true, catalog.addToAlbum(0, 0));
            eq(List.of("song1", "song0"), titles(catalog, 0));
        });

        section("Removing an album: the songs outlive it");
        test("every song and artist stays in the catalog", () -> {
            MusicCatalog catalog = catalog(3, 1);
            for (int song = 0; song < 3; song++) catalog.addToAlbum(0, song);
            eq(true, catalog.removeAlbum(0));
            eq(3, catalog.songCount());
            eq(1, catalog.artistCount());
            for (int song = 0; song < 3; song++) eq("artist", catalog.artistOf(song));
        });
        test("a removed album lists nothing, accepts nothing and can't be removed twice", () -> {
            MusicCatalog catalog = catalog(2, 1);
            catalog.addToAlbum(0, 0);
            catalog.removeAlbum(0);
            eq(List.of(), titles(catalog, 0));
            eq(false, catalog.addToAlbum(0, 1));
            eq(false, catalog.removeFromAlbum(0, 0));
            eq(false, catalog.removeAlbum(0));
        });
        test("other album ids don't move, and the removed id is never reused", () -> {
            MusicCatalog catalog = catalog(3, 3);
            for (int id = 0; id < 3; id++) catalog.addToAlbum(id, id);
            catalog.removeAlbum(1);
            eq(List.of("song0"), titles(catalog, 0));
            eq(List.of("song2"), titles(catalog, 2));
            catalog.removeAlbum(2);
            eq(3, catalog.createAlbum("new"));
            eq(List.of(), titles(catalog, 1));
            eq(List.of(), titles(catalog, 3));
        });
        test("two catalogs are independent", () -> {
            MusicCatalog a = catalog(1, 1);
            MusicCatalog b = catalog(1, 1);
            a.addToAlbum(0, 0);
            eq(List.of(), titles(b, 0));
            b.removeAlbum(0);
            eq(List.of("song0"), titles(a, 0));
        });

        section("Design (from the grading criteria)");
        test("Song holds its title and one Artist reference, both final, and nothing else", () -> {
            eq(1, instanceFields(Song.class, String.class).size());
            eq(1, instanceFields(Song.class, Artist.class).size());
            eq(2, ownFields(Song.class).size());
            for (Field f : ownFields(Song.class)) {
                isTrue(Modifier.isFinal(f.getModifiers()), "Song." + f.getName() + " should be final");
            }
        });
        test("Artist holds only its final name", () -> {
            eq(1, instanceFields(Artist.class, String.class).size());
            eq(1, ownFields(Artist.class).size());
            isTrue(Modifier.isFinal(ownFields(Artist.class).get(0).getModifiers()), "Artist's name should be final");
        });
        test("Album holds a collection of Song references, not titles", () -> {
            boolean found = false;
            List<String> text = new ArrayList<>();
            for (Field f : ownFields(Album.class)) {
                if (typeOf(f).contains("Song")) found = true;
                if (typeOf(f).contains("String")) text.add(typeOf(f));
            }
            isTrue(found, "Album should have a field such as List<Song>");
            eq(List.of("String"), text);
            isTrue(Modifier.isFinal(instanceFields(Album.class, String.class).get(0).getModifiers()), "Album's name should be final");
        });
        test("constructors: Artist(String), Song(String, Artist), Album(String)", () -> {
            onlyConstructor(Artist.class, String.class);
            onlyConstructor(Song.class, String.class, Artist.class);
            onlyConstructor(Album.class, String.class);
        });
        test("Album.add and Album.remove take a Song, so an album can't create one", () -> {
            for (Method m : Album.class.getDeclaredMethods()) {
                if (m.getName().equals("add") || m.getName().equals("remove")) {
                    eq(List.of(Song.class), List.of(m.getParameterTypes()));
                }
            }
        });
        test("all fields are private", () -> {
            List<String> open = new ArrayList<>();
            for (Class<?> c : List.of(Artist.class, Song.class, Album.class)) {
                for (Field f : nonPrivateFields(c)) open.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(open.isEmpty(), "found non-private fields " + open);
        });
        test("MusicCatalog is unchanged: it holds only its three lists", () -> {
            Set<String> fields = new TreeSet<>();
            for (Field f : MusicCatalog.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(typeOf(f) + " " + f.getName());
            }
            eq(new TreeSet<>(List.of("List<Artist> artists", "List<Song> songs", "List<Album> albums")), fields);
        });
        test("MusicCatalog is unchanged: only its ten operations and three lookups", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : MusicCatalog.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addArtist", "addSong", "addToAlbum", "albumAt", "albumSongs", "artistAt", "artistCount",
                    "artistOf", "createAlbum", "removeAlbum", "removeFromAlbum", "songAt", "songCount")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Artist.class, Song.class, Album.class, MusicCatalog.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                MusicCatalog catalog = catalog(2, 1);
                catalog.addSong("x", 9);
                catalog.addToAlbum(0, 0);
                catalog.addToAlbum(0, 0);
                catalog.albumSongs(0);
                catalog.artistOf(0);
                catalog.artistOf(9);
                catalog.removeFromAlbum(0, 0);
                catalog.removeAlbum(0);
                catalog.removeAlbum(0);
                catalog.songCount();
                catalog.artistCount();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** A catalog with one artist, this many songs (song0, song1, ...) and this many empty albums. */
    private static MusicCatalog catalog(int songs, int albums) {
        MusicCatalog catalog = new MusicCatalog();
        catalog.addArtist("artist");
        for (int i = 0; i < songs; i++) catalog.addSong("song" + i, 0);
        for (int i = 0; i < albums; i++) catalog.createAlbum("album" + i);
        return catalog;
    }

    /** albumSongs as a List, so it can be compared and printed. */
    private static List<String> titles(MusicCatalog catalog, int albumId) {
        return List.of(catalog.albumSongs(albumId));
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
