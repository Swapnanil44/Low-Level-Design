# Design Playlist Library

**Difficulty:** Easy · **Topics:** aggregation, shared references, independent lifetimes, read-only views

Design a playlist library that stores **songs** and lets users organize them into **playlists**. Each song is created **once** in the library, then any number of playlists may refer to that same song object.

The provided `PlaylistLibrary` class supports these operations:

| Member | Behaviour |
|---|---|
| `PlaylistLibrary()` | Creates an empty library with no playlists. |
| `boolean addSong(String title)` | Adds a song to the library and returns `true`. A title already in the library is refused with `false`. |
| `boolean createPlaylist(String name)` | Creates an empty playlist and returns `true`. A name already used is refused with `false`. |
| `boolean addToPlaylist(String playlistName, String songTitle)` | Puts that song into that playlist and returns `true`. It **changes nothing** and returns `false` when the playlist does not exist, when the song is not in the library, or when the playlist already contains it. |
| `boolean clearPlaylist(String name)` | Empties that playlist and returns `true`, or returns `false` when it does not exist. The songs **stay in the library**. |
| `int songCount()` | Returns how many songs the library holds. |
| `String[] playlistSongs(String name)` | Returns that playlist's song titles in **insertion order**. An unknown playlist returns an empty result. |

A playlist **aggregates** songs but does not own them. Clearing one playlist removes only its references: the songs remain in the library and in any other playlists that contain them.

**Your task** is to implement the `Song` and `Playlist` classes expected by the provided library. Do not modify `PlaylistLibrary`. `Song` represents one library-owned song, while `Playlist` stores **ordered references to existing `Song` objects** and rejects duplicate references.

## Examples

### Example 1
```
Input:
operations = ["PlaylistLibrary","addSong","createPlaylist","addToPlaylist","playlistSongs","songCount"]
args       = [[],["Song A"],["Gym"],["Gym","Song A"],["Gym"],[]]

Output:
[null,true,true,true,["Song A"],1]
```
**Explanation:** Song A is created in the library before Gym refers to it. Adding that reference does not create another song, so the library count remains 1.

### Example 2
```
Input:
operations = ["PlaylistLibrary","addSong","createPlaylist","createPlaylist","addToPlaylist","addToPlaylist","playlistSongs","playlistSongs","songCount"]
args       = [[],["Shared"],["Gym"],["Chill"],["Gym","Shared"],["Chill","Shared"],["Gym"],["Chill"],[]]

Output:
[null,true,true,true,true,true,["Shared"],["Shared"],1]
```
**Explanation:** Gym and Chill both refer to the same library-owned song. The song appears in both playlists, but the library still stores it only once.

## Constraints
- `1 <= title.length <= 40` and `1 <= name.length <= 40`
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Aggregation modelling** | Songs are created by and owned by the library, and a playlist holds references to existing songs rather than copies of them. | (heavily) A playlist stores song titles as strings, or adding to a playlist creates a new song. |
| **Parts outlive the whole** | Clearing a playlist empties only that playlist and leaves every song in the library, and the same song can sit in several playlists at once. | Clearing removes songs from the library, or a song can belong to only one playlist. |
| **Structure and naming** | Adding a song that is not in the library is refused, duplicates within one playlist are refused, and playlists report songs in insertion order. | Lookup code is duplicated, or it prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define Song with an immutable title and getTitle().
//
// Define Playlist with an immutable name, an insertion-ordered collection of
// Song references, getName(), add(), clear(), and getSongs(). add() should
// reject a Song reference already in that playlist.
// PlaylistLibrary is provided. Do not modify it.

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

/**
 * Your PlaylistLibrary object will be instantiated and called as such:
 * PlaylistLibrary obj = new PlaylistLibrary();
 * boolean param_1 = obj.addSong(title);
 * boolean param_2 = obj.createPlaylist(name);
 * boolean param_3 = obj.addToPlaylist(playlistName, songTitle);
 * boolean param_4 = obj.clearPlaylist(name);
 * int param_5 = obj.songCount();
 * String[] param_6 = obj.playlistSongs(name);
 */
```

---
## Check your answer
Put your code in [`code/PlaylistLibrary.java`](code/PlaylistLibrary.java). Keep its first lines, `package playlistlibrary.code;` and the `java.util` imports that the judge adds for you, and write `Song` and `Playlist` above `PlaylistLibrary` in the same file. Then run:
```bash
practice/test.sh playlistlibrary
```
Try it yourself first, then compare with the [solution](Solution.md).
