package my.edu.um.adwise.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Sends one question to the ILMU API (a Malaysian LLM with an OpenAI-style chat
 * completions API) and returns its answer, using java.net.http (not java.util).
 * JSON is built and read by hand, so no library is needed.
 * LlmExplainer and LlmAdvisor both use it.
 *
 * Any failure (no key, no network, timeout, bad reply) throws IOException, so
 * the caller can fall back to its rule-based version.
 *
 * Docs: https://docs.ilmu.ai/docs/developer-tools/openai-compatibility
 * Owner: D
 */
public class IlmuClient {
    public static final String DEFAULT_URL = "https://api.ilmu.ai/v1/chat/completions";
    public static final String DEFAULT_MODEL = "ilmu-mini-v3.3";

    private final String apiUrl;
    private final String apiKey;
    private final String model;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8)).build();

    public IlmuClient(String apiUrl, String apiKey, String model) {
        this.apiUrl = apiUrl.isEmpty() ? DEFAULT_URL : apiUrl;
        this.apiKey = apiKey;
        this.model = model.isEmpty() ? DEFAULT_MODEL : model;
    }

    public boolean isConfigured() {
        return !apiKey.isEmpty();
    }

    public String getModel() { return model; }

    /** Sends the instructions (system) and one question (user); returns the reply text. */
    public String chat(String system, String user, int maxTokens) throws IOException {
        return chat(system, new String[] { user }, 1, maxTokens);
    }

    /**
     * A conversation: turns[0] is the user's first question, turns[1] the AI's
     * answer, turns[2] the next question, and so on. The last one (turns[n-1])
     * is the question to answer now, so n is always odd.
     */
    public String chat(String system, String[] turns, int n, int maxTokens) throws IOException {
        return chat(system, turns, n, maxTokens, 0.3);
    }

    /**
     * As above, with the temperature: 0 gives the most repeatable answers (used to
     * pick a risk profile), higher values more varied wording.
     */
    public String chat(String system, String[] turns, int n, int maxTokens, double temperature)
            throws IOException {
        if (!isConfigured()) throw new IOException("No LLM_API_KEY in config.txt");

        String messages = "{\"role\":\"system\",\"content\":\"" + escapeJson(system) + "\"}";
        for (int i = 0; i < n; i++) {
            String role = (i % 2 == 0) ? "user" : "assistant";
            messages += ",{\"role\":\"" + role + "\",\"content\":\"" + escapeJson(turns[i]) + "\"}";
        }
        String body = "{\"model\":\"" + escapeJson(model) + "\","
                + "\"temperature\":" + temperature + ",\"max_tokens\":" + maxTokens + ","
                + "\"messages\":[" + messages + "]}";
        HttpRequest req = HttpRequest.newBuilder(URI.create(apiUrl))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200)
                throw new IOException("ILMU API returned HTTP " + res.statusCode());
            return extractContent(res.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted", e);
        }
    }

    // ---------------- reading the reply ----------------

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

}
