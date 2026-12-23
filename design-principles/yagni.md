# You Aren't Gonna Need It (YAGNI) Principle

In this lesson, we'll explore the **You Aren't Gonna Need It** principle, commonly known as **YAGNI**, an important principle of software design.

We'll understand what YAGNI means, why building features for hypothetical future requirements can create problems, and how to apply this principle effectively in low-level design interviews.

---

## 1. Understanding the Problem
Imagine you're designing a task management system, similar to a simple to-do application.

The requirements are straightforward. Users should be able to:

- Create tasks.
- Edit task details.
- Mark tasks as completed.
- View their tasks.

Now, while designing the system, you start thinking about features that might be needed in the future.

- What if users want recurring tasks that automatically repeat every week?
- What if they want reminders, task dependencies, or the ability to assign tasks to team members?
- What if the application eventually supports complex approval workflows?

To prepare for these possibilities, you introduce a `RecurrenceStrategy` interface, a `ReminderScheduler`, a `WorkflowEngine`, and a flexible permissions framework.

```java
// None of these features are part of the current requirements
interface RecurrenceStrategy {
    LocalDate nextOccurrence(LocalDate lastDueDate);
}

class ReminderScheduler {
    public void schedule(Task task, LocalDateTime remindAt) {
        // Reminder delivery logic
    }
}

class WorkflowEngine {
    public void submitForApproval(Task task, String approverId) {
        // Approval workflow logic
    }
}

interface PermissionPolicy {
    boolean isAllowed(String userId, Task task, String action);
}

class TaskService {
    private final TaskRepository repository;
    private final Map<String, RecurrenceStrategy> recurrenceStrategies;
    private final ReminderScheduler reminderScheduler;
    private final WorkflowEngine workflowEngine;
    private final PermissionPolicy permissionPolicy;

    public TaskService(TaskRepository repository,
                       Map<String, RecurrenceStrategy> recurrenceStrategies,
                       ReminderScheduler reminderScheduler,
                       WorkflowEngine workflowEngine,
                       PermissionPolicy permissionPolicy) {
        this.repository = repository;
        this.recurrenceStrategies = recurrenceStrategies;
        this.reminderScheduler = reminderScheduler;
        this.workflowEngine = workflowEngine;
        this.permissionPolicy = permissionPolicy;
    }
}
```

The design becomes much more complicated.

But there's one problem. None of these features are part of the current requirements.

You've spent time designing and implementing functionality that might never be used.

This is exactly the kind of problem the YAGNI principle helps us avoid.

## 2. What Is YAGNI?
YAGNI stands for **You Aren't Gonna Need It**. The principle comes from Extreme Programming, an agile software development methodology.

Its central idea is simple: **Don't implement functionality just because you think you might need it in the future.**

Instead, focus on the requirements you have today. If a new requirement appears later, you can extend or refactor the system to support it.

Let's understand why implementing features too early can be harmful.

- Every additional feature requires development effort. We need to design it, implement it, test it, and maintain it. If the feature is never used, that effort is wasted.
- Unused functionality still introduces complexity. Additional classes, interfaces, configuration options, and dependencies make the system harder to understand and modify.
- Speculative designs are often based on assumptions that turn out to be incorrect.

For example, we might build a reminder system assuming that every task can have a fixed reminder time.

But when the actual requirement arrives, users might want reminders based on deadlines, recurring schedules, or specific events. Our original implementation might require substantial changes or complete replacement.

By waiting until the requirements are clear, we can make better design decisions.

## 3. Applying YAGNI to Our Design
Let's return to our task management system. Instead of designing for every possible future feature, we'll focus on the current requirements.

We can start with three core classes: `Task`, `TaskService`, and `TaskRepository`.

- The `Task` class represents an individual task. It contains information such as the task ID, title, description, completion status, and owner.
- `TaskService` handles the application's core operations. It allows users to create tasks, update their details, mark them as completed, and retrieve their task lists.
- `TaskRepository` handles storing and retrieving tasks.

```mermaid
classDiagram
    class TaskService {
        +createTask(...) Task
        +updateTask(...) void
        +completeTask(id) void
        +getTasks(owner) List~Task~
    }
    class TaskRepository {
        +save(task) void
        +findById(id) Task
        +findByOwner(owner) List~Task~
    }
    class Task {
        -id: String
        -title: String
        -description: String
        -completed: boolean
        -owner: String
        +updateDetails(...) void
        +markCompleted() void
    }
    TaskService --> TaskRepository
    TaskService ..> Task
    TaskRepository --> Task
```

