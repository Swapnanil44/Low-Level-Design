package temperaturesensor.code;

import java.util.ArrayList;
import java.util.List;

class TemperatureSensor {
    private static final int MIN_TEMP = -50;
    private static final int MAX_TEMP = 150;

    private final List<Integer> readings = new ArrayList<>();

    public TemperatureSensor() {
    }

    public boolean addReading(int value) {
        if (value < MIN_TEMP || value > MAX_TEMP) {
            return false;
        }
        readings.add(value);
        return true;
    }

    public int getReadingCount() {
        return readings.size();
    }

    public double getAverage() {
        if (readings.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (int reading : readings) {
            sum += reading;
        }
        return sum / readings.size();
    }

    public int[] getReadings() {
        int[] copy = new int[readings.size()];
        for (int i = 0; i < readings.size(); i++) {
            copy[i] = readings.get(i);
        }
        return copy;
    }
}
