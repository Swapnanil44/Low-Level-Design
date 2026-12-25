package musiccatalog.code;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
