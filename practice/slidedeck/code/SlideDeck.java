package slidedeck.code;

import java.util.ArrayList;
import java.util.List;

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
