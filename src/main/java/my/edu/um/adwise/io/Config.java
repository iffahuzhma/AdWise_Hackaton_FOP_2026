package my.edu.um.adwise.io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Reads data/config.txt (key=value lines) into two parallel arrays.
 * A missing file is fine: every get() has a default.
 * Owner: C
 */
public class Config {
    private final String[] keys = new String[32];
    private final String[] values = new String[32];
    private int count = 0;

    public Config(String path) {
        try (BufferedReader in = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = in.readLine()) != null && count < keys.length) {
                line = line.trim();
                int eq = line.indexOf('=');
                if (line.isEmpty() || line.startsWith("#") || eq < 0) continue;
                keys[count] = line.substring(0, eq).trim();
                values[count] = line.substring(eq + 1).trim();
                count++;
            }
        } catch (IOException e) {
            // No config.txt: run with defaults and the rule-based explainer.
        }
    }

    public String get(String key, String fallback) {
        for (int i = 0; i < count; i++)
            if (keys[i].equals(key) && !values[i].isEmpty()) return values[i];
        return fallback;
    }

    public int getInt(String key, int fallback) {
        try { return Integer.parseInt(get(key, "" + fallback)); }
        catch (NumberFormatException e) { return fallback; }
    }

    public double getDouble(String key, double fallback) {
        try { return Double.parseDouble(get(key, "" + fallback)); }
        catch (NumberFormatException e) { return fallback; }
    }
}
