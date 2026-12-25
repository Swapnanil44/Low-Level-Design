package slidedeck.code;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Slide Deck. Run from anywhere:  practice/test.sh slidedeck */
public class SlideDeckTest {
    private static final int[] OUTSIDE_A_DECK_OF_TWO = {0, -1, 3, 100, Integer.MAX_VALUE, Integer.MIN_VALUE};

    public static void main(String[] args) {
        System.out.println("Design Slide Deck");

        section("Examples from the problem");
        test("Example 1: notes are stored on the slide, the outline is unchanged", () -> {
            SlideDeck deck = new SlideDeck();
            eq(1, deck.addSlide("Why this matters"));
            eq(2, deck.addSlide("The plan"));
            eq(true, deck.setNotes(1, "open with the demo"));
            eq("open with the demo", deck.notesOf(1));
            eq(List.of("Why this matters", "The plan"), outline(deck));
            eq(2, deck.slideCount());
        });
        test("Example 2: after a removal, the later slide keeps its own notes", () -> {
            SlideDeck deck = new SlideDeck();
            eq(1, deck.addSlide("First"));
            eq(2, deck.addSlide("Second"));
            eq(true, deck.setNotes(1, "n1"));
            eq(true, deck.setNotes(2, "n2"));
            eq(true, deck.removeSlide(1));
            eq(List.of("Second"), outline(deck));
            eq("n2", deck.notesOf(1));
            eq(1, deck.slideCount());
        });

        section("Slide on its own");
        test("a new Slide has its heading and empty notes", () -> {
            Slide slide = new Slide("Intro");
            eq("Intro", slide.getHeading());
            eq("", slide.getNotes());
        });
        test("setNotes replaces the notes and leaves the heading alone", () -> {
            Slide slide = new Slide("Intro");
            slide.setNotes("first draft");
            slide.setNotes("final");
            eq("final", slide.getNotes());
            eq("Intro", slide.getHeading());
        });
        test("two slides keep separate notes, even with the same heading", () -> {
            Slide a = new Slide("Demo");
            Slide b = new Slide("Demo");
            a.setNotes("for a");
            eq("for a", a.getNotes());
            eq("", b.getNotes());
        });

        section("Adding slides");
        test("a new deck is empty", () -> {
            SlideDeck deck = new SlideDeck();
            eq(0, deck.slideCount());
            eq(List.of(), outline(deck));
            eq("NO NOTES", deck.notesOf(1));
            eq(false, deck.setNotes(1, "x"));
            eq(false, deck.removeSlide(1));
        });
        test("slides are numbered from 1, in the order added", () -> {
            SlideDeck deck = new SlideDeck();
            eq(1, deck.addSlide("C"));
            eq(2, deck.addSlide("A"));
            eq(3, deck.addSlide("B"));
            eq(List.of("C", "A", "B"), outline(deck));
        });
        test("an empty heading gives -1 and adds nothing", () -> {
            SlideDeck deck = deck("A");
            eq(-1, deck.addSlide(""));
            eq(1, deck.slideCount());
            eq(2, deck.addSlide("B"));
        });
        test("the same heading can be used twice", () -> {
            SlideDeck deck = deck("Demo", "Demo");
            deck.setNotes(2, "second demo");
            eq("NO NOTES", deck.notesOf(1));
            eq("second demo", deck.notesOf(2));
            deck.removeSlide(1);
            eq(List.of("Demo"), outline(deck));
            eq("second demo", deck.notesOf(1));
        });

        section("Speaker notes");
        test("a slide without notes reports NO NOTES", () -> eq("NO NOTES", deck("A").notesOf(1)));
        test("setting notes again replaces them", () -> {
            SlideDeck deck = deck("A");
            deck.setNotes(1, "old");
            eq(true, deck.setNotes(1, "new"));
            eq("new", deck.notesOf(1));
        });
        test("an empty note is refused and keeps the existing notes", () -> {
            SlideDeck deck = deck("A");
            eq(false, deck.setNotes(1, ""));
            eq("NO NOTES", deck.notesOf(1));
            deck.setNotes(1, "keep me");
            eq(false, deck.setNotes(1, ""));
            eq("keep me", deck.notesOf(1));
        });
        test("numbers outside the deck are refused (0, negative, past the end)", () -> {
            SlideDeck deck = deck("A", "B");
            deck.setNotes(1, "n1");
            deck.setNotes(2, "n2");
            for (int number : OUTSIDE_A_DECK_OF_TWO) {
                eq(false, deck.setNotes(number, "x"));
                eq("NO NOTES", deck.notesOf(number));
                eq(false, deck.removeSlide(number));
            }
            eq(List.of("A", "B"), outline(deck));
            eq("n1", deck.notesOf(1));
            eq("n2", deck.notesOf(2));
        });

        section("Removing slides: numbers close up, notes travel");
        test("removing a middle slide", () -> {
            SlideDeck deck = deckWithNotes("A", "B", "C", "D");
            eq(true, deck.removeSlide(2));
            eq(List.of("A", "C", "D"), outline(deck));
            eq(List.of("notes A", "notes C", "notes D"), notes(deck));
        });
        test("removing the last slide", () -> {
            SlideDeck deck = deckWithNotes("A", "B", "C");
            eq(true, deck.removeSlide(3));
            eq(List.of("A", "B"), outline(deck));
            eq(List.of("notes A", "notes B"), notes(deck));
            eq("NO NOTES", deck.notesOf(3));
        });
        test("a slide with no notes doesn't pick up its neighbour's", () -> {
            SlideDeck deck = deck("A", "B", "C");
            deck.setNotes(1, "n1");
            deck.setNotes(3, "n3");
            deck.removeSlide(1);
            eq("NO NOTES", deck.notesOf(1));
            eq("n3", deck.notesOf(2));
        });
        test("a slide added after a removal takes the next position, with no old notes", () -> {
            SlideDeck deck = deckWithNotes("A", "B");
            deck.removeSlide(2);
            eq(2, deck.addSlide("C"));
            eq("NO NOTES", deck.notesOf(2));
            eq(List.of("A", "C"), outline(deck));
        });
        test("removing slide 1 repeatedly empties the deck, which can be reused", () -> {
            SlideDeck deck = deckWithNotes("A", "B", "C");
            for (int i = 0; i < 3; i++) eq(true, deck.removeSlide(1));
            eq(false, deck.removeSlide(1));
            eq(0, deck.slideCount());
            eq(1, deck.addSlide("Fresh"));
            eq("NO NOTES", deck.notesOf(1));
        });
        test("two decks are independent", () -> {
            SlideDeck a = deck("Same");
            SlideDeck b = deck("Same");
            a.setNotes(1, "only in a");
            eq("NO NOTES", b.notesOf(1));
            a.removeSlide(1);
            eq(1, b.slideCount());
        });
        test("changing the returned outline doesn't change the deck", () -> {
            SlideDeck deck = deck("A", "B");
            deck.outline()[0] = "Changed";
            eq(List.of("A", "B"), outline(deck));
        });

        section("Design (from the grading criteria)");
        test("Slide holds exactly two private texts: its heading and its notes", () -> {
            eq(2, instanceFields(Slide.class, String.class).size());
            int all = 0;
            for (Field f : Slide.class.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) all++;
            }
            eq(2, all);
            isTrue(nonPrivateFields(Slide.class).isEmpty(), "Slide's fields should be private");
        });
        test("the heading is immutable: one final field, and no setHeading", () -> {
            int finals = 0;
            for (Field f : instanceFields(Slide.class, String.class)) {
                if (Modifier.isFinal(f.getModifiers())) finals++;
            }
            eq(1, finals);
            for (Method m : Slide.class.getDeclaredMethods()) {
                isTrue(!m.getName().equals("setHeading"), "Slide should not have setHeading");
            }
        });
        test("a Slide is built from its heading alone: Slide(String)", () -> onlyConstructor(Slide.class, String.class));
        test("code outside the package can't construct a Slide", () -> {
            boolean open = false;
            for (Constructor<?> k : Slide.class.getDeclaredConstructors()) {
                if (Modifier.isPublic(k.getModifiers())) open = true;
            }
            isTrue(!(open && Modifier.isPublic(Slide.class.getModifiers())),
                    "a public Slide class should not have a public constructor");
        });
        test("the deck never accepts or hands out a Slide", () -> {
            for (Method m : SlideDeck.class.getDeclaredMethods()) {
                if (Modifier.isPrivate(m.getModifiers()) || m.isSynthetic()) continue;
                isTrue(!Arrays.asList(m.getParameterTypes()).contains(Slide.class), m.getName() + " should not accept a Slide");
                isTrue(!m.getGenericReturnType().getTypeName().contains("Slide"), m.getName() + " should not return slides");
            }
        });
        test("SlideDeck is unchanged: it holds only a List of Slide (no parallel notes list)", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : SlideDeck.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "") + " " + f.getName());
            }
            eq(List.of("List<Slide> slides"), fields);
        });
        test("SlideDeck is unchanged: only its six operations and one lookup", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : SlideDeck.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addSlide", "notesOf", "outline", "removeSlide", "setNotes", "slideAt", "slideCount")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Slide.class, SlideDeck.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                SlideDeck deck = deck("A", "B");
                deck.addSlide("");
                deck.setNotes(1, "n1");
                deck.setNotes(9, "x");
                deck.notesOf(1);
                deck.outline();
                deck.removeSlide(1);
                deck.slideCount();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** A deck with these headings and no notes. */
    private static SlideDeck deck(String... headings) {
        SlideDeck deck = new SlideDeck();
        for (String heading : headings) deck.addSlide(heading);
        return deck;
    }

    /** A deck where the slide "A" has the notes "notes A", and so on. */
    private static SlideDeck deckWithNotes(String... headings) {
        SlideDeck deck = deck(headings);
        for (int i = 0; i < headings.length; i++) deck.setNotes(i + 1, "notes " + headings[i]);
        return deck;
    }

    /** outline as a List, so it can be compared and printed. */
    private static List<String> outline(SlideDeck deck) {
        return List.of(deck.outline());
    }

    /** Every slide's notes, in order. */
    private static List<String> notes(SlideDeck deck) {
        List<String> result = new ArrayList<>();
        for (int number = 1; number <= deck.slideCount(); number++) result.add(deck.notesOf(number));
        return result;
    }
}
