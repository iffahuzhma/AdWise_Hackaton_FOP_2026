package my.edu.um.adwise.exception;

/**
 * Rules 4-5: thrown for fewer than 3 holdings, a weight over 40%, a negative weight, or weights not summing to 100%.
 * Owner: C
 */
public class AllocationLimitException extends AdWiseException {
    public AllocationLimitException(String message) {
        super(message);
    }
}
