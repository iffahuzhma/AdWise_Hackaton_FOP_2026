package my.edu.um.adwise.exception;

/**
 * Rule 8: thrown when an asset has fewer than 13 monthly prices or is inactive.
 * Owner: C
 */
public class InsufficientDataException extends AdWiseException {
    public InsufficientDataException(String message) {
        super(message);
    }
}
