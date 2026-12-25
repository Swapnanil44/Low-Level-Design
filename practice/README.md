# Practice Problems

Small LLD problems to apply the theory (start with [oop/](../oop/README.md)). Each one has a statement, starter code, an explained solution, and tests that check your answer.

Problems are grouped below by the theory topic they practise. The folders all sit directly in `practice/`, so this file is the only place the grouping is kept.

## OOP Basics
Practice for [Building blocks](../oop/buildingblocks/README.md) and [Four pillars](../oop/pillars/README.md): classes and objects, encapsulation, interfaces, abstract classes, inheritance and polymorphism.

| # | Problem | Difficulty | Topics |
|---|---------|------------|--------|
| 1 | [Design Car](designcar/Problem.md) | Easy | class & object, constructors, object state |
| 2 | [Design Library Book](librarybook/Problem.md) | Easy | encapsulation, object state, state transitions |
| 3 | [Design Traffic Light Controller](trafficlight/Problem.md) | Easy | enums, object state, single source of truth |
| 4 | [Design Plugin Editor](plugineditor/Problem.md) | Easy | interfaces, realization, polymorphism, pipelines |
| 5 | [Design Bank Account](bankaccount/Problem.md) | Easy | encapsulation, invariants, guard clauses |
| 6 | [Design a Temperature Sensor](temperaturesensor/Problem.md) | Easy | encapsulation, validation, defensive copies |
| 7 | [Design a Shape Calculator](shapecalculator/Problem.md) | Medium | abstract classes, polymorphism, shared behaviour on the base class |
| 8 | [Design Payment Methods](paymentmethods/Problem.md) | Medium | inheritance, abstract classes, polymorphism |
| 9 | [Design Notification Center](notificationcenter/Problem.md) | Easy | polymorphism, abstract classes, inheritance |
| 10 | [Design Step Tracker](steptracker/Problem.md) | Easy | derived state, single source of truth, boundary conditions |
| 11 | [Design Order Tracker](ordertracker/Problem.md) | Medium | enums, state machines, single source of truth |
| 12 | [Design an Input Validator](inputvalidator/Problem.md) | Medium | interfaces, polymorphism, per-instance configuration |
| 13 | [Design a Shopping Cart](shoppingcart/Problem.md) | Medium | encapsulation, state transitions, guard clauses, derived state |
| 14 | [Design an Event Exporter](eventexporter/Problem.md) | Medium | abstract classes, template method, polymorphism, open/closed |
| 15 | [Design Subscription Plans](subscriptionplans/Problem.md) | Medium | inheritance, abstract classes, polymorphism, shared behaviour on the base class |
| 16 | [Design a Discount Calculator](discountcalculator/Problem.md) | Medium | polymorphism, abstract classes, inheritance, shared behaviour on the base class |

## Class Relations
Practice for [Class relations](../oop/relations/README.md): association, aggregation, composition, dependency and realization.

| # | Problem | Difficulty | Topics |
|---|---------|------------|--------|
| 1 | [Design Course Registry](courseregistry/Problem.md) | Easy | association, independent lifetimes, object references, single source of truth |
| 2 | [Design Playlist Library](playlistlibrary/Problem.md) | Easy | aggregation, shared references, independent lifetimes, read-only views |
| 3 | [Design Slide Deck](slidedeck/Problem.md) | Easy | composition, ownership, keeping state together, positions vs ids |
| 4 | [Preview a Temporary Alert](temporaryalert/Problem.md) | Easy | dependency, method parameters, temporary locals, stateless classes |
| 5 | [Design Team Directory](teamdirectory/Problem.md) | Medium | aggregation, shared references, independent lifetimes, single source of truth |
| 6 | [Design Computer Workshop](computerworkshop/Problem.md) | Easy | composition, ownership, parts created by the whole, derived state |
| 7 | [Design Follow Graph](followgraph/Problem.md) | Medium | association, self-association, two-way links, invariants |
| 8 | [Design Music Catalog](musiccatalog/Problem.md) | Medium | aggregation, association, shared references, stable ids |
| 9 | [Design a Video Editor](videoeditor/Problem.md) | Medium | nested composition, ownership, derived counts, positions vs ids |

## Conventions
- **Every problem is a folder** with the same layout:
  ```
  <problem>/
  ├── Problem.md     the statement, examples, grading criteria and starter code (start here)
  ├── Solution.md    the solution, explained
  └── code/
      ├── Car.java       the reference solution (overwrite it with your own when practising)
      └── CarTest.java   self-check: the examples, edge cases and the grading criteria
  ```
- **`practice/` is the source root.** A file in `practice/<problem>/code/` starts with `package <problem>.code;`.
- **A new problem gets a row under its topic's heading** above. When a problem starts a new topic (for example design principles), add a `## <Topic>` heading with its own table. Folders stay flat in `practice/`; only this file records the topic.
- Folder names must be valid Java identifiers: lowercase, with no hyphens and no leading digits (`designcar`, not `design-car`).
- The starter code in `Problem.md` has no `package` line, because that's how the online judge expects it. The files in `code/` need it.

- **`testkit/`** holds `Check.java`, the small shared test helper every `*Test.java` uses. It needs no libraries, only the JDK.

## Practising on your own
1. Read the problem's `Problem.md`.
2. Open `code/Car.java` and replace everything **below** the first line, `package designcar.code;`, with the starter code. Keep that package line.
3. Solve it, then run the tests (from anywhere):
   ```bash
   practice/test.sh designcar
   ```
   Each check prints `PASS` or `FAIL` with the reason, e.g. `expected 70 but got 30`. The design checks mirror the problem's grading criteria, so a `FAIL` there means the online grader would mark you down even if your outputs are right.
4. Once everything passes, read `Solution.md` and compare your design with it.
5. Get the reference solution back with `git restore practice/designcar/code/Car.java`.

`practice/test.sh` with no problem name runs every problem's tests. Compiled classes go to `practice/out/`, which is git-ignored.
