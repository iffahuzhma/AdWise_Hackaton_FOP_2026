package my.edu.um.adwise.exception;

/**
 * Rule 1: thrown when someone registers a username that is already taken.
 * Owner: C
 */
public class DuplicateUserException extends AdWiseException {
    public DuplicateUserException(String message) {
        super(message);
    }
}
