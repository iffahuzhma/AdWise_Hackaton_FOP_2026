package my.edu.um.adwise.io;

/**
 * Writes numbers for the data files by hand, always with a "." and plain digits.
 *
 * Why not String.format("%.2f", x)? It follows the computer's language setting:
 * on a German or Indonesian laptop it writes 9545,00, Double.parseDouble cannot
 * read that back, and the whole line is skipped at the next start-up.
 * Owner: C
 */
public class FileFormat {

    /** Money with exactly two decimals: 9545.5 becomes "9545.50". */
    public static String money(double x) {
        long cents = Math.round(x * 100);
        String sign = cents < 0 ? "-" : "";
        cents = Math.abs(cents);
        long ringgit = cents / 100;
        long sen = cents % 100;
        return sign + ringgit + "." + (sen < 10 ? "0" : "") + sen;
    }

    /** An id such as u007: the prefix, then the number padded with zeros to the given width. */
    public static String id(String prefix, int number, int width) {
        String digits = "" + number;
        while (digits.length() < width) digits = "0" + digits;
        return prefix + digits;
    }
}
