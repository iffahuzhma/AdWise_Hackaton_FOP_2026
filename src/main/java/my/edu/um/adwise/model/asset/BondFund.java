package my.edu.um.adwise.model.asset;

/** Owner: B */
public class BondFund extends Asset {

    public BondFund(String id, String name, String sector, boolean shariahCompliant, boolean active) {
        super(id, name, sector, shariahCompliant, active);
    }

    @Override public String typeCode() { return "BOND"; }
    @Override public RiskCategory riskCategory() { return RiskCategory.LOW; }
    @Override public boolean isEquity() { return false; }

    @Override
    public String describe() {
        return "Bond / sukuk fund: " + name;
    }

    @Override
    public String roleInPortfolio() {
        return "Steadies the portfolio: its price moves far less than shares.";
    }
}
