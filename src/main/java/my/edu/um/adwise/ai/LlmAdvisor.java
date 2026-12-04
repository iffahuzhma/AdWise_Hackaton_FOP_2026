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
            + "how AdWise works (risk quiz, the optimiser that picks weights with the best Sharpe ratio "
            + "inside the risk limits, rebalancing, the zakat estimate), and general Islamic finance and "
            + "investing terms.\n"
            + "Rules:\n"
            + "1. For any number about the investor, use only the facts below. If a fact is missing, say so. "
            + "Never invent prices, returns or forecasts.\n"
            + "2. Never tell the investor to buy, sell or hold a particular security, and never predict "
            + "prices. If asked, explain that AdWise's optimiser sets the weights within their risk profile, "
            + "and that personal advice needs a licensed adviser.\n"
            + "3. Do not decide whether a company is Shariah-compliant. AdWise uses the Securities "
            + "Commission Malaysia's list; only repeat the status given in the facts.\n"
            + "4. For zakat questions beyond the estimate, refer them to their state zakat body.\n"
            + "5. If the question is not about investing, Islamic finance or AdWise, say politely that you "
            + "can only help with those.\n"
            + "6. Reply in plain text without markdown, in at most 120 words, in the language the investor "
            + "used (English or Malay).\n\n"
            + "Facts about this investor:\n";

    @Override
    public String answer(AdvisorFacts facts, String[] turns, int n) throws IOException {
        String reply = ilmu.chat(RULES + facts.toText(), turns, n, 400);
        reply = reply.replace("**", "").replace("##", "").trim();   // in case it uses markdown anyway
        if (reply.isEmpty()) throw new IOException("Empty answer");
        return reply;
    }

    @Override
    public String sourceLabel() { return "Answered by AI (ILMU " + ilmu.getModel() + ")"; }
}
