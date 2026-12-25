# Design Playlist Library: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
The library **owns** the songs; playlists only **organize** them. That distinction becomes visible when a playlist is cleared.

A song exists because it was added to the library, and it continues to exist regardless of which playlists refer to it. This independent lifetime is what makes the playlist-to-song relationship an **aggregation**.

## Shared parts that outlive the whole
| Action | Playlist | Library |
|---|---|---|
| `addSong("Shared")` | No change | Stores the new song |
| Add it to Gym | Gym refers to the song | No change |
| Add it to Chill | Chill refers to the **same** song | No change |
| Clear Gym | Gym drops its reference | Still stores the song |

Gym and Chill can point to the same `Song` object at the same time. Clearing Gym changes only Gym's list; it neither removes the song from the library nor affects Chill.

```mermaid
classDiagram
    class Song {
        -String title
        +getTitle() String
    }
    class Playlist {
        -String name
        -List~Song~ songs
        +getName() String
        +add(Song song) boolean
        +clear() void
        +getSongs() List~Song~
    }
    class PlaylistLibrary {
        -Map~String, Song~ songsByTitle
        -Map~String, Playlist~ playlistsByName
        +addSong(String title) boolean
        +createPlaylist(String name) boolean
        +addToPlaylist(String playlistName, String songTitle) boolean
        +clearPlaylist(String name) boolean
        +songCount() int
        +playlistSongs(String name) String[]
    }
    PlaylistLibrary *-- "*" Song : owns
    PlaylistLibrary *-- "*" Playlist : owns
    Playlist "*" o-- "*" Song : refers to
```

The **filled diamonds** show that the library owns the `Song` and `Playlist` objects it creates. The **hollow diamond** shows a weaker relationship: a playlist groups songs whose lifetime is controlled elsewhere.

## Designing the classes
- **Small, mostly immutable types.** `Song` has one immutable value: its title. A `Playlist` has an immutable name and an insertion-ordered collection of `Song` references.
- **Only `PlaylistLibrary.addSong` creates songs.** `addToPlaylist` must look up an existing song and pass that object to the playlist. It never creates a replacement from the supplied title.
- **Store references, not copied titles.** This allows two playlists to share the same song and lets `Playlist.add` reject a duplicate by checking whether that exact object is already present. (`List.contains` uses `equals`, and since `Song` doesn't override it, that means the same object.)
- **`clear` empties only its own collection.** The library's song map is untouched because the playlist never owned those objects. Any other playlist's references remain valid as well.
- **Each class enforces its own rule.** The library keeps maps keyed by song title and playlist name, so the keys naturally enforce uniqueness and make each lookup direct. Once `addToPlaylist` resolves both objects, the playlist remains responsible for its own duplicate rule and insertion order.

**Don't leak the list.** Where possible, `getSongs` returns a **read-only view or a copy**, so callers may inspect a playlist without being able to add references behind its back. Here `Collections.unmodifiableList` gives a read-only view.

**Who owns what?** In C++ the library owns songs with smart pointers, while playlists store non-owning pointers to those stable objects. In Java both are ordinary references, so ownership shows in *who creates the object* and *who only receives it*.

> This is the playlist analogy from [Relations §2](../../oop/relations/docs/02-aggregation.md) turned into code: `Playlist` has the same shape as `CuratedList`, with songs in place of restaurants. Compare with [Design Course Registry](../courseregistry/Solution.md): a course merely *knows* its instructor (plain association), while a playlist is a *group made of* songs (whole and part).

## Code
[`code/PlaylistLibrary.java`](code/PlaylistLibrary.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
class Song {
    private final String title;

    Song(String title) {
        this.title = title;
    }

    String getTitle() {
        return title;
    }
}

class Playlist {
    private final String name;
    private final List<Song> songs = new ArrayList<>();

    Playlist(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }

    boolean add(Song song) {
        if (songs.contains(song)) {
            return false;
        }
        songs.add(song);
        return true;
    }

    void clear() {
        songs.clear();
    }

    List<Song> getSongs() {
        return Collections.unmodifiableList(songs);
    }
}

class PlaylistLibrary {
    private final Map<String, Song> songsByTitle = new HashMap<>();
    private final Map<String, Playlist> playlistsByName = new HashMap<>();

    public PlaylistLibrary() {
    }

    public boolean addSong(String title) {
        if (songsByTitle.containsKey(title)) {
            return false;
        }
        songsByTitle.put(title, new Song(title));
        return true;
    }

    public boolean createPlaylist(String name) {
        if (playlistsByName.containsKey(name)) {
            return false;
        }
        playlistsByName.put(name, new Playlist(name));
        return true;
    }

    public boolean addToPlaylist(String playlistName, String songTitle) {
        Playlist playlist = playlistsByName.get(playlistName);
        Song song = songsByTitle.get(songTitle);
        return playlist != null && song != null && playlist.add(song);
    }

    public boolean clearPlaylist(String name) {
        Playlist playlist = playlistsByName.get(name);
        if (playlist == null) {
            return false;
        }
        playlist.clear();
        return true;
    }

    public int songCount() {
        return songsByTitle.size();
    }

    public String[] playlistSongs(String name) {
        Playlist playlist = playlistsByName.get(name);
        if (playlist == null) {
            return new String[0];
        }
        List<Song> songs = playlist.getSongs();
        String[] titles = new String[songs.size()];
        for (int i = 0; i < songs.size(); i++) {
            titles[i] = songs.get(i).getTitle();
        }
        return titles;
    }
}
```

## Test it
[`code/PlaylistLibraryTest.java`](code/PlaylistLibraryTest.java) replays both examples and covers:
- `Song` and `Playlist` on their own: insertion order, duplicates, clearing, and a list callers can't change
- one song shared by several playlists, still stored once in the library
- clearing one playlist leaving the library and the other playlists untouched
- refused additions changing nothing and creating nothing
- the design rules from the grading criteria

```bash
practice/test.sh playlistlibrary
```
