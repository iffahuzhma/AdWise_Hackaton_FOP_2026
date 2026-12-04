package my.edu.um.adwise.io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Two live rates from Bank Negara Malaysia's free Open API (no key needed):
 *   - the OPR (Overnight Policy Rate), used as the risk-free return in the Sharpe ratio
 *   - the Kijang Emas gold coin price, used to work out the zakat nisab (85 g of gold)
 *
 * Each rate is taken from the first of these that works:
 *   1. BNM's API, at start-up (skipped if config.txt says LIVE_RATES=false)
 *   2. data/rates.txt, the copy saved after the last successful fetch
 *   3. config.txt (RISK_FREE, NISAB)
 *   4. a built-in default
 * So the app still runs offline, and says on screen where each number came from.
 * Owner: B
 */
public class MarketRates {
    public static final String OPR_URL = "https://api.bnm.gov.my/public/opr";
    public static final String GOLD_URL = "https://api.bnm.gov.my/public/kijang-emas";
    public static final double GRAMS_PER_OUNCE = 31.1034768;   // a troy ounce
    public static final double NISAB_GRAMS = 85;

    // where a rate came from
    public static final String LIVE = "live";
    public static final String SAVED = "saved";
    public static final String CONFIG = "config";

    private double oprPercent;           // e.g. 2.75
    private String oprDate = "";         // the date BNM set it
    private String oprFrom;

    private double goldPerOunce;         // Kijang Emas 1 oz buying price, RM
    private String goldDate = "";
    private String goldFrom;

    private final String nisabNote;      // label for a nisab taken from config.txt

    private MarketRates(Config config) {
        oprPercent = config.getDouble("RISK_FREE", 0.03) * 100;
        oprFrom = CONFIG;
        goldPerOunce = config.getDouble("NISAB", 38748) / NISAB_GRAMS * GRAMS_PER_OUNCE;
        goldFrom = CONFIG;
        nisabNote = config.get("NISAB_SOURCE", "Lembaga Zakat Selangor, July-December 2026");
    }

    /** Loads the rates in the order above, and saves any fresh ones to rates.txt. */
    public static MarketRates load(String dataDir, Config config) {
        MarketRates r = new MarketRates(config);
        String file = dataDir + "/rates.txt";
        r.readSaved(file);

        if (!config.get("LIVE_RATES", "true").equalsIgnoreCase("false")) {
            boolean changed = false;
            try {
                String json = fetch(OPR_URL);
                r.oprPercent = numberAfter(json, "\"new_opr_level\":");
                r.oprDate = textAfter(json, "\"date\":\"");
                r.oprFrom = LIVE;
                changed = true;
            } catch (IOException | RuntimeException e) {
                System.err.println("Could not fetch the OPR from BNM: " + e.getMessage());
            }
            try {
                String json = fetch(GOLD_URL);
                String oneOunce = json.substring(json.indexOf("\"one_oz\""));
                r.goldPerOunce = numberAfter(oneOunce, "\"buying\":");
                r.goldDate = textAfter(json, "\"effective_date\":\"");
                r.goldFrom = LIVE;
                changed = true;
            } catch (IOException | RuntimeException e) {
                System.err.println("Could not fetch the gold price from BNM: " + e.getMessage());
            }
            if (changed) r.save(file);
        }
        return r;
    }

    // ---------------- what the rest of the app uses ----------------

    /** The risk-free return as a fraction: 2.75% is 0.0275. */
    public double riskFree() { return oprPercent / 100; }

    /** The nisab in RM: the price of 85 g of gold. */
    public double nisab() { return goldPerOunce / GRAMS_PER_OUNCE * NISAB_GRAMS; }

    public double goldPerGram() { return goldPerOunce / GRAMS_PER_OUNCE; }

    public String oprFrom() { return oprFrom; }
    public String goldFrom() { return goldFrom; }

    /** For the screen, e.g. "BNM's OPR of 2.75% (set 2026-11-05)". */
    public String riskFreeLabel() {
        String rate = String.format("%.2f%%", oprPercent);
        if (oprFrom.equals(CONFIG)) return "the default " + rate + " (BNM's OPR could not be loaded)";
        String label = "BNM's OPR of " + rate + " (set " + oprDate + ")";
        return oprFrom.equals(SAVED) ? label + ", saved copy: offline" : label;
    }

    /** For the screen, e.g. "85 g of gold at BNM's Kijang Emas buying price on 2026-12-04". */
    public String nisabLabel() {
        if (goldFrom.equals(CONFIG)) return nisabNote;
        String label = "85 g of gold at BNM's Kijang Emas buying price on " + goldDate
                + String.format(" (RM %.2f a gram)", goldPerGram());
        return goldFrom.equals(SAVED) ? label + ", saved copy: offline" : label;
    }

    // ---------------- rates.txt ----------------

    /** Lines: OPR|2.75|2026-11-05 and GOLD|15882|2026-12-04 (RM per ounce). */
    private void readSaved(String file) {
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                String[] f = line.trim().split("\\|");
                if (f.length < 3 || f[0].startsWith("#")) continue;
                try {
                    double v = Double.parseDouble(f[1]);
                    if (f[0].equals("OPR") && v > 0 && v < 20) {
                        oprPercent = v;
                        oprDate = f[2];
                        oprFrom = SAVED;
                    } else if (f[0].equals("GOLD") && v > 0) {
                        goldPerOunce = v;
                        goldDate = f[2];
                        goldFrom = SAVED;
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Skipped bad line in rates.txt: " + line);
                }
            }
        } catch (IOException e) {
            // no rates.txt yet: keep the config or default values
        }
    }

    private void save(String file) {
        try (PrintWriter out = new PrintWriter(file)) {
            out.println("# Saved from Bank Negara Malaysia's Open API; used when the app is offline.");
            out.println("# OPR|percent|date set    GOLD|Kijang Emas 1 oz buying price in RM|date");
            if (!oprFrom.equals(CONFIG)) out.println("OPR|" + oprPercent + "|" + oprDate);
            if (!goldFrom.equals(CONFIG)) out.println("GOLD|" + goldPerOunce + "|" + goldDate);
        } catch (IOException e) {
            System.err.println("Could not save rates.txt: " + e.getMessage());
        }
    }

    // ---------------- talking to BNM ----------------

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3)).build();

    /** GETs a BNM URL. BNM answers 400 unless the Accept header names its API version. */
    private static String fetch(String url) throws IOException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/vnd.BNM.API.v1+json")
                .GET().build();
        try {
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200)
                throw new IOException("BNM returned HTTP " + res.statusCode());
            return res.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted");
        }
    }

    // ---------------- reading the JSON reply by hand ----------------
    // BNM's replies are small, e.g. {"data":{"date":"2026-11-05","new_opr_level":2.75}},
    // so finding a key and reading what follows is enough: no JSON library needed.

    /** The number right after key, e.g. 2.75 after "new_opr_level":. */
    public static double numberAfter(String json, String key) {
        int start = json.indexOf(key);
        if (start < 0) throw new IllegalArgumentException("no " + key + " in the reply");
        start += key.length();
        int end = start;
        while (end < json.length() && "0123456789.-".indexOf(json.charAt(end)) >= 0) end++;
        return Double.parseDouble(json.substring(start, end));
    }

    /** The text between key and the next quote, e.g. 2026-11-05 after "date":". */
    public static String textAfter(String json, String key) {
        int start = json.indexOf(key);
        if (start < 0) throw new IllegalArgumentException("no " + key + " in the reply");
        start += key.length();
        return json.substring(start, json.indexOf('"', start));
    }
}
