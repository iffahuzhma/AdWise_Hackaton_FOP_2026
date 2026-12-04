package my.edu.um.adwise.service;

import java.time.LocalDate;

import my.edu.um.adwise.exception.InvalidInputException;
import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.asset.BondFund;
import my.edu.um.adwise.model.asset.MoneyMarketFund;
import my.edu.um.adwise.model.asset.PriceSeries;
import my.edu.um.adwise.model.asset.Reit;
import my.edu.um.adwise.model.asset.Stock;
import my.edu.um.adwise.store.AssetStore;

/** Asset management for admins. Assets are deactivated, never deleted. Owner: B */
public class AdminService {
    private final AssetStore assets;

    public AdminService(AssetStore assets) {
        this.assets = assets;
    }

    /** type is STOCK, REIT, BOND or MMF. */
    public Asset addAsset(String type, String id, String name, String sector, boolean compliant)
            throws InvalidInputException {
        id = clean(id, "ID").toUpperCase();
        if (!lettersAndDigits(id) || id.length() > 10)
            throw new InvalidInputException("The code can only use letters and digits, up to 10 of them.");
        name = clean(name, "Name");
        sector = clean(sector, "Sector");
        if (assets.findById(id) != null)
            throw new InvalidInputException("An asset with id " + id + " already exists.");

        Asset a;
        if ("STOCK".equals(type))     a = new Stock(id, name, sector, compliant, true);
        else if ("REIT".equals(type)) a = new Reit(id, name, sector, compliant, true);
        else if ("BOND".equals(type)) a = new BondFund(id, name, sector, compliant, true);
        else if ("MMF".equals(type))  a = new MoneyMarketFund(id, name, sector, compliant, true);
        else throw new InvalidInputException("Type must be STOCK, REIT, BOND or MMF.");

        a.setPrices(new PriceSeries(LocalDate.now().toString().substring(0, 7)));
        assets.add(a);
        return a;
    }

    public void setActive(String id, boolean active) throws InvalidInputException {
        Asset a = assets.findById(id);
        if (a == null) throw new InvalidInputException("No asset with id " + id + ".");
        a.setActive(active);
    }

    /** Appends this month's price; drives drift in investors' portfolios. */
    public void addPrice(String id, String priceText) throws InvalidInputException {
        Asset a = assets.findById(id);
        if (a == null) throw new InvalidInputException("No asset with id " + id + ".");
        double price;
        try {
            price = Double.parseDouble(priceText == null ? "" : priceText.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Enter the price as a number, for example 4.25.");
        }
        if (Double.isNaN(price) || Double.isInfinite(price) || price <= 0)
            throw new InvalidInputException("A price must be more than zero.");
        a.getPrices().add(price);
    }

    /** True if every character is A-Z or 0-9 (":" or a space would break portfolios.txt). */
    private static boolean lettersAndDigits(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) return false;
        }
        return true;
    }

    /** Trims a text field; rejects blanks and the file separator. */
    private static String clean(String s, String field) throws InvalidInputException {
        s = s == null ? "" : s.trim();
        if (s.isEmpty()) throw new InvalidInputException(field + " cannot be empty.");
        if (s.contains("|")) throw new InvalidInputException(field + " cannot contain \"|\".");
        return s;
    }
}
