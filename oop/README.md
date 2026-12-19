# OOP in Java

Each topic is a self-contained **Java package** with its own notes (`README.md` plus a `docs/` folder) and runnable code in a `code/` folder.
Work through them in order:

| # | Topic | Package / folder | Status |
|---|-------|------------------|--------|
| 1 | [Building blocks](buildingblocks/README.md): class & object, constructors, access modifiers, interface, abstract class | `buildingblocks` | ✅ done |
| 2 | [Four pillars](pillars/README.md): encapsulation, abstraction, inheritance, polymorphism | `pillars` | ✅ done |
| 3 | [Class relations](relations/README.md): association, aggregation, composition, dependency, realization, UML class diagrams | `relations` | ✅ done  |

## Conventions
- **Every topic has the same layout:** `README.md` (start here: the scenario, the lesson list and how to run it), a `docs/` folder with one file per lesson, and the Java code in `code/`.
  ```
  <topic>/
  ├── README.md
  ├── docs/01-....md, 02-....md, ...
  └── code/*.java
  ```
- **`oop/` is the source root.** A file in `oop/<topic>/code/` starts with `package <topic>.code;`, and a file in `oop/<topic>/code/sub/` starts with `package <topic>.code.sub;`.
- Folder names must be valid Java identifiers: lowercase, with no hyphens and no leading digits. This table keeps the reading order.
- **Topics never import from each other.** If a later topic needs an `Account`, it gets its own copy (`pillars.code.Account`), so changing one lesson can't break another.

## Compile & run (always from inside `oop/`)
```bash
javac -d out <topic>/code/*.java && java -cp out <topic>.code.<MainClass>

# e.g.
javac -d out buildingblocks/code/*.java && java -cp out buildingblocks.code.BankApp
```
Compiled classes go to `oop/out/`, which is git-ignored.
