package my.edu.um.adwise.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import my.edu.um.adwise.exception.DuplicateUserException;
import my.edu.um.adwise.exception.InvalidInputException;
import my.edu.um.adwise.exception.InvalidLoginException;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.User;
import my.edu.um.adwise.store.UserStore;

/** Register and log in (rule 1). Passwords are stored as SHA-256 hashes. Owner: B */
public class AuthService {
    public static final int MIN_PASSWORD = 6;

    private final UserStore users;

    public AuthService(UserStore users) {
        this.users = users;
    }

    public Investor register(String username, String password)
            throws DuplicateUserException, InvalidInputException {
        username = username == null ? "" : username.trim();
        if (username.isEmpty() || username.contains("|"))
            throw new InvalidInputException("Choose a username without the | character.");
        if (password == null || password.length() < MIN_PASSWORD)
            throw new InvalidInputException("Passwords need at least " + MIN_PASSWORD + " characters.");
        if (users.findByUsername(username) != null)
            throw new DuplicateUserException("The username \"" + username + "\" is already taken.");

        Investor inv = new Investor(users.nextInvestorId(), username, hash(password),
                null, true, 0, Investor.STARTING_CASH);
        users.add(inv);
        return inv;
    }

    public User login(String username, String password) throws InvalidLoginException {
        User u = users.findByUsername(username == null ? "" : username.trim());
        if (u == null || password == null || !u.getPasswordHash().equals(hash(password)))
            throw new InvalidLoginException("Wrong username or password.");
        return u;
    }

    /** SHA-256 as 64 lowercase hex characters. */
    public static String hash(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8));
            String hex = "";
            for (int i = 0; i < digest.length; i++) hex += String.format("%02x", digest[i]);
            return hex;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is missing from this Java install", e);
        }
    }
}
