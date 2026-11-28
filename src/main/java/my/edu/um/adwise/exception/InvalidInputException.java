package my.edu.um.adwise.exception;

/**
 * Rule 1: thrown for bad form input, e.g. a password shorter than 6 characters or an unanswered quiz question.
 * Owner: C
 */
public class InvalidInputException extends AdWiseException {
    public InvalidInputException(String message) {
        super(message);
    }
}
