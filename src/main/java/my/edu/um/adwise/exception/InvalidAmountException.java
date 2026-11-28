package my.edu.um.adwise.exception;

/**
 * Rule 3: thrown when an amount is under RM100, not a number, or more than the cash balance.
 * Owner: C
 */
public class InvalidAmountException extends AdWiseException {
    public InvalidAmountException(String message) {
        super(message);
    }
}
