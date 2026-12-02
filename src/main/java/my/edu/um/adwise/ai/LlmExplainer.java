package my.edu.um.adwise.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import my.edu.um.adwise.model.asset.Asset;
import my.edu.um.adwise.model.portfolio.Holding;
import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.profile.RiskProfile;

/**
 * Asks the ILMU API (Malaysian LLM, OpenAI-compatible chat completions) for one
 * line per holding, using java.net.http (not java.util). JSON is built and read by
 * hand, so no library is needed.
 *
 * Any failure (no key, no network, timeout, bad reply) throws IOException, and
 * AdWiseApp falls back to RuleBasedExplainer, so the demo never breaks.
 *
 * Docs: https://docs.ilmu.ai/docs/developer-tools/openai-compatibility
 * Owner: D
 */
public class LlmExplainer implements Explainer {
    public static final String DEFAULT_URL = "https://api.ilmu.ai/v1/chat/completions";
    public static final String DEFAULT_MODEL = "ilmu-mini-v3.3";

    private final String apiUrl;
    private final String apiKey;
    private final String model;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8)).build();

    public LlmExplainer(String apiUrl, String apiKey, String model) {
        this.apiUrl = apiUrl.isEmpty() ? DEFAULT_URL : apiUrl;
        this.apiKey = apiKey;
        this.model = model.isEmpty() ? DEFAULT_MODEL : model;
    }

    public boolean isConfigured() {
        return !apiKey.isEmpty();
    }

    @Override
    public String[] explain(Portfolio p, RiskProfile profile) throws IOException {
        if (!isConfigured()) throw new IOException("No LLM_API_KEY in config.txt");

        HttpRequest req = HttpRequest.newBuilder(URI.create(apiUrl))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(buildBody(buildPrompt(p, profile))))
                .build();
        try {
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200)
                throw new IOException("ILMU API returned HTTP " + res.statusCode());
            return matchLines(extractContent(res.body()), p);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted", e);
        }
    }

    // ---------------- request ----------------

    private static final String SYSTEM_PROMPT =
            "You explain a student's simulated investment portfolio in plain English. "
            + "This is an educational simulator, not financial advice: explain why each holding "
            + "fits, never tell the user to buy or sell. Reply with exactly one line per holding, "
            + "in the form ID: reason. Use the IDs given. Keep each line under 30 words. "
            + "No other text.";

    /** Lists each holding with its type, weight and risk, plus the profile's limits. */
    String buildPrompt(Portfolio p, RiskProfile profile) {
        String s = "Risk profile: " + profile.name()
                + " (max volatility " + pct(profile.maxVolatility())
                + ", max equity " + pct(profile.maxEquityShare()) + ").\n"
                + "Profile advice: " + profile.getAdvice() + "\nHoldings:\n";
        for (int i = 0; i < p.count(); i++) {
            Holding h = p.get(i);
            Asset a = h.getAsset();
            s += a.getId() + " | " + a.getName() + " | " + a.typeCode()
                    + " | risk " + a.riskCategory()
                    + " | " + (a.isShariahCompliant() ? "Shariah-compliant" : "not Shariah-compliant")
                    + " | target weight " + pct(h.getTargetWeight()) + "\n";
        }
        return s;
    }

    /** OpenAI-format chat completions body, built by hand. */
    String buildBody(String prompt) {
        return "{\"model\":\"" + escapeJson(model) + "\","
                + "\"temperature\":0.3,\"max_tokens\":600,"
                + "\"messages\":["
                + "{\"role\":\"system\",\"content\":\"" + escapeJson(SYSTEM_PROMPT) + "\"},"
                + "{\"role\":\"user\",\"content\":\"" + escapeJson(prompt) + "\"}]}";
    }

    // ---------------- response ----------------

    /** Reads choices[0].message.content out of the reply, and drops any <think> block. */
    static String extractContent(String json) throws IOException {
        // The reply looks like  {... "message": {... "content": "TNB: reason\nKLCC: reason"} ...}
        // 1. find "message", then the "content" key after it
        int msg = json.indexOf("\"message\"");
        if (msg < 0) throw new IOException("Reply has no message content");
        int key = json.indexOf("\"content\"", msg);
        if (key < 0) throw new IOException("Reply has no message content");

        // 2. skip the colon and any spaces; the text must start with a quote
        int i = json.indexOf(':', key) + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        if (i >= json.length() || json.charAt(i) != '"') throw new IOException("Empty reply");

        // 3. read the text up to its closing quote
        String text = readJsonString(json, i);

        // 4. some models "think" first inside <think>...</think>: keep only what comes after
        int endThink = text.indexOf("</think>");
        if (endThink >= 0) text = text.substring(endThink + "</think>".length());
        return text.trim();
    }

    /** One explanation per holding, matched by "ID:"; throws if any holding is missing. */
    static String[] matchLines(String text, Portfolio p) throws IOException {
        String[] lines = text.split("\n");
        String[] out = new String[p.count()];
        for (int i = 0; i < p.count(); i++) {
            String id = p.get(i).getAsset().getId();
            for (int j = 0; j < lines.length && out[i] == null; j++) {
                String line = stripMarkers(lines[j]);
                if (line.toUpperCase().startsWith(id.toUpperCase() + ":"))
                    out[i] = line.substring(id.length() + 1).trim();
            }
            if (out[i] == null || out[i].isEmpty())
                throw new IOException("No explanation for " + id);
        }
        return out;
    }

    /** Removes list bullets and bold markers such as "- **TNB**: ...". */
    private static String stripMarkers(String line) {
        line = line.trim();
        while (line.startsWith("-") || line.startsWith("*") || line.startsWith("•"))
            line = line.substring(1).trim();
        return line.replace("**", "").trim();
    }

    /**
     * Reads a JSON string starting at its opening quote, one character at a time.
     * Inside a JSON string a backslash starts an escape: \n is a new line, \" is a
     * quote, and \u0041 is a character written as 4 hexadecimal digits.
     */
    private static String readJsonString(String json, int quote) throws IOException {
        StringBuilder sb = new StringBuilder();
        int i = quote + 1;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '"') return sb.toString();
            if (c == '\\' && i + 1 < json.length()) {
                i++;                                // look at the character after the backslash
                char e = json.charAt(i);
                switch (e) {
                    case 'n': sb.append('\n'); break;
                    case 't': sb.append('\t'); break;
                    case 'r': break;
                    case 'u':
                        if (i + 4 >= json.length()) throw new IOException("Bad escape in reply");
                        sb.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
                        i += 4;
                        break;
                    default: sb.append(e);   // \" \\ \/
                }
            } else {
                sb.append(c);
            }
            i++;
        }
        throw new IOException("Reply was cut off");
    }

    static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "").replace("\t", "\\t");
    }

    private static String pct(double x) {
        return Math.round(x * 100) + "%";
    }

    @Override
    public String sourceLabel() { return "Written by AI (ILMU " + model + ")"; }
}
