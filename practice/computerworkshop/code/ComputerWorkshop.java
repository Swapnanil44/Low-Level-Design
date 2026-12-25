package computerworkshop.code;

import java.util.HashMap;
import java.util.Map;

class Cpu {
    private final String model;
    private final int cores;

    Cpu(String model, int cores) {
        this.model = model;
        this.cores = cores;
    }

    String describe() {
        return "CPU: " + model + " (" + cores + " cores)";
    }
}

class Ram {
    private final int gigabytes;

    Ram(int gigabytes) {
        this.gigabytes = gigabytes;
    }

    String describe() {
        return "RAM: " + gigabytes + " GB";
    }
}

class Disk {
    private final int gigabytes;

    Disk(int gigabytes) {
        this.gigabytes = gigabytes;
    }

    String describe() {
        return "Disk: " + gigabytes + " GB";
    }
}

class Computer {
    private static final int DISK_GB = 512;

    private final Cpu cpu;
    private final Ram ram;
    private final Disk disk;

    Computer(String cpuModel, int cores, int ramGb) {
        this.cpu = new Cpu(cpuModel, cores);
        this.ram = new Ram(ramGb);
        this.disk = new Disk(DISK_GB);
    }

    String describe() {
        return cpu.describe() + " | " + ram.describe() + " | " + disk.describe();
    }
}

class ComputerWorkshop {
    private static final int PARTS_PER_COMPUTER = 3;

    private final Map<Integer, Computer> computers = new HashMap<>();
    private int nextId = 0;

    public ComputerWorkshop() {
    }

    public int build(String cpuModel, int cores, int ramGb) {
        int id = nextId++;
        computers.put(id, new Computer(cpuModel, cores, ramGb));
        return id;
    }

    public int computerCount() {
        return computers.size();
    }

    public int partCount() {
        return computers.size() * PARTS_PER_COMPUTER;
    }

    public String describe(int id) {
        Computer computer = computers.get(id);
        return computer == null ? "SCRAPPED" : computer.describe();
    }

    public boolean scrap(int id) {
        return computers.remove(id) != null;
    }
}
