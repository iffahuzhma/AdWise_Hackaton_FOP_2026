package my.edu.um.adwise.exception;

/**
 * Rule 7: thrown when volatility or equity share exceeds the profile limit, or when no portfolio can fit the limits.
 * Owner: C
 */
public class RiskLimitExceededException extends AdWiseException {
    public RiskLimitExceededException(String message) {
        super(message);
    }
}
