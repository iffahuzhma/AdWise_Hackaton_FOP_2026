package my.edu.um.adwise.store;

import my.edu.um.adwise.model.asset.Asset;

/**
 * All assets, in a plain array with a counter. No ArrayList.
 * This is the reference pattern every store follows (report section 3.1).
 * Owner: B
 */
public class AssetStore {
    private Asset[] assets = new Asset[16];
    private int assetCount = 0;

    public void add(Asset a) {
        if (assetCount == assets.length) {          // grow by hand
            Asset[] bigger = new Asset[assets.length * 2];
            for (int i = 0; i < assetCount; i++) bigger[i] = assets[i];
            assets = bigger;
        }
        assets[assetCount++] = a;
    }

    public Asset findById(String id) {
        for (int i = 0; i < assetCount; i++)
            if (assets[i].getId().equals(id)) return assets[i];
        return null;
    }

    public void removeAt(int index) {               // shift left, clear the last slot
        for (int i = index; i < assetCount - 1; i++) assets[i] = assets[i + 1];
        assets[--assetCount] = null;
    }

    public int count() { return assetCount; }
    public Asset get(int i) { return assets[i]; }

    /** A trimmed copy, safe to hand to the GUI. */
    public Asset[] toArray() {
        Asset[] out = new Asset[assetCount];
        for (int i = 0; i < assetCount; i++) out[i] = assets[i];
        return out;
    }
}
