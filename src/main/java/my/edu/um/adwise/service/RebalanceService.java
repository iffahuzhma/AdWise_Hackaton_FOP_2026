package my.edu.um.adwise.service;

import my.edu.um.adwise.model.portfolio.Holding;
import my.edu.um.adwise.model.portfolio.Portfolio;

/** Rule 9: finds drift and restores target weights. Owner: B (D takes over if B is behind) */
public class RebalanceService {
    public static final double DRIFT_LIMIT = 0.05;   // 5 percentage points

    /** drift[i] = current weight - target weight of holding i. */
    public double[] findDrift(Portfolio p) {
        double[] drift = new double[p.count()];
        for (int i = 0; i < p.count(); i++)
            drift[i] = p.currentWeight(i) - p.get(i).getTargetWeight();
        return drift;
    }

    public boolean needsRebalance(Portfolio p) {
        double[] drift = findDrift(p);
        for (int i = 0; i < drift.length; i++)
            if (Math.abs(drift[i]) > DRIFT_LIMIT) return true;
        return false;
    }

    /**
     * What rebalance() would trade, without doing it: for each holding, the units to
     * buy (positive) or sell (negative) to get back to its target weight.
     */
    public double[] previewTrades(Portfolio p) {
        double total = p.totalValue();
        double[] change = new double[p.count()];
        for (int i = 0; i < p.count(); i++) {
            Holding h = p.get(i);
            double targetUnits = total * h.getTargetWeight() / h.getAsset().getPrices().latest();
            change[i] = targetUnits - h.getUnits();
        }
        return change;
    }

    /** Resets every holding's units so it matches its target weight at today's prices. */
    public void rebalance(Portfolio p, String today) {
        double total = p.totalValue();
        for (int i = 0; i < p.count(); i++) {
            Holding h = p.get(i);
            h.setUnits(total * h.getTargetWeight() / h.getAsset().getPrices().latest());
        }
        p.setDate(today);
    }
}
