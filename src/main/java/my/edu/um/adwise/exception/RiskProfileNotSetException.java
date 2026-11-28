package my.edu.um.adwise.exception;

/**
 * Rule 2: thrown when an investor builds a portfolio before taking the risk quiz.
 * Owner: C
 */
public class RiskProfileNotSetException extends AdWiseException {
    public RiskProfileNotSetException(String message) {
        super(message);
    }
}
