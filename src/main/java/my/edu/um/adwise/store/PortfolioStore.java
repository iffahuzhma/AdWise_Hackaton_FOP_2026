package my.edu.um.adwise.store;

import my.edu.um.adwise.model.portfolio.Portfolio;

/** One portfolio per investor, in a plain array with a counter. Owner: B */
public class PortfolioStore {
    private Portfolio[] portfolios = new Portfolio[16];
    private int portfolioCount = 0;

    /** Adds a portfolio, or replaces the owner's existing one. */
    public void put(Portfolio p) {
        // TODO(B): if findByOwner(p.getOwnerId()) exists, replace it in place;
        //          otherwise append, growing the array by hand like AssetStore.add().
    }

    public Portfolio findByOwner(String ownerId) {
        for (int i = 0; i < portfolioCount; i++)
            if (portfolios[i].getOwnerId().equals(ownerId)) return portfolios[i];
        return null;
    }

    public int count() { return portfolioCount; }
    public Portfolio get(int i) { return portfolios[i]; }
}
