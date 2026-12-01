package my.edu.um.adwise.io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.asset.BondFund;
import my.edu.um.adwise.model.asset.MoneyMarketFund;
import my.edu.um.adwise.model.asset.PriceSeries;
import my.edu.um.adwise.model.asset.Reit;
import my.edu.um.adwise.model.asset.Stock;
import my.edu.um.adwise.model.portfolio.Holding;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.portfolio.Transaction;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.model.user.Admin;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.User;
import my.edu.um.adwise.store.AssetStore;
import my.edu.um.adwise.store.PortfolioStore;
import my.edu.um.adwise.store.TransactionStore;
import my.edu.um.adwise.store.UserStore;

/**
 * Loads every data file at start-up and saves after every change.
 * Files are pipe-delimited; lines starting with # are comments.
 * Saving writes a .tmp file first and then renames it, so a crash mid-save
 * never leaves a half-written file.
 * Owner: C
 */
public class FileManager {
    private final String dir;

    public FileManager(String dir) {
        this.dir = dir;
    }

    /** Order matters: prices need assets, portfolios need users and assets. */
    public void loadAll(UserStore users, AssetStore assets,
                        PortfolioStore portfolios, TransactionStore transactions) {
        loadUsers(users);
        loadAssets(assets);
        loadPrices(assets);
        loadPortfolios(portfolios, assets);
        loadTransactions(transactions);
    }

    // ---------- users.txt (worked example: copy this pattern for the others) ----------

    public void loadUsers(UserStore users) {
        String[] lines = readLines("users.txt");
        for (int i = 0; i < lines.length; i++) {
            String[] f = lines[i].split("\\|");
            try {
                if (f[0].equals("ADMIN")) {
                    users.add(new Admin(f[1], f[2], f[3]));
                } else if (f[0].equals("INV")) {
                    users.add(new Investor(f[1], f[2], f[3], RiskProfile.fromName(f[4]),
                            Boolean.parseBoolean(f[5]), Integer.parseInt(f[6]),
                            Double.parseDouble(f[7])));
                }
            } catch (RuntimeException e) {   // bad number or missing field
                System.err.println("Skipped bad line in users.txt: " + lines[i]);
            }
        }
    }

    public void saveUsers(UserStore users) {
        String[] lines = new String[users.count()];
        for (int i = 0; i < users.count(); i++) {
            User u = users.get(i);
            lines[i] = u.toFileLine();
        }
        writeLines("users.txt",
                "# TYPE|id|username|sha256(password)|profile|shariahOnly|quizScore|cash", lines);
    }

    // ---------- assets.txt and prices.txt ----------

    private static final String ASSETS_HEADER =
            "# TYPE|id|name|sector|shariah|status\n"
            + "# TYPE is STOCK, REIT, BOND or MMF. shariah is COMPLIANT or NON_COMPLIANT. "
            + "status is ACTIVE or INACTIVE.";
    private static final String PRICES_HEADER =
            "# id|startMonth|p1|p2|...   (monthly prices, oldest first; at least 13, aim for 36)";

    public void loadAssets(AssetStore assets) {
        String[] lines = readLines("assets.txt");
        for (int i = 0; i < lines.length; i++) {
            String[] f = lines[i].split("\\|");
            try {
                boolean compliant = f[4].equals("COMPLIANT");
                boolean active = f[5].equals("ACTIVE");
                Asset a;
                if (f[0].equals("STOCK"))     a = new Stock(f[1], f[2], f[3], compliant, active);
                else if (f[0].equals("REIT")) a = new Reit(f[1], f[2], f[3], compliant, active);
                else if (f[0].equals("BOND")) a = new BondFund(f[1], f[2], f[3], compliant, active);
                else if (f[0].equals("MMF"))  a = new MoneyMarketFund(f[1], f[2], f[3], compliant, active);
                else throw new IllegalArgumentException("unknown type " + f[0]);
                if (assets.findById(a.getId()) != null)
                    throw new IllegalArgumentException("duplicate id " + a.getId());
                assets.add(a);
            } catch (RuntimeException e) {
                System.err.println("Skipped bad line in assets.txt: " + lines[i]);
            }
        }
    }

    /** Call after loadAssets(): each line is matched to its asset by id. */
    public void loadPrices(AssetStore assets) {
        String[] lines = readLines("prices.txt");
        for (int i = 0; i < lines.length; i++) {
            String[] f = lines[i].split("\\|");
            try {
                Asset a = assets.findById(f[0]);
                if (a == null) throw new IllegalArgumentException("no asset " + f[0]);
                PriceSeries series = new PriceSeries(f[1]);
                for (int k = 2; k < f.length; k++) series.add(Double.parseDouble(f[k]));
                a.setPrices(series);
            } catch (RuntimeException e) {
                System.err.println("Skipped bad line in prices.txt: " + lines[i]);
            }
        }
    }