When a user creates a task, `TaskService` validates the required information, creates a `Task` object, and saves it through `TaskRepository`.

When a user marks a task as completed, `TaskService` retrieves the task, updates its status, and persists the change.

### `TaskService.java`
```java
import java.util.List;

class TaskService {
    private final TaskRepository repository;
    private int nextId = 1;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task createTask(String owner, String title, String description) {
        requireTitle(title);
        Task task = new Task("t" + nextId++, owner, title, description);
        repository.save(task);
        return task;
    }

    public void updateTask(String id, String title, String description) {
        requireTitle(title);
        Task task = getTask(id);
        task.updateDetails(title, description);
        repository.save(task);
    }

    public void completeTask(String id) {
        Task task = getTask(id);
        task.markCompleted();
        repository.save(task);
    }

    public List<Task> getTasks(String owner) {
        return repository.findByOwner(owner);
    }

    private Task getTask(String id) {
        Task task = repository.findById(id);
        if (task == null) {
            throw new IllegalArgumentException("task not found: " + id);
        }
        return task;
    }

    private void requireTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
    }
}
```

### `TaskRepository.java`
```java
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class TaskRepository {
    private final Map<String, Task> tasks = new LinkedHashMap<>();

    public void save(Task task) {
        tasks.put(task.getId(), task);
    }

    public Task findById(String id) {
        return tasks.get(id);
    }

    public List<Task> findByOwner(String owner) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getOwner().equals(owner)) {
                result.add(task);
            }
        }
        return result;
    }
}
```

### `Task.java`
```java
class Task {
    private final String id;
    private String title;
    private String description;
    private boolean completed;
    private final String owner;

    public Task(String id, String owner, String title, String description) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = false;
        this.owner = owner;
    }

    public String getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public void updateDetails(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public void markCompleted() {
        completed = true;
    }

    public String describe() {
        return (completed ? "[x] " : "[ ] ") + id + ": " + title;
    }
}
```

### `Main.java`
```java
public class Main {
    public static void main(String[] args) {
        TaskService service = new TaskService(new TaskRepository());

        Task milk = service.createTask("alice", "Buy milk", "Two litres");
        Task report = service.createTask("alice", "Write report", "Q3 summary");
        service.createTask("bob", "Book flights", "For the offsite");

        service.updateTask(report.getId(), "Write Q3 report", "Due Friday");
        service.completeTask(milk.getId());

        for (Task task : service.getTasks("alice")) {
            System.out.println(task.describe());
        }

        try {
            service.createTask("alice", " ", "No title");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
```

**Output**
```
[x] t1: Buy milk
[ ] t2: Write Q3 report
Rejected: title is required
```

This simple design satisfies our current requirements. We don't need a scheduling engine, notification framework, or complex workflow management system.

We can introduce those components later if the requirements actually demand them.

## 4. Avoiding Unnecessary Abstractions
YAGNI applies not only to features but also to how we structure our code.

For example, suppose our task management system currently supports only two task states: pending and completed.

We could introduce a `TaskState` interface with separate classes for `PendingState` and `CompletedState`. We might also create a `TaskStateFactory` to construct the appropriate state object.

```java
interface TaskState {
    TaskState complete();
    String name();
}

class PendingState implements TaskState {
    public TaskState complete() {
        return new CompletedState();
    }

    public String name() {
        return "pending";
    }
}

class CompletedState implements TaskState {
    public TaskState complete() {
        return this;
    }

    public String name() {
        return "completed";
    }
}

class TaskStateFactory {
    public static TaskState create(String name) {
        if (name.equals("completed")) {
            return new CompletedState();
        }
        return new PendingState();
    }
}

class Task {
    private TaskState state = TaskStateFactory.create("pending");

    public void markCompleted() {
        state = state.complete();
    }
}
```

But if the application only needs to mark tasks as completed, these abstractions don't provide much value. A simple `boolean` completion status field might be sufficient.

```java
class Task {
    private boolean completed;

    public void markCompleted() {
        completed = true;
    }

    public boolean isCompleted() {
        return completed;
    }
}
```

Now, suppose the requirements change. Tasks need to support multiple states, such as To Do, In Progress, In Review, and Completed, with specific rules governing transitions.

