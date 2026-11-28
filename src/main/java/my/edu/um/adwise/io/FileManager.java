package my.edu.um.adwise.io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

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

    public void loadAssets(AssetStore assets) {
        // TODO(C): read assets.txt; make a Stock, Reit, BondFund or MoneyMarketFund
        //          from the TYPE field (STOCK, REIT, BOND, MMF) and add it to the store.
    }

    public void loadPrices(AssetStore assets) {
        // TODO(C): read prices.txt; for each line find the asset by id, build a
        //          PriceSeries(startMonth), add() every price, then asset.setPrices(series).
    }

    public void saveAssets(AssetStore assets) {
        // TODO(C): one asset.toFileLine() per asset, with the format comment on top.
    }

    public void savePrices(AssetStore assets) {
        // TODO(C): asset.getId() + "|" + asset.getPrices().toFileLine() per asset.
    }

    // ---------- portfolios.txt ----------

    public void loadPortfolios(PortfolioStore portfolios, AssetStore assets) {
        // TODO(C): userId|invested|date|assetId:weight:units|...
        //          split each holding field on ":" and look the asset up by id.
    }

    public void savePortfolios(PortfolioStore portfolios) {
        // TODO(C): one portfolio.toFileLine() per portfolio.
    }

    // ---------- transactions.txt ----------

    public void loadTransactions(TransactionStore transactions) {
        // TODO(C)
    }

    public void saveTransactions(TransactionStore transactions) {
        // TODO(C)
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
