package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.exception.AdWiseException;
import my.edu.um.adwise.model.profile.Aggressive;
import my.edu.um.adwise.model.profile.Conservative;
import my.edu.um.adwise.model.profile.Moderate;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.model.user.Screen;
import my.edu.um.adwise.ui.Router;

/** Risk quiz: questions come from the backend, the profile is set by submitQuiz. Owner: A */
public class QuizView {

    public static Parent create(Router r) {
        String[] questions = r.app().quizQuestions();
        ToggleGroup[] groups = new ToggleGroup[questions.length];

        VBox list = new VBox(14);
        for (int q = 0; q < questions.length; q++) {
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
        Label result = new Label();
        result.getStyleClass().add("result-text");
        Label advice = new Label();
        advice.setWrapText(true);
        Button next = Screens.primary("Build my portfolio");
        next.setOnAction(e -> r.show(Screen.BUILD));
        VBox resultCard = new VBox(8, result, advice, next);
        resultCard.getStyleClass().add("card");

        Investor inv = (Investor) r.app().currentUser();
        if (inv.getProfile() != null) {
            result.setText("Your risk profile: " + Screens.titleCase(inv.getProfile().name()));
            advice.setText("Answer the questions again to change it.");
        } else {
            resultCard.setVisible(false);
            resultCard.setManaged(false);
        }

        FlowPane cards = new FlowPane(14, 14);
        fillProfileCards(cards, inv.getProfile());

        Button submit = Screens.primary("See my result");
        if (inv.getProfile() != null) submit.getStyleClass().remove("primary");
        Parent[] page = new Parent[1];          // filled in below, so the button can scroll it
        submit.setOnAction(e -> {
            int[] answers = new int[questions.length];
            for (int q = 0; q < questions.length; q++)
                answers[q] = groups[q].getSelectedToggle() == null
                        ? -1 : (Integer) groups[q].getSelectedToggle().getUserData();
            try {
                RiskProfile p = r.app().submitQuiz(answers);   // InvalidInput if any is -1
                result.setText("Your risk profile: " + Screens.titleCase(p.name()));
                advice.setText(p.getAdvice());
                fillProfileCards(cards, p);                    // move the "Your profile" tag
                resultCard.setVisible(true);
                resultCard.setManaged(true);
                submit.getStyleClass().remove("primary");     // the next step is now the main action
                ((ScrollPane) page[0]).setVvalue(0);           // jump up to the result
            } catch (AdWiseException ex) {
                r.showError(ex);
            }
        });

        page[0] = Screens.page("Risk Quiz", resultCard, list, submit,
                Screens.section("What the profiles mean"), cards);
        return page[0];
    }

    /** One card per profile: its score range, its limits, and which one is yours. */
    private static void fillProfileCards(FlowPane cards, RiskProfile mine) {
        RiskProfile[] all = { new Conservative(), new Moderate(), new Aggressive() };
        String[] scores = { "Score 5-11", "Score 12-18", "Score 19-25" };   // RiskProfile.fromScore
        cards.getChildren().clear();
        for (int i = 0; i < all.length; i++) {
            Label name = new Label(Screens.titleCase(all[i].name()));
            name.getStyleClass().add("card-heading");
            Label advice = new Label(all[i].getAdvice());
            advice.setWrapText(true);
            VBox card = new VBox(6, name, Screens.note(scores[i]), advice,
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
