package videoeditor.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design a Video Editor. Run from anywhere:  practice/test.sh videoeditor */
public class VideoStudioTest {
    private static final List<Class<?>> OWNED = List.of(Clip.class, Track.class, Project.class);

    public static void main(String[] args) {
        System.out.println("Design a Video Editor");

        section("Examples from the problem");
        test("Example 1: a project owns a track, which owns two clips", () -> {
            VideoStudio studio = new VideoStudio();
            eq(0, studio.createProject("Launch video"));
            eq(1, studio.addTrack(0, "Voiceover"));
            eq(1, studio.addClip(0, 1, "intro"));
            eq(2, studio.addClip(0, 1, "demo"));
            eq(List.of("intro", "demo"), clips(studio, 0, 1));
            eq(1, studio.trackCount());
            eq(2, studio.clipCount());
        });
        test("Example 2: deleting a project removes everything it owns", () -> {
            VideoStudio studio = new VideoStudio();
            eq(0, studio.createProject("Draft"));
            eq(1, studio.addTrack(0, "Main"));
            eq(1, studio.addClip(0, 1, "clip"));
            eq(true, studio.deleteProject(0));
            counts(studio, 0, 0, 0);
            eq(List.of(), tracks(studio, 0));
        });

        section("Project on its own");
        test("a new Project has no tracks and no clips", () -> {
            Project project = new Project("Draft");
            eq(0, project.trackCount());
            eq(0, project.clipCount());
            eq(0, project.trackNames().length);
        });
        test("Project numbers its tracks from 1 and delegates clips to the right one", () -> {
            Project project = new Project("Draft");
            eq(1, project.addTrack("video"));
            eq(2, project.addTrack("audio"));
            eq(1, project.addClip(2, "music"));
            eq(List.of("video", "audio"), List.of(project.trackNames()));
            eq(List.of(), List.of(project.trackClips(1)));
            eq(List.of("music"), List.of(project.trackClips(2)));
            eq(1, project.clipCount());
        });
        test("Project refuses a track number outside it, including 0", () -> {
            Project project = new Project("Draft");
            project.addTrack("video");
            for (int number : new int[] {0, -1, 2, Integer.MAX_VALUE, Integer.MIN_VALUE}) {
                eq(-1, project.addClip(number, "x"));
                eq(false, project.deleteTrack(number));
                eq(0, project.trackClips(number).length);
            }
            eq(1, project.trackCount());
            eq(0, project.clipCount());
        });

        section("Creating and numbering");
        test("a new studio is empty", () -> {
            VideoStudio studio = new VideoStudio();
            counts(studio, 0, 0, 0);
            eq(false, studio.deleteProject(0));
            eq(List.of(), tracks(studio, 0));
        });
        test("track numbers restart in every project, clip positions in every track", () -> {
            VideoStudio studio = new VideoStudio();
            for (int project = 0; project < 2; project++) {
                eq(project, studio.createProject("p" + project));
                for (int track = 1; track <= 2; track++) {
                    eq(track, studio.addTrack(project, "t" + track));
                    for (int clip = 1; clip <= 3; clip++) eq(clip, studio.addClip(project, track, "c" + clip));
                }
            }
            counts(studio, 2, 4, 12);
        });
        test("the same names can be used again at every level", () -> {
            VideoStudio studio = studio("same", "same");
            eq(1, studio.addTrack(0, "same"));
            eq(2, studio.addTrack(0, "same"));
            eq(1, studio.addClip(0, 1, "same"));
            eq(2, studio.addClip(0, 1, "same"));
            eq(List.of("same", "same"), tracks(studio, 0));
            eq(List.of("same", "same"), clips(studio, 0, 1));
            eq(List.of(), clips(studio, 0, 2));
        });
        test("empty names are refused at every level, and don't use up an id or number", () -> {
            VideoStudio studio = new VideoStudio();
            eq(-1, studio.createProject(""));
            eq(0, studio.createProject("p"));
            eq(-1, studio.addTrack(0, ""));
            eq(1, studio.addTrack(0, "t"));
            eq(-1, studio.addClip(0, 1, ""));
            eq(1, studio.addClip(0, 1, "c"));
            counts(studio, 1, 1, 1);
        });
        test("unknown projects and tracks are refused, changing nothing", () -> {
            VideoStudio studio = studio("p");
            studio.addTrack(0, "t");
            for (int id : new int[] {-1, 1, 99}) {
                eq(-1, studio.addTrack(id, "x"));
                eq(-1, studio.addClip(id, 1, "x"));
                eq(false, studio.deleteTrack(id, 1));
                eq(false, studio.deleteProject(id));
                eq(List.of(), tracks(studio, id));
                eq(List.of(), clips(studio, id, 1));
            }
            for (int number : new int[] {0, -1, 2}) {
                eq(-1, studio.addClip(0, number, "x"));
                eq(false, studio.deleteTrack(0, number));
                eq(List.of(), clips(studio, 0, number));
            }
            counts(studio, 1, 1, 0);
        });

        section("Deleting a track takes its clips");
        test("exactly that track's clips go, and later tracks move up with their own clips", () -> {
            VideoStudio studio = full(1, 3, 2);
            studio.addClip(0, 2, "extra");
            counts(studio, 1, 3, 7);
            eq(true, studio.deleteTrack(0, 2));
            counts(studio, 1, 2, 4);
            eq(List.of("p0t1", "p0t3"), tracks(studio, 0));
            eq(List.of("p0t1c1", "p0t1c2"), clips(studio, 0, 1));
            eq(List.of("p0t3c1", "p0t3c2"), clips(studio, 0, 2));
            eq(List.of(), clips(studio, 0, 3));
        });
        test("deleting the last track, then adding one: the number is reused, the clips are not", () -> {
            VideoStudio studio = full(1, 2, 2);
            eq(true, studio.deleteTrack(0, 2));
            eq(false, studio.deleteTrack(0, 2));
            eq(2, studio.addTrack(0, "new"));
            eq(List.of(), clips(studio, 0, 2));
            eq(1, studio.addClip(0, 2, "first"));
        });
        test("other projects are untouched", () -> {
            VideoStudio studio = full(2, 2, 1);
            studio.deleteTrack(0, 1);
            eq(List.of("p1t1", "p1t2"), tracks(studio, 1));
            eq(List.of("p1t1c1"), clips(studio, 1, 1));
            counts(studio, 2, 3, 3);
        });
        test("a project can lose every track and still be used", () -> {
            VideoStudio studio = full(1, 2, 2);
            studio.deleteTrack(0, 1);
            studio.deleteTrack(0, 1);
            counts(studio, 1, 0, 0);
            eq(1, studio.addTrack(0, "again"));
        });

        section("Deleting a project takes the whole tree");
        test("all its tracks and clips go, and the other projects keep theirs", () -> {
            VideoStudio studio = full(3, 2, 2);
            counts(studio, 3, 6, 12);
            eq(true, studio.deleteProject(1));
            counts(studio, 2, 4, 8);
            eq(List.of("p0t1", "p0t2"), tracks(studio, 0));
            eq(List.of("p2t2c1", "p2t2c2"), clips(studio, 2, 2));
        });
        test("a deleted project refuses everything", () -> {
            VideoStudio studio = full(1, 1, 1);
            studio.deleteProject(0);
            eq(false, studio.deleteProject(0));
            eq(-1, studio.addTrack(0, "x"));
            eq(-1, studio.addClip(0, 1, "x"));
            eq(false, studio.deleteTrack(0, 1));
            eq(List.of(), clips(studio, 0, 1));
            counts(studio, 0, 0, 0);
        });
        test("project ids are never reused", () -> {
            VideoStudio studio = studio("a", "b");
            studio.deleteProject(1);
            eq(2, studio.createProject("c"));
            studio.deleteProject(0);
            studio.deleteProject(2);
            eq(3, studio.createProject("d"));
            eq(List.of(), tracks(studio, 3));
        });

        section("The counts always match the tree");
        test("after 3000 random operations, names and counts match a simple model", () -> {
            Random random = new Random(11);                       // fixed seed: the same run every time
            VideoStudio studio = new VideoStudio();
            List<List<List<String>>> model = new ArrayList<>();   // project -> track -> clip names; null = deleted
            for (int step = 0; step < 3000; step++) {
                int project = random.nextInt(model.size() + 1);
                int track = random.nextInt(5);
                List<List<String>> tracks = project < model.size() ? model.get(project) : null;
                boolean trackExists = tracks != null && track >= 1 && track <= tracks.size();
                int action = random.nextInt(100);
                if (action < 4) {
                    eq(model.size(), studio.createProject("p"));
                    model.add(new ArrayList<>());
                } else if (action < 35) {
                    if (tracks != null) tracks.add(new ArrayList<>());
                    eq(tracks == null ? -1 : tracks.size(), studio.addTrack(project, "t"));
                } else if (action < 80) {
                    if (trackExists) tracks.get(track - 1).add("c" + step);
                    eq(trackExists ? tracks.get(track - 1).size() : -1, studio.addClip(project, track, "c" + step));
                } else if (action < 97) {
                    eq(trackExists, studio.deleteTrack(project, track));
                    if (trackExists) tracks.remove(track - 1);
                } else {
                    eq(tracks != null, studio.deleteProject(project));
                    if (tracks != null) model.set(project, null);
                }
                int projects = 0, trackTotal = 0, clipTotal = 0;
                for (List<List<String>> p : model) {
                    if (p == null) continue;
                    projects++;
                    trackTotal += p.size();
                    for (List<String> t : p) clipTotal += t.size();
                }
                counts(studio, projects, trackTotal, clipTotal);
                if (project < model.size() && model.get(project) != null) {
                    for (int t = 0; t < model.get(project).size(); t++) {
                        eq(model.get(project).get(t), clips(studio, project, t + 1));
                    }
                }
            }
        });
        test("two studios are independent", () -> {
            VideoStudio a = full(1, 1, 1);
            VideoStudio b = full(1, 1, 1);
            a.deleteProject(0);
            counts(b, 1, 1, 1);
            eq(1, b.createProject("next"));
        });

        section("Design (from the grading criteria)");
        test("each level holds only its name and its own children, all private", () -> {
            eq(List.of("String"), fieldTypes(Clip.class));
            children(Track.class, "Clip");
            children(Project.class, "Track");
            for (Class<?> c : OWNED) {
                isTrue(nonPrivateFields(c).isEmpty(), c.getSimpleName() + "'s fields should be private");
            }
        });
        test("names are immutable (final)", () -> {
            for (Class<?> c : OWNED) {
                for (Field f : instanceFields(c, String.class)) {
                    isTrue(Modifier.isFinal(f.getModifiers()), c.getSimpleName() + "." + f.getName() + " should be final");
                }
            }
        });
        test("each is built from a name alone, not from ready-made children", () -> {
            for (Class<?> c : OWNED) onlyConstructor(c, String.class);
        });
        test("no level accepts or hands out a child object or a list of them", () -> {
            for (Class<?> c : List.of(Clip.class, Track.class, Project.class, VideoStudio.class)) {
                for (Method m : c.getDeclaredMethods()) {
                    if (Modifier.isPrivate(m.getModifiers()) || m.isSynthetic()) continue;
                    List<String> types = new ArrayList<>();
                    types.add(shortName(m.getGenericReturnType().getTypeName()));
                    for (var p : m.getGenericParameterTypes()) types.add(shortName(p.getTypeName()));
                    for (String type : types) {
                        isTrue(!type.contains("Clip") && !type.contains("Track") && !type.contains("Project"),
                                c.getSimpleName() + "." + m.getName() + " should not use " + type);
                    }
                }
            }
        });
        test("VideoStudio is unchanged: only its projects and the next id (no track or clip registry)", () -> {
            Set<String> fields = new TreeSet<>();
            for (Field f : VideoStudio.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(shortName(f.getGenericType().getTypeName()) + " " + f.getName());
            }
            eq(new TreeSet<>(List.of("Map<Integer, Project> projects", "int nextProjectId")), fields);
        });
        test("VideoStudio is unchanged: only its ten operations", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : VideoStudio.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addClip", "addTrack", "clipCount", "createProject", "deleteProject", "deleteTrack",
                    "projectCount", "projectTracks", "trackClips", "trackCount")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Clip.class, Track.class, Project.class, VideoStudio.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                VideoStudio studio = full(2, 2, 2);
                studio.createProject("");
                studio.addTrack(9, "x");
                studio.addClip(0, 9, "x");
                studio.trackClips(0, 1);
                studio.projectTracks(0);
                studio.deleteTrack(0, 1);
                studio.deleteTrack(0, 9);
                studio.deleteProject(0);
                studio.deleteProject(0);
                studio.projectCount();
                studio.trackCount();
                studio.clipCount();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** A studio with these projects and no tracks. */
    private static VideoStudio studio(String... projects) {
        VideoStudio studio = new VideoStudio();
        for (String name : projects) studio.createProject(name);
        return studio;
    }

    /** A studio where every project has this many tracks and every track this many clips, named like p0t1c2. */
    private static VideoStudio full(int projects, int tracks, int clips) {
        VideoStudio studio = new VideoStudio();
        for (int p = 0; p < projects; p++) {
            studio.createProject("p" + p);
            for (int t = 1; t <= tracks; t++) {
                studio.addTrack(p, "p" + p + "t" + t);
                for (int c = 1; c <= clips; c++) studio.addClip(p, t, "p" + p + "t" + t + "c" + c);
            }
        }
        return studio;
    }

    private static void counts(VideoStudio studio, int projects, int tracks, int clips) {
        eq(List.of(projects, tracks, clips), List.of(studio.projectCount(), studio.trackCount(), studio.clipCount()));
    }

    private static List<String> clips(VideoStudio studio, int projectId, int trackNumber) {
        return List.of(studio.trackClips(projectId, trackNumber));
    }

    private static List<String> tracks(VideoStudio studio, int projectId) {
        return List.of(studio.projectTracks(projectId));
    }

    /** Fails unless the class holds exactly its String name and one collection of this child type. */
    private static void children(Class<?> owner, String child) {
        List<String> types = fieldTypes(owner);
        isTrue(types.size() == 2 && types.contains("String") && types.stream().anyMatch(t -> t.contains("<" + child + ">")),
                owner.getSimpleName() + " should hold only a String name and a collection of " + child + ", but holds " + types);
    }

    /** Types of the class's own instance (non-static) fields, e.g. "List<Clip>". */
    private static List<String> fieldTypes(Class<?> c) {
        List<String> types = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) types.add(shortName(f.getGenericType().getTypeName()));
        }
        return types;
    }

    /** A type name without its package names. */
    private static String shortName(String typeName) {
        return typeName.replaceAll("[\\w.]*\\.", "");
    }
}
