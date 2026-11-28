package my.edu.um.adwise.model.asset;

/** Owner: B */
public class Reit extends Asset {

    public Reit(String id, String name, String sector, boolean shariahCompliant, boolean active) {
        super(id, name, sector, shariahCompliant, active);
    }

    @Override public String typeCode() { return "REIT"; }
    @Override public RiskCategory riskCategory() { return RiskCategory.MEDIUM; }
    @Override public boolean isEquity() { return true; }

    @Override
    public String describe() {
        return "Property trust: " + name;
    }

    @Override
    public String roleInPortfolio() {
        return "Pays steady rental income and spreads risk beyond shares.";
    }
}
