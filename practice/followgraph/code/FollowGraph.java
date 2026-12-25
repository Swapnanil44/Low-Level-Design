package followgraph.code;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