At this point, we can introduce a more structured representation of task states and transitions using enums.

```java
enum TaskStatus {
    TODO,
    IN_PROGRESS,
    IN_REVIEW,
    COMPLETED;

    public boolean canMoveTo(TaskStatus next) {
        switch (this) {
            case TODO:
                return next == IN_PROGRESS;
            case IN_PROGRESS:
                return next == IN_REVIEW;
            case IN_REVIEW:
                return next == IN_PROGRESS || next == COMPLETED;
            default:
                return false;
        }
    }
}

class Task {
    private TaskStatus status = TaskStatus.TODO;

    public void moveTo(TaskStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException(status + " cannot move to " + next);
        }
        status = next;
    }
}
```

If the behavior becomes complex enough, the State design pattern might be appropriate.

The important lesson is to introduce abstractions when they solve an actual problem, rather than designing for every possible future variation.

## 5. YAGNI Doesn't Mean Ignoring Good Design
A common misunderstanding is that YAGNI encourages developers to take shortcuts or ignore good engineering practices. That's not the case.

For example, our task management system should still validate user input. It shouldn't allow users to create tasks with invalid required information.

It should also ensure that users can only access or modify tasks they're authorized to manage. We shouldn't ignore these requirements just because implementing them adds complexity.

```java
class TaskService {
    public void updateTask(String taskId, String userId, String title, String description) {
        // Reject invalid required information
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }

        Task task = repository.findById(taskId);
        if (task == null) {
            throw new IllegalArgumentException("task not found: " + taskId);
        }

        // Only the task's owner can modify it
        if (!task.getOwner().equals(userId)) {
            throw new SecurityException(userId + " cannot modify " + taskId);
        }

        task.updateDetails(title, description);
        repository.save(task);
    }
}
```

Similarly, we should handle errors, maintain consistent state, and write meaningful tests. We should also keep classes focused and responsibilities clearly separated.

YAGNI discourages speculative functionality, not necessary engineering work.

In fact, clean code, proper testing, and well-defined responsibilities make it easier to introduce new features when they're actually needed.

## 6. YAGNI vs. KISS
YAGNI is closely related to the [KISS](kiss.md) principle.

- KISS encourages us to choose the simplest reasonable solution that satisfies our requirements.
- YAGNI goes a step further by discouraging functionality and flexibility that we don't currently need.

For our example, KISS encourages us to implement task completion using straightforward logic rather than a complicated state management framework.

YAGNI encourages us not to build reminder scheduling, recurring tasks, or team collaboration until those capabilities are required.

These principles complement each other, but they shouldn't be followed blindly. Good design requires balancing these principles based on the actual problem.

## 7. YAGNI in Low-Level Design Interviews
YAGNI is an important principle to keep in mind during low-level design interviews, where it's easy to overengineer a solution by adding features and abstractions that aren't actually required.

For example:

- When designing a Snake and Ladder game, there's no need to support multiple dice types, custom board configurations, or computer-controlled players if the requirements only specify a standard game.
- And when designing a URL shortener, there's no need to introduce custom analytics dashboards or link expiration policies unless the interviewer asks for them.

```mermaid
flowchart LR
    A["1. Clarify"] --> B["2. Identify"] --> C["3. Design classes"]
```

| Problem | Build now | Leave out until asked |
|---|---|---|
| Snake and Ladder | `Board`, `Game` | Multiple dice types, custom boards, computer-controlled players |
| URL shortener | `ShortUrl`, `UrlService` | Analytics dashboards, link expiration |

In an interview, start by clarifying the requirements and identifying the core functionality. Design the classes and interactions needed to support those requirements.

Avoid adding features or design patterns based on hypothetical future needs.

If the interviewer introduces a new requirement, explain how you would extend or refactor your existing design to accommodate it. This shows that you understand extensibility without overengineering the initial solution.

---

## Key Takeaways
- The YAGNI principle encourages us to avoid implementing functionality based on hypothetical future requirements.
- It helps reduce unnecessary complexity, save development effort, and keep systems easier to understand and maintain.
- Instead of building every possible feature in advance, we focus on current requirements and evolve the design when new needs arise.
- However, YAGNI doesn't mean ignoring correctness, maintainability, or good engineering practices.
- Build what you need today, and extend the design when there's a real reason to do so.
