package com.example.adwise_hackaton_fop_2026;

public class FakeAsset {
    private String code;
    private String name;
    private String type;
    private String riskLevel;
    private String shariah;

    public FakeAsset(String code, String name, String type,
                     String riskLevel, String shariah) {
        this.code = code;
        this.name = name;
        this.type = type;
        this.riskLevel = riskLevel;
        this.shariah = shariah;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getRiskLevel() { return riskLevel; }
    public String getShariah() { return shariah; }
}