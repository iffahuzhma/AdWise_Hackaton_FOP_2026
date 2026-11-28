package my.edu.um.adwise.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import my.edu.um.adwise.model.portfolio.Portfolio;
import my.edu.um.adwise.model.profile.RiskProfile;

/**
 * Asks an LLM API for one line per holding, using java.net.http (not java.util).
 * Any failure throws IOException, and the facade falls back to RuleBasedExplainer.
 * Owner: D
 */
public class LlmExplainer implements Explainer {
    private final String apiUrl;
    private final String apiKey;
    private final String model;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8)).build();

    public LlmExplainer(String apiUrl, String apiKey, String model) {
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
        this.model = model;
    }

    public boolean isConfigured() {
        return !apiUrl.isEmpty() && !apiKey.isEmpty() && !model.isEmpty();
    }

    @Override
    public String[] explain(Portfolio p, RiskProfile profile) throws IOException {
        if (!isConfigured()) throw new IOException("No API key in config.txt");

        String prompt = buildPrompt(p, profile);
        HttpRequest req = HttpRequest.newBuilder(URI.create(apiUrl))
                .timeout(Duration.ofSeconds(8))
                .header("content-type", "application/json")
                // TODO(D): the auth header your provider needs, built from apiKey
                .POST(HttpRequest.BodyPublishers.ofString(buildBody(prompt)))
                .build();
        try {
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) throw new IOException("HTTP " + res.statusCode());
            return parseLines(res.body(), p);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted", e);
        }
    }

    /** Ask for exactly one line per holding in the form "ASSET_ID: reason". */
    private String buildPrompt(Portfolio p, RiskProfile profile) {
        // TODO(D): list each holding (id, type, target weight), the profile name and limit,
        //          the portfolio's volatility and Sharpe ratio. Tell the model to explain,
        //          never to recommend buying, and to keep each line under 30 words.
        return "";
    }

    /** JSON request body, built by hand. */
    private String buildBody(String prompt) {
        // TODO(D): the request JSON for your provider, with model and escapeJson(prompt).
        return "{}";
    }

    /** Pull the reply text out of the JSON, split on newlines, match each "ID:" to a holding. */
    private String[] parseLines(String json, Portfolio p) throws IOException {
        // TODO(D): if any holding gets no line, throw IOException so the fallback runs.
        throw new IOException("parseLines not written yet");
    }

    static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    @Override
    public String sourceLabel() { return "Written by AI (" + model + ")"; }
}
