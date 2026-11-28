package my.edu.um.adwise.model.asset;

/** Owner: B */
public class Stock extends Asset {

    public Stock(String id, String name, String sector, boolean shariahCompliant, boolean active) {
        super(id, name, sector, shariahCompliant, active);
    }

    @Override public String typeCode() { return "STOCK"; }
    @Override public RiskCategory riskCategory() { return RiskCategory.HIGH; }
    @Override public boolean isEquity() { return true; }

    @Override
    public String describe() {
        return "Shares in " + name + " (" + sector + ")";
    }

    @Override
    public String roleInPortfolio() {
        return "Drives long-term growth, with the biggest swings.";
    }
}