    public void saveAssets(AssetStore assets) {
        String[] lines = new String[assets.count()];
        for (int i = 0; i < assets.count(); i++) lines[i] = assets.get(i).toFileLine();
        writeLines("assets.txt", ASSETS_HEADER, lines);
    }

    public void savePrices(AssetStore assets) {
        String[] lines = new String[assets.count()];
        for (int i = 0; i < assets.count(); i++) {
            Asset a = assets.get(i);
            lines[i] = a.getId() + "|" + a.getPrices().toFileLine();
        }
        writeLines("prices.txt", PRICES_HEADER, lines);
    }

    // ---------- portfolios.txt ----------

    private static final String PORTFOLIOS_HEADER =
            "# userId|invested|date|assetId:targetWeight:units|assetId:targetWeight:units|...";

    /** Call after loadAssets(): each holding is matched to its asset by id. */
    public void loadPortfolios(PortfolioStore portfolios, AssetStore assets) {
        String[] lines = readLines("portfolios.txt");
        for (int i = 0; i < lines.length; i++) {
            String[] f = lines[i].split("\\|");
            try {
                Portfolio p = new Portfolio(f[0], Double.parseDouble(f[1]), f[2]);
                for (int k = 3; k < f.length; k++) {
                    String[] h = f[k].split(":");
                    Asset a = assets.findById(h[0]);
                    if (a == null) throw new IllegalArgumentException("no asset " + h[0]);
                    p.addHolding(new Holding(a, Double.parseDouble(h[1]), Double.parseDouble(h[2])));
                }
                portfolios.put(p);
            } catch (RuntimeException e) {
                System.err.println("Skipped bad line in portfolios.txt: " + lines[i]);
            }
        }
    }

    public void savePortfolios(PortfolioStore portfolios) {
        String[] lines = new String[portfolios.count()];
        for (int i = 0; i < portfolios.count(); i++) lines[i] = portfolios.get(i).toFileLine();
        writeLines("portfolios.txt", PORTFOLIOS_HEADER, lines);
    }

    // ---------- transactions.txt ----------

    private static final String TRANSACTIONS_HEADER =
            "# txId|userId|date|type|amount|detail     (type is INVEST or REBALANCE)";

    public void loadTransactions(TransactionStore transactions) {
        String[] lines = readLines("transactions.txt");
        for (int i = 0; i < lines.length; i++) {
            String[] f = lines[i].split("\\|");
            try {
                String detail = f.length > 5 ? f[5] : "";
                transactions.add(new Transaction(f[0], f[1], f[2], f[3],
                        Double.parseDouble(f[4]), detail));
            } catch (RuntimeException e) {
                System.err.println("Skipped bad line in transactions.txt: " + lines[i]);
            }
        }
    }

    public void saveTransactions(TransactionStore transactions) {
        String[] lines = new String[transactions.count()];
        for (int i = 0; i < transactions.count(); i++) lines[i] = transactions.get(i).toFileLine();
        writeLines("transactions.txt", TRANSACTIONS_HEADER, lines);
    }

    // ---------- helpers ----------

    /** Every non-blank, non-comment line of a data file, in a trimmed array. */
    String[] readLines(String fileName) {
        String[] lines = new String[64];
        int count = 0;
        try (BufferedReader in = new BufferedReader(new FileReader(dir + "/" + fileName))) {
            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                if (count == lines.length) {
                    String[] bigger = new String[lines.length * 2];
                    for (int i = 0; i < count; i++) bigger[i] = lines[i];
                    lines = bigger;
                }
                lines[count++] = line;
            }
        } catch (IOException e) {
            System.err.println("Could not read " + fileName + ": " + e.getMessage());
        }
        String[] out = new String[count];
        for (int i = 0; i < count; i++) out[i] = lines[i];
        return out;
    }

    /** Writes header + lines to a .tmp file, then renames it over the real file. */
    void writeLines(String fileName, String header, String[] lines) {
        Path target = Path.of(dir, fileName);
        Path tmp = Path.of(dir, fileName + ".tmp");
        try (PrintWriter out = new PrintWriter(tmp.toFile())) {
            out.println(header);
            for (int i = 0; i < lines.length; i++) out.println(lines[i]);
        } catch (IOException e) {
            System.err.println("Could not write " + fileName + ": " + e.getMessage());
            return;
        }
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Could not replace " + fileName + ": " + e.getMessage());
        }
    }
}
