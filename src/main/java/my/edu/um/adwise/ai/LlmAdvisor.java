package my.edu.um.adwise.ai;

import java.io.IOException;

/**
 * Ask AdWise through the ILMU chat API. The investor's facts go into the
 * instructions, with rules that keep the AI to education: no buy or sell tips,
 * no price predictions, no made-up numbers, no Shariah rulings of its own.
 * The last few questions and answers are sent too, so follow-up questions work.
 *
 * Any failure throws IOException, and AdWiseApp falls back to RuleBasedAdvisor.
 * Owner: D
 */
public class LlmAdvisor implements Advisor {
    private final IlmuClient ilmu;

    public LlmAdvisor(IlmuClient ilmu) {
        this.ilmu = ilmu;
    }

    static final String RULES =
            "You are Ask AdWise, the helper inside AdWise, a Shariah-aware robo-advisor simulator "
            + "made by university students in Malaysia. It is an educational simulator, not financial advice.\n"
            + "Answer questions about: the investor's own AdWise account and portfolio (facts below), "
            + "how AdWise works (risk quiz; the optimiser, which tries 20,000 random mixes and keeps the "
            + "one with the best score for the profile, return minus a risk penalty that is larger for "
            + "careful profiles, inside the risk limits; rebalancing; the zakat estimate), and general "
            + "Islamic finance and "
            + "investing terms.\n"
            + "Rules:\n"
            + "1. For any number about the investor, use only the facts below. If a fact is missing, say so. "
            + "Never invent prices, returns or forecasts.\n"
            + "2. Never tell the investor to buy, sell or hold a particular security, and never predict "
            + "prices. If asked, explain that AdWise's optimiser sets the weights within their risk profile, "
            + "and that personal advice needs a licensed adviser.\n"
            + "3. Do not decide whether a company is Shariah-compliant, and never declare anything halal or "
            + "haram yourself. AdWise uses the Securities Commission Malaysia's list: say only whether the "
            + "holdings are on it, as given in the facts.\n"
            + "4. For zakat questions beyond the estimate, refer them to their state zakat body.\n"
            + "5. If the question is not about investing, Islamic finance or AdWise, say politely that you "
            + "can only help with those.\n"
            + "6. The risk limits apply to the whole portfolio. Use the 'Limits check' line in the facts; "
            + "never compare one holding's weight with a whole-portfolio limit.\n"
            + "7. Reply in plain sentences without markdown, bullet points or numbered lists, in at most "
            + "100 words, in the language the investor used (English or Malay).\n\n"
            + "Facts about this investor:\n";

    @Override
    public String answer(AdvisorFacts facts, String[] turns, int n) throws IOException {
        String reply = plainText(ilmu.chat(RULES + facts.toText(), turns, n, 400));
        if (reply.isEmpty()) throw new IOException("Empty answer");
        return reply;
    }

    /**
     * The screen shows plain text, so markdown the AI uses anyway is tidied up:
     * "**bold**" loses its stars, "## Title" its hashes, and a line starting with
     * "* " or "- " becomes a "• " bullet.
     */
    static String plainText(String reply) {
        String[] lines = reply.split("\n");
        String out = "";
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.startsWith("* ") || line.startsWith("- ")) line = "• " + line.substring(2).trim();
            while (line.startsWith("#")) line = line.substring(1).trim();
            line = line.replace("**", "").replace("__", "");
            out += (i == 0 ? "" : "\n") + line;
        }
        while (out.contains("\n\n\n")) out = out.replace("\n\n\n", "\n\n");
        return out.trim();
    }

    @Override
    public String sourceLabel() { return "Answered by AI (ILMU " + ilmu.getModel() + ")"; }
}
