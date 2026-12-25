# Design Follow Graph

**Difficulty:** Medium · **Topics:** association, self-association, two-way links, invariants

Design a follow graph for a social network. A follow is **directional**: if ada follows bob, Bob gains a follower, but Bob does not automatically follow Ada. Both users must still reflect the **same relationship consistently**.

The provided `FollowGraph` class supports these operations:

| Member | Behaviour |
|---|---|
| `FollowGraph()` | Creates a graph with no users. |
| `boolean addUser(String name)` | Adds a user and returns `true`. A name already present is refused with `false`. |
| `boolean follow(String followerName, String targetName)` | Records that the first user follows the second and returns `true`. It **changes nothing** and returns `false` when either name is unknown, the names refer to the same user, or the relationship already exists. |
| `boolean unfollow(String followerName, String targetName)` | Removes the follow and returns `true`. It **changes nothing** and returns `false` when either name is unknown or the follow does not exist. |
| `String[] following(String name)` | Returns who that user follows, in the order the follows were made. |
| `String[] followers(String name)` | Returns who follows that user, in the order those follows were made. |
| `boolean isFollowing(String followerName, String targetName)` | Returns whether the first follows the second. |

Following and unfollowing only create or remove a **relationship**. Both users continue to exist and retain all their other connections.

**Your task** is to implement the `User` class expected by the provided graph. Do not modify `FollowGraph`. Each user should store **references** to the users they follow and the users who follow them. A single `startFollowing` or `stopFollowing` call must update **both sides** of the relationship.

## Examples

### Example 1
```
Input:
operations = ["FollowGraph","addUser","addUser","follow","following","followers","isFollowing"]
args       = [[],["ada"],["bob"],["ada","bob"],["ada"],["bob"],["ada","bob"]]

Output:
[null,true,true,true,["bob"],["ada"],true]
```
**Explanation:** Ada's following list gains Bob, and Bob's followers list gains Ada. These are two views of the same directional relationship, and one `follow` call updates both.

### Example 2
```
Input:
operations = ["FollowGraph","addUser","follow","follow","following"]
args       = [[],["ada"],["ada","ada"],["ada","ghost"],["ada"]]

Output:
[null,true,false,false,[]]
```
**Explanation:** Ada cannot follow herself, and ghost does not identify a registered user. Both operations return `false` and leave Ada's following list empty.

## Constraints
- `1 <= name.length <= 20`
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Bidirectional consistency** | One call updates both sides so the following and followers lists can never disagree, and unfollowing removes both entries. | (heavily) The caller has to update the second side separately, or only one direction is maintained. |
| **Association modelling** | Users are separate objects holding references to each other, and both users survive a follow being removed. | A user stores the other's name as a string, or the graph is kept as a table outside the users rather than as links between them. |
| **Structure and naming** | Self-follows, unknown names and repeat follows are each refused without changing anything, and lists report insertion order. | A refused call still mutates a list, or it prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define a User class that stores a name plus following and followers
// collections of User references. Expose name(), following(), followers(),
// startFollowing(), and stopFollowing(). Keep both collections consistent.
//
// FollowGraph is provided. Do not modify it.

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

/**
 * Your FollowGraph object will be instantiated and called as such:
 * FollowGraph obj = new FollowGraph();
 * boolean param_1 = obj.addUser(name);
 * boolean param_2 = obj.follow(followerName, targetName);
 * boolean param_3 = obj.unfollow(followerName, targetName);
 * String[] param_4 = obj.following(name);
 * String[] param_5 = obj.followers(name);
 * boolean param_6 = obj.isFollowing(followerName, targetName);
 */
```

---
## Check your answer
Put your code in [`code/FollowGraph.java`](code/FollowGraph.java). Keep its first lines, `package followgraph.code;` and the `java.util` imports that the judge adds for you, and write `User` above `FollowGraph` in the same file. Then run:
```bash
practice/test.sh followgraph
```
Try it yourself first, then compare with the [solution](Solution.md).
