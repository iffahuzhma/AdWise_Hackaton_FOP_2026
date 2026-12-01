package com.example.adwise_hackaton_fop_2026;

public class FakeBackend {

    private static String riskProfile = null;
    private static FakePortfolio currentPortfolio = null;

    private static String[] usernames = new String[100];
    private static String[] passwords = new String[100];
    private static int userCount = 0;

    private static FakeAsset[] assets = new FakeAsset[50];
    private static int assetCount = 0;

    static {
        usernames[0] = "aisyah";
        passwords[0] = "pass123";
        usernames[1] = "admin";
        passwords[1] = "admin123";
        userCount = 2;

        assets[0] = new FakeAsset("MAYBANK", "Malayan Banking", "Stock", "High", "Not compliant");
        assets[1] = new FakeAsset("TENAGA", "Tenaga Nasional", "Stock", "Medium", "Compliant");
        assets[2] = new FakeAsset("KLCC", "KLCC REIT", "REIT", "Medium", "Compliant");
        assets[3] = new FakeAsset("BONDMY", "Malaysia Bond Fund", "Bond Fund", "Low", "Compliant");
        assets[4] = new FakeAsset("MMF01", "Money Market Fund", "Money Market", "Low", "Compliant");
        assetCount = 5;
    }

    public static String login(String username, String password) throws InvalidLoginException {
        for (int i = 0; i < userCount; i++) {
            if (usernames[i].equals(username) && passwords[i].equals(password)) {
                riskProfile = null;
                currentPortfolio = null;
                return username;
            }
        }
        throw new InvalidLoginException("Wrong username or password.");
    }

    public static void register(String username, String password)
            throws DuplicateUserException {
        for (int i = 0; i < userCount; i++) {
            if (usernames[i].equalsIgnoreCase(username)) {
                throw new DuplicateUserException("That username is already taken.");
            }
        }
        usernames[userCount] = username;
        passwords[userCount] = password;
        userCount++;
    }

    public static boolean isAdmin(String username) {
        return username.equals("admin");
    }

    public static String setRiskProfile(int score) {
        if (score <= 5) {
            riskProfile = "Conservative";
        } else if (score <= 7) {
            riskProfile = "Moderate";
        } else {
            riskProfile = "Aggressive";
        }
        return riskProfile;
    }

    public static String getRiskProfile() {
        return riskProfile;
    }

    public static FakeAsset[] getAssets() {
        FakeAsset[] copy = new FakeAsset[assetCount];
        for (int i = 0; i < assetCount; i++) {
            copy[i] = assets[i];
        }
        return copy;
    }

    public static void addAsset(String code, String name, String type,
                                String risk, String shariah, String priceCountText)
            throws InsufficientDataException {
        int prices;
        try {
            prices = Integer.parseInt(priceCountText.trim());
        } catch (NumberFormatException e) {
            throw new InsufficientDataException("Please enter the number of prices as a whole number.");
        }
        if (prices < 12) {
            throw new InsufficientDataException("An asset needs at least 12 prices on file.");
        }
        assets[assetCount] = new FakeAsset(code, name, type, risk, shariah);
        assetCount++;
    }

    public static void removeAsset(String code) {
        for (int i = 0; i < assetCount; i++) {
            if (assets[i].getCode().equals(code)) {
                for (int j = i; j < assetCount - 1; j++) {
                    assets[j] = assets[j + 1];
                }
                assets[assetCount - 1] = null;
                assetCount--;
                return;
            }
        }
    }

    public static FakePortfolio buildPortfolio(String amountText, boolean shariahOnly)
            throws InvalidAmountException, RiskProfileNotSetException {

        if (riskProfile == null) {
            throw new RiskProfileNotSetException("Please take the risk quiz first.");
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Please enter a valid number.");
        }
        if (amount < 100) {
            throw new InvalidAmountException("Minimum investment is RM100.");
        }

        FakeAsset[] all = getAssets();
        FakeAsset[] chosen = new FakeAsset[all.length];
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            if (shariahOnly && all[i].getShariah().equals("Not compliant")) {
                continue;
            }
            chosen[count] = all[i];
            count++;
        }

        FakePortfolio p = new FakePortfolio(amount, count);
        for (int i = 0; i < count; i++) {
            p.addHolding(chosen[i], 1.0 / count);
        }
        currentPortfolio = p;
        return p;
    }
    public static FakePortfolio getCurrentPortfolio() {
        return currentPortfolio;
    }
}