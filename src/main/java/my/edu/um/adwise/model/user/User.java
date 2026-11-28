package my.edu.um.adwise.model.user;

/**
 * Abstract parent of Investor and Admin.
 * Polymorphism: the GUI calls getMenu() and canAccess() without checking the type.
 * Owner: B
 */
public abstract class User {
    protected final String id;
    protected final String username;
    protected final String passwordHash;

    protected User(String id, String username, String passwordHash) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }

    /** Screens shown in this user's sidebar, in order. */
    public abstract Screen[] getMenu();

    /** Whether this user may open the given screen. */
    public abstract boolean canAccess(Screen screen);

    /** One line of users.txt. */
    public abstract String toFileLine();
}
