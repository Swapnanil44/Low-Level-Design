package playlistlibrary.code;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
