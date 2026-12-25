# Design Music Catalog: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
The catalog creates three domain types, `Artist`, `Song`, and `Album`, but those objects **do not all own one another**.

A song refers to an artist who already exists. An album similarly collects references to songs that already exist. Because the album does not own those songs, the **same `Song` object** can appear in several albums at once.

The **catalog** controls the lifetime of artists and songs. Removing an album therefore removes only that collection, never the music it happened to reference.

## What removal removes
| Call | What goes away | What stays |
|---|---|---|
| `removeFromAlbum(0, 5)` | One reference in album 0 | The song and every other album reference |
| `removeAlbum(0)` | The album and its collection | Every artist and song in the catalog |
| No operation removes a song | Nothing | Artists and songs remain permanent |

**The middle row captures the ownership boundary.** An album contains references to catalog-owned songs, so removing the album drops those references without changing `songCount` or `artistOf`.

**The first row shows why each album must hold the existing `Song` object** rather than create a copy from its title. Removing a song from one album affects one collection only; every other album still points to the same catalog entry.

```mermaid
classDiagram
    class Artist {
        -String name
        +getName() String
    }
    class Song {
        -String title
        -Artist artist
        +getTitle() String
        +getArtist() Artist
    }
    class Album {
        -String name
        -List~Song~ songs
        +getName() String
        +getSongs() List~Song~
        +add(Song song) boolean
        +remove(Song song) boolean
    }
    class MusicCatalog {
        -List~Artist~ artists
        -List~Song~ songs
        -List~Album~ albums
        +addArtist(String name) int
        +addSong(String title, int artistId) int
        +createAlbum(String name) int
        +addToAlbum(int albumId, int songId) boolean
        +removeFromAlbum(int albumId, int songId) boolean
        +removeAlbum(int albumId) boolean
        +albumSongs(int albumId) String[]
        +artistOf(int songId) String
        +songCount() int
        +artistCount() int
    }
    MusicCatalog *-- "*" Artist : artists
    MusicCatalog *-- "*" Song : songs
    MusicCatalog *-- "*" Album : albums
    Album "*" o-- "*" Song : collects
    Song "*" --> "1" Artist : recorded by
```

Three strengths of relation meet in one diagram:
- **Filled diamonds (composition):** the catalog owns the records it creates.
- **Hollow diamond (aggregation):** an album groups songs, but does not own them.
- **Plain arrow (association):** a song knows its artist. It does not own the artist, and an artist is not a *part* of a song.

## Designing the classes
- **Three small types.** `Artist` has an immutable name. `Song` has an immutable title and an `Artist` reference. `Album` has an immutable name and an insertion-ordered collection of `Song` references.
- **A song always has a real artist.** `addSong` resolves the artist id before constructing a song. An invalid id returns `-1`, so every stored song points to a real artist and `artistOf` can follow that reference directly.
- **`addToAlbum` passes the existing object.** It resolves a song and hands that object to `Album.add`. The album preserves insertion order and rejects the same object a second time. Two albums can still hold that one object independently.
- **Album ids stay stable after removal.** The catalog stores albums in id-indexed slots, and `removeAlbum` clears one slot (sets it to `null`) instead of shifting the list. A cleared slot behaves like an unknown album, while all other ids remain unchanged.
- **`removeFromAlbum` removes one reference from one album.** The song stays in the catalog and in every other album that contains it. `List.remove(Object)` already returns whether anything was removed, so `Album.remove` needs no separate check.
- **Don't leak the list.** `getSongs` returns a read-only view, so callers cannot bypass the album's duplicate and ordering rules.

**Same title, different song.** Titles are not unique here: two artists can each record a "Hello", and one album may hold both. Duplicates are therefore decided by **object identity**, not by title. `List.contains` uses `equals`, and since `Song` doesn't override it, that means the same object.

**Who owns what?** In C++, the catalog owns artists, songs, and albums with smart pointers. The pointers stored by `Song` and `Album` are non-owning references to those stable catalog-owned objects.

> Compare with [Design Playlist Library](../playlistlibrary/Solution.md): `Album` is a `Playlist` that can also drop a single song. Compare the ids with [Design Slide Deck](../slidedeck/Solution.md): slide numbers are positions that close up after a removal, while album ids are permanent, so the slot stays empty. The theory is in [Relations §1](../../oop/relations/docs/01-association.md) and [§2](../../oop/relations/docs/02-aggregation.md).

## Code
[`code/MusicCatalog.java`](code/MusicCatalog.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
class Artist {
    private final String name;

    public Artist(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

class Song {
    private final String title;
    private final Artist artist;

    public Song(String title, Artist artist) {
        this.title = title;
        this.artist = artist;
    }

    public String getTitle() {
        return title;
    }

    public Artist getArtist() {
        return artist;
    }
}

class Album {
    private final String name;
    private final List<Song> songs = new ArrayList<>();

    public Album(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Song> getSongs() {
        return Collections.unmodifiableList(songs);
    }

    public boolean add(Song song) {
        if (songs.contains(song)) {
            return false;
        }
        songs.add(song);
        return true;
    }

    public boolean remove(Song song) {
        return songs.remove(song);
    }
}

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
```

## Test it
[`code/MusicCatalogTest.java`](code/MusicCatalogTest.java) replays both examples and covers:
- `Artist`, `Song` and `Album` on their own, including a song list callers can't change
- one song shared by several albums, and removed from only one of them
- two different songs with the same title in one album
- removing an album: songs and artists stay, other ids don't move, and the id is never reused
- unknown and removed ids refused by every operation
- the design rules from the grading criteria

```bash
practice/test.sh musiccatalog
```
