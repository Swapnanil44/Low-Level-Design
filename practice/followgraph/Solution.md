# Design Follow Graph: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
Following is **one relationship with two views**. When Ada follows Bob, Ada's following collection gains Bob and Bob's followers collection gains Ada. These are not separate relationships; they are two representations of the same directional link.

The design must keep those views **synchronized**. A successful follow updates both, a successful unfollow removes both, and a rejected operation changes neither.

## One relationship, two views
| After `follow("ada", "bob")` | Contains |
|---|---|
| `following("ada")` | `"bob"` |
| `followers("bob")` | `"ada"` |
| `following("bob")` | Nothing |
| `followers("ada")` | Nothing |

The last two rows capture the **directional** nature of the relationship. The reverse view of Ada following Bob is Bob being followed by Ada, not Bob following Ada.

A follow is rejected when either user is unknown, both names resolve to the same user, or the relationship already exists. Each case returns `false` **before either collection is modified**.

```mermaid
classDiagram
    class User {
        -String name
        -List~User~ following
        -List~User~ followers
        +name() String
        +following() List~User~
        +followers() List~User~
        +startFollowing(User other) boolean
        +stopFollowing(User other) boolean
    }
    class FollowGraph {
        -List~User~ users
        +addUser(String name) boolean
        +follow(String followerName, String targetName) boolean
        +unfollow(String followerName, String targetName) boolean
        +following(String name) String[]
        +followers(String name) String[]
        +isFollowing(String followerName, String targetName) boolean
    }
    FollowGraph *-- "*" User : users
    User "*" --> "*" User : follows
```

The self-referencing arrow shows a **many-to-many association** where both endpoints have the same type: each `User` can follow many users and be followed by many users.

## Designing the relationship
- **`startFollowing` writes both sides.** `User` stores its name and two collections of `User` references. `startFollowing` first checks whether the target is already present. If not, it adds the target to its own `following` collection and adds itself to the target's `followers` collection.
- **One method protects the invariant.** If `FollowGraph` or its caller had to update the two collections separately, another code path could easily perform only half of the operation.
- **`stopFollowing` mirrors it.** It verifies that the relationship exists, then removes the corresponding reference from both collections. If the target is absent, it returns `false` without changing either user.
- **Each check lives where its data is.** The provided graph handles name lookup and rejects unknown users or self-follows before delegating. Duplicate and missing-relationship checks remain on `User`, because they depend on that user's current associations.
- **Unfollowing removes only a link.** Both users remain registered and retain every other relationship, which distinguishes association from ownership.
- **Order is kept, and lists are read-only.** The collections preserve insertion order and are never sorted. `following()` and `followers()` return read-only views, so callers can't bypass `startFollowing` and `stopFollowing` and break the invariant.

**Reaching into the other user.** `other.followers.add(this)` compiles although `followers` is `private`, because Java's `private` is per **class**, not per object: code inside `User` can use the private fields of any `User`. That lets one method update both ends without adding an `addFollower` method that others could call on its own.

**Who owns what?** In C++, the graph owns users through smart pointers while the relationship collections store non-owning pointers. Those pointers describe associations; they do not control user lifetimes.

> This is the "two-way trap" from [Relations §1](../../oop/relations/docs/01-association.md): **change both ends in one method**, as `Order.assign` does. Compare with [Design Course Registry](../courseregistry/Solution.md) and [Design Team Directory](../teamdirectory/Solution.md), which store the link once and scan for the reverse view. Here both directions are stored, so each user can answer both questions and report followers in the order they arrived. The price is an invariant that has to be protected.

## Code
[`code/FollowGraph.java`](code/FollowGraph.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
class User {
    private final String name;
    private final List<User> following = new ArrayList<>();
    private final List<User> followers = new ArrayList<>();

    User(String name) {
        this.name = name;
    }

    String name() {
        return name;
    }

    List<User> following() {
        return Collections.unmodifiableList(following);
    }

    List<User> followers() {
        return Collections.unmodifiableList(followers);
    }

    boolean startFollowing(User other) {
        if (following.contains(other)) {
            return false;
        }
        following.add(other);
        other.followers.add(this);
        return true;
    }

    boolean stopFollowing(User other) {
        if (!following.contains(other)) {
            return false;
        }
        following.remove(other);
        other.followers.remove(this);
        return true;
    }
}

class FollowGraph {
    private final List<User> users = new ArrayList<>();

    public FollowGraph() {
    }

    private User find(String name) {
        for (User user : users) {
            if (user.name().equals(name)) {
                return user;
            }
        }
        return null;
    }

    private String[] names(List<User> users) {
        String[] names = new String[users.size()];
        for (int i = 0; i < users.size(); i++) {
            names[i] = users.get(i).name();
        }
        return names;
    }

    public boolean addUser(String name) {
        if (find(name) != null) {
            return false;
        }
        users.add(new User(name));
        return true;
    }

    public boolean follow(String followerName, String targetName) {
        User follower = find(followerName);
        User target = find(targetName);
        if (follower == null || target == null || follower == target) {
            return false;
        }
        return follower.startFollowing(target);
    }

    public boolean unfollow(String followerName, String targetName) {
        User follower = find(followerName);
        User target = find(targetName);
        if (follower == null || target == null) {
            return false;
        }
        return follower.stopFollowing(target);
    }

    public String[] following(String name) {
        User user = find(name);
        return user == null ? new String[0] : names(user.following());
    }

    public String[] followers(String name) {
        User user = find(name);
        return user == null ? new String[0] : names(user.followers());
    }

    public boolean isFollowing(String followerName, String targetName) {
        User follower = find(followerName);
        User target = find(targetName);
        return follower != null && target != null && follower.following().contains(target);
    }
}
```

## Test it
[`code/FollowGraphTest.java`](code/FollowGraphTest.java) replays both examples and covers:
- `User` on its own: one call updating both sides, refused repeats, and lists callers can't change
- direction: a follow is not mutual, and mutual follows are two separate links
- refused calls (unknown names, self-follows, repeats, missing follows) changing nothing
- both lists in the order the follows were made, including after an unfollow and a new follow
- the two views agreeing for every pair of users after a long mix of follows and unfollows
- the design rules from the grading criteria

```bash
practice/test.sh followgraph
```
