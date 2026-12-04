package my.edu.um.adwise.ui.screens;

import javafx.concurrent.Task;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.AdWiseApp;
import my.edu.um.adwise.exception.InvalidInputException;
import my.edu.um.adwise.ui.Router;

/**
 * Ask AdWise: a chat about the investor's own portfolio, zakat and Islamic
 * finance terms. Answers come from the ILMU AI when a key is set, otherwise
 * from AdWise's rules. Like the "why" cards, asking runs on a background
 * thread so the window does not freeze while the AI thinks.
 * Owner: A
 */
public class AskView {

    private static final String[] SUGGESTIONS = {
        "Is my portfolio too risky for me?",
        "Why do I hold a sukuk fund?",
        "Should I rebalance now?",
        "Do I need to pay zakat?",
        "What does the Sharpe ratio mean?",
        "Apa itu REIT Islam?"
    };

    public static Parent create(Router r) {
        Label intro = new Label("Ask about your portfolio, your risk profile, rebalancing, zakat or "
                + "Islamic finance terms. Answers use your real AdWise figures.");
        intro.setWrapText(true);
        Label mode = Screens.note(r.app().aiConfigured()
                ? "Answers come from the ILMU AI, or from AdWise's rules if it cannot be reached."
                : "No ILMU key is set, so AdWise's rules answer. Add LLM_API_KEY to data/config.txt for AI answers.");
        Label disclaimer = Screens.note("Educational only, not financial advice. Ask AdWise will not tell "
                + "you what to buy or sell.");

        // ---- the conversation so far ----
        VBox log = new VBox(10);
        String[] history = r.app().chatHistory();
        for (int i = 0; i + 1 < history.length; i += 2)
            log.getChildren().addAll(question(history[i]), answer(history[i + 1], r.app().chatLabel(i + 1)));

        // ---- the question box ----
        TextField box = new TextField();
        box.setPromptText("Type a question, e.g. Why is my sukuk only 22%?");
        HBox.setHgrow(box, Priority.ALWAYS);
        Button ask = Screens.primary("Ask");
        HBox row = new HBox(10, box, ask);

        Parent[] page = new Parent[1];            // filled in below, so asking can scroll it
        Runnable send = () -> send(r, box, ask, log, (ScrollPane) page[0]);
        ask.setOnAction(e -> send.run());
        box.setOnAction(e -> send.run());         // Enter sends too

        FlowPane chips = new FlowPane(8, 8);
        for (int i = 0; i < SUGGESTIONS.length; i++) {
            String s = SUGGESTIONS[i];
            Button chip = new Button(s);
            chip.getStyleClass().add("chip");
            chip.setOnAction(e -> {
                box.setText(s);
                send.run();
            });
            chips.getChildren().add(chip);
        }

        page[0] = Screens.page("Ask AdWise", intro, chips, log, row, mode, disclaimer);
        return page[0];
    }

    /** Shows the question, then asks on a background thread and swaps in the answer. */
    private static void send(Router r, TextField box, Button ask, VBox log, ScrollPane page) {
        String q = box.getText().trim();
        if (q.isEmpty()) {
            r.showError(new InvalidInputException("Type a question first."));
            return;
        }
        if (q.length() > AdWiseApp.MAX_QUESTION) {
            r.showError(new InvalidInputException("Keep your question under "
                    + AdWiseApp.MAX_QUESTION + " characters."));
            return;
        }
        Label thinking = Screens.note("Thinking...");
        log.getChildren().addAll(question(q), thinking);
        box.clear();
        box.setDisable(true);
        ask.setDisable(true);

        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                return r.app().ask(q);
            }
        };
        task.setOnSucceeded(e -> {
            String[] history = r.app().chatHistory();
            int last = history.length - 1;
            log.getChildren().set(log.getChildren().indexOf(thinking),
                    answer(task.getValue(), r.app().chatLabel(last)));
            done(box, ask, page);
        });
        task.setOnFailed(e -> {
            log.getChildren().remove(thinking);
            Throwable ex = task.getException();
            if (ex instanceof InvalidInputException) r.showError((InvalidInputException) ex);
            done(box, ask, page);
        });
        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    private static void done(TextField box, Button ask, ScrollPane page) {
        box.setDisable(false);
        ask.setDisable(false);
        box.requestFocus();
        page.layout();
        page.setVvalue(1);                         // scroll down to the newest answer
    }

    private static VBox question(String text) {
        Label who = Screens.note("You");
        Label q = new Label(text);
        q.setWrapText(true);
        q.getStyleClass().add("card-heading");
        VBox box = new VBox(2, who, q);
        return box;
    }

    private static VBox answer(String text, String source) {
        Label a = new Label(text);
        a.setWrapText(true);
        VBox card = new VBox(6, a, Screens.note(source));
        card.getStyleClass().add("card");
        return card;
    }
}
