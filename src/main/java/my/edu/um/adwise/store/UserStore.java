package my.edu.um.adwise.store;

import my.edu.um.adwise.io.FileFormat;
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

    /**
     * Next free id such as u007: one more than the highest investor number so far.
     * (Counting users instead could repeat an id if a line of users.txt was skipped,
     * and the new investor would then be handed someone else's portfolio.)
     */
    public String nextInvestorId() {
        int highest = 0;
        for (int i = 0; i < userCount; i++) {
            String id = users[i].getId();
            if (!id.startsWith("u")) continue;          // a001 is an admin
            try {
                int number = Integer.parseInt(id.substring(1));
                if (number > highest) highest = number;
            } catch (NumberFormatException e) {
                // not a number after the u: ignore this id
            }
        }
        return FileFormat.id("u", highest + 1, 3);
    }

    public int count() { return userCount; }
    public User get(int i) { return users[i]; }
}
