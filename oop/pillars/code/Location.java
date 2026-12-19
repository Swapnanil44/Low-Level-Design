package pillars.code;

public final class Location {
    private final String name;
    private final double x;
    private final double y;

    public Location(String name, double x, double y){
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public String getName(){
        return name;
    }

    public double distanceTo(Location other){
        return Math.hypot(other.x - x, other.y - y);
    }

    @Override
    public String toString(){
        return name;
    }
}
