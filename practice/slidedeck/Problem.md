# Design Slide Deck

**Difficulty:** Easy · **Topics:** composition, ownership, keeping state together, positions vs ids

Design a `SlideDeck` that **creates, orders, and removes its own slides**. Each slide belongs to **one** deck and carries both its **heading** and **speaker notes**.

The provided `SlideDeck` class supports these operations:

| Member | Behaviour |
|---|---|
| `SlideDeck()` | Creates an empty deck. |
| `int addSlide(String heading)` | Adds a slide to the end of the deck and returns its number, or `-1` for an empty heading. Slides are numbered **from 1**. |
| `boolean setNotes(int number, String notes)` | Sets that slide's speaker notes and returns `true`. It returns `false` for an empty note or a number outside the deck. |
| `String notesOf(int number)` | Returns that slide's speaker notes, or `"NO NOTES"` if it has none or the number is outside the deck. |
| `boolean removeSlide(int number)` | Removes that slide and returns `true`, or returns `false` if the number is outside the deck. Every later slide **moves up one position**. |
| `String[] outline()` | Returns the slide headings in order. |
| `int slideCount()` | Returns how many slides the deck holds. |

A slide number represents its **current position**, not a permanent id. After a removal, every later slide moves up one position while keeping its own heading and notes.

**Your task** is to implement the `Slide` class expected by the provided deck. Do not modify `SlideDeck`. A slide should store an **immutable heading**, start with **no notes**, and keep its notes as part of the **same object**.

## Examples

### Example 1
```
Input:
operations = ["SlideDeck","addSlide","addSlide","setNotes","notesOf","outline","slideCount"]
args       = [[],["Why this matters"],["The plan"],[1,"open with the demo"],[1],[],[]]

Output:
[null,1,2,true,"open with the demo",["Why this matters","The plan"],2]
```
**Explanation:** The deck creates two slides in order. Notes are stored on the first slide itself, so `notesOf(1)` returns them while the outline remains unchanged.

### Example 2
```
Input:
operations = ["SlideDeck","addSlide","addSlide","setNotes","setNotes","removeSlide","outline","notesOf","slideCount"]
args       = [[],["First"],["Second"],[1,"n1"],[2,"n2"],[1],[],[1],[]]

Output:
[null,1,2,true,true,true,["Second"],"n2",1]
```
**Explanation:** Removing First shifts Second into position 1. Its `n2` notes move with it because the heading and notes belong to the same slide object.

## Constraints
- `0 <= heading.length, notes.length <= 40`
- At most 20 slides in one deck.
- At most 100 calls in total are made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **The deck creates and owns its slides** | `addSlide` builds a `Slide` inside the deck from the heading it was given, and there is no way for code outside the deck to construct a slide or hand one in. | (heavily) `SlideDeck` is the only class and the headings live in a bare list of strings. |
| **A slide carries its own notes** | The notes are a field on the slide, so a slide keeps its notes when the slides around it are removed. | (heavily) The deck keeps notes in a second list indexed by slide number, because removing a slide then leaves every later slide holding the wrong notes. |
| **Structure and naming** | Slide numbers are positions counted from `1` and close up after a removal, a slide with no notes reports `NO NOTES`, and an empty heading or a number outside the deck is refused. | It prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define Slide with an immutable heading, notes that start empty,
// getHeading(), getNotes(), and setNotes().
// SlideDeck is provided. Do not modify it.

class SlideDeck {
    private final List<Slide> slides = new ArrayList<>();

    public SlideDeck() {
    }

    private Slide slideAt(int number) {
        if (number < 1 || number > slides.size()) {
            return null;
        }
        return slides.get(number - 1);
    }

    public int addSlide(String heading) {
        if (heading.isEmpty()) {
            return -1;
        }
        slides.add(new Slide(heading));
        return slides.size();
    }

    public boolean setNotes(int number, String notes) {
        Slide slide = slideAt(number);
        if (slide == null || notes.isEmpty()) {
            return false;
        }
        slide.setNotes(notes);
        return true;
    }

    public String notesOf(int number) {
        Slide slide = slideAt(number);
        if (slide == null || slide.getNotes().isEmpty()) {
            return "NO NOTES";
        }
        return slide.getNotes();
    }

    public boolean removeSlide(int number) {
        if (slideAt(number) == null) {
            return false;
        }
        slides.remove(number - 1);
        return true;
    }

    public String[] outline() {
        String[] headings = new String[slides.size()];
        for (int i = 0; i < slides.size(); i++) {
            headings[i] = slides.get(i).getHeading();
        }
        return headings;
    }

    public int slideCount() {
        return slides.size();
    }
}

/**
 * Your SlideDeck object will be instantiated and called as such:
 * SlideDeck obj = new SlideDeck();
 * int param_1 = obj.addSlide(heading);
 * boolean param_2 = obj.setNotes(number, notes);
 * String param_3 = obj.notesOf(number);
 * boolean param_4 = obj.removeSlide(number);
 * String[] param_5 = obj.outline();
 * int param_6 = obj.slideCount();
 */
```

---
## Check your answer
Put your code in [`code/SlideDeck.java`](code/SlideDeck.java). Keep its first lines, `package slidedeck.code;` and the `java.util` imports that the judge adds for you, and write `Slide` above `SlideDeck` in the same file. Then run:
```bash
practice/test.sh slidedeck
```
Try it yourself first, then compare with the [solution](Solution.md).
