package my.edu.um.adwise.exception;

/**
 * Thrown when the username or password is wrong.
 * Owner: C
 */
public class InvalidLoginException extends AdWiseException {
    public InvalidLoginException(String message) {
        super(message);
    }
}
