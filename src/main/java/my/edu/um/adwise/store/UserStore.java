package my.edu.um.adwise.store;

import my.edu.um.adwise.model.user.User;

/** All users, in a plain array with a counter. Owner: B */
public class UserStore {
    private User[] users = new User[16];
    private int userCount = 0;

    public void add(User u) {
        if (userCount == users.length) {
            User[] bigger = new User[users.length * 2];
            for (int i = 0; i < userCount; i++) bigger[i] = users[i];
            users = bigger;
        }
        users[userCount++] = u;
    }

    /** Case-insensitive, so "Aisyah" and "aisyah" count as the same name. */
    public User findByUsername(String username) {
        for (int i = 0; i < userCount; i++)
            if (users[i].getUsername().equalsIgnoreCase(username)) return users[i];
        return null;
    }

    /** Next free id such as u007. */
    public String nextInvestorId() {
        return String.format("u%03d", userCount + 1);
    }

    public int count() { return userCount; }
    public User get(int i) { return users[i]; }
}
