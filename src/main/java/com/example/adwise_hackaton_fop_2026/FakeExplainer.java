package com.example.adwise_hackaton_fop_2026;

public class FakeExplainer {

    public static String explain(FakeAsset asset, double weight, String riskProfile) {
        String percent = String.format("%.0f", weight * 100);

        String reason;
        if (asset.getRiskLevel().equals("Low")) {
            reason = "it is low risk and keeps your portfolio steady";
        } else if (asset.getRiskLevel().equals("Medium")) {
            reason = "it gives a balance between growth and safety";
        } else {
            reason = "it has higher growth potential, but its price can move a lot";
        }

        String text = asset.getName() + " is " + percent
                + "% of your portfolio because " + reason
                + ". You chose " + riskProfile + " risk.";

        if (asset.getShariah().equals("Compliant")) {
            text += " It is Shariah-compliant.";
        }
        return text;
    }
}