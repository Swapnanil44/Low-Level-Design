# Design Slide Deck: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
A slide is a **true part** of its deck. The deck creates it from a heading, controls its position, and removes it when that part of the presentation is deleted. This shared lifecycle is **composition**.

Two design choices follow:
- the deck's public API accepts **slide data** rather than external `Slide` objects;
- each slide stores **all state that should travel with it**.

## Where the notes live
| Design | `setNotes(2, "x")` then `removeSlide(1)` then `notesOf(1)` |
|---|---|
| Notes stored on `Slide` | `"x"`: the slide moved with all its state |
| Notes stored in a parallel deck list | Correct only if two lists are updated together on every edit |

Both designs appear to work while the deck only grows. A parallel notes list, however, **duplicates the slide order** and must be kept synchronized after every insertion or removal.

Keeping notes on `Slide` avoids that synchronization entirely. The deck has **one ordered collection**, and moving a slide automatically moves its heading and notes together.

**Slide numbers close up for the same reason:** they describe positions in the current deck. If slide 1 is removed, the former slide 2 becomes the new slide 1 without changing the slide object itself.

```mermaid
classDiagram
    class Slide {
        -String heading
        -String notes
        +getHeading() String
        +getNotes() String
        +setNotes(String notes) void
    }
    class SlideDeck {
        -List~Slide~ slides
        +addSlide(String heading) int
        +setNotes(int number, String notes) boolean
        +notesOf(int number) String
        +removeSlide(int number) boolean
        +outline() String[]
        +slideCount() int
    }
    SlideDeck "1" *-- "*" Slide : slides
```

The **filled diamond** represents composition: `SlideDeck` owns the slides it creates. Callers interact with those slides only through deck operations.

## Designing the classes
- **`Slide` keeps its state together.** It stores an immutable heading and mutable notes. Notes begin as an empty string, which represents the absence of speaker notes. Turning that into `"NO NOTES"` is the deck's job.
- **The deck builds its own parts.** `SlideDeck.addSlide` accepts a heading rather than a `Slide`. The deck constructs and appends the part it owns; no public deck method accepts a slide created elsewhere. `Slide`'s constructor is package-private, so code in other packages can't create one either.
- **One place for the numbering rule.** The private `slideAt` helper validates a 1-based slide number and converts it into a 0-based list position. Centralizing validation keeps the rule consistent across note and removal operations.
- **Removing a slide deletes one object from one collection.** The list closes the gap automatically, and the remaining slide objects keep their own notes.

**Who owns what?** In C++, `SlideDeck` expresses ownership directly with smart pointers. In garbage-collected languages such as Java, the same composition boundary comes from **construction and access**: the deck creates the slides and never exposes a way to attach an externally managed one.

> This is the same shape as `Order` and `OrderLine` in [Relations §3](../../oop/relations/docs/03-composition.md): the caller passes the ingredients, and the whole creates the part. Compare with [Design Playlist Library](../playlistlibrary/Solution.md): a playlist is handed songs that already exist and can be shared (aggregation), while a slide is created by one deck and never leaves it (composition).

## Code
[`code/SlideDeck.java`](code/SlideDeck.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
class Slide {
    private final String heading;
    private String notes = "";

    Slide(String heading) {
        this.heading = heading;
    }

    public String getHeading() {
        return heading;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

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
```

## Test it
[`code/SlideDeckTest.java`](code/SlideDeckTest.java) replays both examples and covers:
- `Slide` on its own: its heading, empty starting notes, and replacing them
- numbering from 1, and refusing empty headings, empty notes and numbers outside the deck
- removing the first, a middle and the last slide, with every other slide keeping its own notes
- slides with the same heading staying separate
- the design rules from the grading criteria

```bash
practice/test.sh slidedeck
```
