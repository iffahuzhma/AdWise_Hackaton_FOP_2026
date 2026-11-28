package my.edu.um.adwise.exception;

/**
 * Parent of every custom exception in AdWise.
 * The GUI catches this one type and shows getMessage() in an alert,
 * so each subclass only needs a clear, user-facing message.
 * Owner: C
 */
public class AdWiseException extends Exception {
    public AdWiseException(String message) {
        super(message);
    }
}
