# Design Computer Workshop: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
A caller supplies **specifications** (a CPU model, a core count, and a RAM size), not component objects. `Computer` uses those values to **create the parts it owns**. This is **composition**.

The disk makes this ownership especially clear. No `build` argument supplies one, yet every computer creates the same 512 GB disk as part of its own construction.

## Parts that live and die with the whole
| Action | Computers | Parts |
|---|---|---|
| Build an i5 computer | 1 | 3 |
| Build an i9 computer | 2 | 6 |
| Scrap computer 0 | 1 | 3 |

**`partCount` is derived rather than stored:** each active computer contributes exactly three parts. Scrapping a computer removes the owner, so its three parts disappear from the count automatically. A separate mutable counter would only duplicate this fact.

```mermaid
classDiagram
    class Cpu {
        -String model
        -int cores
        +describe() String
    }
    class Ram {
        -int gigabytes
        +describe() String
    }
    class Disk {
        -int gigabytes
        +describe() String
    }
    class Computer {
        -Cpu cpu
        -Ram ram
        -Disk disk
        +describe() String
    }
    class ComputerWorkshop {
        -Map~Integer, Computer~ computers
        -int nextId
        +build(String cpuModel, int cores, int ramGb) int
        +computerCount() int
        +partCount() int
        +describe(int id) String
        +scrap(int id) boolean
    }
    ComputerWorkshop "1" *-- "*" Computer : computers
    Computer "1" *-- "1" Cpu : cpu
    Computer "1" *-- "1" Ram : ram
    Computer "1" *-- "1" Disk : disk
```

**Every diamond is filled** because both relationships express ownership. The workshop owns each computer, and each computer owns its CPU, RAM, and disk.

## Designing the classes
- **Parts know only themselves.** `Cpu`, `Ram`, and `Disk` each store only the values needed for their own description. They do not know about `Computer` or `ComputerWorkshop`.
- **The computer builds its own parts.** `Computer` receives raw specifications and calls all three part constructors itself. It exposes no method for replacing or retrieving a component. The parts are created with their owner and share its lifecycle.
- **The disk size is a computer-level constant.** Keeping that default near the construction logic makes it clear that the disk is an implementation choice made by `Computer`, not a dependency supplied by the workshop.
- **Each part formats its own description.** `Computer.describe` only joins those three results, so responsibility for CPU wording stays with `Cpu`, RAM wording with `Ram`, and disk wording with `Disk`.
- **Scrapping is one removal.** `ComputerWorkshop` stores computers by id, and scrapping removes one entry from that ownership map. No separate part cleanup is needed because no other object holds those parts.
- **Ids are never reused.** The next-id counter only increases. A scrapped id therefore remains unavailable, and a later build receives a fresh id rather than taking the old computer's place.

**Who owns what?** In C++ both ownership layers are explicit: the workshop owns computers with smart pointers, while each `Computer` stores its parts directly by value. In Java the same boundary comes from creating the parts inside the constructor and never handing them out.

> This is composition as in [Relations §3](../../oop/relations/docs/03-composition.md), here in **two layers**. Compare with [Design Slide Deck](../slidedeck/Solution.md): a deck's slides come and go while the deck lives, and their numbers are positions that close up. A computer's three parts are fixed at construction, and workshop ids are permanent.

## Code
[`code/ComputerWorkshop.java`](code/ComputerWorkshop.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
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
```

## Test it
[`code/ComputerWorkshopTest.java`](code/ComputerWorkshopTest.java) replays both examples and covers:
- each part describing itself, and a computer joining the three descriptions
- the smallest and largest specs the constraints allow
- scrapping: parts going with the computer, other computers untouched, ids never reused
- the part count always being three times the computer count
- the design rules from the grading criteria, including every computer having its own three part objects

```bash
practice/test.sh computerworkshop
```
