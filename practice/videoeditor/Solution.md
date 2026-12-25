# Design a Video Editor: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
A project is more than a label attached to tracks. It **creates** those tracks, **owns** them, and determines how long they live. The same relationship exists one level lower: a track creates and owns its clips.

That gives us a simple **ownership tree**: the studio owns projects, each project owns tracks, and each track owns clips. The caller supplies names and positions, never prebuilt child objects.

A flat, studio-wide collection of tracks or clips would blur those boundaries. Deleting a project would then require searching several registries and carefully removing every descendant. With **composition**, deleting the project removes the root of that subtree, so everything underneath it naturally goes too.

## What each deletion takes
| Call | `projectCount` | `trackCount` | `clipCount` |
|---|---|---|---|
| `deleteTrack(0, 1)` | unchanged | drops by 1 | drops by that track's clips |
| `deleteProject(0)` | drops by 1 | drops by that project's tracks | drops by every clip under them |

**No separate cleanup routine is needed** for either operation. Removing a track also removes the only owner of its clips. Removing a project does the same for every track and clip below it.

**The counts are derived** from the active ownership tree rather than maintained as mutable totals. This makes `trackCount` and `clipCount` slightly more expensive, but it prevents a deletion from leaving the counts out of sync.

**Positions are not ids.** Track numbers and clip positions describe locations inside their immediate owner. After track 1 is removed, the former track 2 becomes track 1. Project ids behave differently and are never reused.

```mermaid
classDiagram
    class Clip {
        -String name
        +name() String
    }
    class Track {
        -String name
        -List~Clip~ clips
        +name() String
        +addClip(String clipName) int
        +clipNames() String[]
        +clipCount() int
    }
    class Project {
        -String name
        -List~Track~ tracks
        +name() String
        +addTrack(String trackName) int
        +addClip(int trackNumber, String clipName) int
        +deleteTrack(int trackNumber) boolean
        +trackClips(int trackNumber) String[]
        +trackNames() String[]
        +trackCount() int
        +clipCount() int
    }
    class VideoStudio {
        -Map~Integer, Project~ projects
        -int nextProjectId
        +createProject(String name) int
        +addTrack(int projectId, String name) int
        +addClip(int projectId, int trackNumber, String name) int
        +deleteTrack(int projectId, int trackNumber) boolean
        +deleteProject(int projectId) boolean
        +trackClips(int projectId, int trackNumber) String[]
        +projectTracks(int projectId) String[]
        +projectCount() int
        +trackCount() int
        +clipCount() int
    }
    VideoStudio "1" *-- "*" Project : projects
    Project "1" *-- "*" Track : tracks
    Track "1" *-- "*" Clip : clips
```

The **filled diamonds** mark composition at every level. A child is reachable only through its owner, so the object graph mirrors the lifecycle described by the problem.

## Designing the classes
- **`Clip` is the leaf.** It stores a name and exposes that immutable value when its track needs to build a list of clip names.
- **`Track` creates its clips.** It stores its own name and a private list of clips. Its `addClip` method accepts a name and constructs the `Clip` internally. It returns names and counts instead of exposing the mutable clip list.
- **`Project` applies the same pattern one level higher.** It creates tracks, translates one-based track numbers into list indices in `trackAt`, and delegates clip operations to the selected track. Removing an item from its track list automatically closes the numbering gap.
- **`VideoStudio` stores only active projects** in an id-to-project map. A separate counter issues increasing ids, so removing a map entry does not make that id available again. Because the map contains only active projects, `projectCount` is simply its size.
- **The remaining counts follow ownership.** `trackCount` asks each project for its number of tracks, while `clipCount` asks each project for the total clips below it. Neither count needs a field that must be updated after every mutation.

**Each level talks only to the next one.** The studio never touches a `Track` or a `Clip`: it asks the project, and the project asks the track. This is the [Law of Demeter](../../design-principles/law-of-demeter.md), and it keeps the child objects hidden inside their owner.

> This is composition from [Relations §3](../../oop/relations/docs/03-composition.md) applied at every level. Compare with [Design Slide Deck](../slidedeck/Solution.md), which has one owner and position numbers that close up, and [Design Computer Workshop](../computerworkshop/Solution.md), which has two layers and permanent ids. This problem combines both. In [Design Music Catalog](../musiccatalog/Solution.md) the opposite holds: removing an album leaves its songs alive, because the album never owned them.

## Code
[`code/VideoStudio.java`](code/VideoStudio.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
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
```

## Test it
[`code/VideoStudioTest.java`](code/VideoStudioTest.java) replays both examples and covers:
- `Project` on its own, down to its clips
- numbering: tracks from 1 in every project, clips from 1 in every track, project ids from 0
- empty names and unknown projects or tracks refused at every level, changing nothing
- deleting a track or a project: exactly what is below it goes, and everything else stays
- names and counts matching a simple model after a long random mix of operations
- the design rules from the grading criteria

```bash
practice/test.sh videoeditor
```
