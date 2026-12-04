package my.edu.um.adwise.model.portfolio;

import my.edu.um.adwise.model.asset.Asset;

/**
 * One asset inside a portfolio. Units, not just weights, are stored so that
 * price changes move the holding away from its target (rule 9: drift).
 * Owner: B
 */
public class Holding {
    private final Asset asset;
    private double targetWeight;   // 0.25 means 25%
    private double units;

    public Holding(Asset asset, double targetWeight, double units) {
        this.asset = asset;
        this.targetWeight = targetWeight;
        this.units = units;
    }

    public double currentValue() {
        return units * asset.currentPrice();          // today's price if there is one
    }

    /** "assetId:targetWeight:units", one field of portfolios.txt. */
    public String toFileField() {
        return asset.getId() + ":" + targetWeight + ":" + units;
    }

    public Asset getAsset() { return asset; }
    public double getTargetWeight() { return targetWeight; }
    public void setTargetWeight(double w) { this.targetWeight = w; }
    public double getUnits() { return units; }
    public void setUnits(double units) { this.units = units; }
}
