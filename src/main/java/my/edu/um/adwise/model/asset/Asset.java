package my.edu.um.adwise.model.asset;

/**
 * Abstract parent of Stock, Reit, BondFund and MoneyMarketFund.
 * This is the hierarchy to show in the video: the same call (riskCategory(),
 * isEquity(), roleInPortfolio()) behaves differently for each subclass.
 * Owner: B
 */
public abstract class Asset {
    protected final String id;
    protected String name;
    protected String sector;
    protected boolean shariahCompliant;
    protected boolean active;
    protected PriceSeries prices;

    protected Asset(String id, String name, String sector, boolean shariahCompliant, boolean active) {
        this.id = id;
        this.name = name;
        this.sector = sector;
        this.shariahCompliant = shariahCompliant;
        this.active = active;
        this.prices = new PriceSeries("-");
    }

    /** STOCK, REIT, BOND or MMF: the first field of assets.txt. */
    public abstract String typeCode();

    public abstract RiskCategory riskCategory();

    /** Stocks and REITs count toward the equity share in rule 7. */
    public abstract boolean isEquity();

    /** One-line description for the Browse screen. */
    public abstract String describe();

    /** What this kind of asset does in a portfolio; used by the rule-based explainer. */
    public abstract String roleInPortfolio();

    public String toFileLine() {
        return typeCode() + "|" + id + "|" + name + "|" + sector + "|"
                + (shariahCompliant ? "COMPLIANT" : "NON_COMPLIANT") + "|"
                + (active ? "ACTIVE" : "INACTIVE");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }
    public boolean isShariahCompliant() { return shariahCompliant; }
    public void setShariahCompliant(boolean c) { this.shariahCompliant = c; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public PriceSeries getPrices() { return prices; }
    public void setPrices(PriceSeries prices) { this.prices = prices; }
}
