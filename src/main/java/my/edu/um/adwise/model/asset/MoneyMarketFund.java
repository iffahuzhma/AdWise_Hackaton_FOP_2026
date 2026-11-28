package my.edu.um.adwise.model.asset;

/** Owner: B */
public class MoneyMarketFund extends Asset {

    public MoneyMarketFund(String id, String name, String sector, boolean shariahCompliant, boolean active) {
        super(id, name, sector, shariahCompliant, active);
    }

    @Override public String typeCode() { return "MMF"; }
    @Override public RiskCategory riskCategory() { return RiskCategory.VERY_LOW; }
    @Override public boolean isEquity() { return false; }

    @Override
    public String describe() {
        return "Money market fund: " + name;
    }

    @Override
    public String roleInPortfolio() {
        return "Keeps part of the money almost risk-free and easy to withdraw.";
    }
}
