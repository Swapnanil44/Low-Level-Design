package videoeditor.code;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Clip {
    private final String name;

    Clip(String name) {
        this.name = name;
    }

    String name() {
        return name;
    }
}

class Track {
    private final String name;
    private final List<Clip> clips = new ArrayList<>();

    Track(String name) {
        this.name = name;
    }

    String name() {
        return name;
    }

    int addClip(String clipName) {
        clips.add(new Clip(clipName));
        return clips.size();
    }

    String[] clipNames() {
        String[] names = new String[clips.size()];
        for (int i = 0; i < clips.size(); i++) {
            names[i] = clips.get(i).name();
        }
        return names;
    }

    int clipCount() {
        return clips.size();
    }
}

class Project {
    private final String name;
    private final List<Track> tracks = new ArrayList<>();

    Project(String name) {
        this.name = name;
    }

    String name() {
        return name;
    }

    int addTrack(String trackName) {
        tracks.add(new Track(trackName));
        return tracks.size();
    }

    int addClip(int trackNumber, String clipName) {
        Track track = trackAt(trackNumber);
        return track == null ? -1 : track.addClip(clipName);
    }

    boolean deleteTrack(int trackNumber) {
        if (trackAt(trackNumber) == null) {
            return false;
        }
        tracks.remove(trackNumber - 1);
        return true;
    }

    String[] trackClips(int trackNumber) {
        Track track = trackAt(trackNumber);
        return track == null ? new String[0] : track.clipNames();
    }

    String[] trackNames() {
        String[] names = new String[tracks.size()];
        for (int i = 0; i < tracks.size(); i++) {
            names[i] = tracks.get(i).name();
        }
        return names;
    }

    int trackCount() {
        return tracks.size();
    }

    int clipCount() {
        int total = 0;
        for (Track track : tracks) {
            total += track.clipCount();
        }
        return total;
    }

    private Track trackAt(int number) {
        if (number < 1 || number > tracks.size()) {
            return null;
        }
        return tracks.get(number - 1);
    }
}

class VideoStudio {
    private final Map<Integer, Project> projects = new HashMap<>();
    private int nextProjectId = 0;

    public VideoStudio() {
    }

    public int createProject(String name) {
        if (name.isEmpty()) {
            return -1;
        }
        int id = nextProjectId++;
        projects.put(id, new Project(name));
        return id;
    }

    public int addTrack(int projectId, String name) {
        Project project = projects.get(projectId);
        if (project == null || name.isEmpty()) {
            return -1;
        }
        return project.addTrack(name);
    }

    public int addClip(int projectId, int trackNumber, String name) {
        Project project = projects.get(projectId);
        if (project == null || name.isEmpty()) {
            return -1;
        }
        return project.addClip(trackNumber, name);
    }

    public boolean deleteTrack(int projectId, int trackNumber) {
        Project project = projects.get(projectId);
        return project != null && project.deleteTrack(trackNumber);
    }

    public boolean deleteProject(int projectId) {
        return projects.remove(projectId) != null;
    }

    public String[] trackClips(int projectId, int trackNumber) {
        Project project = projects.get(projectId);
        return project == null ? new String[0] : project.trackClips(trackNumber);
    }

    public String[] projectTracks(int projectId) {
        Project project = projects.get(projectId);
        return project == null ? new String[0] : project.trackNames();
    }

    public int projectCount() {
        return projects.size();
    }

    public int trackCount() {
        int total = 0;
        for (Project project : projects.values()) {
            total += project.trackCount();
        }
        return total;
    }

    public int clipCount() {
        int total = 0;
        for (Project project : projects.values()) {
            total += project.clipCount();
        }
        return total;
    }
}
