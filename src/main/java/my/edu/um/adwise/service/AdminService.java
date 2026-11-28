package my.edu.um.adwise.service;

import my.edu.um.adwise.exception.InvalidInputException;
import my.edu.um.adwise.model.asset.Asset;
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
        // TODO(B): reject a blank or duplicate id, or any field containing "|";
        //          create the right subclass from type; assets.add(a); return a.
        throw new InvalidInputException("TODO(B): addAsset");
    }

    public void setActive(String id, boolean active) throws InvalidInputException {
        Asset a = assets.findById(id);
        if (a == null) throw new InvalidInputException("No asset with id " + id + ".");
        a.setActive(active);
    }

    /** Appends this month's price; drives drift in investors' portfolios. */
    public void addPrice(String id, String priceText) throws InvalidInputException {
        // TODO(B): parse, reject <= 0 or not a number, then a.getPrices().add(price)
        throw new InvalidInputException("TODO(B): addPrice");
    }
}
