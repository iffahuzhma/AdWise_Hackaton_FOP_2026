package my.edu.um.adwise.ui.screens;

import javafx.concurrent.Task;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.ai.ProfileAssessment;
import my.edu.um.adwise.exception.AdWiseException;
import my.edu.um.adwise.model.profile.Aggressive;
import my.edu.um.adwise.model.profile.Conservative;
import my.edu.um.adwise.model.profile.Moderate;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.service.QuizService;
import my.edu.um.adwise.ui.Router;

/**
 * Risk quiz: 12 questions in two parts, from the backend. On submit the ILMU AI
 * reads the answers and decides the profile (AdWise's scoring rule checks it, and
 * decides alone when there is no AI). That can take a second or two, so it runs
 * on a background thread while the screen says it is assessing.
 * Owner: A
 */
public class QuizView {

    public static Parent create(Router r) {
        String[] questions = r.app().quizQuestions();
        ToggleGroup[] groups = new ToggleGroup[questions.length];

        VBox list = new VBox(14);
        for (int q = 0; q < questions.length; q++) {
            if (q == 0)
                list.getChildren().addAll(Screens.section("Part 1 · What you can afford"),
                        Screens.note("Your age, when you need the money, your savings, income and debts."));
            if (q == QuizService.CAPACITY_QUESTIONS)
                list.getChildren().addAll(Screens.section("Part 2 · How you feel about risk"),
                        Screens.note("How you react to losses, what you want, and what you know."));
            groups[q] = new ToggleGroup();
            Label text = new Label((q + 1) + ". " + questions[q]);
            text.getStyleClass().add("card-heading");
            text.setWrapText(true);
            VBox box = new VBox(8, text);
            String[] options = r.app().quizOptions(q);
            for (int o = 0; o < options.length; o++) {
                RadioButton rb = Screens.option(new RadioButton(options[o]));
                rb.setToggleGroup(groups[q]);
                rb.setUserData(o);
                box.getChildren().add(rb);
            }
            box.getStyleClass().add("card");
            list.getChildren().add(box);
        }

        // ---- result card, at the top so it is seen straight away ----
        VBox resultCard = new VBox(8);
        resultCard.getStyleClass().add("card");
        Investor inv = (Investor) r.app().currentUser();
        if (r.app().lastAssessment() != null) {
            showAssessment(r, resultCard, r.app().lastAssessment());
        } else if (inv.getProfile() != null) {
            Label result = new Label("Your risk profile: " + Screens.titleCase(inv.getProfile().name()));
            result.getStyleClass().add("result-text");
            resultCard.getChildren().addAll(result, new Label("Answer the 12 questions again to change it."),
                    buildButton(r));
        } else {
            resultCard.setVisible(false);
            resultCard.setManaged(false);
        }

        FlowPane cards = new FlowPane(14, 14);
        fillProfileCards(cards, inv.getProfile());

        Button submit = Screens.primary("See my result");
        if (inv.getProfile() != null) submit.getStyleClass().remove("primary");
        Label working = Screens.note("");
        Parent[] page = new Parent[1];          // filled in below, so the button can scroll it
        submit.setOnAction(e -> {
            int[] answers = new int[questions.length];
            for (int q = 0; q < questions.length; q++)
                answers[q] = groups[q].getSelectedToggle() == null
                        ? -1 : (Integer) groups[q].getSelectedToggle().getUserData();

            submit.setDisable(true);
            working.setText(r.app().aiConfigured()
                    ? "The ILMU AI is assessing your answers..." : "Assessing your answers...");
            Task<RiskProfile> task = new Task<>() {
                @Override
                protected RiskProfile call() throws Exception {
                    return r.app().submitQuiz(answers);   // InvalidInput if any is -1
                }
            };
            task.setOnSucceeded(ev -> {
                submit.setDisable(false);
                working.setText("");
                showAssessment(r, resultCard, r.app().lastAssessment());
                fillProfileCards(cards, task.getValue());      // move the "Your profile" tag
                resultCard.setVisible(true);
                resultCard.setManaged(true);
                submit.getStyleClass().remove("primary");     // the next step is now the main action
                ((ScrollPane) page[0]).setVvalue(0);           // jump up to the result
            });
            task.setOnFailed(ev -> {
                submit.setDisable(false);
                working.setText("");
                if (task.getException() instanceof AdWiseException)
                    r.showError((AdWiseException) task.getException());
            });
            Thread t = new Thread(task);
            t.setDaemon(true);
            t.start();
        });

        page[0] = Screens.page("Risk Quiz", resultCard, list, submit, working,
                Screens.section("What the profiles mean"), cards);
        return page[0];
    }

    /** The profile, why, what to fix first, what suits, and who decided. */
    private static void showAssessment(Router r, VBox card, ProfileAssessment a) {
        Label result = new Label("Your risk profile: " + Screens.titleCase(a.profile.name()));
        result.getStyleClass().add("result-text");
        card.getChildren().setAll(result, Screens.note(a.source),
                labelled("Why", a.reason));
        boolean warn = !a.warnings.isEmpty() && !a.warnings.equalsIgnoreCase("None.")
                && !a.warnings.equalsIgnoreCase("None");
        Label w = labelled("Before you invest", warn ? a.warnings : "Nothing to fix first.");
        if (warn) w.getStyleClass().add("status-bad");
        card.getChildren().addAll(w, labelled("Suits you", a.suits));
        if (!a.note.isEmpty()) {
            Label note = new Label(a.note);
            note.setWrapText(true);
            note.getStyleClass().add("success-text");
            card.getChildren().add(note);
        }
        card.getChildren().addAll(Screens.note(a.ruleCheck), buildButton(r));
    }

    private static Label labelled(String what, String text) {
        Label l = new Label(what + ": " + text);
        l.setWrapText(true);
        return l;
    }

    private static Button buildButton(Router r) {
        Button next = Screens.primary("Build my portfolio");
        next.setOnAction(e -> r.show(Screen.BUILD));
        return next;
    }

    /** One card per profile: its limits, and which one is yours. */
    private static void fillProfileCards(FlowPane cards, RiskProfile mine) {
        RiskProfile[] all = { new Conservative(), new Moderate(), new Aggressive() };
        cards.getChildren().clear();
        for (int i = 0; i < all.length; i++) {
            Label name = new Label(Screens.titleCase(all[i].name()));
            name.getStyleClass().add("card-heading");
            Label advice = new Label(all[i].getAdvice());
            advice.setWrapText(true);
            VBox card = new VBox(6, name, advice,
                    new Label("Volatility up to " + Screens.pct(all[i].maxVolatility())),
                    new Label("Shares and REITs up to " + Screens.pct(all[i].maxEquityShare())));
            if (mine != null && mine.name().equals(all[i].name())) {
                Label yours = new Label("Your profile");
                yours.getStyleClass().add("success-text");
                card.getChildren().add(1, yours);
            }
            card.getStyleClass().add("card");
            card.setPrefWidth(250);
            cards.getChildren().add(card);
        }
    }
}
