package my.edu.um.adwise.quant;

/**
 * Seeded random number generator (Park-Miller, 1988), written by hand so the
 * backend needs no java.util.Random and the same seed always gives the same portfolio.
 * Owner: B
 */
public class Rng {
    private static final long MOD = 2147483647L;   // 2^31 - 1
    private static final long MULT = 16807L;
    private long state;

    public Rng(long seed) {
        state = seed % MOD;
        if (state <= 0) state += MOD - 1;
    }

    /** A number strictly between 0 and 1, so Math.log(nextDouble()) is always safe. */
    public double nextDouble() {
        state = (state * MULT) % MOD;
        return state / (double) MOD;
    }
}
