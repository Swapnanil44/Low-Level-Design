package relations.code;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class CuratedList {
    private final String title;
    private final List<Restaurant> resturants = new ArrayList<>();

    public CuratedList(String title) {
        this.title = title;
    }

    public void add(Restaurant resturant) {
        if (!resturants.contains(resturant)) {
            resturants.add(resturant);
        }
    }

    public void remove(Restaurant resturant) {
        resturants.remove(resturant);
    }

    public List<Restaurant> getResturants() {
        return Collections.unmodifiableList(resturants);
    }

    public List<Restaurant> getOpenResturants() {
        List<Restaurant> open = new ArrayList<>();

        for (Restaurant r : resturants) {
            if (r.isOpen()) {
                open.add(r);
            }
        }
        return open;
    }

    @Override
    public String toString() {
        return title + ": " + resturants;
    }
}
