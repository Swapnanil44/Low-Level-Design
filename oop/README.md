# OOP in Java

Each topic is a self-contained **Java package** with its own notes (`README.md`) and runnable code.
Work through them in order:

| # | Topic | Package / folder | Status |
|---|-------|------------------|--------|
| 1 | [Building blocks](buildingblocks/README.md): class & object, constructors, access modifiers, interface, abstract class | `buildingblocks` | ✅ done |
| 2 | Four pillars: encapsulation, abstraction, inheritance, polymorphism | `pillars` | ⏳ next |
| 3 | Class relations: association, aggregation, composition, dependency | `relations` | ⏳ |

## Conventions
- **`oop/` is the source root.** A file in `oop/<topic>/` starts with `package <topic>;`, and a file in `oop/<topic>/sub/` starts with `package <topic>.sub;`.
- Folder names must be valid Java identifiers: lowercase, with no hyphens and no leading digits. This table keeps the reading order.
- **Topics never import from each other.** If a later topic needs an `Account`, it gets its own copy (`pillars.Account`), so changing one lesson can't break another.

## Compile & run (always from inside `oop/`)
```bash
javac -d out <topic>/*.java && java -cp out <topic>.<MainClass>

# e.g.
javac -d out buildingblocks/*.java && java -cp out buildingblocks.BankApp
```
Compiled classes go to `oop/out/`, which is git-ignored.
