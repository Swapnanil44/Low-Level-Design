package relations.code;

public class Restaurant {
    private final String name;
    private boolean open = true;

    public Restaurant(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public boolean isOpen() {
        return open;
    }

    public void open() {
        open = true;
    }

    public void close() {
        open = false;
    }

    @Override
    public String toString(){
        return open ? name : name + " (closed).";
    }
}
