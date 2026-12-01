package com.example.adwise_hackaton_fop_2026;

public class FakePortfolio {
    private double amount;
    private FakeAsset[] holdings;
    private double[] weights;
    private double[] currentWeights;
    private int holdingCount;

    public FakePortfolio(double amount, int maxHoldings) {
        this.amount = amount;
        holdings = new FakeAsset[maxHoldings];
        weights = new double[maxHoldings];
        currentWeights = new double[maxHoldings];
        holdingCount = 0;
    }

    public void addHolding(FakeAsset asset, double weight) {
        holdings[holdingCount] = asset;
        weights[holdingCount] = weight;
        currentWeights[holdingCount] = weight;
        holdingCount++;
    }

    public void simulateMarketMove() {
        if (holdingCount < 2) {
            return;
        }
        double shift = Math.min(0.08, weights[holdingCount - 1]);
        currentWeights[0] = weights[0] + shift;
        currentWeights[holdingCount - 1] = weights[holdingCount - 1] - shift;
    }

    public void rebalance() {
        for (int i = 0; i < holdingCount; i++) {
            currentWeights[i] = weights[i];
        }
    }

    public double getAmount() { return amount; }
    public FakeAsset[] getHoldings() { return holdings; }
    public double[] getWeights() { return weights; }
    public double[] getCurrentWeights() { return currentWeights; }
    public int getHoldingCount() { return holdingCount; }
}