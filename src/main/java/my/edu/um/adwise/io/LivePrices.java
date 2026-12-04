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
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.asset.PriceSeries;
import my.edu.um.adwise.store.AssetStore;

/**
 * Today's prices, so portfolios are valued at today's market, not last month's.
 * data/quotes.txt says where each asset's price comes from:
 *   YAHOO      a Bursa share or REIT, in RM (Yahoo Finance, e.g. 5347.KL)
 *   YAHOO_USD  a fund priced in US dollars, turned into RM at today's rate
 *   BNM_IMMF   the Islamic money market index, grown to today at Bank Negara's
 *              overnight Islamic interbank rate
 *
 * All quotes are fetched at once, one thread each, and the whole refresh stops
 * after a few seconds. What arrives is saved in data/live.txt; offline, the app
 * uses that saved copy and says so, or else the last monthly close.
 * Yahoo Finance's quote service is free but unofficial, so it may change or stop.
 * Owner: B
 */
public class LivePrices {
    public static final int WAIT_MS = 6000;      // the most a refresh may take
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3)).build();

    private final String dataDir;
    private String[] ids = new String[64];
    private String[] sources = new String[64];
    private String[] symbols = new String[64];
    private int count = 0;

    public LivePrices(String dataDir) {
        this.dataDir = dataDir;
        readQuotes();
    }

    /** Applies the saved copy in live.txt (marked as saved). Call once after loading assets. */
    public void loadSaved(AssetStore assets) {
        try (BufferedReader in = new BufferedReader(new FileReader(dataDir + "/live.txt"))) {
            String line;
            while ((line = in.readLine()) != null) {
                String[] f = line.trim().split("\\|");
                if (f.length < 3 || f[0].startsWith("#")) continue;
                Asset a = assets.findById(f[0]);
                try {
                    double price = Double.parseDouble(f[1]);
                    if (a != null && price > 0) a.setLivePrice(price, f[2], true);
                } catch (NumberFormatException e) {
                    System.err.println("Skipped bad line in live.txt: " + line);
                }
            }
        } catch (IOException e) {
            // no live.txt yet: the monthly closes are used
        }
    }

    /**
     * Fetches every quote at once and applies those that arrive in time.
     * Returns how many assets now have a live price from the internet.
     */
    public int refresh(AssetStore assets) {
        int n = count;
        double[] price = new double[n];
        String[] when = new String[n];
        Thread[] threads = new Thread[n];

        double[] usdRate = new double[1];                // RM per US dollar, fetched once
        Thread fx = new Thread(() -> {
            try { usdRate[0] = yahooQuote("MYR=X")[0]; } catch (IOException | RuntimeException e) { }
        });
        fx.start();

        for (int i = 0; i < n; i++) {
            final int k = i;
            Asset a = assets.findById(ids[k]);
            if (a == null) continue;
            threads[k] = new Thread(() -> {
                try {
                    if (sources[k].equals("YAHOO") || sources[k].equals("YAHOO_USD")) {
                        double[] q = yahooQuote(symbols[k]);          // {price, unix time, offset}
                        price[k] = q[0];
                        when[k] = malaysiaTime((long) q[1]);
                    } else if (sources[k].equals("BNM_IMMF")) {
                        price[k] = moneyMarketToday(a.getPrices());
                        when[k] = malaysiaTime(Instant.now().getEpochSecond());
                    }
                } catch (IOException | RuntimeException e) {
                    price[k] = 0;                                     // stays on the saved or monthly price
                }
            });
            threads[k].start();
        }

        // wait for them all, but never longer than WAIT_MS in total
        long deadline = System.currentTimeMillis() + WAIT_MS;
        waitFor(fx, deadline);
        for (int i = 0; i < n; i++) if (threads[i] != null) waitFor(threads[i], deadline);

        int live = 0;
        for (int i = 0; i < n; i++) {
            if (threads[i] == null || threads[i].isAlive() || price[i] <= 0) continue;   // late or failed
            double p = price[i];
            if (sources[i].equals("YAHOO_USD")) {
                if (fx.isAlive() || usdRate[0] <= 0) continue;           // no rate, no ringgit price
                p = p * usdRate[0];
            }
            assets.findById(ids[i]).setLivePrice(p, when[i], false);
            live++;
        }
        if (live > 0) save(assets);
        return live;
    }

    // ---------------- sources ----------------

    /** {price, unix time of the price, time-zone offset} from Yahoo Finance's chart service. */
    static double[] yahooQuote(String symbol) throws IOException {
        String json = get("https://query1.finance.yahoo.com/v8/finance/chart/" + symbol + "?interval=1d&range=5d",
                "application/json");
        return parseYahoo(json);
    }

    /** Reads regularMarketPrice and regularMarketTime from a Yahoo reply. */
    public static double[] parseYahoo(String json) {
        double price = MarketRates.numberAfter(json, "\"regularMarketPrice\":");
        double time = MarketRates.numberAfter(json, "\"regularMarketTime\":");
        if (price <= 0) throw new IllegalArgumentException("no price");
        return new double[] { price, time };
    }

    /**
     * The money market index today: its last month-end value, grown day by day
     * since then at BNM's overnight Islamic interbank rate (yearly %, over 365 days).
     */
    static double moneyMarketToday(PriceSeries prices) throws IOException {
        String month = prices.latestMonth();                         // e.g. "2026-11"
        LocalDate day = LocalDate.parse(month + "-01").plusMonths(1);   // the first day not yet counted
        LocalDate today = LocalDate.now(ZoneOffset.ofHours(8));
        double value = prices.latest();
        double rate = -1;
        while (!day.isAfter(today)) {
            // one request per month: every business day's rate in that month
            String json = get("https://api.bnm.gov.my/public/islamic-interbank-rate/year/" + day.getYear()
                    + "/month/" + day.getMonthValue(), "application/vnd.BNM.API.v1+json");
            int month0 = day.getMonthValue();
            while (!day.isAfter(today) && day.getMonthValue() == month0) {
                int at = json.indexOf("\"date\":\"" + day + "\"");
                if (at >= 0) rate = MarketRates.numberAfter(json.substring(at), "\"overnight\":");
                if (rate < 0) rate = firstRate(json);                // the month began on a holiday
                value *= 1 + rate / 100 / 365;
                day = day.plusDays(1);
            }
        }
        return value;
    }

    private static double firstRate(String json) {
        return MarketRates.numberAfter(json, "\"overnight\":");
    }

    private static String get(String url, String accept) throws IOException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", accept)
                .header("User-Agent", "Mozilla/5.0")
                .GET().build();
        try {
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) throw new IOException("HTTP " + res.statusCode());
            return res.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted");
        }
    }

    // ---------------- files ----------------

    /** quotes.txt lines: id|source|symbol */
    private void readQuotes() {
        try (BufferedReader in = new BufferedReader(new FileReader(dataDir + "/quotes.txt"))) {
            String line;
            while ((line = in.readLine()) != null && count < ids.length) {
                String[] f = line.trim().split("\\|");
                if (f.length < 3 || f[0].startsWith("#")) continue;
                ids[count] = f[0];
                sources[count] = f[1];
                symbols[count] = f[2];
                count++;
            }
        } catch (IOException e) {
            // no quotes.txt: no live prices, the monthly closes are used
        }
    }

    /** live.txt lines: id|price in RM|when */
    private void save(AssetStore assets) {
        try (PrintWriter out = new PrintWriter(dataDir + "/live.txt")) {
            out.println("# Today's prices, saved after the last refresh; used when the app is offline.");
            out.println("# id|price in RM|when (Malaysia time)");
            for (int i = 0; i < assets.count(); i++) {
                Asset a = assets.get(i);
                if (a.hasLivePrice()) out.println(a.getId() + "|" + a.getLivePrice() + "|" + a.getLiveWhen());
            }
        } catch (IOException e) {
            System.err.println("Could not save live.txt: " + e.getMessage());
        }
    }

    // ---------------- helpers ----------------

    private static void waitFor(Thread t, long deadline) {
        long left = deadline - System.currentTimeMillis();
        if (left <= 0) return;
        try {
            t.join(left);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** "4 Dec 2026, 16:56" in Malaysia time (UTC+8), written by hand so it is the same on every laptop. */
    static String malaysiaTime(long unixSeconds) {
        String[] names = { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec" };
        OffsetDateTime t = Instant.ofEpochSecond(unixSeconds).atOffset(ZoneOffset.ofHours(8));
        return t.getDayOfMonth() + " " + names[t.getMonthValue() - 1] + " " + t.getYear() + ", "
                + (t.getHour() < 10 ? "0" : "") + t.getHour() + ":" + (t.getMinute() < 10 ? "0" : "") + t.getMinute();
    }
}
