# Design Computer Workshop

**Difficulty:** Easy · **Topics:** composition, ownership, parts created by the whole, derived state

Design a `ComputerWorkshop` that **builds and scraps computers**. Every computer **creates and owns** exactly three parts: a **CPU**, a **RAM** module, and a **512 GB disk**.

The provided `ComputerWorkshop` class supports these operations:

| Member | Behaviour |
|---|---|
| `ComputerWorkshop()` | Creates a workshop holding no computers. |
| `int build(String cpuModel, int cores, int ramGb)` | Assembles a computer from those specs and returns the id it was stored at. Every computer also gets a **512 GB disk**, which no argument describes. |
| `int computerCount()` | Returns how many computers exist. |
| `int partCount()` | Returns how many parts exist across all computers. Each computer has **exactly three**. |
| `String describe(int id)` | Returns `"CPU: <model> (<cores> cores) \| RAM: <ramGb> GB \| Disk: 512 GB"`, or `"SCRAPPED"` when no computer has that id. |
| `boolean scrap(int id)` | Destroys that computer and returns `true`, or returns `false` when no computer has that id. **Its parts go with it.** |

Ids are assigned in build order starting at 0 and are **never reused**. Scrapping a computer removes its three parts with it, because those parts have no independent lifecycle.

**Your task** is to implement `Cpu`, `Ram`, `Disk`, and `Computer` as expected by the provided workshop. Do not modify `ComputerWorkshop`. Each part should **describe itself**, and `Computer` must **construct its own parts** from the supplied specifications rather than receive prebuilt components.

## Examples

### Example 1
```
Input:
operations = ["ComputerWorkshop","build","computerCount","partCount","describe"]
args       = [[],["i7",8,16],[],[],[0]]

Output:
[null,0,1,3,"CPU: i7 (8 cores) | RAM: 16 GB | Disk: 512 GB"]
```
**Explanation:** Building the computer creates its CPU and RAM from the supplied specifications and adds the default 512 GB disk. The computer combines the three part descriptions.

### Example 2
```
Input:
operations = ["ComputerWorkshop","build","build","partCount","scrap","partCount","computerCount"]
args       = [[],["i5",4,8],["i9",16,64],[],[0],[],[]]

Output:
[null,0,1,6,true,3,1]
```
**Explanation:** Two computers own six parts in total. Scrapping computer 0 removes that computer and its three parts, leaving one computer with three parts.

## Constraints
- `1 <= cpuModel.length <= 20`
- `1 <= cores <= 128` and `1 <= ramGb <= 1024`
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Composition modelling** | A computer creates its own CPU, RAM and disk inside its constructor from the specs it was given, and there is no way to supply, replace or retrieve a part from outside. | (heavily) Parts are passed into the computer, or the workshop creates them and hands them over. |
| **Parts die with the whole** | Scrapping a computer removes its parts along with it, so the part count always equals three times the computer count. | Scrapped parts survive, the part count is tracked in its own field, or a scrapped computer still describes itself. |
| **Structure and naming** | There are separate part types each describing themselves, a computer that assembles their descriptions, and an unknown id is handled deliberately. | The description is built entirely inside the computer or workshop, or it prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define Cpu with a model, a core count, and describe().
// Define Ram and Disk with a size in gigabytes and describe().
//
// Define Computer with a constructor that accepts cpuModel, cores, and ramGb.
// It must create its own Cpu, Ram, and 512 GB Disk, and expose describe().
// ComputerWorkshop is provided. Do not modify it.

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

/**
 * Your ComputerWorkshop object will be instantiated and called as such:
 * ComputerWorkshop obj = new ComputerWorkshop();
 * int param_1 = obj.build(cpuModel, cores, ramGb);
 * int param_2 = obj.computerCount();
 * int param_3 = obj.partCount();
 * String param_4 = obj.describe(id);
 * boolean param_5 = obj.scrap(id);
 */
```

---
## Check your answer
Put your code in [`code/ComputerWorkshop.java`](code/ComputerWorkshop.java). Keep its first lines, `package computerworkshop.code;` and the `java.util` imports that the judge adds for you, and write `Cpu`, `Ram`, `Disk` and `Computer` above `ComputerWorkshop` in the same file. Then run:
```bash
practice/test.sh computerworkshop
```
Try it yourself first, then compare with the [solution](Solution.md).
