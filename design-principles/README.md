# Design Principles

Guidelines for writing code that is easy to understand, change and extend. Each principle has its own lesson: the problem it solves, the fix in Java, when it can go wrong, and how to use it in LLD interviews.

New to classes and interfaces? Start with [oop/](../oop/README.md) first.

## Topics
| # | Principle | In one line | Example used |
|---|-----------|-------------|--------------|
| 1 | [DRY](dry.md): Don't Repeat Yourself | Keep each business rule in one place | Movie ticket booking |
| 2 | [KISS](kiss.md): Keep It Simple Stupid | Choose the simplest design that meets the requirements | Tic-Tac-Toe |
| 3 | [YAGNI](yagni.md): You Aren't Gonna Need It | Build what's required today, not what might be needed later | Task management system |
| 4 | [Law of Demeter](law-of-demeter.md): Principle of Least Knowledge | Talk only to your immediate collaborators, not to their internals | Movie ticket booking |

## Conventions
- **One file per principle**, named after it in lowercase (`dry.md`, `kiss.md`, `law-of-demeter.md`).
- **A new principle gets a row** in the table above, and a link in the [root README](../README.md).
- **The code lives inside the lesson.** There is no `code/` folder here.

## Run the code
The "Applying ... to Our Design" section of each lesson has a complete program. Save each of its files under the name in its heading, all in one empty folder, then run this from that folder:
```bash
javac -d out *.java && java -cp out Main
```
The other snippets are fragments that illustrate a point, so they don't compile on their own.
