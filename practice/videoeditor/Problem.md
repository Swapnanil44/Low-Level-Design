# Design a Video Editor

**Difficulty:** Medium · **Topics:** nested composition, ownership, derived counts, positions vs ids

Design a `VideoStudio` for organizing video projects. A **project owns its tracks**, and each **track owns its clips**. Those objects form a **composition hierarchy**: tracks do not exist outside their project, and clips do not exist outside their track.

The provided `VideoStudio` class supports these operations:

| Member | Behaviour |
|---|---|
| `VideoStudio()` | Creates an empty studio. |
| `int createProject(String name)` | Creates a project with no tracks and returns its id, or `-1` for an empty name. |
| `int addTrack(int projectId, String name)` | Adds a track to that project and returns its number within the project, counting **from 1**. It returns `-1` for an empty name, an unknown project, or a deleted one. |
| `int addClip(int projectId, int trackNumber, String name)` | Adds a clip to that track and returns its position within the track, counting **from 1**. It returns `-1` for an empty name, an unknown or deleted project, or a track number outside the project. |
| `boolean deleteTrack(int projectId, int trackNumber)` | Deletes that track and returns `true`, or returns `false` for an unknown or deleted project or a track number outside it. **Its clips are deleted with it**, and every later track moves up one number. |
| `boolean deleteProject(int projectId)` | Deletes the project and returns `true`, or returns `false` if it is unknown or already deleted. |
| `String[] trackClips(int projectId, int trackNumber)` | Returns that track's clip names in order. An unknown project or track returns an empty result. |
| `String[] projectTracks(int projectId)` | Returns that project's track names in order. An unknown or deleted project returns an empty result. |
| `int projectCount()` | Returns how many projects have not been deleted. |
| `int trackCount()` | Returns how many tracks exist across all projects that have not been deleted. |
| `int clipCount()` | Returns how many clips exist across all tracks of all projects that have not been deleted. |

**Project ids** are assigned in creation order, starting at 0, and are **never reused**. **Track numbers** restart at 1 for every project, while **clip positions** restart at 1 for every track. Because both are positions rather than permanent ids, later items shift forward when an earlier one is removed.

**Your task** is to implement `Clip`, `Track`, and `Project` as expected by the provided studio. Do not modify `VideoStudio`. A `Track` must create the clips it owns, and a `Project` must create the tracks it owns. Expose names and counts where needed, but **do not expose mutable collections of child objects**.

## Examples

### Example 1
```
Input:
operations = ["VideoStudio","createProject","addTrack","addClip","addClip","trackClips","trackCount","clipCount"]
args       = [[],["Launch video"],[0,"Voiceover"],[0,1,"intro"],[0,1,"demo"],[0,1],[],[]]

Output:
[null,0,1,1,2,["intro","demo"],1,2]
```
**Explanation:** The project owns one track, and that track creates and owns two clips. Clip positions are local to the track, so the two additions return 1 and 2.

### Example 2
```
Input:
operations = ["VideoStudio","createProject","addTrack","addClip","deleteProject","projectCount","trackCount","clipCount","projectTracks"]
args       = [[],["Draft"],[0,"Main"],[0,1,"clip"],[0],[],[],[],[0]]

Output:
[null,0,1,1,true,0,0,0,[]]
```
**Explanation:** Deleting project 0 removes the project and everything it owns. Its track and clip therefore disappear from the studio-wide counts as well.

## Constraints
- `0 <= name.length <= 40`
- At most 20 projects, 20 tracks per project, and 20 clips per track.
- At most 100 calls in total are made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Ownership runs down the whole chain** | A clip is only ever created through the track that holds it and a track only through its project, so deleting a project removes its tracks and every clip underneath them in one operation. | (heavily) Tracks or clips live in studio-level collections that outlive the project. |
| **Deleting at either level takes what is below** | Deleting a track drops exactly that track's clips from the count while the rest of the project is untouched, and deleting a project drops all of its tracks and clips. | (heavily) A deletion at one level leaves the level below it still counted. |
| **Structure and naming** | Track numbers and clip positions count from `1` within their owner and close up after a deletion, an empty name is refused with `-1`, and an unknown or deleted project or track answers with an empty list. | It prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Implement Clip, Track, and Project.
//
// Clip stores a name. Track stores a name, creates its own clips, and exposes
// addClip(), clipNames(), and clipCount(). Project creates its own tracks and
// exposes addTrack(), addClip(), deleteTrack(), trackClips(), trackNames(),
// trackCount(), and clipCount(). Numbered operations are one-based.
//
// VideoStudio is provided. Do not modify it or expose mutable child lists.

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

/**
 * Your VideoStudio object will be instantiated and called as such:
 * VideoStudio obj = new VideoStudio();
 * int param_1 = obj.createProject(name);
 * int param_2 = obj.addTrack(projectId, name);
 * int param_3 = obj.addClip(projectId, trackNumber, name);
 * boolean param_4 = obj.deleteTrack(projectId, trackNumber);
 * boolean param_5 = obj.deleteProject(projectId);
 * String[] param_6 = obj.trackClips(projectId, trackNumber);
 * String[] param_7 = obj.projectTracks(projectId);
 * int param_8 = obj.projectCount();
 * int param_9 = obj.trackCount();
 * int param_10 = obj.clipCount();
 */
```

---
## Check your answer
Put your code in [`code/VideoStudio.java`](code/VideoStudio.java). Keep its first lines, `package videoeditor.code;` and the `java.util` imports that the judge adds for you, and write `Clip`, `Track` and `Project` above `VideoStudio` in the same file. Then run:
```bash
practice/test.sh videoeditor
```
Try it yourself first, then compare with the [solution](Solution.md).
