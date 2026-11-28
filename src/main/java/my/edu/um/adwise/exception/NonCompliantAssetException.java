package my.edu.um.adwise.exception;

/**
 * Rule 6: thrown when a non-compliant asset is added while Shariah-only mode is on.
 * Owner: C
 */
public class NonCompliantAssetException extends AdWiseException {
    public NonCompliantAssetException(String message) {
        super(message);
    }
}
