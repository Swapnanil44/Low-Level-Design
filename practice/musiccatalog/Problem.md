# Design Music Catalog

**Difficulty:** Medium · **Topics:** aggregation, association, shared references, stable ids

Design a music catalog that stores **artists** and **songs**, then lets **albums** collect references to those existing songs. Every song belongs to **one** artist, and the same song may appear in **several** albums.

The provided `MusicCatalog` class supports these operations:

| Member | Behaviour |
|---|---|
| `MusicCatalog()` | Creates an empty catalog. |
| `int addArtist(String name)` | Adds an artist and returns their id. |
| `int addSong(String title, int artistId)` | Adds a song by that artist and returns its id, or `-1` if the artist id is out of range. |
| `int createAlbum(String name)` | Creates an empty album and returns its id. |
| `boolean addToAlbum(int albumId, int songId)` | Adds the song to that album and returns `true`. It returns `false` if either id is out of range, if the album was removed, or if the song is already in that album. |
| `boolean removeFromAlbum(int albumId, int songId)` | Takes the song out of that album and returns `true`, or returns `false` if the song was not in it or the album is unknown or removed. |
| `boolean removeAlbum(int albumId)` | Removes the album and returns `true`, or returns `false` if it is unknown or already removed. |
| `String[] albumSongs(int albumId)` | Returns the titles in that album, in the order they were added. A removed or unknown album returns an empty result. |
| `String artistOf(int songId)` | Returns the name of the artist who recorded that song, or `"UNKNOWN"`. |
| `int songCount()` | Returns how many songs the catalog holds. |
| `int artistCount()` | Returns how many artists the catalog holds. |

Artist, song, and album ids are assigned **independently** in insertion order, starting at 0. Songs and artists are **never removed**. Removing an album does not reuse its id or change any other id.

**Your task** is to implement the `Artist`, `Song`, and `Album` classes expected by the provided catalog. Do not modify `MusicCatalog`. A `Song` should refer to an **existing `Artist`**, while an `Album` should store **ordered references to existing `Song` objects** and reject duplicate references.

## Examples

### Example 1
```
Input:
operations = ["MusicCatalog","addArtist","addSong","createAlbum","addToAlbum","albumSongs","artistOf","songCount"]
args       = [[],["Adele"],["Hello",0],["25"],[0,0],[0],[0],[]]

Output:
[null,0,0,0,true,["Hello"],"Adele",1]
```
**Explanation:** Adele is added before Hello refers to her, and the song is created before album 25 collects it. The album lists the existing song, whose artist remains Adele.

### Example 2
```
Input:
operations = ["MusicCatalog","addArtist","addSong","createAlbum","createAlbum","addToAlbum","addToAlbum","removeAlbum","songCount","artistOf","albumSongs"]
args       = [[],["Sia"],["Titan",0],["A1"],["A2"],[0,0],[1,0],[0],[],[0],[1]]

Output:
[null,0,0,0,1,true,true,true,1,"Sia",["Titan"]]
```
**Explanation:** Both albums refer to the same Titan song. Removing A1 drops only that album; the catalog still owns the song, and A2 still lists it.

## Constraints
- `0 <= name.length, title.length <= 40`
- At most 20 artists, 20 songs, and 20 albums.
- At most 100 calls in total are made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Albums collect songs they do not own** | Removing an album leaves every song it held in the catalog and still answerable through `songCount` and `artistOf`. | (heavily) Removing an album deletes its songs, which treats a collection as a container. |
| **A song is shared, not duplicated** | The same song can be added to several albums and removing it from one album leaves it in the others, because each album holds a reference to the one song object. | (heavily) Adding to an album copies the song, so the catalog holds several versions of the same track. |
| **Structure and naming** | A song is created against an existing artist and refuses an unknown one with `-1`, adding a song twice to the same album is refused, a removed or unknown album lists nothing and accepts nothing, and an unknown song reports `UNKNOWN` for its artist. | It prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define Artist with an immutable name and getName().
//
// Define Song with an immutable title, an Artist reference, getTitle(), and
// getArtist().
//
// Define Album with an immutable name, an insertion-ordered collection of
// Song references, getName(), getSongs(), add(), and remove(). add() should
// reject a Song reference already in that album.
// MusicCatalog is provided. Do not modify it.

class MusicCatalog {
    private final List<Artist> artists = new ArrayList<>();
    private final List<Song> songs = new ArrayList<>();
    private final List<Album> albums = new ArrayList<>();

    public MusicCatalog() {
    }

    private Artist artistAt(int id) {
        if (id < 0 || id >= artists.size()) {
            return null;
        }
        return artists.get(id);
    }

    private Song songAt(int id) {
        if (id < 0 || id >= songs.size()) {
            return null;
        }
        return songs.get(id);
    }

    private Album albumAt(int id) {
        if (id < 0 || id >= albums.size()) {
            return null;
        }
        return albums.get(id);
    }

    public int addArtist(String name) {
        artists.add(new Artist(name));
        return artists.size() - 1;
    }

    public int addSong(String title, int artistId) {
        Artist artist = artistAt(artistId);
        if (artist == null) {
            return -1;
        }
        songs.add(new Song(title, artist));
        return songs.size() - 1;
    }

    public int createAlbum(String name) {
        albums.add(new Album(name));
        return albums.size() - 1;
    }

    public boolean addToAlbum(int albumId, int songId) {
        Album album = albumAt(albumId);
        Song song = songAt(songId);
        return album != null && song != null && album.add(song);
    }

    public boolean removeFromAlbum(int albumId, int songId) {
        Album album = albumAt(albumId);
        Song song = songAt(songId);
        return album != null && song != null && album.remove(song);
    }

    public boolean removeAlbum(int albumId) {
        Album album = albumAt(albumId);
        if (album == null) {
            return false;
        }
        albums.set(albumId, null);
        return true;
    }

    public String[] albumSongs(int albumId) {
        Album album = albumAt(albumId);
        if (album == null) {
            return new String[0];
        }
        List<Song> albumSongs = album.getSongs();
        String[] titles = new String[albumSongs.size()];
        for (int i = 0; i < albumSongs.size(); i++) {
            titles[i] = albumSongs.get(i).getTitle();
        }
        return titles;
    }

    public String artistOf(int songId) {
        Song song = songAt(songId);
        return song == null ? "UNKNOWN" : song.getArtist().getName();
    }

    public int songCount() {
        return songs.size();
    }

    public int artistCount() {
        return artists.size();
    }
}

/**
 * Your MusicCatalog object will be instantiated and called as such:
 * MusicCatalog obj = new MusicCatalog();
 * int param_1 = obj.addArtist(name);
 * int param_2 = obj.addSong(title, artistId);
 * int param_3 = obj.createAlbum(name);
 * boolean param_4 = obj.addToAlbum(albumId, songId);
 * boolean param_5 = obj.removeFromAlbum(albumId, songId);
 * boolean param_6 = obj.removeAlbum(albumId);
 * String[] param_7 = obj.albumSongs(albumId);
 * String param_8 = obj.artistOf(songId);
 * int param_9 = obj.songCount();
 * int param_10 = obj.artistCount();
 */
```

---
## Check your answer
Put your code in [`code/MusicCatalog.java`](code/MusicCatalog.java). Keep its first lines, `package musiccatalog.code;` and the `java.util` imports that the judge adds for you, and write `Artist`, `Song` and `Album` above `MusicCatalog` in the same file. Then run:
```bash
practice/test.sh musiccatalog
```
Try it yourself first, then compare with the [solution](Solution.md).
